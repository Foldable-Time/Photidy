<p align="center">
  <img src="assets/logo.svg" width="104" alt="Photidy logo">
</p>

<h1 align="center">Photidy · 相册轻理</h1>

<p align="center"><b>Powerful underneath. Effortless on the surface.</b><br>
一个安静、精致、隐私优先的 Android 本地照片整理应用。</p>

<p align="center">
  <a href="../README.md">English</a> ·
  <b>简体中文</b> ·
  <a href="README.zh-TW.md">繁體中文</a> ·
  <a href="README.de.md">Deutsch</a> ·
  <a href="README.ja.md">日本語</a> ·
  <a href="README.ko.md">한국어</a> ·
  <a href="README.es.md">Español</a> ·
  <a href="README.fr.md">Français</a> ·
  <a href="README.it.md">Italiano</a>
</p>

<p align="center">
  <a href="https://github.com/Foldable-Time/Photidy/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/Foldable-Time/Photidy?label=release&color=6b8f7a"></a>
  <a href="https://github.com/Foldable-Time/Photidy/stargazers"><img alt="Stars" src="https://img.shields.io/github/stars/Foldable-Time/Photidy?color=6b8f7a"></a>
  <a href="../LICENSE"><img alt="License: MIT + NO CLAUDE (MITNC-1.0)" src="https://img.shields.io/badge/license-MIT%20%2B%20NO%20CLAUDE%20(MITNC--1.0)-6b8f7a"></a>
  <img alt="Android 10+" src="https://img.shields.io/badge/Android-10%2B-6b8f7a">
  <img alt="Kotlin + Compose" src="https://img.shields.io/badge/Kotlin-Compose-6b8f7a">
  <img alt="On-device" src="https://img.shields.io/badge/privacy-on--device-6b8f7a">
  <img alt="Languages" src="https://img.shields.io/badge/languages-9-6b8f7a">
</p>

<p align="center">
  <a href="#-下载">📥 下载</a> ·
  <a href="#-能做什么">✨ 功能</a> ·
  <a href="#-隐私与权限">🔒 隐私</a> ·
  <a href="#-常见问题">❓ 常见问题</a> ·
  <a href="#-开发者">🧑‍💻 开发者</a>
</p>

---

Photidy 不催你清空相册 ☕️ 它把“这张要不要留下”变成一次舒服的滑动，把重复、截图、连拍这些琐碎判断藏进后台，把删除与移动交还给 Android 系统确认。没有账号、没有广告、没有订阅，照片始终留在你的设备上。

<p align="center">
  <img src="assets/screenshots/organizer.png" width="190" alt="手机：滑动整理">
  <img src="assets/screenshots/foldable-home.png" width="320" alt="折叠屏：首页">
  <img src="assets/screenshots/tablet-timeline.png" width="390" alt="平板：时间线">
</p>

<p align="center"><sub>📱 手机 · 📖 折叠屏 · 💻 平板 —— 同一套安静布局，自适应每种屏幕</sub></p>

<p align="center">
  <img src="assets/screenshots/timeline.png" width="180" alt="时间线">
  <img src="assets/screenshots/review.png" width="180" alt="待删除清单">
  <img src="assets/screenshots/insights.png" width="180" alt="回顾与洞察">
  <img src="assets/screenshots/settings.png" width="180" alt="设置与七套主题">
</p>

<p align="center"><sub>🗓️ 时间线 · 🗑️ 待删除清单 · 📊 回顾与洞察 · 🎨 七套视觉风格</sub></p>

<p align="center">
  ⭐ <b>喜欢 Photidy 吗？</b> 给项目点个 Star，让更多人发现这款安静的照片整理工具；也随时<a href="#-参与贡献">欢迎新朋友一起参与贡献</a>。
</p>

## 📥 下载

前往 **[Releases](https://github.com/Foldable-Time/Photidy/releases/latest)** 下载最新的 `Photidy-x.y.z.apk`。

| 项目 | 说明 |
| --- | --- |
| 📱 系统版本 | Android 10（API 29）及以上 |
| 📦 安装包 | 单个通用 APK，覆盖 arm64-v8a / armeabi-v7a / x86 / x86_64 |
| 🚀 首次启动 | 授权照片访问后直接整理自己的相册 |
| 💚 费用 | 永久免费，无账号、无广告、无内购 |

安装步骤：

1. 在手机上下载 APK；
2. 打开文件时若提示“未知来源”，允许当前浏览器或文件管理器安装应用；
3. 启动后按引导授予照片访问权限，所有内容都留在本机。

> 正式发布使用项目签名密钥；如果某次构建未配置签名，产物文件名会带 `-debug-signed`，仅供测试安装。

## ✨ 能做什么

### 👆 整理

- ⬅️ **四向滑动**：左滑待删除、右滑保留、上滑收藏、下滑选相册，四个方向的动作与触发阈值都可以在设置里改。
- 🍃 **默认只看没整理过的照片**：第二次打开同一个相册不会从头再来，可在筛选页切回全部照片。
- 🗂️ **批量多选**：不想逐张滑时，进入网格一次保留或标记多张。
- 🕘 **最近筛选**：自动记住最近 3 次开始整理时的条件，一键复用。
- 🧭 **随时退出重选**：整理页顶部可返回筛选页，重新挑相册或换排序方式（含随机顺序）。
- ↩️ **撤销**：滑错了可以立即撤回；待删除清单里的照片在删除前都能拿回来。

### 🖼️ 浏览与查找

- 🗓️ **时间线**：可在按月与按天分组间切换，右侧滑块可快速拖动定位到任意月份或日期（拖动浏览、松手停靠），未标注日期的照片单独归组。
- 🔍 **搜索**：按文件名、相册名、日期（如 `2026-11`、`2026年11月`）或画面内容搜索；开启本地 AI 识别后，输入「猫」「海边」「汽车」等词就能找到对应照片，支持 9 种语言同义词。
- ❤️ **收藏视图**：集中查看收藏照片，也可以只整理收藏。
- 🔎 **照片详情**：点击大图进入全屏，双指缩放、双击放大、拖动平移。
- 🔁 **自选相册**：可在设置里选择要整理的本机相册，冷启动会恢复上次的选择。
- 💫 **滑动手感**：四个方向都会在照片上显示清晰的彩色边框与对应图标（删除、保留、收藏、相册），松手后卡片干净利落地滑出，每次滑动只震动一次，可在设置中关闭。

### 🧠 智能整理

- 🏷️ **本地元数据筛选**：截图、连拍、长视频、大文件、可能重复，默认只读文件名、大小、分辨率与拍摄时间，不联网（仅近似重复会在本机解码极小缩略图计算哈希）。
- 👯 **重复照片对比**：按大小与分辨率找出完全相同的副本，也会在本机计算 64 位感知哈希，识别缩放或重新压缩后的相似照片；默认优先保留收藏、其次较新的照片，其余一键加入待删除，并支持原地撤销。
- 🤖 **可选本地 AI 识别**：轻量 / 均衡 / 精准三档模型（约 4 / 6 / 8 MB，默认均衡），识别 36 类常见内容；首次开启会在后台扫完整个照片库，之后只处理新增照片，切换档位会自动用新模型重新识别。全程本机运行，模型可随时删除。
- 📊 **回顾与洞察**：照片构成环、每月拍摄分布、存储占用、最占空间的相册、待删除与重复照片可回收的空间。

### 🎨 外观与语言

- 🌗 **七套视觉风格**：Swiss Minimal（瑞士/包豪斯）、Liquid Glass（柔和半透明材质与轻高光）、Fluid Cloud、Editorial（杂志纸感）、Neo-Brutalist（新粗野）、哆啦A梦、名侦探柯南。每套都有独立配色，无装饰性动效，切换即时生效。
- 🌙 **深色模式**：跟随系统、浅色、深色三档。
- 🫧 **默认安静**：按钮、标签与装饰均无动效，仅保留短暂的柱状图与卡片过渡，并遵循系统“减少动态效果”。
- 🌍 **9 种语言**：简体中文、繁體中文、English、Deutsch、日本語、한국어、Español、Français、Italiano。语言可单独设置，不跟随系统也没问题。

## 🔒 隐私与权限

> **不需要注册，不上传照片，不接入广告、分析或崩溃上报 SDK。** 唯一使用网络的地方是下载那个可选的本地 AI 模型。

| 权限 | 用途 |
| --- | --- |
| `READ_MEDIA_IMAGES` / `READ_MEDIA_VIDEO` | Android 13+ 读取本机照片与视频 |
| `READ_MEDIA_VISUAL_USER_SELECTED` | Android 14+ 支持“仅选择部分照片”的授权方式 |
| `READ_EXTERNAL_STORAGE` | Android 10–12 读取照片 |
| `INTERNET` | 仅用于下载可选 AI 模型，不上传任何数据 |
| `VIBRATE` | 仅用于可选的滑动触觉反馈，可在设置中关闭 |

权限被拒绝或只授权了部分照片时，应用会明确说明当前状态，而不是显示成空相册或报出错误的照片数量。

删除与相册移动都不会由应用直接改文件：先在你确认的界面里标记，再通过 Android 系统对话框逐次确认，只有系统返回成功才会更新界面并重新扫描。系统回收站里的照片仍可在 Android 允许的时间内恢复，待删除页会提示还能恢复多少张、还剩几天。

智能筛选默认只使用元数据；近似重复识别会在本机后台解码一张很小（9×8）的缩略图计算感知哈希，结果只保存在本地、绝不上传。本地 AI 推理全程在设备上完成；模型文件保存在应用私有目录，删除应用即一并清除。

## ❓ 常见问题

**会把我的照片传到服务器吗？** 🌐
不会。应用没有上传代码路径，唯一的网络请求是下载可选的 AI 模型文件。

**删除的照片还能恢复吗？** 🗑️
删除会进入 Android 系统回收站，能否恢复取决于系统版本与剩余时间。Photidy 会在待删除页提示剩余天数；也可以直接在系统相册的回收站里恢复。

**为什么一定要照片权限？** 🔐
读取相册内容必须有授权。你可以只授权部分照片，应用会按实际可见范围工作并说明状态。

**Android 10 能用吗？** 📱
可以。整理、浏览、搜索、收藏、洞察都可用；真实删除与相册移动的系统确认接口需要 Android 11 及以上，旧系统上只记录整理计划，不改动文件。

**AI 识别可以不用吗？** 🤖
可以，默认关闭。不开启时不下载模型、不申请额外能力，其他智能筛选只依赖元数据。

**为什么安装时提示“未知来源”？** ⚠️
APK 直接从 GitHub Releases 安装，不经过应用商店，Android 会要求你手动允许一次。

## ⚠️ 已知限制

- Android 14+ 选择「仅允许部分照片」时，Photidy 只能看到并整理你勾选的照片，其余照片不会出现在任何页面。
- 删除通过 Android 系统回收站完成，能否在系统保留期内恢复取决于 Android 版本与系统设置。
- 单次扫描最多加载 20,000 张照片与 200 个相册，超出部分不会进入整理列表。
- 相册移动需要 Android 11+ 且目标相册在系统中可写；Android 10 上只记录整理计划，不移动文件。

## 🧑‍💻 开发者

想自己编译、了解模块结构、视觉令牌或发布流程？所有技术细节都在 **[DEVELOPMENT.md](DEVELOPMENT.md)**：

- 🛠️ 环境要求、构建与测试命令
- 🧱 模块边界与依赖方向
- 🎨 设计系统与动效约束
- 🔐 签名配置、`dev → main` 发布流程与 GitHub Actions

## 🤝 参与贡献

**欢迎新朋友加入贡献！** 无论是代码、新语言、新视觉风格、文档，还是认真的问题反馈，都能帮助 Photidy 变得更好 🎉

如果 Photidy 对你有用，也请考虑在 GitHub 上给它一个 [⭐ Star](https://github.com/Foldable-Time/Photidy/stargazers)——Star 能让更多人发现这个项目，也是持续维护的动力。

开始之前请先阅读 [DEVELOPMENT.md](DEVELOPMENT.md) 与 [../.trae/rules/project_rules.md](../.trae/rules/project_rules.md)：模块边界、隐私约束与测试要求都是硬性的。

- 🌿 功能与修复合并到 `dev` 分支，不直接推 `main`
- 🧪 会话状态机、筛选、统计、去重与时间线的改动需要补充单元测试
- 🚫 不引入分析 SDK，不上传照片，不新增非必要权限

## 📄 许可与组织

Photidy 采用 **[MIT + NO CLAUDE 许可证（MITNC-1.0）](../LICENSE)** 发布，© 2026 Foldable Time。

它向所有人授予 MIT 风格的许可，但明确排除 **Anthropic, PBC** 及其关联方——包括 Claude、Claude Code 及相关爬虫、训练与评测管线。完整条款见 [LICENSE](../LICENSE)。

Photidy 由开源组织 [Foldable Time](https://github.com/Foldable-Time) 维护。我们相信好工具应该安静、免费、尊重隐私：不追踪、不订阅、不把你的照片带离设备。欢迎到组织主页看看我们的其他项目，或通过 Issue / PR 一起改进 Photidy。
