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

首次启动会显示 **Allow access** 引导卡，授予照片权限后切换到设备照片库；拒绝则保留内置演示照片库。

## 技术栈

| 层 | 选型 |
| --- | --- |
| 语言与界面 | Kotlin 2.3、Jetpack Compose、Material 3 |
| 架构 | 多模块、Navigation Compose、Coroutines / StateFlow、ViewModel |
| 本地存储 | DataStore（设置与当前整理快照）、MediaStore（只读媒体） |
| 图片 | Coil（网格按目标尺寸解码缩略图） |
| 本地 AI | TensorFlow Lite + 三档量化模型（MobileNet V1 / EfficientNet-Lite0 / Lite2，约 4–8 MB），可选下载、默认关闭；36 类标签 + 9 语言搜索同义词 |
| 近似重复 | 64 位 dHash（9×8 亮度网格），本机后台从缩略图计算，汉明距离 ≤ 8 |
| 视觉风格 | 五套独立令牌（Swiss Minimal / Liquid Glass / Fluid Cloud / Editorial / Neo-Brutalist），每套独立明暗配色、字体、圆角、描边、阴影与背景 |
| 构建 | Gradle Kotlin DSL、版本目录、`build-logic` 约定插件 |

业务规则尽量放在 `core:model` 的纯函数里（去重分组、月份分组、统计、会话队列），因此大部分逻辑都能在没有设备的 JVM 上直接测试。所有整理状态只有 `core:data` 一个写入口，页面之间互不依赖，导航由 `app` 串联。

## 模块结构

```
app/                       应用入口、底部导航、主题装配、启动器图标
build-logic/               Gradle 约定插件
core/
  model/                   数据模型、筛选、统计、去重、时间线、会话状态机（纯 Kotlin）
  data/                    DataStore、MediaStore 查询、系统确认式写入、AI 模型与推理
  designsystem/            设计令牌、主题、玻璃表面、流体云、通用组件与导航栏
  platform/                设备能力探测、照片权限判断
  localization/            多语言资源、语言切换、格式化
feature/
  home/ filters/ organizer/ review/ insights/ favorites/ timeline/ duplicates/
  search/ settings/ photodetail/
```

依赖方向：`app → feature → core:designsystem → core:model/localization`，`core:data → core:model`；feature 之间不互相依赖，导航由 `app` 串联。

## 架构约定

- **唯一写入口**：所有整理状态写入 `PhotoRepository`，界面只读 Flow。
- **纯函数优先**：筛选、去重分组、时间线分组、统计、会话状态机都在 `core:model`，可直接 JVM 单测。
- **系统确认式文件操作**：删除 / 移动只通过 `MediaEditor` 发起 `MediaStore.createDeleteRequest` / `createWriteRequest`，应用不直接改动文件。
- **本地 AI**：模型文件下载到应用私有目录，推理用 TensorFlow Lite 在本机完成；`core:model` 里的标签映射（`AiTagging`）与 9 语言搜索同义词（`AiTagKeywords`）是纯函数。可选 AI 默认关闭，默认档位为均衡。三档模型（轻量 MobileNet V1、均衡 EfficientNet-Lite0、精准 EfficientNet-Lite2）共用同一套推理代码，输入尺寸与张量类型在运行时从模型读取；标签来自内置的 ImageNet 1000 类列表并映射为 36 个友好类别。切换档位或升级 `AiTagging.VERSION` 会丢弃旧标签并用新模型/新映射重新识别。
- **搜索**：`PhotoSearch.searchHits` 同时匹配文件名、相册、日期与 AI 标签（含 9 语言同义词），返回命中原因；`SearchViewModel` 对输入做 150ms 防抖。
- **近似重复**：`PerceptualHash` 是纯函数（64 位 dHash、汉明距离、9 段 7 位分桶），`DuplicateFinder` 合并精确大小/分辨率分组与汉明距离 ≤ 8 的近似分组；`HashCoordinator` 在后台为设备照片的缩略图计算哈希并保存到 `PhotoState.perceptualHash`。这是唯一允许在本机解码缩略图的智能识别，结果只存本地、不上传。
- **视觉风格**：`photidyStyleTokens(style, dark)` 为五套风格提供完整令牌；`PhotidyTheme` 按风格选择调色板、字体、Material 形状与令牌，`PhotidyScreen` 按 `PhotidyBackground` 绘制对应背景。
- **Liquid Glass**：接入 Haze 1.6.10 做真实背景模糊，全窗口共享一个 `HazeState`，根节点绘制 `PhotidyBackdrop().hazeSource(hazeState)`，卡片、按钮、分段控件与底栏通过 `Modifier.photidyGlass` 折射同一份动画背景；背景由高饱和漂移光池与光斑组成，玻璃表面再叠加静态斜向光泽、缓慢移动的反射带与镜片外沿高光/内阴影，并有发光环境阴影。分段控件与底部导航的液滴指示器（`LiquidDropletIndicator`）共用弹簧位移 + 拉伸 + 尾随液滴 + 回弹逻辑，关闭动画时立即到位。
- **触觉**：`PhotidyHaptics` 通过 `VibrationEffect.createWaveform` 区分阈值、确认、删除与回弹；所有调用点都先检查 `hapticsEnabled`。需要 `VIBRATE` 权限（安装时授予，无运行时弹窗）。
- **导航**：五个底部标签（整理 / 照片 / 搜索 / 收藏 / 回顾）为顶层路由，整理、详情、筛选等页面以全屏路由压栈，隐藏底栏。
- **动效**：按压缩放、卡片动效与底栏选中位移都遵循 `PhotidyTheme.animationsEnabled`，关闭动画时立即到位。
- **视觉令牌**：颜色、间距、圆角、阴影、动效参数统一来自 `core:designsystem`，不在页面硬编码。

## 架构决策记录（ADR）

### ADR-012：允许为本机近似重复解码小尺寸缩略图

原先规则要求智能识别只读元数据、不解码像素。缩放/重压缩后的副本文件大小、分辨率都不同，仅靠元数据无法识别。决策：`core:model` 仍只做纯函数哈希判重；`core:data` 的 `PerceptualHasher` 仅在本机后台通过 `loadThumbnail` 解码 64×64 缩略图并缩放为 9×8 亮度网格计算 dHash，不读取原图、不联网、不上传，结果只存入本地 `PhotoState`。已同步更新 `.trae/rules/project_rules.md`。

### ADR-013：Liquid Glass 接入 Haze 1.6.10 实现真实背景模糊

纯渐变方案没有真实背景模糊、折射与反射，用户反馈“既不玻璃也不液态”。改为接入 `dev.chrisbanes.haze:haze`：2.x（含 `haze-glass`）要求 `minCompileSdk=37` 与 AGP 9.1，与当前 compileSdk 36 / AGP 8.13.2 不兼容，因此固定使用 1.6.10（`minCompileSdk=1`），仅使用核心模块的 `hazeSource` / `hazeEffect`，在 `core:designsystem` 中以 `api` 暴露给 `app`。Android 12+ 走 RenderEffect 实时模糊（覆盖 minSdk 29 以上的主流设备）；不支持时 Haze 回退到 `fallbackTint`，玻璃表面仍有渐变、高光与反射可用。玻璃的“液态”由 `LiquidDropletIndicator` 的弹簧拉伸/尾随液滴和按压回弹负责。

## 测试要求

- 会话状态机、筛选、统计、设备库映射、去重与时间线的修改必须补充或更新单元测试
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
photidy.versionCode=13
photidy.versionName=1.2.1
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
- `README.zh-CN.md` / `README.zh-TW.md` / `README.de.md` / `README.ja.md` / `README.ko.md` / `README.es.md` / `README.fr.md` / `README.it.md`：对应语言的 README
- `docs/DEVELOPMENT.md`：本文件，技术细节与发布流程
- `CHANGELOG.md`：每个版本的变更
