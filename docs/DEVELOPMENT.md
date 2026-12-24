# Photidy 开发说明

面向开发者。使用者文档见 [README](../README.md)。

## 环境要求

| 项目 | 版本 |
| --- | --- |
| JDK | 17+ |
| Android SDK Platform | API 36 |
| Android Build Tools | 36.0.0 |
| Gradle | 8.14.3（wrapper 自动下载） |
| AGP | 8.13.2 |
| Kotlin | 2.3.21 |
| Compose BOM | 2026.06.01 |

`local.properties`（不提交）需要指向本机 SDK，用 Android Studio 打开项目时会自动生成：

```properties
sdk.dir=C\:\\Android\\sdk
```

## 构建与验证

```bash
./gradlew :app:assembleDebug    # 调试包
./gradlew :app:installDebug     # 安装到设备/模拟器
./gradlew test                  # JVM 单元测试
./gradlew lintDebug             # 静态检查
./gradlew connectedDebugAndroidTest  # 界面测试（需已连接设备）
```

APK 输出：`app/build/outputs/apk/debug/app-debug.apk`

首次启动会直接弹出系统照片访问权限请求；授予后可整理本机照片，拒绝或部分授权时会显示明确的状态说明，可在首页重试或跳转系统设置。设置页可勾选要整理的相册。

## 技术栈

| 层 | 选型 |
| --- | --- |
| 语言与界面 | Kotlin 2.3、Jetpack Compose、Material 3 |
| 架构 | 多模块、Navigation Compose、Coroutines / StateFlow、ViewModel |
| 本地存储 | DataStore（设置与当前整理快照）、MediaStore（只读媒体） |
| 图片 | Coil（网格按目标尺寸解码缩略图） |
| 应用更新 | GitHub Releases API（`UpdateRepository`，`HttpURLConnection`，每天最多一次 GET，无第三方 SDK） |
| 视觉风格 | 九套纯配色令牌（Liquid Glass 默认 / Swiss Minimal / Fluid Cloud / Editorial / Neo-Brutalist / Doraemon / Detective Conan / Ink Wash / Porcelain），每套独立明暗配色、字体、圆角、描边与阴影，统一纯色背景与单强调色，不含装饰图案 |
| 构建 | Gradle Kotlin DSL、版本目录、`build-logic` 约定插件 |

业务规则尽量放在 `core:model` 的纯函数里（筛选、月份分组、统计、会话队列），因此大部分逻辑都能在没有设备的 JVM 上直接测试。所有整理状态只有 `core:data` 一个写入口，页面之间互不依赖，导航由 `app` 串联。

## 模块结构

```
app/                       应用入口、底部导航、主题装配、启动器图标
build-logic/               Gradle 约定插件
core/
  model/                   数据模型、筛选、统计、时间线、会话状态机（纯 Kotlin）
  data/                    DataStore、MediaStore 查询、系统确认式写入
  designsystem/            设计令牌、主题、玻璃表面、通用组件与导航栏
  platform/                设备能力探测、照片权限判断
  localization/            多语言资源、语言切换、格式化
feature/
  home/ filters/ organizer/ review/ insights/ favorites/ timeline/
  search/ settings/ photodetail/
```

依赖方向：`app → feature → core:designsystem → core:model/localization`，`core:data → core:model`；feature 之间不互相依赖，导航由 `app` 串联。

## 架构约定

- **唯一写入口**：所有整理状态写入 `PhotoRepository`，界面只读 Flow。
- **相册范围与权限**：应用只整理用户授权的本机照片，用户流程不提供演示库（`PhotoArtwork` 仅用于预览、手势测试与无 `contentUri` 的条目）；首页首次进入直接请求照片权限，拒绝后可重试或打开系统设置。设置页可在全部相册中勾选要整理的相册（`AppSettings.excludedAlbumIds` 持久化），`PhotoRepository` 的 `catalog` / `albums` / `libraryState` 与下游所有页面统一按该范围过滤；排除相册或重新扫描后，`SessionEngine.removeFromQueue` 会同步裁剪活动会话队列并修正 cursor。未授权时时间线、搜索、收藏、待删除、洞察、筛选与整理页均显示统一的权限提示（`PhotidyLockedState`）。
- **持久化与性能**：`LibraryStore` 与 `SettingsRepository` 以内存 `StateFlow` 为准，共享 `JsonDocumentStore` 在 `Dispatchers.Default` 编码并防抖合并，`MainActivity.onStop` 触发 `flush`，开始会话 / 删除 / 移动等关键操作立即落盘；序列化省略默认值（`encodeDefaults = false`）。整理快照拆分为会话与审阅状态两个独立 JSON 文档，滑动只重写小文档，历史单文档数据启动时自动迁移。`PhotoRepository.photos` 是所有页面共享的 `StateFlow` 并在后台线程生成，未变化的 `PhotoWithState` 对象跨快照复用；首页统计与时间线直接使用 `catalog` + `snapshot.states`，避免全量 join。批量状态写入使用单次 `toMutableMap()`（不再逐张复制整张 Map）。大型列表的计算在 `Dispatchers.Default` 执行，整理页只按 ID 索引解析光标附近的卡片。`PhotoImage` 缩略图按实际布局尺寸解码、详情页限制为屏幕像素的两倍；模型与 UI 状态通过 `compose-stability.conf` 标记为稳定。
- **纯函数优先**：筛选、时间线分组、统计、会话状态机与截图名称判断都在 `core:model`，可直接 JVM 单测。
- **系统确认式文件操作**：删除 / 移动只通过 `MediaEditor` 发起 `MediaStore.createDeleteRequest` / `createWriteRequest`，应用不直接改动文件。
- **应用更新**：`core:model` 的 `AppVersions.isNewer` 比较点分版本号；`core:data` 的 `UpdateRepository` 请求 `https://api.github.com/repos/Foldable-Time/Photidy/releases/latest`（10 秒连接 / 15 秒读取超时，带 `User-Agent: Photidy/<version>`），解析 tag、release 页面与 APK 资产（优先正式签名 APK，跳过 `-debug-signed`）。启动时 `checkIfDue` 在开启自动检查且距上次成功检查超过 24 小时时运行一次；设置页可随时手动检查。发现新版本后弹窗提示（同一版本只提醒一次），设置页「应用更新」显示状态并提供更新按钮，统一下载或跳转通过 `LocalUriHandler` 交给系统浏览器。应用不下载文件、不申请安装权限、不上传任何照片或设备数据。
- **搜索**：`PhotoSearch.search` 只匹配文件名、相册与日期片段，不解码图片、不联网；`SearchViewModel` 对输入做 150ms 防抖。搜索页进入时不自动聚焦输入框，不弹出输入法，点击搜索框后才获取焦点。
- **视觉风格**：`photidyStyleTokens(style, dark)` 为九套风格提供完整令牌（Liquid Glass 默认 / Swiss Minimal / Fluid Cloud / Editorial / Neo-Brutalist / Doraemon / Detective Conan / Ink Wash / Porcelain）；采用 Tailwind 式中性灰阶 + 单一强调色 + 语义色（`danger` / `success` / `favorite` / `album`），柔和阴影、细描边与大圆角。非玻璃风格使用纯色背景，Liquid Glass / Fluid Cloud 使用第一层静态双色对角渐变（无动画、无着色器、无光斑）；风格差异只来自配色、中性色温、圆角、描边与字体，Doraemon / Detective Conan 不再内置任何头像或图案。Ink Wash（水墨古画）使用宣纸底色、淡墨文字与朱砂强调；Porcelain（青花瓷）使用白釉底色与钴蓝强调。
- **动作配色**：`photidyActionColor` / `photidyActionIcon` / `PhotidySwipeActionOverlay` 位于 `core:designsystem`；删除 = 红（`danger`）、保留 = 绿（`success`）、收藏 = 粉（`favorite`）、相册 = 蓝/紫（`album`），四向滑动颜色互不相同。首页快捷卡片图标与手势设置行也按语义取色。
- **玻璃按钮对齐**：`PhotidyGlassSurface` 支持 `contentAlignment`，主 / 次玻璃按钮将内容在胶囊内水平与垂直居中；其余文字胶囊与分段控件保持 `Box` 居中对齐。
- **Liquid Glass**：已移除 Haze 实时模糊、AGSL 折射着色器、液滴指示器与所有拖动切换（见 ADR-014、ADR-016）；玻璃只是轻量半透明材质（半透明填充 + 顶边柔光 + 细描边），仅由 `PhotidyGlassSurface` 画两层平面色块。底部导航与分段控件选中态是静态色块，切换即时生效。
- **触觉**：`PhotidyHaptics` 通过 `VibrationEffect.createWaveform` 区分阈值、确认、删除、回弹与时间线滑块跨月的轻触（`tick`）；一次滑动提交只触发一次单脉冲震动（不再有阈值 + 提交双重震动）；所有调用点都先检查 `hapticsEnabled`。需要 `VIBRATE` 权限（安装时授予，无运行时弹窗）。
- **导航**：五个底部标签（整理 / 照片 / 搜索 / 收藏 / 回顾）为顶层路由，整理、详情、筛选等页面以全屏路由压栈，隐藏底栏。
- **时间线**：可在「按月 / 按天」分组间切换（`TimelineGrouping`，持久化在 `AppSettings.timelineGrouping`）。右侧浮动滑块（`TimelineScrubber`）不画刻度，按住或拖动即时跳到对应月份或日期，并在拇指旁显示标签胶囊；拖动时细长拇指变为更大的圆形旋钮。映射由 `core:model` 的纯函数 `Timeline.sections` / `sectionAt` / `fractionOf` 完成并带单元测试。滑块在单个 `Canvas` 上绘制并直接消费指针事件，拖动时仅在绘制/布局阶段读取状态，网格不重组。
- **整理页手势**：照片下方不提供操作按钮，四个动作全部通过四向滑动完成。拖动时照片上只画彩色边框与居中动作徽章（删除红 / 保留绿 / 收藏粉 / 相册蓝紫），松手后卡片以 260ms 沿滑动方向滑出；不再有揉纸团、印章、粒子或 3D 折叠。设置页的「手势测试」与整理页共用 `PhotidySwipeActionOverlay`、`photidyActionColor`、相同的阈值/速度判定与 260ms 滑出，提交后自动复位可反复试。
- **外部链接**：设置页「关于」中的 GitHub 按钮（`https://github.com/Foldable-Time`）与「请我喝咖啡」按钮（`https://www.buymeacoffee.com/fdjiehuae`）都带图标，通过 `LocalUriHandler` 交由系统浏览器打开，应用本身不发起网络请求；仓库根目录的 `.github/FUNDING.yml` 配置了同一 Buy Me a Coffee 账号，GitHub 页面会显示 Sponsor 入口。
- **动效**：按钮、底部标签、分段控件与页面切换均为即时状态切换，不做按压、滑动或淡入淡出动画；仅照片卡片退出、柱状图与卡片入场保留短过渡，并遵循 `PhotidyTheme.animationsEnabled` 与系统“减少动态效果”。
- **渲染性能**：高频变化只在 `graphicsLayer` / 绘制阶段读取，避免逐帧重组；高频路径避免渐变 `Brush`、`Modifier.shadow` 与 RenderEffect/RuntimeShader，改用纯色、`drawBehind` 轻量阴影与单层静态渐变；文字/图标颜色不做逐帧插值。实测底部标签切换 jank 3.91%，p90 28ms（见 ADR-015、ADR-016）。
- **视觉令牌**：颜色、间距、圆角、阴影、动效参数统一来自 `core:designsystem`，不在页面硬编码。

## 架构决策记录（ADR）

### ADR-012：允许为本机近似重复解码小尺寸缩略图（已由 ADR-020 移除）

原先规则要求智能识别只读元数据、不解码像素。缩放/重压缩后的副本文件大小、分辨率都不同，仅靠元数据无法识别。决策：`core:model` 仍只做纯函数哈希判重；`core:data` 的 `PerceptualHasher` 仅在本机后台通过 `loadThumbnail` 解码 64×64 缩略图并缩放为 9×8 亮度网格计算 dHash，不读取原图、不联网、不上传，结果只存入本地 `PhotoState`。已同步更新 `.trae/rules/project_rules.md`。该功能已在 1.2.8 整体移除，见 ADR-020。

### ADR-013：Liquid Glass 接入 Haze 1.6.10 实现真实背景模糊（已被 ADR-014 取代）

纯渐变方案没有真实背景模糊、折射与反射，1.2.1 曾接入 `dev.chrisbanes.haze:haze` 1.6.10 做实时背景模糊，并配合漂移光池背景。该方案在低端与中端设备（尤其切换底部标签、切换主题时）出现明显卡顿，因为每张卡片/按钮都触发背景采样与模糊，且全屏背景每帧重绘。ADR-014 已移除该实现与依赖。

### ADR-014：移除 Haze 与装饰背景，改为纯色 + 轻量玻璃材质

卡顿根因是 GPU 过绘制与逐帧重绘（全屏 Haze 背景采样、卡片/按钮多处模糊、4–5 个无限动画背景、玻璃表面逐帧反射重绘），不是 CPU 计算，因此不引入 Rust/Native。决策：所有主题背景改为纯色；删除 `Glass.kt`、`FluidCloudBackground.kt`、`StyleBackgrounds.kt` 与 `haze` 依赖；颜色收敛为中性灰阶 + 单强调色 + 语义色；玻璃改为半透明填充 + 顶边高光 + 细描边的轻量材质，只保留交互性动效（液滴拖动、滑动照片动效、按压反馈）。

### ADR-015：动画只在帧阶段读取，按合成层隔离

1.2.2 仍有明显卡顿（底部标签切换 jank 41.19%，p90 69ms，p99 650ms），原因是 `animateFloatAsState` 的 `by` 委托在每帧触发重组、卡片 `Modifier.shadow`/渐变 `Brush` 重新生成 RenderNode、以及多处颜色 `animateColorAsState` 扩散无效。决策：动画状态改为在 `graphicsLayer` / `Canvas` 绘制阶段读取（避免重组）；每个动画元素单独 `.graphicsLayer()` 隔离合成层；高频路径用纯色和 `drawBehind` 轻量阴影替代渐变与 elevation；文字/图标颜色不做补间。参考外部液态分段控件仅用 CSS `transform` 过渡的做法——液态感来自短促带回弹的 `transform`/绘制变化，而不是逐帧重算布局与颜色。改造后同机实测 jank 3.48%，p90 28ms，p99 97ms。

### ADR-016：放弃着色器玻璃与按钮动效，回归极简现代材质

曾评估并验证开源液态玻璃方案：PrismalAGSL 需 Kotlin 2.4+、Kyant0 Backdrop 2.x 需 Kotlin 2.5/Compose 1.12，与当前 Kotlin 2.3.21 不自洽；本地 AGSL 折射着色器（含全屏背景采样版本与分析式版本）在模拟器上将底部标签切换 jank 抬到 15.76%–27.74%。用户明确要求“极简、好看、不占用机器资源”，按钮与切换也不需要动效。决策：彻底删除 RuntimeShader / RenderEffect / 背景采样 / `LiquidDropletIndicator` / 拖拽切换 / 按压缩放 / 页面过渡；改用 Tailwind 式设计令牌（中性灰阶、单强调色、细描边、20dp 大圆角、单层轻阴影）与静态双色渐变背景；玻璃仅为两层平面半透明材质；底部导航与分段控件选中态为静态色块，切换即时生效；滑动反馈回归彩色边框 + 居中动作图标 + 260ms 滑出。改造后 Liquid Glass 下同机实测 jank 3.91%，p90 28ms。

### ADR-017：移除用户流程中的演示库，改为相册选择

原先首次启动允许「继续使用演示照片」，且设置页可在演示 / 本机之间切换；但切换逻辑在未授权时不会触发权限请求，导致用户选了示例后无法再回到本机相册。照片整理应用的核心对象是用户自己的照片，演示数据只应服务于预览和调试。决策：移除 `LibraryMode`、`libraryChoiceMade` 与相关设置项；`AppSettings` 新增 `excludedAlbumIds` 保存用户取消勾选的相册（默认全部包含）；首次进入首页自动发起系统照片权限请求，拒绝后可重试或跳转系统设置；设置页改为展示权限状态与「要整理的相册」多选弹窗；所有页面统一使用过滤后的 `catalog`。旧版本持久化 JSON 中的未知字段由 `ignoreUnknownKeys` 忽略，升级后自动回到本机相册流程。

### ADR-018：整理状态内存优先与防抖持久化

每次滑动都在 DataStore `edit` 中重新序列化整份 `LibrarySnapshot`（包含两万张照片的会话队列）并同步映射全部照片，是切页与滑动卡顿的主要来源；同时原有的 `photos` 冷流会让每个订阅者各自在主线程重建列表。决策：`LibraryStore` 改为内存 `MutableStateFlow` 作为唯一事实来源，更新在 `Dispatchers.Default` 串行执行，写盘按版本号防抖合并并在关键操作与退后台时立即 flush；`SettingsRepository` 同样内存优先（避免拖动滑块逐帧写盘）；`PhotoRepository.photos` 改为共享 `StateFlow` 并在后台线程生成；大型派生计算（时间线、洞察、筛选、收藏、待删除、重复、搜索）加 `flowOn(Dispatchers.Default)`；整理页只解析光标附近卡片并以 `photoIndex` 做 O(1) 查找。MediaStore 扫描跳过已有序数据的重复排序、降低分页发布频率，外部变化由 `ContentObserver` 防抖触发。

### ADR-019：持久化按关注点拆分、分析线程隔离与会话范围同步

1.2.7 性能审查发现三个遗留风险：一是 `PhotoRepository` 的批量写入与 `SessionEngine.commitBatch` 在循环内逐张执行 `states + (id to state)`，两万张照片的 AI / 哈希识别或全选批量会产生上亿次 Map 条目复制；二是每次防抖写盘都会重新序列化包含全部 AI 标签与哈希的整份快照，滑动与后台分析互相放大写入；三是哈希在应用启动即全库解码缩略图，并与 UI 计算共享 `Dispatchers.Default`。决策：批量状态更新改为单次 `toMutableMap()`；`LibraryStore` 将快照拆成 session / review / analysis 三个独立 `JsonDocumentStore` 文档并保留旧 key 自动迁移，与 `SettingsRepository` 共享防抖写入实现；`HashCoordinator` / `AiAnalysisCoordinator` 使用专用单线程分析调度器，哈希改为在筛选 / 重复 / 洞察页按需启动，缩略图解码统一走 `loadThumbnail`；`SessionEngine.removeFromQueue` 在排除相册或重新扫描后同步裁剪活动会话，首页在无权限时挂起会话显示；首页统计与时间线不再订阅全量 `photos` join。新增对应单元测试（批量更新、分块往返与差异、协调器增量、会话裁剪、9 语言资源对齐）。其中 AI 与感知哈希相关内容已在 1.2.8 移除，持久化文档相应缩减为两个，见 ADR-020。

### ADR-020：移除本地 AI、重复照片与智能筛选；新增古画 / 青花瓷配色并默认液态玻璃

用户反馈本地 AI、重复照片检测与智能筛选价值有限且增加复杂度，同时哆啦A梦 / 名侦探柯南主题的内置头像图案不好看。决策：彻底删除 AI 模型管理 / 推理 / 标签 / 搜索同义词 / 设置与筛选 UI、重复照片页面与分组算法、感知哈希与 `HashCoordinator`、`SmartFilter` 与相关资源字符串，移除 `feature:duplicates` 模块、TensorFlow Lite 依赖、ImageNet 资源与 `INTERNET` 权限；`PhotoState` 只保留审阅决策、收藏与相册覆盖字段，`LibraryStore` 改为会话与审阅状态两个 JSON 文档（原 analysis 文档不再读取，旧设备上残留文件会被忽略）；`SmartInsights` 仅保留纯元数据的截图名称判断供洞察统计使用。设计侧删除 `PhotidyStyleAvatars`、两张 CC0 头像与首页问候区头像，Doraemon / Conan 只保留配色；新增只使用配色的 `INK_WASH`（水墨古画：宣纸底色、淡墨文字、朱砂强调、衬线标题）与 `PORCELAIN`（青花瓷：白釉底色、钴蓝强调）两套主题，全部九套风格可在设置即时切换；`AppSettings.visualStyle` 默认值改为 `LIQUID_GLASS`。修复 `PhotidyGlassSurface` 未居中内容导致玻璃主 / 次按钮文字偏移的问题，增加 `contentAlignment` 参数并在按钮中居中。设置页支持链接改用可访问的 `https://www.buymeacoffee.com/fdjiehuae`，并新增 `.github/FUNDING.yml` 配置 GitHub Sponsor 按钮。README（9 语言）、DEVELOPMENT、CHANGELOG 与工程规则同步更新。

### ADR-021：应用内更新检查与 `INTERNET` 权限的有限恢复

1.2.8 移除了 AI 模型下载，因此也移除了 `INTERNET` 权限；随后用户要求补充标准化的版本更新提示与设置页更新入口。决策：`AppSettings` 新增 `autoUpdateCheck`（默认开启）、`lastUpdateCheckAtMillis` 与 `dismissedUpdateVersion`；`UpdateRepository` 只访问 GitHub Releases 公共 API 的最新 Release 接口，使用 `HttpURLConnection` 并设置超时，不引入 HTTP / JSON 第三方库；`AppVersions.isNewer` 与 `parseRelease` 作为纯函数并补充单测。新版本只弹窗提示并打开 Release 页面或正式 APK 链接，不在后台下载、不申请安装未知应用权限，也不收集设备信息。`AndroidManifest` 仅为此恢复 `INTERNET` 权限。同一版本用户选择“稍后 / 前往更新”后不再弹窗，但设置页始终显示更新通知；设置页同时提供「自动检查更新」开关。

## 已知限制

- Android 14+ 选择「仅允许部分照片」时，Photidy 只能看到并整理用户勾选的照片，其余照片不会出现在任何页面。
- 删除通过 Android 系统回收站完成，能否在系统保留期内恢复取决于 Android 版本与系统设置；应用不直接删除文件。
- 单次扫描最多加载 20,000 张照片与 200 个相册，超出部分不会进入整理列表。
- 相册移动需要 Android 11+ 且目标相册在 MediaStore 中可写；Android 10 上仅记录整理计划，不移动文件。
- 唯一的网络请求是检查 GitHub Releases 是否有新版本（每天最多一次，可在设置中关闭）；应用不包含 AI 识别、重复照片检测或智能筛选功能，所有本地辅助判断只使用元数据。

## 测试要求

- 会话状态机、筛选、统计、设备库映射与时间线的修改必须补充或更新单元测试
- 每完成一个阶段运行 `./gradlew :app:assembleDebug`、`./gradlew test`、`./gradlew lintDebug`
- 无模拟器/设备时，交付说明中必须写明“未运行”的验证项
- 关键组件提供 `@Preview`

## 发布

仓库采用 `dev` → `main` 工作流：

- 日常开发推送到 `dev`，不触发构建或发布
- 合并到 `main` 时，`.github/workflows/release.yml` 读取 `gradle.properties` 的版本号，构建 release APK 并创建 GitHub Release（tag 为 `v<versionName>`）
- 也可以在 Actions 页面手动 `Run workflow`

发版前修改：

```properties
photidy.versionCode=21
photidy.versionName=1.2.9
```

签名通过仓库 Secrets 注入；未配置时自动回退 debug 签名（产物名带 `-debug-signed`，仅供测试）：

| Secret | 说明 |
| --- | --- |
| `KEYSTORE_BASE64` | keystore 文件内容的 Base64 |
| `KEYSTORE_PASSWORD` | keystore 密码 |
| `KEY_ALIAS` | 签名 alias |
| `KEY_PASSWORD` | 签名密码 |

生成 Base64（PowerShell）：

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes('C:\keys\photidy-release.jks'))
```

本地构建 release：

```bash
./gradlew :app:assembleRelease
```

签名信息通过 `gradle.properties` 或命令行属性注入，不写入仓库：

```properties
photidy.keystore.path=C\:\\keys\\photidy-release.jks
photidy.keystore.storePassword=******
photidy.keystore.keyAlias=photidy
photidy.keystore.keyPassword=******
```

## 文档

- `README.md`：面向使用者的英文说明（默认，功能、下载、隐私）
- `docs/README.zh-CN.md` / `docs/README.zh-TW.md` / `docs/README.de.md` / `docs/README.ja.md` / `docs/README.ko.md` / `docs/README.es.md` / `docs/README.fr.md` / `docs/README.it.md`：对应语言的 README（放在 `docs/` 下，根目录只保留默认英文 `README.md`）
- `docs/DEVELOPMENT.md`：本文件，技术细节与发布流程
- `LICENSE`：MIT + NO CLAUDE（MITNC-1.0），除 Anthropic / Claude 及其关联方外保持 MIT 许可
- `CHANGELOG.md`：每个版本的变更
