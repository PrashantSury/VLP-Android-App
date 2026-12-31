# VLP Studio (Android)

Native **Kotlin + Jetpack Compose** rewrite of the Video Lesson Pipeline (`PrashantSury/video-lesson-pipeline`) dashboard and curriculum studio, built with Material Design 3 and the original **Chai Light / Chai Dark** design system.

## Ported Features

- **Lesson Studio (3-Stage Workflow)** — Select a series and syllabus objective, create new series, preview interactive 16:9 ChaiCode slides rendered on Compose `Canvas`, edit slide content and narration, switch video themes, hear on-device voice narration via Android `TextToSpeech` (Marathi `mr-IN`, Hindi `hi-IN`, English `en-IN`), run automated pipeline steps, and review publish previews.
- **Pipeline Board** — Track episodes across series and stages (`PLANNED` → `SCRIPTED` → `RENDERED` → `QA_PASSED` → `REVIEWED` → `APPROVED` → `UPLOADED`) with search, filter chips, stage progress dots, and slide/QA inspection.
- **Chunks QA & 12-Theme Gallery** — Contact-sheet grid of episode slides, stale render warnings, and series/lesson theme override precedence across all 12 VLP video themes (`chai_hybrid`, `chai_dark`, `chai_light`, `light_whiteboard`, `masterji`, `chalkboard`, `forest_study`, `clear_sky`, `editorial_cream`, `neon_blue`, `exam_focus`, `glass_purple`).
- **Approval Gate** — Review rendered slides, playback speed controls, on-device TTS preview, QA checklist, and human review notes with permanently locked **Signoff** and **Approve** controls (terminal-only human gate).
- **Guided Lesson Prep (7 Steps)** — Objective selector, AI provider configuration, missing-field drafting, and field verification status ledger.
- **Planner, Bulk Prep & Batch History** — Multi-select episodes to run local batch jobs and inspect batch run history.
- **Sources Library** — Filterable catalog of syllabus docs, textbooks, previous papers, answer keys, and visual assets with metadata registration.
- **YouTube Quota & System Health** — Local upload quota gauges, queue view, and system doctor checks.
- **Local Persistence & Typography** — Stored in **Room** (`vlp_studio.db`) and **DataStore** (`vlp_prefs`), seeded with MSCE Scholarship Class 4 (Maths & Marathi), JNVST, and NMMS curriculum records, bundled with full Devanagari **Mukta** (`Regular` & `Bold`) and **JetBrains Mono** fonts.
- **Adaptive Layout** — Permanent Chai sidebar drawer on tablets/wide screens (`≥ 840.dp`), modal navigation drawer + bottom bar on phones, and edge-to-edge theming.

## Desktop / Terminal-Only Items (Intentionally Locked or Stubbed)

- **Human Publication Gate**: `vlp signoff`, `vlp approve`, and `vlp upload` remain permanently disabled inside the app UI in accordance with repository policy.
- **Desktop Video & Media Engines**: FFmpeg, Pillow, Manim CE, HyperFrames, and actual MP4 file muxing are not bundled on Android; the app renders live 16:9 slide previews and tracks metadata locally.
- **External AI Providers**: Local Ollama runs on a desktop workstation only; cloud AI providers (Gemini, Groq, OpenRouter) are listed for configuration only without active network calls on Android.
- **YouTube Data API OAuth**: Quota counters and upload queue display local seeded state; real uploads remain terminal-only.

## Known Limitations

- Slide pipeline execution and batch runs simulate stage progression and record QA checks locally without generating MP4 video files on device.
- On-device Marathi/Hindi TTS quality depends on the voices installed in the Android device's Text-to-Speech engine (falls back to `en-IN` if missing).
