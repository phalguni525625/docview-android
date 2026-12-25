# DocView — Plan

## Goal
A complete, offline-first Android document viewer (DocView) built with Kotlin + Jetpack Compose + Material 3. No Android Studio/SDK/emulator is installed locally; all builds and emulator tests run in GitHub Actions.

## Target stack
- Language: Kotlin
- UI: Jetpack Compose, Material 3 (light + dark themes)
- minSdk 26, compileSdk/targetSdk 34
- Gradle wrapper, AGP 8.10.0, Kotlin 1.9.24, JDK 17
- PDF: Android PdfRenderer (API 21+), render off main thread, page recycling
- Images: Coil (Compose) for JPEG/PNG/WebP
- Text/Markdown: UTF-8 streaming read, bounded size
- Recents: SharedPreferences (no Room/DataStore needed)
- File picking: Storage Access Framework (ACTION_OPEN_DOCUMENT), persistable URI permissions
- Office formats (DOC/DOCX/XLS/XLSX/PPT/PPTX): open-with/share fallback only

## CI (GitHub Actions)
- `.github/workflows/android-ci.yml`: push / pull_request / workflow_dispatch
- ubuntu-latest, temurin JDK 17, ReactiveCircus/android-emulator-runner (API 34)
- `testDebugUnitTest`, `connectedDebugAndroidTest`, `lintDebug`, debug APK build
- Artifacts: test reports, debug APK, logcat on failure (retention 7 days)
- Workflow permissions: `contents: read` only

## Milestones
1. Scaffold + plan docs
2. App implementation (list + viewer for PDF/text/image, office fallback)
3. Unit tests + instrumentation tests
4. CI workflow + initial push
5. Bounded repair loop (max 5 rounds) until green
6. Final summary
