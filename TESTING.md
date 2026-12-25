# DocView — Testing

## Unit tests (src/test, JVM, no emulator)
- DocumentTypeTest: detection by file extension and MIME type (PDF, text, markdown, image, office, unknown)
- RecentDocumentsTest: add/dedupe/cap, remove, sort by name, sort by date, storage line encode/decode

## Instrumentation tests (src/androidTest, emulator API 34)
- AppLaunchTest: app launches, DocView branding and "Open document" button render
- MainScreenEmptyStateTest: empty state shows when no recents
- PdfRenderingTest: synthetic multi-page PDF (PdfWriter), opens, shows "Page 1 of N", navigate next/prev, page counter updates
- TextDocumentTest: UTF-8 text file opens and content displays
- ImageDocumentTest: synthetic PNG opens and renders without error
- InvalidDocumentTest: inaccessible/invalid document shows a recoverable error, no crash
- RecentDocumentsFlowTest: recents persisted, clicking re-opens document, revoked-permission path shows permission-denied state

## Synthetic fixtures
Tests generate their own small PDF (PdfWriter), text, and PNG files in externalCacheDir; no private files or network.

## Static checks
- `testDebugUnitTest`, `connectedDebugAndroidTest`, `lintDebug`
