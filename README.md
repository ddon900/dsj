<div align="center">

# 酒店直播 · HDTV

## 小型酒店 · 民宿专用的国内电视播放器

**装上一个 App，客房电视秒变有线电视 —— 即开即用，0 配置，0 维护**

基于 [mytv-android](https://github.com/yaoxieyoulei/mytv-android) 深度定制 · Kotlin · Jetpack Compose · Media3

[![Android 5.0+](https://img.shields.io/badge/Android-5.0%2B-informational?logo=android)](https://apilevels.com)
![Version 2.7.3](https://img.shields.io/badge/version-2.7.3-blue)
![License MIT](https://img.shields.io/badge/license-MIT-green)

</div>

---

## 一句话，它解决什么

开一家小型酒店或民宿，最烦的就是客房电视：拉有线电视要交年费，装机顶盒要维护，客人还总抱怨「没台看」「不会用」。

**酒店直播把这一切省掉。** 只要客房电视或盒子是安卓系统，装上它，打开就是满屏电视频道——央视、卫视、地方台全都有，节目单自动更新，遥控器上下换台，客人一看就会。

> 即开即用 · 方便快捷 · 专为国内客房场景打磨

## 为什么选它

| | 传统有线电视 / 机顶盒 | 酒店直播 HDTV |
| --- | --- | --- |
| 开通费用 | 初装费 + 每月 / 每年订阅费 | 装个 App 即可，零订阅费 |
| 部署 | 布线、装机顶盒、逐间调试 | 拷个 APK，几分钟装好一间房 |
| 频道 | 受运营商套餐限制 | 央视全套 + 各省卫视 + 地方台 |
| 节目单 | 额外设备或纸质单 | 内置每日自动更新，当前 / 下一节目一目了然 |
| 维护 | 出故障等运营商上门 | 自动更新、多线路自动兜底，省心 |
| 客人上手 | 遥控器逻辑各异 | 开机即看，上下换台，零学习成本 |

## 核心卖点

- **即开即用**：直播源、备用源、节目单全部内置，装完打开就能看，不用填任何地址。
- **频道丰富**：央视、卫视、地方台多分组，高清 / 4K 频道也能流畅播放。
- **节目单自动更新**：每天自动拉取最新节目单，当前节目、下一节目、播放进度一屏看清，凌晨也不空白。
- **稳定不掉线**：同一频道多线路，当前线路卡住自动切换；主源异常时备用源兜底。
- **遥控器友好**：专为大屏与遥控器设计，数字选台、换台反转、经典选台面板，老人小孩都会用。
- **开机自启**：客房电视一开机直接进直播，客人无需找入口。
- **自动升级**：新版本自动提示，覆盖安装即升级，不用逐间跑动。
- **轻量流畅**：原生开发，老旧安卓盒子也能跑得动。

## 界面预览

| 直播 + 当日节目单 | 选台面板 | 设置页 |
| --- | --- | --- |
| ![直播与节目单](./screenshots/Screenshot_play.png) | ![选台面板](./screenshots/Screenshot_panel.png) | ![设置页](./screenshots/Screenshot_settings.png) |

## 适用场景

小型酒店 · 民宿 · 宾馆 · 旅馆 · 服务式公寓 · 长租公寓 · 洗浴足疗休息区 · 养老院 · 员工宿舍 —— 凡是需要「打开电视就有台看」的地方，都合适。

## 快速部署（3 步搞定一间房）

1. **装**：把 APK 拷进 U 盘插到电视 / 盒子安装，或 `adb install` 一键推送。
2. **开**：打开应用，同意一次使用须知，即进入直播。
3. **看**：遥控器上下换台，OK 键选台，节目单自动就位。

> 后续升级无需重装机：应用检测到新版本会提示，覆盖安装即可，签名统一、版本递增即可持续升级。

## 下载

正式安装包通过 Gitee 发布仓库分发（国内直连，下载快）：

- 最新版：[酒店直播-2.7.3.apk](https://gitee.com/ddon900/hdtv/releases/download/v2.7.3/%E9%85%92%E5%BA%97%E7%9B%B4%E6%92%AD-2.7.3.apk)
- 历史版本与发布说明：[Gitee Releases](https://gitee.com/ddon900/hdtv/releases)

| 项目 | 值 |
| --- | --- |
| 包名 | `com.Alang.HDtv` |
| 当前版本 | 2.7.3（versionCode 273） |
| 系统要求 | Android 5.0 及以上 |
| 架构 | arm64-v8a / armeabi-v7a |

## 常见问题

**需要联网吗？** 需要。直播与节目单都走网络，客房有宽带 / Wi-Fi 即可。

**要手动配置直播源吗？** 不用。默认源与备用源均已内置，开箱即用；也支持自定义订阅源（m3u / tvbox）。

**节目单要自己做吗？** 不用。内置每日自动更新的节目单源，自动匹配频道名。

**怎么升级？** 应用启动自动检查新版本，高于本机才提示，覆盖安装即升级，不打扰客人。

**收费吗？** 应用本身免费开源（MIT）。直播内容来自网络，与本软件无关。

## 技术说明（给运维 / 开发）

- 基于 [mytv-android](https://github.com/yaoxieyoulei/mytv-android) 定制，Kotlin + Jetpack Compose + Media3。
- 频道名归一化匹配（`ChannelNameUtils`）：`CCTV1综合`、`CCTV2财经` 等带后缀名称也能正确匹配节目单。
- 节目单全天刷新 + 启动强制刷新 + 清理过期缓存，确保凌晨 / 当日节目单不空白。
- 设置页分类精简：直播源 / 节目单 / 界面 / 应用 / 更新 / 播放器 / 日志 / 推送 / 关于。
- 远程自定义设置：浏览器访问 `http://<设备IP>:10481`。

### 从源码构建

- 环境：JDK 17、Android SDK（platform 35，build-tools 34+）、Gradle 8.7（wrapper 提供）。
- 签名：在根目录新建 `key.properties`（`storePassword` / `keyPassword` / `keyAlias` / `storeFile`），keystore 放到 `tv/` 下；`key.properties`、`*.jks`、`local.properties` 均不入库。
- 构建：

  ```bash
  ./gradlew :tv:assembleRelease
  ```

  产物：`tv/build/outputs/apk/release/酒店直播-<版本>.apk`

## 相关仓库

- 发布与下载（公开）：[gitee.com/ddon900/hdtv](https://gitee.com/ddon900/hdtv)
- 本源码仓库（私有）：[github.com/ddon900/HDTV](https://github.com/ddon900/HDTV)
- 上游项目：[yaoxieyoulei/mytv-android](https://github.com/yaoxieyoulei/mytv-android)

## 免责声明

本软件为开源软件，仅供学习交流使用，禁止用于任何商业用途。软件本身不提供任何直播内容，所有直播内容均来自网络。如侵犯您的合法权益，请联系作者删除相关内容。继续使用即表示您已理解并同意上述内容。

## 许可与致谢

- 本项目基于 [mytv-android](https://github.com/yaoxieyoulei/mytv-android)，遵循 [MIT License](./LICENSE)。
- 致谢上游及 [my-tv](https://github.com/lizongying/my-tv)、[live](https://github.com/fanmingming/live) 等开源项目。

## 赞赏

如果它帮你省下了有线电视年费与维护精力，欢迎扫码请作者喝杯咖啡，支持持续更新：

<img src="./screenshots/mm_reward_qrcode.png" width="48%"/>
