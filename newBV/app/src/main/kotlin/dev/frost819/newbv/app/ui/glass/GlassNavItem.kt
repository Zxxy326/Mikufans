package dev.frost819.newbv.app.ui.glass

/**
 * Liquid Glass 主导航的 8 个栏目。
 *
 * 这是 app 层的 UI 枚举，不复用 data 模块的 [LeftNaviItem]/[HomeTopNavItem]，
 * 因为新导航把原本的两层（左侧抽屉 + 首页 Tab）拍平为一层，语义已改变。
 * 顺序即界面从左到右的显示顺序。
 */
enum class GlassNavItem(
    val displayName: String,
) {
    Home("首页"),
    Hot("热门"),
    Rank("排行"),
    Dynamic("动态"),
    Chase("追番"),
    Live("直播"),
    Personal("我的"),
    Search("搜索"),
    ;

    companion object {
        /** 默认选中的栏目。 */
        val DEFAULT: GlassNavItem = Home
    }
}
