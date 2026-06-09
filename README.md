# FIDE French Practice

Offline-first Android app for practising French writing tasks for the **FIDE exam (A1–B2)**.
No backend, no login, no cloud AI. Evaluation runs entirely on-device — either a
deterministic offline "mock" examiner (default) or an optional local LLM (Qwen GGUF)
that the user downloads from Hugging Face after install.

## Stack

- Kotlin + Jetpack Compose (Material 3)
- MVVM (ViewModel + StateFlow)
- Room (SQLite) for the 100-task seed
- Coroutines + Flow
- WorkManager for the background model download
- OkHttp for resumable streaming downloads
- llama.cpp integration layer — **stub only** (no JNI in this MVP)

## Features

- **Home** — list of 100 FIDE-style writing tasks, filterable by level (A1/A2/B1/B2).
- **Task** — shows the prompt + required elements, multiline answer field, *Evaluate* button.
- **Result** — grammar / vocabulary / task-completion scores (each 0–15, total 0–45),
  a must-include checklist (✔ / ❌), corrections, and an improved version.
- **Settings** — pick evaluation mode, download/delete the local model with live progress,
  and a WiFi-only toggle.

## AI modes

`AiEvaluator.evaluate(task, userText): EvaluationResult` has two implementations:

- **Offline mock** (`MockAiEvaluator`, default) — deterministic pseudo-random scoring
  (seeded from the input so the same answer always scores the same), always returns at
  least one correction, and checks the task's `must_include` list against keyword cues.
- **Local LLM** (`LocalLlmEvaluator` + `LocalLlm`) — builds the FIDE examiner prompt,
  calls `LocalLlm.generate(prompt)`, and parses the JSON response. `StubLocalLlm` stands
  in for the real llama.cpp/JNI backend and returns a schema-correct sample payload.

## Model download

`ModelManager` downloads the GGUF model **after install** into private internal storage
(`filesDir/models`), never bundled in the APK:

- OkHttp streaming to a `.part` file, promoted to the final file on success.
- **Resume** via HTTP `Range` requests; restarts cleanly if the server ignores the range.
- Retries on failure, with a GitHub-Releases fallback URL.
- Runs in `DownloadWorker` (WorkManager) with a WiFi-only (`UNMETERED`) constraint option.
- Verifies the file exists and exceeds a minimum size before marking it installed.

Primary source:
`https://huggingface.co/Qwen/Qwen2.5-4B-Instruct-GGUF/resolve/main/qwen2.5-4b-instruct-q4_k_m.gguf`
(fallback URL is a placeholder in `ModelConfig.kt`).

## Project layout

```
app/src/main/
  assets/tasks.json              # 100-task seed (embedded, loaded on first launch)
  java/com/fide/frenchpractice/
    FideApp.kt, MainActivity.kt, AppContainer.kt
    data/    # Room entity/DAO/db, repository, seeder, SettingsStore
    domain/  # EvaluationResult, Correction
    ai/      # AiEvaluator, MockAiEvaluator, LocalLlm (+ stub), LocalLlmEvaluator
    model/   # ModelManager, DownloadWorker, DownloadScheduler, ModelConfig
    ui/      # theme, screens (Home/Task/Result/Settings), navigation, ViewModels
```

## Build

Open in Android Studio (Giraffe+ / AGP 8.5) and Run, or from the CLI:

```bash
./gradlew assembleDebug
```

> **Gradle wrapper jar:** if `gradle/wrapper/gradle-wrapper.jar` is missing (it is a
> binary and may not be included), run `gradle wrapper --gradle-version 8.7` once, or
> just open the project in Android Studio, which regenerates it automatically.

- `minSdk` 26, `targetSdk`/`compileSdk` 34, JDK 17.

## Notes / next steps

- Replace `StubLocalLlm` with a real JNI bridge to llama.cpp loading the downloaded GGUF.
- The mock evaluator's keyword cues can be expanded for richer feedback.
