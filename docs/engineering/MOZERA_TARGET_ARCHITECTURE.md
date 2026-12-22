# MOZERA Target Technical Architecture — Stage 4

Status: proposed architecture baseline, derived from the Stage 1 audit and Stage 2/3 documents.
Target branch: `dev/keyboard-foundation`
Migration policy: incremental, backwards-compatible where possible, test-first, no destructive rewrite.

## 1. Architecture goals

1. Keep the Android IME service small and lifecycle-focused.
2. Make typing independent of translation, voice, AI, clipboard, and network availability.
3. Put privacy decisions in shared policy gates so features cannot bypass them accidentally.
4. Make every feature independently testable and replaceable.
5. Keep local data local by default; sync only explicitly selected categories.
6. Preserve current working behavior while moving responsibilities out of the monolithic service.
7. Distinguish pure Kotlin logic tests from Android integration and physical-device validation.

## 2. Proposed package boundaries

All packages remain in the current `com.liquidglass.keyboard` namespace initially. Avoid creating multiple Gradle modules until boundaries are stable.

| Package | Responsibility | Current code to migrate/adapt |
|---|---|---|
| `ime` | Android `InputMethodService` adapter, lifecycle, editor/session ownership | `LiquidGlassImeService` |
| `ime.editor` | Safe `InputConnection` operations, composing text, selection, editor actions | Existing direct editor calls in service |
| `keyboard.layout` | Language profiles, rows, symbols, geometry, RTL/LTR rules | `KeyboardLanguages`, `KeyboardSymbolLayouts` |
| `keyboard.input` | Key actions, long press, pointer tracking, swipe/cursor gestures | Existing touch listeners and popup logic |
| `keyboard.ui` | Key, toolbar, suggestion strip, panels, popups, preview rendering | Existing view construction in service/activity |
| `design` | Glass material, theme tokens, typography, spacing, motion, icons | `GlassMaterial`, drawable resources |
| `suggestions` | Prefix/phrase/next-word/emoji candidate pipeline and ranking | `SmartSuggestionEngine`, `KeyboardDictionary` |
| `correction` | Correction decisions, protected-token rules, explanations | `AutocorrectEngine`, `ArabicHamzaNormalizer` |
| `personalization` | Personal dictionary, local learning, shortcuts, exclusions, incognito policy | `PersonalLexiconPolicy`, `PersonalLexiconStore` |
| `clipboard` | Text/image history, folders, retention, search, import/export, insertion | `ClipboardHistoryCodec`, `ClipboardSearch`, service clipboard code |
| `translation` | Source detection, model lifecycle, translation provider, composing replacement | `LiveTranslationController` |
| `voice` | Recognition provider, session lifecycle, transcript formatting/insertion | `VoiceRecognitionController`, `VoiceTextFormatter` |
| `ai` | Explicit AI actions, provider adapters, privacy, preview/apply/undo | New; no current implementation |
| `settings` | Settings models, validation, persistence, preview state | `MainActivity`, `KeyboardPrefs` |
| `backup` | Versioned local backup, restore, import/export | New |
| `sync` | Google OAuth, Drive appDataFolder, sync state/conflicts | New |
| `privacy` | Central feature gates, sensitive editor classification, app exclusions, retention | Existing scattered checks to consolidate |
| `accessibility` | TalkBack semantics, focus, reduced motion, touch target checks | Existing partial descriptions and UI |
| `diagnostics` | Non-content telemetry/logging, feature error codes, performance timings | New; never log typed text |

## 3. Core runtime flow

```mermaid
flowchart TD
    A[Android Editor / EditorInfo] --> B[IME Adapter]
    B --> C[Editor Session Gateway]
    C --> D[Keyboard Layout + Input Controller]
    D --> E[Key Commit / Editing Actions]
    D --> F[Suggestion Pipeline]
    F --> G[Privacy Gate]
    G --> H[Local Dictionary + Personalization]
    D --> I[Toolbar / Feature Panels]
    I --> J[Clipboard Repository]
    I --> K[Translation Provider]
    I --> L[Voice Provider]
    I --> M[AI Orchestrator]
    M --> N[Explicit Consent + Secure Provider]
    K --> C
    L --> C
    M --> C
    J --> O[Local Storage]
    H --> O
    O --> P[Local Backup]
    O --> Q[Opt-in Sync Repository]
```

The IME adapter owns the active editor session. Feature modules receive a narrow session interface rather than reaching into the service or retaining stale `InputConnection` references.

## 4. Core interfaces

### Editor gateway

Provide a small interface for:
- reading bounded text around the cursor only when permitted;
- committing text;
- setting/finishing composing text;
- replacing selected text;
- moving the cursor/selection when supported;
- performing editor actions;
- checking supported content MIME types and committing image content.

The gateway must validate the current editor session before every asynchronous callback. A result created for an old editor must never write into a newly focused app.

### Privacy gate

One shared policy receives:
- current `EditorInfo` classification;
- incognito state;
- app exclusion state;
- feature-specific user settings;
- whether the action is explicit or background.

It returns separate permissions for suggestions, correction, learning, clipboard capture, translation, voice, AI, and image insertion. Secure-field classification is conservative: if the editor cannot be classified safely, do not learn or capture its content.

### Suggestion pipeline

Pipeline order:
1. classify editor and privacy eligibility;
2. normalize current token without changing committed text;
3. get fast local candidates;
4. merge personal dictionary candidates only if allowed;
5. merge dictionary candidates asynchronously;
6. rank/deduplicate and cap result count;
7. verify request ID and editor session before rendering.

The keyboard must remain usable if dictionary loading or any optional provider fails.

### Clipboard repository

Separate clipboard responsibilities from the IME view:
- current primary clip snapshot;
- event-driven clip updates;
- sensitive/incognito/app-exclusion filtering;
- text and image persistence;
- retention/expiry and size limits;
- folders, pinning, editing, search;
- insertion capability checks;
- explicit MediaStore/photo discovery permission and rescan policy.

Never use clipboard history as a hidden cloud-sync source.

### Translation provider

Define a provider contract with:
- supported language pairs;
- model state (missing/downloading/ready/failed);
- source detection;
- cancellable request IDs;
- result/error callbacks;
- explicit model download and retry.

ML Kit remains the initial local provider. The UI should not assume that source detection is robust merely because a provider supports it; test script detection and multilingual edge cases.

### Voice provider

Define a provider contract with:
- availability by locale;
- start/stop/cancel;
- partial and final transcript;
- error/status states;
- explicit offline capability reporting.

Android SpeechRecognizer is the first adapter. Report offline capability as unknown/unavailable unless the device service confirms it; do not promise offline recognition from the app alone.

### AI orchestrator

AI actions are explicit and separated from typing:
- receive selected/current bounded text;
- apply the central privacy gate;
- require consent before cloud transmission;
- route to a provider adapter;
- validate output and show preview;
- apply only after user confirmation;
- support undo where editor capabilities permit.

No private API key is embedded in the APK. No cloud AI provider is part of the initial baseline until separately costed and approved.

## 5. Persistence strategy

### Near term

- Keep current SharedPreferences behind repository interfaces to avoid a risky migration during core stabilization.
- Introduce versioned serializers and explicit migration tests before changing persisted formats.
- Keep encrypted personal lexicon storage isolated and retain Android Keystore protection.
- Store clipboard image files in app-private storage with strict size/type limits and cleanup.
- Avoid persisting current clipboard content unless the user has enabled the feature.

### Local backup

- Versioned archive format with manifest, checksums, and explicit category selection.
- Include settings, dictionary, shortcuts, layouts, and themes.
- Exclude clipboard text/images by default.
- Encrypt archives when they contain personal data; never export Android Keystore private keys.
- Validate the archive before replacing local data; support rollback on failed restore.

### Cloud sync

- Initial approved route: Google OAuth plus Drive appDataFolder.
- Sync only user-selected settings, personal dictionary, shortcuts, layouts, and themes.
- Exclude clipboard content/images by default.
- Encrypt payloads before upload where appropriate; store schema version, device identifier, modified time, and sync metadata.
- Define deterministic conflict resolution and preserve a recoverable previous state.
- Show account, last successful sync, pending changes, and error state.
- Do not create a custom MOZERA backend/account system for the first release.

## 6. UI and rendering strategy

- Keep the current programmatic Views for now; do not combine a UI framework migration with IME stability work.
- Extract reusable key, toolbar, suggestion, popup, and panel components.
- Keep layout data independent from drawing direction; physical row order must be deterministic.
- The preview consumes the same layout/theme models as the real keyboard but uses a safe preview editor adapter, not the live IME session.
- Settings state must be observable so a single setting change refreshes both preview and persisted state.
- Glass rendering must expose a graceful fallback for Android versions/OEMs without advanced shader or blur support.
- Never trade key contrast, hit target size, or typing latency for glass effects.

## 7. Test architecture

### JVM unit tests
- layout ordering and language cycling;
- key/action mapping;
- privacy gate decisions for every editor type and feature;
- protected-token correction;
- suggestion ranking and request freshness;
- clipboard retention, expiry, migration, and exclusion policy;
- translation request cancellation and stale results;
- voice transcript formatting;
- backup schema validation and sync conflict rules.

### Android integration/instrumentation tests
- IME create/start/finish/destroy lifecycle;
- editor switching while async translation/voice/suggestion work is pending;
- password, email, URL, numeric, and no-personalized-learning fields;
- composing-text replacement and selection behavior;
- clipboard listener registration/unregistration and initial snapshot;
- FileProvider grants and supported/unsupported image targets;
- permission denial, partial photo access, and revocation;
- long-press, multi-touch, release/cancel, and RTL/LTR placement.

### Device validation
- actual keyboard selection and activation;
- Gboard replacement behavior and third-party text fields;
- Arabic/English layout and typing speed;
- translation and voice on supported devices;
- OEM blur behavior, memory, latency, and lifecycle edge cases;
- TalkBack and large-screen/foldable behavior.

## 8. Incremental migration plan

1. Add a centralized privacy policy and tests; route existing checks through it without changing intended behavior.
2. Add an editor-session gateway and migrate asynchronous translation/voice/suggestion callbacks to it.
3. Extract clipboard repository and fix initial snapshot, expiry, and privacy rules.
4. Extract key interaction/layout components and add deterministic RTL/LTR tests.
5. Add instrumentation test infrastructure before expanding feature scope.
6. Improve local suggestions/correction and make dictionary build reproducible.
7. Complete translation/voice provider boundaries and offline capability reporting.
8. Add backup/restore and shortcuts.
9. Add handwriting, advanced layouts, accessibility, and physical keyboard support.
10. Add Google Drive sync after local data schemas and backup/restore are stable.
11. Add AI orchestration only after privacy and provider decisions are approved.
12. Complete visual refinement and release hardening.

## 9. Architectural decisions that must not be reversed casually

- No all-at-once rewrite of `LiquidGlassImeService`.
- No feature may bypass the central privacy gate.
- No cloud AI or clipboard upload by default.
- No custom MOZERA backend for first-release sync.
- No UI-framework migration during the initial stability phase.
- No claim of offline voice or complete language support without provider/device evidence.
- No release-readiness claim based on a green Debug APK build alone.
