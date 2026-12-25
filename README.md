# DocView

Offline-first document viewer for Android, built with Kotlin and Jetpack Compose. No accounts, no cloud, no ads, no tracking.

## Supported formats
- **PDF** — native rendering via `PdfRenderer`, pagination, zoom, fit-to-width
- **Plain text / Markdown** — UTF-8 reading with scrolling
- **Images** — JPEG, PNG, WebP via Coil
- **DOC, DOCX, XLS, XLSX, PPT, PPTX** — open-with compatible app / share fallback (no native rendering)

## Features
- Material 3 light and dark themes
- Recent documents list with search and sort (name, modification date)
- Storage Access Framework file picker; persistable URI permissions
- Empty, loading, error, and permission-denied states
- Share / open-with for supported files
- Accessibility labels on meaningful controls

## Build
This project has no local Android SDK requirement. Builds run in GitHub Actions (`.github/workflows/android-ci.yml`) on Ubuntu with the ReactiveCircus Android emulator runner.

Locally (requires the Android SDK):
```
./gradlew assembleDebug
./gradlew testDebugUnitTest
./gradlew lintDebug
```

## CI
Runs on push, pull request, and workflow dispatch: compilation, unit tests, lint, debug APK, emulator-based instrumentation tests. Artifacts (test reports, APK, diagnostics) kept 7 days.

## Limitations
- Office formats are not rendered natively; use "Open with"
- No PDF text search or annotations
- WebP decoding on API 26–27 may fall back to platform support
- No internet permission requested

## Privacy
No document contents leave the device. No network permission is declared.
