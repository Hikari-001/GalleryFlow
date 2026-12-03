# Gallery Flow Setup

完整的产品介绍、截图、配置说明与架构说明请查看 [README.md](README.md)。

## Requirements

- Android Studio Meerkat or newer
- JDK 17
- Android SDK 35
- Android device or emulator running API 28+

## Quick Start

1. Copy `local.properties.example` to `local.properties`.
2. Set `sdk.dir` to the local Android SDK path.
3. Optionally set `DEEPSEEK_API_KEY` and `DEEPSEEK_BASE_URL`.
4. Open the project in Android Studio, wait for Gradle Sync, then run the `app` configuration.

Command-line build:

```powershell
.\gradlew.bat :app:assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

Never commit `local.properties` or a real API key. The app is designed to fall back to local time-based curation when DeepSeek is unavailable.
