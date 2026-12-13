package dev.frost819.newbv.app.ui.screen.main

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import dev.frost819.newbv.app.ui.component.rememberDoublePressExit
import dev.frost819.newbv.app.ui.component.rememberFocusSaver
import dev.frost819.newbv.app.ui.component.user.UserPanel
import dev.frost819.newbv.app.ui.glass.GlassNavItem
import dev.frost819.newbv.app.ui.glass.GlassTopNav
import dev.frost819.newbv.app.ui.screen.home.GlassDynamicScreen
import dev.frost819.newbv.app.ui.screen.home.GlassRankScreen
import dev.frost819.newbv.app.ui.screen.home.RecommendScreen
import dev.frost819.newbv.app.ui.screen.live.GlassLiveContent
import dev.frost819.newbv.app.ui.screen.personal.GlassPersonalContent
import dev.frost819.newbv.app.ui.screen.pgc.GlassPgcContent
import dev.frost819.newbv.app.ui.screen.search.SearchInputContent
import dev.frost819.newbv.app.viewmodel.home.HomeViewModel
import dev.frost819.newbv.app.viewmodel.search.SearchInputViewModel
import dev.frost819.newbv.app.viewmodel.user.UserViewModel
import dev.frost819.newbv.app.viewmodel.weather.WeatherViewModel
import dev.frost819.newbv.core.log.Loggers

/** 焦点追踪日志：统一 tag=FOCUS_TRACE，装机后用 logcat -s FOCUS_TRACE 抓取。 */
private val focusLog = Loggers.get("FOCUS_TRACE")

/**
 * 主页面框架（Liquid Glass 版）。
 *
 * 与原版的区别：去掉左侧 NavigationDrawer，改为单个 [GlassTopNav] 驱动 8 栏目，
 * 把原本的两层导航（左侧抽屉 + 首页 Tab）拍平为一层。内容区用 [AnimatedContent] 切换。
 *
 * 栏目映射：首页=推荐流、热门=热门流、排行=占位、动态=动态流、
 * 追番=PGC、直播=直播、我的=个人页、搜索=搜索入口。
 *
 * 背景统一使用一张海报并做极致模糊，目的是兜底低分辨率封面：
 * 模糊后只剩色彩氛围，任何质量的封面都能作为背景，且玻璃面板有内容可透。
 *
 * 保留双击返回退出与用户面板逻辑。
 *
 * @param navController 导航控制器（跳转设置/登录等页面）。
 */
@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    userViewModel: UserViewModel = hiltViewModel(),
    homeViewModel: HomeViewModel = hiltViewModel(),
    weatherViewModel: WeatherViewModel = hiltViewModel(),
) {
    val userUiState by userViewModel.uiState.collectAsState()
    val weatherUiState by weatherViewModel.uiState.collectAsState()
    val context = LocalContext.current
    var showUserPanel by remember { mutableStateOf(false) }
    var selectedItem by rememberSaveable { mutableStateOf(GlassNavItem.DEFAULT) }
    var focusInitialized by rememberSaveable { mutableStateOf(false) }

    // 首页项：仅用于启动时的初始聚焦；当前栏目项：上键/返回键回顶栏的落点。
    // 搜索页软键盘另用一个 requester，避免与导航首项共用一个导致 requestFocus 目标不确定。
    val navFocusRequester = remember { FocusRequester() }
    val navSelectedFocusRequester = remember { FocusRequester() }
    val searchKeyboardFocusRequester = remember { FocusRequester() }
    // 首页 Hero 的「立即播放」：从顶栏下移时焦点应落在这里，
    // 而不是几何上更靠近 pill 中心的「稍后再看」。
    var homePlayFocusRequester by remember { mutableStateOf<FocusRequester?>(null) }
    // 顶栏下键后置 true，等待 Hero requester 就绪后只聚焦一次（见下方 LaunchedEffect）。
    // 取代原先 repeat(8) 盲重试：那会在用户继续下键时反复把焦点拽回 Hero。
    var pendingHeroFocus by remember { mutableStateOf(false) }
    var navRowFocused by remember { mutableStateOf(false) }
    val focusSaver = rememberFocusSaver()

    // Hero requester 就绪 + 有待处理请求 => 只聚焦一次，随后清零。
    // onPlayFocusReady 可能在下键之后才上报（Hero 首帧加载慢），此 effect 会在其就绪时补一次。
    LaunchedEffect(pendingHeroFocus, homePlayFocusRequester) {
        if (pendingHeroFocus) {
            val requester = homePlayFocusRequester
            if (requester != null) {
                val ok = runCatching { requester.requestFocus() }.isSuccess
                focusLog.info { "[FOCUS] pendingHeroFocus 单次聚焦 Hero播放键, success=$ok" }
                pendingHeroFocus = false
            } else {
                focusLog.info { "[FOCUS] pendingHeroFocus=true 但 requester 尚未就绪, 继续等待" }
            }
        }
    }

    // 只保留 RestoreFocus 真正生效Determine：函数入口调用不代表抢焦点（内部是 LaunchedEffect(Unit)）。
    if (focusInitialized) {
        focusSaver.RestoreFocus()
    }

    val handleBack =
        rememberDoublePressExit(
            onExit = { (context as? android.app.Activity)?.finish() },
            message = "再按一次退出",
        )

    val onFocusToNav: () -> Unit = {
        focusLog.info { "[FOCUS] onFocusToNav() -> navFocusRequester.requestFocus()" }
        runCatching { navFocusRequester.requestFocus() }
    }
    val onFocusToCurrentNav: () -> Unit = {
        focusLog.info { "[FOCUS] onFocusToCurrentNav() -> navSelectedFocusRequester.requestFocus()" }
        runCatching { navSelectedFocusRequester.requestFocus() }
    }

    LaunchedEffect(Unit) {
        if (!focusInitialized) {
            focusInitialized = true
            focusSaver.clearFocusedKey()
            focusLog.info { "[FOCUS] init 首次聚焦 -> onFocusToNav()" }
            onFocusToNav()
        }
    }

    // 返回键分两级：焦点在内容区时先回到当前栏目顶栏（不切页）；
    // 焦点已在顶栏时才执行原来的"回首页 / 双击退出"。
    BackHandler {
        focusLog.info { "[FOCUS] BackHandler 触发, navRowFocused=$navRowFocused, selectedItem=$selectedItem" }
        when {
            !navRowFocused -> onFocusToCurrentNav()
            selectedItem != GlassNavItem.Home -> {
                selectedItem = GlassNavItem.Home
                onFocusToNav()
            }
            else -> handleBack()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // 背景由 AppNavHost 统一铺 GlassBackdrop，此处保持透明，
        // 避免同屏叠加多层模糊导致整体过暗。

        // 内容铺满整屏，导航悬浮其上；首页 Hero 因此能延伸到屏幕顶端，
        // 不再露出一条导航高度的深色底。其它栏目自行下移，避免内容被导航压住。
        AnimatedContent(
            targetState = selectedItem,
            label = "glass-main-content",
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            modifier = Modifier.fillMaxSize(),
        ) { screen ->
            val contentModifier =
                Modifier
                    .fillMaxSize()
                    .then(
                        if (screen == GlassNavItem.Home) {
                            Modifier
                        } else {
                            Modifier.padding(top = CONTENT_TOP_INSET_DP.dp)
                        },
                    )
            Box(modifier = contentModifier) {
                when (screen) {
                    GlassNavItem.Home ->
                        RecommendScreen(
                            viewModel = homeViewModel,
                            navController = navController,
                            focusSaver = focusSaver,
                            onPlayFocusReady = {
                                focusLog.info { "[FOCUS] onPlayFocusReady 上报 Hero 播放键 requester" }
                                homePlayFocusRequester = it
                            },
                        )
                    GlassNavItem.Hot ->
                        dev.frost819.newbv.app.ui.screen.home.PopularScreen(
                            viewModel = homeViewModel,
                            navController = navController,
                            focusSaver = focusSaver,
                        )
                    GlassNavItem.Rank ->
                        GlassRankScreen(
                            navController = navController,
                            focusSaver = focusSaver,
                            onFocusUp = onFocusToCurrentNav,
                        )
                    GlassNavItem.Dynamic ->
                        GlassDynamicScreen(
                            viewModel = homeViewModel,
                            navController = navController,
                            focusSaver = focusSaver,
                        )
                    GlassNavItem.Chase ->
                        GlassPgcContent(
                            navController = navController,
                            focusSaver = focusSaver,
                        )
                    GlassNavItem.Live ->
                        GlassLiveContent(
                            navController = navController,
                            focusSaver = focusSaver,
                            onFocusUp = onFocusToCurrentNav,
                        )
                    GlassNavItem.Personal ->
                        GlassPersonalContent(
                            navController = navController,
                            focusSaver = focusSaver,
                        )
                    GlassNavItem.Search -> {
                        val searchInputViewModel: SearchInputViewModel = hiltViewModel()
                        SearchInputContent(
                            viewModel = searchInputViewModel,
                            focusRequester = searchKeyboardFocusRequester,
                            focusSaver = focusSaver,
                            onSearch = { keyword, type ->
                                searchInputViewModel.commitSearch(keyword) {
                                    navController.navigate(
                                        dev.frost819.newbv.app.ui.navigation.SearchResultRoute(
                                            keyword = keyword,
                                            type = type.httpTypeParam,
                                        ),
                                    )
                                }
                            },
                        )
                    }
                }
            }
        }

        // 外层 Box 负责观察"焦点是否在导航条内"：BackHandler 据此决定返回键是
        // 回顶栏还是切页/退出。hasFocus 覆盖子项聚焦的情况，isFocused 不会。
        Box(
            modifier =
                Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(top = NAV_TOP_PADDING_DP.dp)
                    .zIndex(2f)
                    .onFocusChanged { navRowFocused = it.hasFocus },
        ) {
            GlassTopNav(
                items = GlassNavItem.entries,
                selected = selectedItem,
                avatarUrl = userUiState.avatar,
                nickname = userUiState.username,
                isLoggedIn = userUiState.isLogin,
                userLevel = userUiState.level,
                isSeniorMember = userUiState.isSeniorMember,
                weatherState = weatherUiState,
                focusRequester = navFocusRequester,
                selectedFocusRequester = navSelectedFocusRequester,
                onSelected = { selectedItem = it },
                onClick = { selectedItem = it },
                onFocusDown =
                    if (selectedItem == GlassNavItem.Home) {
                        {
                            // 只标记待聚焦，由 LaunchedEffect 在 requester 就绪后请求一次。
                            // 不再用 repeat(8) 盲重试——那会在用户继续下键时把焦点反复拽回 Hero。
                            focusLog.info { "[FOCUS] onFocusDown 下键 -> pendingHeroFocus=true" }
                            pendingHeroFocus = true
                            true
                        }
                    } else {
                        null
                    },
            )
        }

        if (showUserPanel) {
            val userPanelFocusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
            LaunchedEffect(Unit) {
                runCatching { userPanelFocusRequester.requestFocus() }
            }
            BackHandler { showUserPanel = false }
            Dialog(
                onDismissRequest = { showUserPanel = false },
                properties =
                    DialogProperties(
                        usePlatformDefaultWidth = false,
                        dismissOnBackPress = true,
                    ),
            ) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.6f)),
                ) {
                    UserPanel(
                        modifier =
                            Modifier
                                .align(Alignment.Center)
                                .width(400.dp)
                                .padding(12.dp),
                        focusRequester = userPanelFocusRequester,
                        onHide = { showUserPanel = false },
                        onGoUserSwitch = {
                            showUserPanel = false
                            navController.navigate(dev.frost819.newbv.app.ui.navigation.UserSwitchRoute)
                        },
                        onGoFollowList = {
                            showUserPanel = false
                            val uid = userUiState.uid
                            if (uid != 0L) {
                                navController.navigate(
                                    dev.frost819.newbv.app.ui.navigation.FollowRoute(mid = uid),
                                )
                            }
                        },
                    )
                }
            }
        }
    }
}

/** 导航顶部留白：设计稿 30px → 15dp。 */
private const val NAV_TOP_PADDING_DP = 15

/** 导航整体占据的顶部高度：留白 15dp + 导航高 40dp，非首页内容据此下移。 */
private const val CONTENT_TOP_INSET_DP = 55

