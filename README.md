<div align="center">

# Gallery Flow

**把私人照片策展成可以漫游的视觉展览。**

Gallery Flow 是一款原生 Android 影像策展应用。它从系统图库读取照片，借助 AI 或本地规则生成有标题、主题与叙事的展览，再用封面流、空间画廊、动态光影和音乐，把照片变成一段可探索的观看体验。

<p>
  <img alt="Android" src="https://img.shields.io/badge/Android-9%2B-3DDC84?style=flat-square&logo=android&logoColor=white">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.1-7F52FF?style=flat-square&logo=kotlin&logoColor=white">
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white">
  <img alt="DeepSeek" src="https://img.shields.io/badge/AI-DeepSeek-1A1C24?style=flat-square">
  <a href="https://github.com/Hikari-001/GalleryFlow/actions/workflows/android.yml"><img alt="Android CI" src="https://github.com/Hikari-001/GalleryFlow/actions/workflows/android.yml/badge.svg"></a>
</p>

[功能](#核心功能) · [界面预览](#界面预览) · [快速开始](#快速开始) · [技术架构](#技术架构) · [隐私说明](#隐私与密钥说明)

</div>

---

## 产品理念

相册通常按日期和文件夹组织，照片只是被“存放”起来。Gallery Flow 想把它们重新组织成有情绪、有节奏、有观看顺序的展览。

每个展览包含：

- **标题**：像电影或艺术展一样命名
- **主题**：Night、City、Light、Memory 等视觉标签
- **叙事**：一至两句展墙文字或旁白
- **照片序列**：可以从 Flow 进入空间画廊逐张观看
- **个性化设置**：配色、字体、自动轮播、音乐与 API Key

整个过程默认在设备上完成；只有启用 AI 策展时，照片的**名称、时间与尺寸等元数据**会发送给 DeepSeek，原图不会上传。

## 界面预览

<p align="center">
  <a href="docs/screenshots/00-gallery-flow-overview.jpg">
    <img src="docs/screenshots/00-gallery-flow-overview.jpg" width="100%" alt="Gallery Flow 产品界面总览">
  </a>
</p>

<p align="center">
  <sub>Flow 封面流 · 空间画廊 · 色彩与音乐控制 · 新建展览 · AI 与个性化设置</sub>
</p>

<p align="center">
  <a href="docs/screenshots/01-flow-and-gallery.jpg">
    <img src="docs/screenshots/01-flow-and-gallery.jpg" width="100%" alt="Flow 封面流、空间画廊与色彩控制">
  </a>
</p>

<p align="center">
  <sub>Flow 封面流 · 空间画廊 · 色温、饱和度、亮度、暗角与颗粒控制</sub>
</p>

<p align="center">
  <a href="docs/screenshots/02-curation-and-settings.jpg">
    <img src="docs/screenshots/02-curation-and-settings.jpg" width="100%" alt="音乐、展览创建、API 与自动滚动设置">
  </a>
</p>

<p align="center">
  <sub>本地音乐 · 展览编辑 · API 设置 · 自动滚动与字体</sub>
</p>

<p align="center">
  <a href="docs/screenshots/03-api-settings.jpg"><img src="docs/screenshots/03-api-settings.jpg" width="32%" alt="DeepSeek API Key 与基础 URL 设置"></a>
</p>

<p align="center">
  <sub>DeepSeek API Key 与 Base URL 可在应用内直接配置</sub>
</p>

### 更多界面细节

<table align="center">
  <tr>
    <td width="33%" align="center" valign="top">
      <a href="docs/screenshots/01-onboarding.png"><img src="docs/screenshots/01-onboarding.png" width="100%" alt="首次引导"></a>
      <br><sub>首次引导</sub>
    </td>
    <td width="33%" align="center" valign="top">
      <a href="docs/screenshots/02-library-selection.png"><img src="docs/screenshots/02-library-selection.png" width="100%" alt="图库多选"></a>
      <br><sub>图库多选</sub>
    </td>
    <td width="33%" align="center" valign="top">
      <a href="docs/screenshots/03-create-exhibition.png"><img src="docs/screenshots/03-create-exhibition.png" width="100%" alt="新建展览"></a>
      <br><sub>新建展览</sub>
    </td>
  </tr>
  <tr>
    <td width="33%" align="center" valign="top">
      <a href="docs/screenshots/04-flow.png"><img src="docs/screenshots/04-flow.png" width="100%" alt="Flow 封面流"></a>
      <br><sub>Flow 封面流</sub>
    </td>
    <td width="33%" align="center" valign="top">
      <a href="docs/screenshots/05-gallery.png"><img src="docs/screenshots/05-gallery.png" width="100%" alt="空间画廊"></a>
      <br><sub>空间画廊</sub>
    </td>
    <td width="33%" align="center" valign="top">
      <a href="docs/screenshots/06-settings.png"><img src="docs/screenshots/06-settings.png" width="100%" alt="语言、主题、自动滚动与字体设置"></a>
      <br><sub>个性化设置</sub>
    </td>
  </tr>
</table>

## 核心功能

### 1. 两种策展方式

**AI 自动策展**

应用读取最近照片的元数据，通过 DeepSeek API 生成展览标题、叙事、主题和照片分组。提示词要求模型只依据可推断的元数据，不臆测画面内容。

**手动创建展览**

在三维图库中长按照片进入多选模式，挑选任意照片后进入编辑页，设置标题、叙事和主题。内置主题包括 Night、City、Warmth、Solitude、Journey、Memory、Light 与 Stillness，也可以添加自定义主题。

### 2. Flow 封面流

- 横向卡片切换，带缩放、旋转和透明度变化
- 当前卡片自动呼吸式放大
- 主题与叙事随焦点渐入
- 支持自动轮播与轮播间隔设置
- 长按卡片可编辑或删除展览

### 3. 空间画廊

- 根据当前照片动态提取背景色，形成沉浸式色场
- 多层光影、颗粒与晕影叠加
- 原图比例展示，支持缩放和裁切比例调整
- 点击卡片翻面，可写下照片笔记与标签
- 支持向已有展览继续添加照片
- 展览内部可开启自动漫游

### 4. 声音与氛围

应用可从设备媒体库读取音乐，并通过前台媒体服务播放，为展览提供声音背景。音乐选择与画廊控制集成在同一空间内。

### 5. 个性化

- 中文、English、日本語三种界面语言
- 深海、暖木、森林、象牙白、系统与自选主题
- 自定义背景、表面、强调色和文字颜色
- Modern Sans、Serif Museum、Mono Archive 等字体方案
- 概览与展览内部独立设置自动滚动

## 使用流程

1. 首次启动时授予照片和音频访问权限。
2. 在 **Flow** 查看自动生成的展览；如果没有可用 AI 或没有展览，则进入 **图库**。
3. 长按任意照片进入多选，选择照片后点击 **创建展览**。
4. 编辑标题、叙事与主题，点击 **创建展览**。
5. 在 Flow 点击展览封面，进入空间画廊。
6. 在画廊中左右滑动、点击翻面、缩放裁切，或通过右上角菜单打开视觉与音乐控制。

### 示例：手动展览

```text
标题      A Certain Light
叙述      6 moments woven into a visual story.
主题      Light
照片      咖啡店 / 海岸 / 森林 / 湖泊 / 山谷 / 夜城
```

### 示例：AI 策展结果

```json
{
  "exhibitions": [
    {
      "title": "Night Drift",
      "narrative": "A quiet journey through city lights and empty streets after midnight.",
      "theme": "night",
      "photo_indexes": [0, 2, 5]
    },
    {
      "title": "The Long Way Home",
      "narrative": "Open roads, changing light, and the landscapes passed along the way.",
      "theme": "journey",
      "photo_indexes": [1, 3, 4]
    }
  ]
}
```

## 快速开始

### 环境要求

| 项目 | 要求 |
| --- | --- |
| Android Studio | Meerkat 或更高版本 |
| JDK | 17 |
| Android SDK | API 35 |
| 设备 | Android 9 / API 28 及以上 |
| 构建工具 | Gradle 8.13（随 Wrapper 提供） |

### 1. 克隆项目

```bash
git clone https://github.com/Hikari-001/GalleryFlow.git
cd GalleryFlow
```

### 2. 配置本地环境

复制配置模板：

```powershell
Copy-Item local.properties.example local.properties
```

然后填写本机 Android SDK 路径：

```properties
sdk.dir=C\:\\Users\\YOUR_USER\\AppData\\Local\\Android\\Sdk
```

`local.properties` 已加入 `.gitignore`，不要将它提交到仓库。

### 3. 配置 DeepSeek（可选）

AI 策展是可选能力。没有 API Key 时，应用仍可使用手动策展与本地回退逻辑。

推荐使用环境变量：

```powershell
$env:DEEPSEEK_API_KEY = "sk-your-key"
$env:DEEPSEEK_BASE_URL = "https://api.deepseek.com"
```

也可以在 `local.properties` 中配置：

```properties
DEEPSEEK_API_KEY=sk-your-key
DEEPSEEK_BASE_URL=https\://api.deepseek.com
```

配置优先级：

```text
Gradle property > Environment variable > local.properties > 空值
```

### 4. 构建

Windows：

```powershell
.\gradlew.bat :app:assembleDebug
```

macOS / Linux：

```bash
./gradlew :app:assembleDebug
```

APK 输出位置：

```text
app/build/outputs/apk/debug/app-debug.apk
```

也可以在 Android Studio 中打开项目，等待 Gradle Sync 完成后直接运行到模拟器或真机。

## 技术架构

```text
┌─────────────────────────────────────────────────────────┐
│                     Jetpack Compose UI                  │
│  Flow / Library / Gallery3D / Create / Settings         │
└───────────────────────┬─────────────────────────────────┘
                        │
┌───────────────────────▼─────────────────────────────────┐
│                    ViewModels + State                   │
│  FlowViewModel / LibraryViewModel / GalleryViewModel    │
└───────────────┬───────────────────────┬─────────────────┘
                │                       │
┌───────────────▼────────────┐  ┌───────▼─────────────────┐
│ CurationRepository         │  │ MediaStore Repositories │
│ AI + rule-based fallback   │  │ Photos / Music          │
└───────────────┬────────────┘  └─────────────────────────┘
                │
┌───────────────▼────────────┐
│ DeepSeek API + Moshi       │
│ metadata-only curation     │
└────────────────────────────┘

Room:      展览与音乐持久化
Coil:      本地图片加载与缓存
Retrofit:  DeepSeek HTTP 接口
Canvas:    光影、颗粒、色场与空间画廊绘制
```

### 主要模块

| 路径 | 职责 |
| --- | --- |
| `ui/flow` | 封面流、展览卡片与编辑交互 |
| `ui/library` | 系统照片网格、权限与多选 |
| `ui/exhibition` | 展览创建、叙述层与 Ken Burns 效果 |
| `ui/gallery3d` | 空间画廊、色场、翻面笔记、裁切与音乐控制 |
| `ui/settings` | 语言、主题、字体、滚动、API Key |
| `curator` | AI 策展提示词与本地时间分组回退 |
| `data/repository` | 照片、音乐与展览数据协调 |
| `data/local` | Room 数据库与 DAO |
| `engine` | 相机、光照、物理与空间渲染实验模块 |

### 技术栈

- Kotlin 2.1 + Jetpack Compose Material 3
- Android Architecture Components / ViewModel
- Navigation Compose
- Room + KSP
- Retrofit + OkHttp + Moshi
- Coil
- Kotlin Coroutines
- Android MediaStore
- DeepSeek Chat Completions API

## 项目结构

```text
GalleryFlow/
├── .github/workflows/android.yml
├── app/src/main/java/com/galleryflow/
│   ├── curator/                 # AI 与规则策展
│   ├── data/
│   │   ├── api/                 # DeepSeek API
│   │   ├── local/               # Room
│   │   ├── model/               # Photo / Exhibition / Music
│   │   └── repository/          # 数据协调层
│   ├── ui/
│   │   ├── flow/                # Flow 封面流
│   │   ├── gallery3d/           # 空间画廊
│   │   ├── library/             # 图库多选
│   │   ├── exhibition/          # 展览创建与叙述
│   │   ├── music/               # 音乐服务与选择器
│   │   ├── onboarding/          # 首次引导
│   │   └── settings/            # 设置与多语言
│   └── engine/                  # 空间渲染实验模块
├── docs/screenshots/            # README 演示截图
├── local.properties.example
└── gradle/libs.versions.toml
```

## 隐私与密钥说明

- 原图只在设备本地读取和展示。
- AI 策展只发送照片名称、拍摄时间与尺寸等元数据。
- 未配置 DeepSeek API Key 时，AI 请求失败会自动回退到本地时间分组。
- `local.properties` 不会进入 Git。
- **客户端内置 API Key 无法被视为安全存储**：APK 仍可能被反编译提取。只建议在个人构建中使用；公开分发或生产部署时应通过自建后端代理调用 AI，避免在客户端保存长期密钥。
- 如果密钥曾出现在公开仓库、日志或共享 APK 中，请立即在 DeepSeek 控制台撤销并重新生成。

## 持续集成

仓库包含 [Android CI](.github/workflows/android.yml)。每次推送到 `main` 或发起 Pull Request 时：

1. 使用 JDK 17 和 Gradle 8.13。
2. 执行 `./gradlew :app:assembleDebug`。
3. 上传 `GalleryFlow-debug` APK artifact。

如需在 CI 中启用 AI 策展，可在 GitHub 仓库的 **Settings → Secrets and variables → Actions** 中添加 `DEEPSEEK_API_KEY`。未添加时构建仍然成功，应用使用本地回退逻辑。

## 已知限制

- 当前工程主要面向手机竖屏体验。
- AI 策展质量受照片元数据完整度影响。
- 音乐播放依赖设备媒体库中存在可读音频文件。
- 发布签名当前使用本地 debug keystore，正式上架前需要替换为独立 release keystore。
- 空间画廊包含较多 Canvas 动画，在低端设备上可能需要进一步优化帧率。

## 路线图

- [ ] 展览封面与叙事导出
- [ ] 更多 AI 策展模型与本地模型支持
- [ ] 平板与横屏布局
- [ ] 展览分享链接或视频导出
- [ ] 单元测试与 Compose UI 测试
- [ ] 正式 release 签名与 Play Store 打包流程

## 致谢

- UI 与交互：Jetpack Compose、Material 3
- 图片加载：Coil
- AI 策展：DeepSeek API
- 界面截图与演示照片由项目作者提供，仅用于产品展示

---

<div align="center">
  <sub>Gallery Flow · An exhibition environment.</sub>
</div>
