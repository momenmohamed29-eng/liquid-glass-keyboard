# MOZERA engineering direction

This document records the engineering lessons extracted from the four reference projects and how they should shape MOZERA. It is an implementation guide, not a commitment to copy another project's code or UI.

## Product and architecture principles

1. **Android-native first.** MOZERA is an Android IME. Its runtime must be built around `InputMethodService`, `InputConnection`, `EditorInfo`, Android lifecycle rules, and the realities of third-party text fields.
2. **Fast local typing, deliberate AI.** Local key handling, autocorrect, dictionary lookup, and next-word suggestions must stay responsive and work without a network. Expensive language-model calls belong behind explicit user actions such as Rewrite, Proofread, Translate, or Voice cleanup—not on every keystroke.
3. **Feature boundaries.** Keep the IME lifecycle/controller separate from suggestion engines, editing actions, clipboard storage, voice recognition, translation, AI providers, preferences, and visual rendering. A feature should be replaceable without rewriting the keyboard service.
4. **Privacy by default.** Never send password/secure-field content to suggestion or AI providers. Do not collect or log typed content. Make network-backed features explicit, explain what text is sent, and provide a clear local/offline path wherever feasible.
5. **Test before expanding.** Pure logic should have JVM unit tests; IME/editor integration should have Android instrumentation or repeatable device checks. A green APK build alone does not prove that a keyboard interaction works on a real device.
6. **One coherent design system.** Keyboard, toolbar, dialogs, settings, onboarding, and launcher identity should share spacing, typography, motion, color, and icon rules. Glass styling must not reduce contrast, key hit targets, or typing speed.

## Lessons from the supplied references

### LeanType / HeliBoard
- Strongest reference for a mature Android keyboard feature architecture.
- Its useful patterns are dedicated suggestion and dictionary layers, clipboard history as a distinct subsystem, text editing as its own panel, voice and OCR behind plugin/service boundaries, and categorized settings.
- Its broad feature surface should be treated as a product roadmap, not copied wholesale.
- The repository is GPL-3.0 and is based on HeliBoard. MOZERA must not copy or derive code from it unless a deliberate licensing and distribution decision is made first. Independent implementations of general ideas are the safe default.

### smartKeyboard
- Useful compact reference for Android IME mechanics: cursor movement, selection, copy/cut/paste, repeat-delete behavior, and keyboard interaction patterns.
- MIT is permissive, but any reused substantial code must retain its copyright and license notice. Current MOZERA work is an independent implementation.

### KeyboardGPT
- The key architectural lesson is the hybrid model: local prediction for instant typing and a dedicated AI action for richer contextual output.
- A backend proxy is preferable to embedding a provider secret in an APK. AI calls need timeouts, cancellation, bounded context, safe error states, and user-visible consent.
- GitHub does not declare a license for this repository; do not copy its code unless the owner supplies clear reuse permission.

### KeyboardKit
- Useful as a product-design and API-design reference for separating actions, layouts, themes, and extension points.
- The supplied repository is Swift/iOS and its checked-in license describes closed-source commercial restrictions. Do not port or reuse its source/assets in MOZERA.

## Target MOZERA boundaries

| Area | Responsibility |
|---|---|
| IME adapter | Lifecycle, editor capabilities, input connection, keyboard visibility, safe field detection |
| Layout engine | Arabic/English layouts, symbols, language direction, key geometry and profiles |
| Suggestion engine | Local dictionaries, prefix matching, phrase completion, next-word ranking, learned vocabulary controls |
| Editing tools | Cursor movement, selection, clipboard actions, undo/redo where supported |
| Clipboard vault | Search, pin, folders, retention limits, sensitive-content filtering |
| Voice | Recognition provider, transcript review, local formatting, optional AI refinement |
| Translation | Model lifecycle, language pair selection, progress, retry and preview/insert |
| AI orchestration | Provider abstraction, prompts, privacy gates, cancellation, response validation |
| Design system | Tokens, key components, toolbar components, dialogs, settings components, motion |

These are target boundaries. The current repository is still a compact single-module prototype; extraction should happen incrementally with tests, not as a risky all-at-once rewrite.

## Delivery sequence

### Stage 1 — Reliable typing foundation
- Audit every language layout and special key.
- Add deterministic tests for Arabic and English suggestion behavior.
- Correct editor-action handling, selection replacement, repeat delete, and sensitive-field behavior.
- Measure keyboard open time and key-to-commit responsiveness.

### Stage 2 — Useful offline writing
- Expand phrase and next-word suggestions using licensed dictionaries.
- Add optional personal dictionary learning with controls to inspect, clear, or disable learning.
- Keep suggestion ranking local and deterministic before introducing model inference.

### Stage 3 — Editing and clipboard
- Build a proper editing panel with cursor controls and selection-aware actions.
- Replace the one-item clipboard dialog with searchable, pinned history, retention limits, and sensitive-data filtering.
- Keep clipboard storage local and make persistence behavior visible.

### Stage 4 — Voice and translation
- Give voice recognition a stable provider boundary, visible listening/processing/error states, and a review-before-insert flow.
- Add optional AI cleanup only after a secure provider/backend design exists.
- Make translation model download, offline availability, and failure/retry states explicit.

### Stage 5 — AI writing assistant
- Support provider adapters behind one interface.
- Use explicit actions and bounded editor context; never transmit password fields.
- Do not embed private API keys in the APK. Provide user-managed credentials only with secure storage, or use a properly secured backend.
- Validate model output and let the user review before replacing text.

### Stage 6 — Customization and visual quality
- Separate keyboard style profiles from geometry and behavior settings.
- Add previews and reset-to-default behavior.
- Improve true glass depth and motion only where supported by Android rendering APIs; do not label static gradients as live refraction.

## Build and verification rules

- Every change is committed to `dev/keyboard-foundation`; `main` remains untouched.
- Run JVM unit tests before assembling the debug APK.
- Cancel superseded branch builds so a burst of small commits does not waste CI time.
- Report build status separately from device verification. Do not describe a feature as device-tested unless it has actually been exercised on a device.
- Keep a short change log with commit SHA, tests run, build result, and known device checks still needed.
