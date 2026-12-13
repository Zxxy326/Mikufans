package dev.frost819.newbv.app.data.weather

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test

/** Open-Meteo WMO code 到顶部栏天气类别的映射。 */
class WeatherRepositoryTest {
    @Test
    fun `maps WMO codes to weather kinds`() {
        assertThat(weatherKindOf(0)).isEqualTo(WeatherKind.Clear)
        assertThat(weatherKindOf(1)).isEqualTo(WeatherKind.PartlyCloudy)
        assertThat(weatherKindOf(2)).isEqualTo(WeatherKind.PartlyCloudy)
        assertThat(weatherKindOf(3)).isEqualTo(WeatherKind.Cloudy)
        assertThat(weatherKindOf(45)).isEqualTo(WeatherKind.Fog)
        assertThat(weatherKindOf(48)).isEqualTo(WeatherKind.Fog)
        assertThat(weatherKindOf(61)).isEqualTo(WeatherKind.Rain)
        assertThat(weatherKindOf(71)).isEqualTo(WeatherKind.Snow)
        assertThat(weatherKindOf(75)).isEqualTo(WeatherKind.Snow)
        assertThat(weatherKindOf(95)).isEqualTo(WeatherKind.Thunder)
        assertThat(weatherKindOf(99)).isEqualTo(WeatherKind.Thunder)
    }
}
