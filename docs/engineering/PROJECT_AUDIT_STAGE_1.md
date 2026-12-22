# MOZERA Project Audit — Stage 1

Audit date: 2026-12-23
Audited branch: `dev/keyboard-foundation`
Audited HEAD: `86ec6d06a209aff99d8a4c3a01136d63cd4b0408`
Scope: repository inventory, Android configuration, IME/settings implementation, feature modules, tests, and CI. No application source code was changed during this audit.

## 1. Repository inventory

- 78 tracked files in the audited tree.
- 22 production Kotlin files.
- 11 JVM unit-test files.
- One Android application module (`:app`).
- No `src/androidTest` instrumentation-test suite was present.
- Main runtime entry points: `LiquidGlassImeService.kt` (2,819 lines) and `MainActivity.kt` (1,157 lines).
- Main independent logic modules include language layouts, dictionary, suggestions, autocorrect, personal lexicon, clipboard codec/search, translation, voice recognition, toolbar policy, and glass rendering.

## 2. Platform and build configuration

- Android Gradle Plugin 8.5.2; Kotlin 1.9.24; Gradle wrapper/tooling configured for Gradle 8.7 in CI.
- compileSdk 34, targetSdk 34, minSdk 26; Java/Kotlin target 17.
- IME service is declared with `BIND_INPUT_METHOD` and the Android input-method intent/metadata.
- Current manifest permissions: VIBRATE, RECORD_AUDIO, INTERNET, ACCESS_NETWORK_STATE.
- FileProvider is scoped to app-private `clipboard-images/`.
- Debug CI signing material exists in the repository as `ci/debug.keystore.b64`; it is for development builds, not a production release key. Review whether keeping a stable shared debug key in source control remains necessary.
- `prepareMozeraDictionaries` downloads Arabic and English frequency lists during `preBuild`. Multiple mirrors and retries exist, but a clean build still fails if every source is unavailable. This is a reproducibility/offline-build risk.
- Dictionary data attribution and CC BY-SA 4.0 notices are present in the repository. Keep source-code licensing and dictionary-data licensing distinct.

## 3. Existing implementation (code presence confirmed; runtime quality not yet device-verified)

- Arabic and English keyboard layouts plus additional regional/language layouts.
- Number row, symbols, emoji panel, spacebar language swipe, language picker, editor-action Enter behavior, and repeat-delete handling.
- Local suggestion engine, phrase/emoji suggestions, frequency-list completions, autocorrect helpers, and personal lexicon.
- Personal lexicon encryption using Android Keystore-backed AES-GCM; personal-data learning has a separate opt-in.
- Toolbar actions include clipboard, copy/cut/paste, translation, voice, settings, emoji, text editing, and saved snippets.
- Clipboard history, folders, pinned snippets/images, text search, and user-selected image import; image insertion checks whether the target editor accepts image MIME types.
- ML Kit translation with language selection, source detection, model download state, retry, and composing-text replacement.
- Android SpeechRecognizer integration with partial results, stop/cancel, transcript formatting, and insertion.
- Shared glass rendering primitives, key press states, IME-window blur where supported, and a live preview embedded in MainActivity.
- Settings for key height, opacity, number row, digit style, haptics, language behavior, toolbar actions, suggestions, autocorrect, personal learning, clipboard, translation, voice, and personal dictionary.

## 4. Confirmed gaps against the approved MOZERA direction

The following capabilities were not found in the audited tracked source tree or dependency configuration. Treat them as not implemented until a later audit proves otherwise:

- AI Copilot/provider orchestration.
- Google sign-in and Drive appDataFolder cloud sync.
- Local backup/restore and settings/dictionary/shortcut/theme import/export.
- Handwriting input / ML Kit Digital Ink.
- Text shortcuts and replacement rules.
- Automatic multilingual typing/language detection during normal typing.
- Incognito mode and per-app learning exclusions.
- Clipboard auto-expiry and automatic screenshot/gallery discovery with explicit photo-access controls.
- Full floating, split, and one-handed keyboard modes.
- Cursor/arrow control pad and the full approved editor-gesture set.
- Kaomoji library, unified emoji/snippet/clipboard search, and word/character counter.
- Physical keyboard shortcut support.
- Dedicated accessibility/TalkBack and Android instrumentation coverage.
- The approved per-settings-page floating preview workflow; the current preview is a single in-activity mock keyboard and has limited behavior/settings reflection.

## 5. Risks and technical observations

1. **Monolithic IME service:** most UI, state, editor operations, clipboard, translation, voice, and touch handling remain in one 2,819-line service. Refactor incrementally behind tests; do not rewrite wholesale.
2. **Settings activity concentration:** settings and preview are built programmatically in a 1,157-line activity. A systematic settings inventory is needed to find missing controls and non-persisting controls.
3. **Clipboard initial snapshot:** the clipboard listener is registered in `onStartInputView`, but the inspected path does not immediately snapshot the already-existing primary clip on keyboard open. History capture currently depends on a clip-change event while listening.
4. **Gallery screenshots:** current image intake uses the system document picker or clipboard image URI. No media/gallery permission or MediaStore screenshot discovery path is present.
5. **Voice offline guarantee:** voice uses Android `SpeechRecognizer`; actual offline availability depends on the device's installed recognition service and language packs. The app does not currently provide its own offline speech model.
6. **Dictionary build reproducibility:** external downloads are attached to `preBuild`; pin versions/checksums and provide a checked-in or cached fallback before release.
7. **Test coverage:** 11 JVM test files cover pure logic. There is no Android instrumentation suite in the audited tree, so IME lifecycle, InputConnection behavior, permission flows, touch interactions, and OEM compatibility remain unverified.
8. **Liquid Glass scope:** the code contains layered drawable and API-33 shader rendering paths plus compositor blur. This is a real rendering implementation, but it does not by itself prove the final visual requirement of liquid, flowing adjacent key bodies or consistent rendering across Android/OEM versions.
9. **CI schedule:** the workflow documents that GitHub scheduled events run from the repository default branch; a schedule defined only on the development branch will not provide the expected recurring verification until the workflow is also present on the default branch.
10. **Third-party workflow action:** review the pinned source, permissions, and behavior of the external Codex Autopilot action before treating it as trusted automation.

## 6. Verification snapshot

- Latest push workflow associated with audited HEAD: run 51184263764, completed successfully.
- Workflow includes JVM unit tests, Android lint, Debug APK assembly, APK signature verification, and artifact upload.
- This is CI evidence only; it is not a substitute for runtime or physical-device verification.
- No source code was changed during this audit.

## 7. Stage status and next sequence

- Stage 1 — Full project inventory: audit completed and recorded in this document.
- Stage 2 — Freeze and normalize the cumulative requirements: pending.
- Stage 3 — Requirement-to-code gap matrix and dependency/risk ordering: pending final normalization.
- Legacy repair groups: 0/15 fully closed and verified. The existing tracker remains open for all 15 groups.

The next implementation work should not start by adding AI or cloud features. First normalize the requirements and establish a traceable feature matrix, then stabilize the core typing/IME lifecycle and close the highest-risk legacy groups with tests.
