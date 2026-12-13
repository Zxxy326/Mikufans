<div align="center">

# Mikufans

**基于 newBV 的 Android TV 哔哩哔哩客户端**

[![Android](https://img.shields.io/badge/Android-5.0%2B-informational?logo=android)](https://apilevels.com/)
[![Release](https://img.shields.io/github/v/release/Zxxy326/Mikufans?label=release&logo=github)](https://github.com/Zxxy326/Mikufans/releases)

</div>

---

Mikufans 是基于 [newBV](https://github.com/Frost819/newBV) 定制的 [哔哩哔哩](https://www.bilibili.com) 第三方 **Android TV** 客户端，使用 Jetpack Compose 开发，支持 Android 5.0+，为遥控器与「十英尺」观看场景设计。

> 中国大陆地区不推荐使用，如有相关需求请使用 [云视听小电视](https://app.bilibili.com)。

## 下载与安装

### 最新版本

| 项目 | 内容 |
|---|---|
| 版本 | **v1.0.1**（versionCode 2） |
| APK | [Mikufans_1.0.1_release.apk](https://github.com/Zxxy326/Mikufans/releases/download/v1.0.1/Mikufans_1.0.1_release.apk) |
| 发布页 | https://github.com/Zxxy326/Mikufans/releases |
| 签名 | 正式密钥，SHA256 指纹 `2C:01:A4:78:FB:0D:21:22` |

### 安装说明

- 直接下载 APK，通过 U 盘、局域网或 TV 浏览器安装。
- 从调试版或其他签名的版本升级时，必须先卸载旧版再安装，否则会报 `INSTALL_FAILED_UPDATE_INCOMPATIBLE`（签名不一致）。
- 后续版本沿用同一签名，可覆盖升级，登录状态与设置保留。

### 装机并优化启动速度（交给 AI 执行）

新装 APK 默认以 `verify` 编译，内置的 Baseline Profile 不会生效，冷启动会慢约 44%（MiTV 实测 ~928ms vs ~518ms）。下面这段指令可**整段复制给 AI 直接执行**，完成「装包 → 激活 profile → 校验 → 冷启动取样」全流程。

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

## 功能特性

### 空降助手（SponsorBlock 众包片段）

- 自动拉取众包标记的赞助、片头、片尾等片段并跳过，播放中提示「已跳过 X 片段」
- 12 个片段类别 × 5 种策略：总是跳过 / 跳过一次 / 手动跳过 / 仅显示 / 禁用
- 服务器地址可在设置中修改，兼容任意 SponsorBlock 协议实例
- 进度条以类别配色画出片段区间，跳过前后都能看到
- 跳过上限（30 秒 / 1 分钟 / 2 分钟 / 5 分钟）：超过长度的片段只标记不跳，避免被错误标注带到视频结尾

> 上游 BilibiliSponsorBlock 已于 2026-12 停止维护并关停官方服务端。默认指向继承其数据库的社区实例，若镜像失效，可在「设置 → 播放设置 → 空降助手 → 服务器地址」更换。

### 内容过滤

- 关键词、正则、屏蔽 UP 三类规则，只存本机，不依赖登录
- 一次配置同时作用于首页推荐、相关推荐与弹幕
- 总开关关闭时不做任何解析与匹配，不影响加载性能

### 播放

- Media3 播放器（点播 + 直播），支持 HLS / FLV 多线路
- 画质、视频编码（AVC / HEVC / AV1）、音频编码、音轨、倍速、字幕手动切换
- 进度条三段明度配色（已缓冲 / 已播放 / 未缓冲），亮画面上仍可区分
- 遥控器左右键跳转（连按加速）、双击返回退出、播放结束动作可配
- 播放器内自定义快捷键映射、播放器调试信息、CDN 测速
- 分 P / 合集 / 番剧（PGC）观看，相关推荐浮层

### 弹幕

- AkDanmaku 弹幕渲染，支持透明度、字号、滚动速度、显示区域
- 防遮挡蒙版、AI 云屏蔽等级、账号云端屏蔽规则（关键词 / 正则 / 用户）
- 点播与直播共用同一套屏蔽判定

### 搜索与发现

- 5 类结果：视频 / 番剧 / 影视 / UP 主 / 直播间，支持排序与时长筛选
- 搜索失败自动重试，不再卡在加载态
- 搜索历史、热搜、联想词，遥控器输入友好
- 首页推荐、热门、排行榜、UP 主页、动态、直播分区与关注

### 详情与社交

- 视频详情、简介、分 P、三连交互、评论（预览 + 独立弹窗 + 楼中楼）
- 个人中心：历史、稍后再看、收藏、关注、账号切换、扫码登录

### 界面与 TV 交互

- 玻璃拟态 UI + 统一焦点体系，焦点框不越界、不跳动
- Hugeicons 全局图标（MIT）
- 深色 / 浅色 / 跟随系统主题；界面缩放适配不同电视
- 设置分组：播放设置、界面设置、更多设置、存储管理、设备信息、关于
- 缓存 LRU 自动清理、应用内在线更新

## 技术栈

- Kotlin + Jetpack Compose（TV Material3）、Hilt 依赖注入、StateFlow 单向数据流
- Media3（ExoPlayer）点播/直播、gRPC + HTTP 双接口、DataStore 持久化
- 多模块：`app`、`data`、`bili-api`、`player`、`danmaku-engine`、`core`

## 构建

- 环境：JDK 17 + Android SDK（compileSdk 36）
- 源码位于 `newBV/`，构建：`cd newBV && ./gradlew :app:assembleRelease`
- 正式签名密钥通过 `newBV/signing.properties` 配置（`releaseStoreFile` / `releaseStorePassword` / `releaseKeyAlias` / `releaseKeyPassword`），该文件与 keystore 不入库
- 版本号在 `newBV/buildSrc/src/main/kotlin/AppConfiguration.kt`，规则为纯数字 `major.minor.patch`，`versionCode` 顺序递增
- 发布：`bash publish-release.sh`（读取上述版本号，创建 Release 并上传 APK；用 `GH_TOKEN` 传入 classic PAT，或按提示粘贴）

## 致谢与许可

- 源自 [aaa1115910/bv](https://github.com/aaa1115910/bv) 与 [Frost819/newBV](https://github.com/Frost819/newBV)
- 图标：[Hugeicons](https://hugeicons.com)（MIT）
- 弹幕渲染：[AkDanmaku](https://github.com/Frost819/AkDanmaku)
- MIT License
