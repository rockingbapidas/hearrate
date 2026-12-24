# `:heartrate-ai` Module

Standalone Android library module that provides **on-device heart rate insights** behind a minimal public API (`com.bapidas.heartrate.ai.api`). It has zero dependencies on `:app`.

## Runtime Priority Chain

`HeartRateAiEngineImpl` automatically selects the first available backend:

1. **Gemini Nano (`InsightSource.GEMINI_NANO`)** — ML Kit GenAI Prompt API via AICore. Uses `@Generable` structured output (`HeartRateInsightSchema`) when `Feature.STRUCTURED_OUTPUT` is available, otherwise plain text generation.
2. **Local SLM (`InsightSource.LOCAL_SLM_LITERT`)** — Self-hosted **LiteRT-LM** (`litertlm-android`) running a quantized `.litertlm` model file (e.g., Gemma 3 1B IT int4, Qwen, or Phi) on devices without AICore.
3. **Offline Fallback (`InsightSource.RULE_BASED_FALLBACK`)** — Deterministic `RuleBasedInsightGenerator` used when no model is available or if inference fails.

## Public API (`com.bapidas.heartrate.ai.api`)

- `HeartRateAiEngine` — `checkAvailability()`, `downloadModel()`, `warmup()`, `analyze()`, `analyzeStream()`, `close()`
- `HeartRateAnalysisRequest` — verified numeric `bpm`, optional `recentBpms`, and optional `contextNote`
- `HeartRateAiInsight` — `zoneLabel`, `summary`, `tips`, `source`, and default non-medical `disclaimer`
- `AiAvailability` — `Available`, `Downloadable`, `Downloading`, `Unavailable`
- `AiModelDownloadState` — `Started`, `Progress(bytesDownloaded)`, `Completed`, `Failed(message)`
- `LocalSlmConfig` — `modelPath`, optional `modelDownloadUrl`, optional `authToken` (Bearer), token limits, and `cacheDir`

## Using a Local `.litertlm` Model

By default, `HeartRateAiModule` looks for a model file at:

```text
<app filesDir>/models/heartrate-slm.litertlm
```

To download on demand instead of sideloading, provide a `LocalSlmConfig` with `modelDownloadUrl` (and optional `authToken` for gated repos such as Hugging Face). `LiteRtLmClient.downloadModel()` streams to a `.tmp` file on `Dispatchers.IO`, emits throttled `Progress` updates, and atomically moves the file into place upon completion.

## Requirements & Legal

- **Min SDK:** API 26 (required by `com.google.mlkit:genai-prompt:1.0.0`).
- **R8 / ProGuard:** `consumer-rules.pro` automatically keeps `HeartRateInsightSchema` for structured output deserialization in release builds.
- **Terms of Service:** Use of the ML Kit GenAI Prompt API is governed by the [ML Kit GenAI API Additional Terms of Service](https://developers.google.com/ml-kit/genai-terms).
- **Medical Disclaimer:** All generated output is informational wellness content only and must not be presented as a medical diagnosis.

## Running Tests

```bash
./gradlew :heartrate-ai:testDebugUnitTest
```
