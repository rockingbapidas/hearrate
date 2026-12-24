# Architecture Guide

This document describes the module boundaries, layer responsibilities, and data flows of the Heart Rate Monitor project.

## Module & Layer Diagram

```mermaid
graph TD
    subgraph App_Module [":app"]
        subgraph Presentation ["presentation/ (Compose + M3)"]
            Activity[MainActivity]
            Screens["MainScreen / HeartRateScreen / HistoryScreen / MeasurementResultSheet"]
            VMs["HeartRateViewModel / HistoryViewModel"]
            States["HeartRateUiState / HistoryUiState / InsightUiState"]
        end

        subgraph Domain ["domain/ (Pure Kotlin)"]
            UseCases["GetHistory / SaveHeartRate / MeasureHeartRate / StopMeasurement / EvaluateMeasurement / AnalyzeHeartRate"]
            RepoIfaces["HistoryRepository / HeartRateSensorRepository / HeartRateInsightRepository"]
            DomainModels["HeartRateRecord / MeasurementEvent / MeasurementResult / HeartRateInsight"]
        end

        subgraph Data ["data/"]
            HistoryRepo[HistoryRepositoryImpl]
            SensorRepo[HeartRateSensorRepositoryImpl]
            InsightRepo[HeartRateInsightRepositoryImpl]
            Mapper[HistoryMapper]
            Room["AppDatabase / HistoryDao / HistoryEntity"]
        end

        subgraph Sensor ["core/ & camera/"]
            HeartRate[HeartRate Session Coordinator]
            Camera["CameraSupport / CameraSupportImpl / CameraNew (CameraX)"]
        end

        subgraph CoreAlgo ["core/algorithm/ (Pure Kotlin)"]
            PulseDetector[PulseDetector]
            RedAnalyzer[RedChannelAnalyzer]
            YuvConv[YuvConverter]
            WaveState[PulseWaveState]
        end
    end

    subgraph AiModule [":heartrate-ai"]
        AiApi["api/: HeartRateAiEngine, LocalSlmConfig, API Models"]
        AiImpl["internal/: HeartRateAiEngineImpl"]
        Gemini[GeminiNanoClient]
        LiteRT[LiteRtLmClient]
        Fallback[RuleBasedInsightGenerator]
    end

    Activity --> VMs
    Activity --> Screens
    VMs --> States
    VMs --> UseCases

    UseCases --> RepoIfaces
    UseCases --> DomainModels

    HistoryRepo -.implements.-> RepoIfaces
    SensorRepo -.implements.-> RepoIfaces
    InsightRepo -.implements.-> RepoIfaces

    HistoryRepo --> Mapper
    HistoryRepo --> Room
    SensorRepo --> HeartRate
    HeartRate --> Camera
    HeartRate --> PulseDetector
    PulseDetector --> WaveState
    Camera --> YuvConv
    Camera --> RedAnalyzer

    InsightRepo --> AiApi
    AiImpl -.implements.-> AiApi
    AiImpl --> Gemini
    AiImpl --> LiteRT
    AiImpl --> Fallback
```

## Module Structure

### `:app`
```text
com.bapidas.heartrate
├── HeartApplication.kt
├── core/
│   ├── HeartRate.kt                  # Session & timer coordinator (delegates math to PulseDetector)
│   ├── HeartSupport.kt
│   ├── PulseListener.kt
│   ├── TimerListener.kt
│   └── algorithm/                    # 100% pure Kotlin — zero Android/framework imports
│       ├── PulseDetector.kt          # PPG rolling-average beat detection & BPM smoothing
│       ├── PulseWaveState.kt         # GREEN / RED waveform phase enum
│       ├── RedChannelAnalyzer.kt     # NV21 (YUV 4:2:0) → average red intensity (0–255)
│       └── YuvConverter.kt           # Raw Y/U/V byte planes → NV21 layout
├── camera/
│   ├── CameraSupport.kt
│   ├── CameraSupportImpl.kt
│   ├── CameraNew.kt                  # CameraX adapter; extracts byte planes for core/algorithm
│   └── PreviewListener.kt
├── domain/                           # 100% pure Kotlin — zero Android/Room imports
│   ├── model/                        # HeartRateRecord, MeasurementEvent, MeasurementResult, HeartRateInsight
│   ├── repository/                   # Pure interfaces
│   └── usecase/                      # Single-responsibility interactors
├── data/
│   ├── local/                        # AppDatabase, HistoryDao, HistoryEntity (table: history_table)
│   ├── mapper/                       # HistoryMapper (HistoryEntity <-> HeartRateRecord)
│   └── repository/                   # HistoryRepositoryImpl, HeartRateSensorRepositoryImpl, HeartRateInsightRepositoryImpl
├── presentation/
│   ├── MainActivity.kt               # Collects ViewModel states & requests CAMERA permission
│   ├── main/MainScreen.kt            # Tabbed scaffold (Calculate / History)
│   ├── measure/                      # HeartRateUiState, HeartRateViewModel, HeartRateScreen, MeasurementResultSheet
│   ├── history/                      # HistoryUiState, HistoryViewModel, HistoryScreen
│   └── theme/                        # Color, Type, Theme (Material 3)
└── di/
    ├── AppModule.kt                  # CameraSupport & HeartSupport bindings
    ├── DatabaseModule.kt             # Room AppDatabase & HistoryDao
    └── RepositoryModule.kt           # Domain repository bindings
```

### `:heartrate-ai`
```text
com.bapidas.heartrate.ai
├── api/                              # Public contract consumed by :app
│   ├── HeartRateAiEngine.kt
│   ├── AiAvailability.kt
│   ├── AiModelDownloadState.kt
│   ├── HeartRateAnalysisRequest.kt
│   ├── HeartRateAiInsight.kt
│   ├── LocalSlmConfig.kt
│   └── LocalSlmClient.kt             # Internal runtime contract
├── internal/
│   ├── HeartRateAiEngineImpl.kt      # Priority fallback orchestrator
│   ├── GeminiNanoClient.kt           # ML Kit GenAI Prompt API + @Generable structured output
│   ├── HeartRateInsightSchema.kt     # KSP @Generable schema (kept in consumer-rules.pro)
│   ├── LiteRtLmClient.kt             # LiteRT-LM (.litertlm) runtime + HTTP downloader
│   ├── HeartRatePromptBuilder.kt     # Grounded, non-diagnostic prompt template
│   └── RuleBasedInsightGenerator.kt  # Deterministic offline fallback
└── di/
    └── HeartRateAiModule.kt          # Hilt providers for LocalSlmConfig & HeartRateAiEngine
```

## Key Architectural Principles

1. **Strict Dependency Direction:** `presentation` → `domain` ← `data`. Neither `domain/` nor `core/algorithm/` depends on Android, Room, CameraX, or `:heartrate-ai`.
2. **Isolated Pure Algorithms:** All frame conversion and pulse-detection math lives in `core/algorithm/` with deterministic inputs (including injectable timestamps in `PulseDetector`), enabling fast pure-JVM tests without mocks.
3. **Stateless Composables & Single UI State:** Each screen receives an immutable `*UiState` and event callbacks; ViewModels are never passed down into feature composables.
4. **Decoupled On-Device AI Module:** `:app` only calls `:heartrate-ai`'s public `HeartRateAiEngine` interface through `HeartRateInsightRepositoryImpl`, isolating model SDKs, prompts, downloads, and ProGuard rules.

## End-to-End Measurement & Analysis Flow

1. User taps **START** in `HeartRateScreen` → calls `onToggleMeasurement()` → `HeartRateViewModel` invokes `MeasureHeartRateUseCase`.
2. `HeartRateSensorRepositoryImpl` wraps `HeartSupport` callbacks in a `callbackFlow<MeasurementEvent>` with cleanup in `awaitClose`.
3. `CameraNew` captures `176×144` frames, converts Y/U/V planes via `YuvConverter.toNv21(...)`, and computes average red intensity via `RedChannelAnalyzer.calculateAverageRed(...)`.
4. `HeartRate` feeds each sample into `PulseDetector.processSample(...)` and emits BPM updates until the 20-second timer stops.
5. On `MeasurementEvent.Stopped`, `EvaluateMeasurementUseCase` validates the reading (`>= 50 BPM` → `MeasurementResult.Success`, otherwise `MeasurementResult.Error`).
6. On success, `HeartRateViewModel` immediately opens `MeasurementResultSheet` in `InsightUiState.Loading` and runs `AnalyzeHeartRateUseCase`:
   - Reads the last 5 records from `HistoryRepository.getHistoryWithLimit(5)`.
   - Calls `HeartRateInsightRepository.analyze(...)` → `:heartrate-ai`'s `HeartRateAiEngineImpl`:
     1. **Gemini Nano** (structured output if supported, else plain text)
     2. **LiteRT-LM** local `.litertlm` model (if present on disk)
     3. **Rule-Based Fallback** (deterministic offline guide)
   - Transitions `insightState` to `InsightUiState.Ready(insight)`.
7. User taps **SAVE** (persists via `SaveHeartRateUseCase` → `HistoryRepositoryImpl` → `HistoryMapper` → Room `HistoryDao`) or **DISCARD** (resets state and cancels any pending analysis).
