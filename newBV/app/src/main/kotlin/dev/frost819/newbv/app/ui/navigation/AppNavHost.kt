package dev.frost819.newbv.app.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Typography
import androidx.tv.material3.darkColorScheme
import dev.frost819.newbv.app.ui.glass.GlassBackdrop
import dev.frost819.newbv.app.ui.glass.LocalFocusStyle
import dev.frost819.newbv.data.datastore.Prefs
import dev.frost819.newbv.app.ui.screen.detail.videoDetailScreen
import dev.frost819.newbv.app.ui.screen.home.homeScreen
import dev.frost819.newbv.app.ui.screen.live.liveAreaScreen
import dev.frost819.newbv.app.ui.screen.live.liveFollowScreen
import dev.frost819.newbv.app.ui.screen.login.loginScreen
import dev.frost819.newbv.app.ui.screen.pgc.pgcFeatureScreen
import dev.frost819.newbv.app.ui.screen.player.livePlayerScreen
import dev.frost819.newbv.app.ui.screen.player.videoPlayerScreen
import dev.frost819.newbv.app.ui.screen.search.searchResultScreen
import dev.frost819.newbv.app.ui.screen.settings.settingsScreen
import dev.frost819.newbv.app.ui.screen.user.followScreen
import dev.frost819.newbv.app.ui.screen.user.userSpaceScreen
import dev.frost819.newbv.app.ui.screen.user.userSwitchScreen
import dev.frost819.newbv.core.log.Loggers

/**
 * 应用 Navigation 宿主。
 *
 * 单 Activity 架构：所有页面通过 Navigation-Compose 导航，无新 Activity 启动。
 * 路由定义见 [Routes]。
 *
 * 全站背景与深色 TV 主题在此统一铺一次：
 * - [GlassBackdrop] 让所有路由页面（含详情页、播放页、搜索结果、用户空间等
 *   二级页）共享同一层极致模糊海报，避免逐个页面铺底导致深浅不一或漏铺；
 * - TV 深色配色保证二级页的 tv.Text 在暗底上是浅色文字，不会变成黑字。
 * 各页面自身保持透明；播放器仅在视频画面之外透出此背景。
 *
 * @param navController 导航控制器，默认使用 [rememberNavController]
 * @param startDestination 起始路由，默认 [HomeRoute]
 */
@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController(),
    startDestination: Any = HomeRoute,
) {
    val logger = Loggers.get("AppNavHost")


    // 焦点样式只在此订阅一次，通过 CompositionLocal 下发给全站所有 aerialFocus，
    // 避免每个卡片/列表项各自 collectAsState 造成的协程与 Flow 订阅风暴。
    val focusStyle by Prefs.focusStyleFlow.collectAsState()

    LaunchedEffect(navController) {
        var previousRoute: String? = null
        navController.currentBackStackEntryFlow.collect { entry ->
            val route = entry.destination.route?.substringAfterLast('.') ?: "unknown"
            if (previousRoute != null && previousRoute != route) {
                logger.info { "[NAV] from=$previousRoute to=$route" }
            }
            previousRoute = route
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GlassBackdrop()

        MaterialTheme(
            colorScheme = darkColorScheme(),
            typography =
                Typography().let { base ->
                    base.copy(
                        displaySmall = base.displaySmall.copy(color = Color.White),
                        displayMedium = base.displayMedium.copy(color = Color.White),
                    )
                },
        ) {
            CompositionLocalProvider(LocalFocusStyle provides focusStyle) {
                NavHost(
                    navController = navController,
                    startDestination = startDestination,
                ) {
                    // ── 主流程 ────────────────────────────────────────────────
                    homeScreen(navController)
                    searchResultScreen(navController)

                    // ── 视频详情 ─────────────────────────────────────────────
                    videoDetailScreen(navController)

                    // ── 直播 ─────────────────────────────────────────────────
                    liveAreaScreen(navController)
                    liveFollowScreen(navController)

                    // ── 播放器 ───────────────────────────────────────────────
                    videoPlayerScreen(navController)
                    livePlayerScreen(navController)

                    // ── 用户 ─────────────────────────────────────────────────
                    userSpaceScreen(navController)
                    followScreen(navController)

                    // ── PGC ──────────────────────────────────────────────────
                    pgcFeatureScreen(navController)

                    // ── 设置 ─────────────────────────────────────────────────
                    settingsScreen(navController)
                    userSwitchScreen(navController)

                    // ── 登录 ─────────────────────────────────────────────────
                    loginScreen(navController)
                }
            }
        }
    }
}
