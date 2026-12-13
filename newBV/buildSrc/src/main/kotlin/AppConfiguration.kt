/**
 * 应用全局配置。
 *
 * 集中管理包名、SDK 版本、版本号等构建配置，
 * 供各模块 build.gradle.kts 引用。
 */
object AppConfiguration {
    const val appId = "dev.frost819.newbv"
    const val applicationId = "com.frost819.biliroom"
    /** 对外品牌名，同时用于 APK 文件名。 */
    const val appName = "Mikufans"
    const val compileSdk = 36
    const val minSdk = 21
    const val targetSdk = 36

    /**
     * 自有版本方案（与上游 newBV 的 git tag 版本解耦）：
     * versionName = major.minor.patch，versionCode = 顺序递增的发行号。
     * 每次发版只改这里两处，APK 文件名与系统「应用信息」会同步更新。
     */
    const val versionName = "1.0.1"
    const val versionCode = 2
}
