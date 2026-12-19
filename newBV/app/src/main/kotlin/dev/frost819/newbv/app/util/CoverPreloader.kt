package dev.frost819.newbv.app.util

import android.content.Context
import coil3.SingletonImageLoader
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade

/**
 * Hero 封面预热：把接下来可能展示的封面提前解码进 Coil 内存缓存。
 *
 * 为什么需要它：首页 Hero 按**全屏尺寸**请求封面，底部横滑卡片按**缩略尺寸**请求同一个
 * URL。Coil 的内存缓存 key 包含请求尺寸，所以两者无法互相复用 —— 焦点每移动一格，
 * Hero 都要重新下载/解码一整张全屏图。实测弱 GPU 电视上这是首页最主要的卡顿来源
 * （gfxinfo：UI 线程慢帧多、`Slow bitmap uploads=0`，说明卡在解码与绘制而非纹理上传）。
 *
 * 做法：焦点落到第 i 张卡片时，把 i±1 的全屏封面提前解码好；焦点真正移过去时
 * 直接命中内存缓存、零解码。
 *
 * 关键约束：[width]/[height] 必须与 Hero 实际请求的尺寸**完全一致**，否则内存缓存
 * key 不匹配，预热不但无效、还白耗一次 CPU 与内存。因此两侧都从 [heroCoverSize]
 * 取尺寸，保证同源。
 */
object CoverPreloader {
    /**
     * 预热一张封面。
     *
     * 直接 `enqueue` 即可：Coil 会在后台线程完成下载+解码并写入内存缓存，
     * 相同 key 的进行中请求由其内部去重，所以不必自己做防抖表。
     */
    fun preload(
        context: Context,
        url: String?,
        width: Int,
        height: Int,
    ) {
        if (url.isNullOrBlank() || width <= 0 || height <= 0) return
        val request =
            ImageRequest
                .Builder(context)
                .data(url)
                .size(width, height)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .crossfade(false)
                .build()
        SingletonImageLoader.get(context).enqueue(request)
    }
}

/**
 * Hero 封面的统一请求尺寸（像素）。
 *
 * 取屏幕像素而不是 composable 的测量约束：应用是全屏 TV 界面，两者基本一致；
 * 更重要的是全屏解码本来就是这个量级，固定下来才能让预热与正式请求的缓存 key 对齐。
 */
fun heroCoverSize(context: Context): Pair<Int, Int> {
    val metrics = context.resources.displayMetrics
    return metrics.widthPixels to metrics.heightPixels
}
