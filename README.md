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
| 版本 | **v1.0.1.r2**（versionName 1.0.1 / versionCode 2） |
| APK | [Mikufans_1.0.1_r2_release.apk](https://github.com/Zxxy326/Mikufans/releases/download/v1.0.1/Mikufans_1.0.1_r2_release.apk)（7.4 MB） |
| 发布页 | https://github.com/Zxxy326/Mikufans/releases/tag/v1.0.1 |
| 签名 | 正式密钥，SHA256 指纹 `2C:01:A4:78:FB:0D:21:22` |

### 安装说明

- 直接下载 APK，通过 U 盘、局域网或 TV 浏览器安装。
- **从调试版或其他签名的版本升级时，必须先卸载旧版再安装**，否则会报 `INSTALL_FAILED_UPDATE_INCOMPATIBLE`（签名不一致）。
- 切换正式签名后首次安装为全新安装，原有登录状态会被清空，需要重新扫码登录。

### 装机并优化启动速度（交给 AI 执行）

新装 APK 默认以 `verify` 编译，内置的 Baseline Profile 不会生效，冷启动会慢约 44%（MiTV 实测 ~928ms vs ~518ms）。下面这段指令可**整段复制给 AI 直接执行**，完成"装包 → 激活 profile → 校验 → 冷启动取样"全流程。

```text
请帮我在 Android TV 上装机并优化启动速度，严格按以下步骤执行：

【背景】项目根目录 D:/workbuddy/bilibili；已有脚本 tools/install-perf.sh 完成
装包 + 激活 Baseline Profile + speed-profile 重编译 + 冷启动取样，幂等可重跑。
包名 PKG=com.frost819.biliroom，Activity=dev.frost819.newbv.app.MainActivity。
注意电视 ADB 的 IP 会因 DHCP 变化（历史在 192.168.31.33 / .34 之间跳），
不要写死 IP，先探测再连。

【步骤】
1. 定位设备：扫描 192.168.31.0/24 网段的 5555 端口找到电视 IP，
   然后 adb connect <IP>:5555，并用 adb devices 确认已连接。
2. 确认 APK：使用最新的 release APK（默认取
   newBV/app/build/outputs/apk/release/ 下最新的 .apk）；
   若需要指定，作为第二个参数传给脚本。
3. 执行优化脚本：
     bash tools/install-perf.sh <IP>:5555 [可选APK路径]
   脚本会依次：安装 → force-stop → 广播
   androidx.profileinstaller.action.INSTALL_PROFILE →
   cmd package compile -m speed-profile -f → 校验 status → 3 次冷启动取样。
4. 校验成功标准：dumpsys package 输出必须是 status=speed-profile；
   冷启动 TotalTime 应在 ~500-560ms。若仍是 ~900ms+ 或 status 不对，
   静置约 60 秒后重跑脚本一次（新装包后系统会忙一阵，dexopt/扫描会让
   立即取样失真）。
5. 如脚本报找不到 adb，用环境变量指定：
   ADB="D:/workbuddy/bilibili/toolchain/android-sdk/platform-tools/adb.exe"。

【要求】只在电视上验证，不要改动源码或签名配置；执行后报告探测到的 IP、
status 值和 3 次冷启动耗时。
```

## v1.0.1.r2 更新内容

### 新增：空降助手（SponsorBlock）

- 自动拉取众包标记的赞助、片头、片尾等片段并跳过，播放时提示「已跳过赞助片段」
- 12 个片段类别 × 5 种策略：总是跳过 / 跳过一次 / 手动跳过 / 仅显示 / 禁用
- **服务器地址可修改**，兼容任意 SponsorBlock 协议实例
- 进度条以类别配色画出片段区间；超过上限的片段只标记不跳（30s / 1m / 2m / 5m）

> 上游 BilibiliSponsorBlock 已于 2026-12 停止维护并关停官方服务端（`bsbsb.top` 接口已 404）。
> 默认地址指向继承其数据库的社区实例；若失效请在「设置 → 播放设置 → 空降助手 → 服务器地址」更换。

### 新增：本地内容过滤

- 关键词 / 正则 / 屏蔽 UP，只存本机、不依赖登录
- 一次配置同时作用于首页推荐、相关推荐与弹幕

### 修复

- **搜索偶发失败**：自动重试 2 次（300/600ms 退避），不再卡在加载态
- **seek 后控制条 1 秒收起**：改为跟随 5 秒自动隐藏，片段标记来得及看清

## v1.0.0.r1 更新内容（历史）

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
