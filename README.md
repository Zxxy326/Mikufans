<div align="center">

# Mikufans

**基于 newBV 的 Android TV 哔哩哔哩客户端 · 自有版本线**

[![Android](https://img.shields.io/badge/Android-5.0%2B-informational?logo=android)](https://apilevels.com/)
[![Release](https://img.shields.io/github/v/release/Zxxy326/Mikufans?label=release&logo=github)](https://github.com/Zxxy326/Mikufans/releases)

</div>

---

Mikufans 是基于 [newBV](https://github.com/Frost819/newBV) 定制的 [哔哩哔哩](https://www.bilibili.com) 第三方 **Android TV** 客户端，采用 Jetpack Compose 开发，支持 Android 5.0+。本项目使用独立的版本线与正式签名密钥，与上游 newBV 不共享更新。

> 中国大陆地区不推荐使用，如有相关需求请使用 [云视听小电视](https://app.bilibili.com)。

## 下载与安装

### 最新版本

| 项目 | 内容 |
|---|---|
| 版本 | **v1.0.0.r1**（versionName 1.0.0 / versionCode 1） |
| APK | [Mikufans_1.0.0_r1_release.apk](https://github.com/Zxxy326/Mikufans/releases/download/v1.0.0/Mikufans_1.0.0_r1_release.apk)（7.4 MB） |
| 发布页 | https://github.com/Zxxy326/Mikufans/releases/tag/v1.0.0 |
| 签名 | 正式密钥，SHA256 指纹 `2C:01:A4:78:FB:0D:21:22` |

### 安装说明

- 直接下载 APK，通过 U 盘、局域网或 TV 浏览器安装。
- **从调试版或其他签名的版本升级时，必须先卸载旧版再安装**，否则会报 `INSTALL_FAILED_UPDATE_INCOMPATIBLE`（签名不一致）。
- 切换正式签名后首次安装为全新安装，原有登录状态会被清空，需要重新扫码登录。

## v1.0.0.r1 更新内容

### 视觉与交互

- **设置页重设计**：左侧图标导航 + 分组布局、当前值独立成行、玻璃质感弹窗与粉色勾选
- **Hugeicons 全局图标**：统一替换为 Hugeicons（MIT）圆润矢量图标，修复图标偏移与显示不全
- **播放器控制栏**：按钮改为「图标 + 文字」并等宽铺满，进度条采用品牌粉三段明度配色
- **播放器菜单**：二级菜单半宽收窄、一级导航纯图标化
- **个人页**：观看历史两行卡片铺满内容区，头像卡焦点缩放收敛

### 功能补齐

- 动态页关注列表与头像显示、TV IP 搜索
- 直播页分区切换与分页加载
- 播放设置新增「显示搜索热词 / 默认弹幕 / 默认字幕」，移除不适用项
- 修复 UP 主页及其他页面视频卡片标题过暗问题

## 项目特性（继承自 newBV）

- 直播观看：推荐 / 分区 / 关注 / 排行榜，HLS/FLV 多线路，WebSocket 实时弹幕
- 评论系统：预览 + 独立弹窗、楼中楼、无限滚动
- 缓存自动清理（LRU 策略）、D-pad / 触屏双模式、播放器手势
- 深色 / 浅色 / 跟随系统主题
- Media3 播放器（VOD + Live）、Hilt 依赖注入、StateFlow 单向数据流

## 构建

- 环境：JDK 17 + Android SDK（compileSdk 36）
- 正式签名密钥通过 `signing.properties` 配置（`releaseStoreFile` / `releaseStorePassword` / `releaseKeyAlias` / `releaseKeyPassword`）
- 发布脚本：`bash publish-release.sh`（按提示粘贴 classic PAT，需 `repo` 权限）

## 致谢与许可

- 源自 [aaa1115910/bv](https://github.com/aaa1115910/bv) 与 [Frost819/newBV](https://github.com/Frost819/newBV)
- 图标：[Hugeicons](https://hugeicons.com)（MIT）
- 弹幕渲染：[AkDanmaku](https://github.com/Frost819/AkDanmaku)
- MIT License
