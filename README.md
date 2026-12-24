# Heart Rate Monitor

Measure your heart rate using your phone's camera and flash, track your history locally, and get **on-device AI insights** powered by **Gemini Nano (ML Kit)** or a self-hosted **LiteRT-LM** local SLM — with zero cloud calls.

## Screenshots

<p align="center">
  <img src="https://github.com/rockingbapidas/hearrate/raw/master/screenshots/Screenshot_2020-05-22-13-36-22-286_com.bapidas.heartrate.jpg" height="400" alt="Heart Rate Monitor measurement screen">
  <img src="https://github.com/rockingbapidas/hearrate/raw/master/screenshots/Screenshot_2020-05-22-13-36-28-229_com.bapidas.heartrate.jpg" height="400" alt="Heart Rate Monitor measuring">
  <img src="https://github.com/rockingbapidas/hearrate/raw/master/screenshots/Screenshot_2020-05-22-13-36-33-574_com.bapidas.heartrate.jpg" height="400" alt="Heart Rate Monitor result">
  <img src="https://github.com/rockingbapidas/hearrate/raw/master/screenshots/Screenshot_2020-05-22-13-36-48-528_com.bapidas.heartrate.jpg" height="400" alt="Heart Rate Monitor history">
</p>

## Modules & Architecture

The project is split into two Gradle modules following **MVVM + Clean Architecture** and strict separation of concerns. See [ARCHITECTURE.md](ARCHITECTURE.md) for full diagrams and data flows.

| Module | Responsibility |
|---|---|
| **`:app`** | Android app with `presentation/`, pure Kotlin `domain/`, `data/`, `camera/`, isolated pure Kotlin `core/algorithm/`, and `di/`. |
| **`:heartrate-ai`** | Standalone library exposing a clean public API (`HeartRateAiEngine`) with **Gemini Nano → LiteRT-LM → Rule-Based Fallback**. See [heartrate-ai/README.md](heartrate-ai/README.md). |

### Key Highlights
- **Pure Kotlin Core Algorithms (`core/algorithm/`):** `PulseDetector`, `RedChannelAnalyzer`, `YuvConverter`, and `PulseWaveState` have zero Android, CameraX, Room, or Hilt dependencies.
- **Unidirectional Data Flow (UDF):** ViewModels depend only on domain use cases and expose a single immutable `StateFlow<*UiState>` to stateless Jetpack Compose screens.
- **Modern Result Sheet:** Completed readings open a Material 3 `ModalBottomSheet` displaying the hero BPM, color-coded zone badge, engine source pill (`Gemini Nano`, `Local SLM`, or `Offline Guide`), summary, tips, and non-medical disclaimer.
- **Privacy First:** All signal processing, history storage, and AI analysis run 100% locally on the device.

## Tech Stack

- **Language:** Kotlin (JVM 17)
- **Min SDK:** API 26 (required by ML Kit GenAI Prompt API)
- **UI:** Jetpack Compose + Material 3
- **DI:** Dagger Hilt (with KSP)
- **Async:** Kotlin Coroutines & Flow
- **Database:** Room
- **Camera:** CameraX (lifecycle-aware `ImageAnalysis` + torch)
- **On-Device AI:** ML Kit GenAI Prompt API (Gemini Nano / AICore + `@Generable` structured output) & LiteRT-LM (`.litertlm` models)
- **Testing:** JUnit 4, Mockito, Coroutines Test, Turbine, Compose UI Test

## How It Works

1. **Capture:** CameraX captures low-resolution frames (`176×144`) with the torch enabled.
2. **Convert & Analyze:** `CameraNew` extracts raw Y/U/V plane bytes and delegates NV21 assembly and red-channel averaging to `YuvConverter` and `RedChannelAnalyzer` in `core/algorithm/`.
3. **Detect Pulse:** `PulseDetector` tracks rolling-average waveform transitions over a 5-second window and smooths valid readings (30–180 BPM).
4. **Analyze Locally:** After a valid 20-second reading (`>= 50 BPM`), `AnalyzeHeartRateUseCase` combines the reading with recent history and queries `:heartrate-ai` (`HeartRateAiEngine`).
5. **Review & Save:** Results appear in `MeasurementResultSheet`, where the user can save the record to Room or discard it.

## Getting Started

1. Clone the repository.
2. Open the project in Android Studio.
3. Build and run `:app` on a physical device (camera & flash required for measurement).
4. *(Optional)* To test the LiteRT-LM fallback on devices without AICore, provide a quantized `.litertlm` model file or `modelDownloadUrl` via `LocalSlmConfig` (see [heartrate-ai/README.md](heartrate-ai/README.md)).

## Running Tests

```bash
# Run all unit tests across :app and :heartrate-ai
./gradlew :app:testDebugUnitTest :heartrate-ai:testDebugUnitTest

# Compile Android instrumented UI tests
./gradlew :app:compileDebugAndroidTestKotlin

# Build debug APK
./gradlew :app:assembleDebug
```

> **Disclaimer:** This app is for informational and wellness purposes only. Camera-based PPG is not a medical device and cannot diagnose, treat, cure, or prevent any medical condition.
