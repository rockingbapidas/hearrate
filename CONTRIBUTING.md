# Contributing to Heart Rate Monitor

We welcome contributions — bug reports, architectural discussions, fixes, and new features.

## Development Process

1. **Fork** the repo and create your branch from `master`.
2. Keep changes scoped to the right module and layer (see [ARCHITECTURE.md](ARCHITECTURE.md)).
3. Add or update **unit tests** (and Compose UI tests for UI changes).
4. Verify builds and tests pass:
   ```bash
   ./gradlew :app:testDebugUnitTest :heartrate-ai:testDebugUnitTest :app:compileDebugAndroidTestKotlin :app:assembleDebug
   ```
5. Open a pull request.

## Architecture & Coding Conventions

- **Kotlin** for all new code, following the [Official Kotlin Style Guide](https://kotlinlang.org/docs/coding-conventions.html).
- **Keep `domain/` and `core/algorithm/` pure Kotlin:** Do not import `android.*`, `androidx.*`, Room, CameraX, or `:heartrate-ai` inside those packages.
- **Unidirectional Data Flow:** Expose a single immutable `StateFlow<*UiState>` from ViewModels and keep Compose screens stateless (pass state + lambdas, not ViewModel instances).
- **Isolate AI runtime details in `:heartrate-ai`:** `:app` should only talk to `com.bapidas.heartrate.ai.api.*` through `HeartRateInsightRepositoryImpl`.
- **Dependency Injection:** Use **Dagger Hilt** (with KSP).
- **Testing:** Prefer deterministic pure-JVM tests for `core/algorithm/` and `domain/`; use Mockito/Turbine for ViewModel and repository tests; keep Compose UI tests mock-free using fake `*UiState` instances.
- **Never commit build artifacts or local model files:** `.gradle/`, `**/build/`, `*.litertlm`, `*.task`, `*.tmp`, `*.apk`, and `*.aab` are ignored in `.gitignore`.

## Pull Request Guidelines

- Provide a clear, concise title and summary of changes.
- Link any related issues.
- Include screenshots or Compose previews for UI changes.
- Note any new dependencies or changes to `minSdk` / ProGuard rules.

## Reporting Bugs

Open an issue on GitHub with:
- A concise summary and expected vs. actual behavior.
- Steps to reproduce.
- Device model, Android version, and whether AICore/Gemini Nano is available (for AI issues).
- Relevant logcat snippets if applicable.
