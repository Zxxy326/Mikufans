package dev.frost819.newbv.app.data.weather

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.net.ssl.SSLException
import javax.inject.Singleton
import kotlin.math.roundToInt

/** WMO 天气代码，与 Open-Meteo 的 weather_code 一致。 */
enum class WeatherKind {
    Clear,
    PartlyCloudy,
    Cloudy,
    Fog,
    Rain,
    Snow,
    Thunder,
    ;

    /** 顶部栏无图标可用时的兜底文案。 */
    val label: String
        get() =
            when (this) {
                Clear -> "晴"
                PartlyCloudy -> "多云"
                Cloudy -> "阴"
                Fog -> "雾"
                Rain -> "雨"
                Snow -> "雪"
                Thunder -> "雷雨"
            }
}

/** 一次实时天气读数。 */
data class WeatherNow(
    val celsius: Int,
    val kind: WeatherKind,
    val day: Boolean,
)

/** 顶部栏天气状态：读数与地名分开，地名未定位成功时不显示。 */
data class WeatherState(
    val now: WeatherNow? = null,
    val place: String? = null,
)

/**
 * 顶部栏天气数据源，参考 aerial-tv 的实现：
 *
 * - Open-Meteo 实时天气接口 + 地名查询接口，均无需 Key，国内可访问；
 * - 城市先用本机偏好，没有则用 ipinfo.io 按公网 IP 定位，每天最多一次；
 * - 主页可见时刷新，最多每小时一次；最近一次读数缓存 3 小时，开机先显示缓存；
 * - 任何一步失败只隐藏天气，不影响顶部栏其它信息。
 *
 * 所有 Compose 可见状态只在主线程写，网络与解析在 IO 线程。
 */
@Singleton
class WeatherRepository
    @Inject
    constructor(
        @ApplicationContext context: Context,
    ) {
        private val prefs: SharedPreferences =
            context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        private val client =
            OkHttpClient
                .Builder()
                .connectTimeout(8, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .build()
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

        private val _state = MutableStateFlow(WeatherState())
        val state: StateFlow<WeatherState> = _state.asStateFlow()

        private var lastAttempt = 0L

        init {
            restoreCache()
            refreshIfStale()
        }

        /** 回到主页时调用；1 小时内不重复请求。 */
        fun refreshIfStale() {
            val now = System.currentTimeMillis()
            if (now - lastAttempt < REFRESH_MS) return
            lastAttempt = now
            scope.launch {
                val result = withContext(Dispatchers.IO) { runCatching { fetch() }.getOrNull() }
                if (result == null) return@launch
                prefs.edit().putLong(KEY_FETCHED_AT, System.currentTimeMillis()).apply()
                _state.value = result
            }
        }

        /** 启动时先显示 3 小时内的缓存，避免电视开机后长时间空白。 */
        private fun restoreCache() {
            val fetchedAt = prefs.getLong(KEY_FETCHED_AT, 0L)
            if (System.currentTimeMillis() - fetchedAt >= STALE_MS) return
            val kind = runCatching { WeatherKind.valueOf(prefs.getString(KEY_KIND, null).orEmpty()) }.getOrNull()
            if (kind == null) return
            _state.value =
                WeatherState(
                    now =
                        WeatherNow(
                            celsius = prefs.getInt(KEY_CELSIUS, 0),
                            kind = kind,
                            day = prefs.getBoolean(KEY_DAY, true),
                        ),
                    place = prefs.getString(KEY_PLACE, null),
                )
        }

        /** IO 线程：先确保有坐标，再取实时天气。 */
        private fun fetch(): WeatherState {
            var lat = prefs.getFloat(KEY_LAT, Float.NaN)
            var lon = prefs.getFloat(KEY_LON, Float.NaN)
            val locatedLongAgo = System.currentTimeMillis() - prefs.getLong(KEY_LOCATED_AT, 0L) > RELOCATE_MS
            if (lat.isNaN() || lon.isNaN() || locatedLongAgo) {
                val location = JSONObject(get("$IPINFO_URL/json"))
                val loc = location.getString("loc").split(',')
                lat = loc[0].toFloat()
                lon = loc[1].toFloat()
                val place = location.optString("city").ifBlank { null }
                prefs
                    .edit()
                    .putFloat(KEY_LAT, lat)
                    .putFloat(KEY_LON, lon)
                    .putString(KEY_PLACE, place)
                    .putLong(KEY_LOCATED_AT, System.currentTimeMillis())
                    .apply()
            }
            val json =
                JSONObject(
                    get(
                        "$OPEN_METEO_URL?latitude=$lat&longitude=$lon" +
                            "&current=temperature_2m,weather_code,is_day&timezone=auto",
                    ),
                )
            val current = json.getJSONObject("current")
            val reading =
                WeatherNow(
                    celsius = current.getDouble("temperature_2m").roundToInt(),
                    kind = weatherKindOf(current.optInt("weather_code")),
                    day = current.optInt("is_day", 1) == 1,
                )
            prefs
                .edit()
                .putLong(KEY_FETCHED_AT, System.currentTimeMillis())
                .putInt(KEY_CELSIUS, reading.celsius)
                .putString(KEY_KIND, reading.kind.name)
                .putBoolean(KEY_DAY, reading.day)
                .apply()
            return WeatherState(now = reading, place = prefs.getString(KEY_PLACE, null))
        }

        private fun get(url: String): String =
            try {
                read(url)
            } catch (e: SSLException) {
                // 老电视不信任 Let's Encrypt 根证书时退回 HTTP（本项目已放行明文）。
                read(url.replaceFirst("https://", "http://"))
            }

        private fun read(url: String): String {
            val response =
                client.newCall(Request.Builder().url(url).build()).execute().use { response ->
                    if (!response.isSuccessful) error("weather HTTP ${response.code}")
                    response.body?.string().orEmpty()
                }
            require(response.isNotBlank()) { "empty weather response" }
            return response
        }

        companion object {
            private const val PREFS_NAME = "mikufans_weather"
            private const val OPEN_METEO_URL = "https://api.open-meteo.com/v1/forecast"
            private const val IPINFO_URL = "https://ipinfo.io"
            private const val REFRESH_MS = 60 * 60 * 1000L
            private const val RELOCATE_MS = 24 * 60 * 60 * 1000L
            private const val STALE_MS = 3 * 60 * 60 * 1000L

            private const val KEY_LAT = "lat"
            private const val KEY_LON = "lon"
            private const val KEY_PLACE = "place"
            private const val KEY_LOCATED_AT = "located_at"
            private const val KEY_FETCHED_AT = "fetched_at"
            private const val KEY_CELSIUS = "celsius"
            private const val KEY_KIND = "kind"
            private const val KEY_DAY = "day"
        }
    }

/** WMO code → 天气类别；毛毛雨、阵雨等统一归为雨。 */
internal fun weatherKindOf(code: Int): WeatherKind =
    when (code) {
        0 -> WeatherKind.Clear
        1, 2 -> WeatherKind.PartlyCloudy
        3 -> WeatherKind.Cloudy
        45, 48 -> WeatherKind.Fog
        in 71..77, 85, 86 -> WeatherKind.Snow
        in 95..99 -> WeatherKind.Thunder
        else -> WeatherKind.Rain
    }
