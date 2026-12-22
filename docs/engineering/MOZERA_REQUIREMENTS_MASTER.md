# MOZERA Master Requirements — Normalized Baseline

Status: Stage 2 draft baseline recorded for traceability.
Branch: `dev/keyboard-foundation`
Policy: cumulative requirements. New requirements add to this document; they do not silently cancel earlier requirements. A requirement is not complete merely because a UI control or placeholder exists.

## 1. Product foundation and architecture

- MOZERA is an independent Android Input Method Editor (IME), not an overlay that imitates a keyboard.
- Keep normal typing, key commits, basic editing, and local suggestions responsive and usable offline.
- Build around Android `InputMethodService`, `InputConnection`, `EditorInfo`, and lifecycle constraints.
- Separate IME lifecycle, layout/rendering, suggestions, dictionary, autocorrect, personal lexicon, editing, clipboard, translation, voice, AI, preferences, and backup/sync into replaceable boundaries.
- Prefer incremental refactoring with tests. Do not rewrite the whole service or discard existing history without a justified migration plan.
- Keep source code, bundled language data, model licenses, and third-party assets under separately documented license obligations.

## 2. Languages and keyboard layouts

- Arabic and English are launch-critical and must both be fully usable.
- Support additional languages through an extensible language-profile system.
- Arabic rows must follow the agreed physical ordering and must not be mirrored a second time by RTL rendering.
- English default layout is QWERTY; language-specific layouts such as AZERTY/QWERTZ must use their correct physical order.
- Arabic number row order: `0 9 8 7 6 5 4 3 2 1`; English number row order: `1 2 3 4 5 6 7 8 9 0`.
- Support Arabic-Indic and Western digit preferences where relevant.
- Include symbols, punctuation, emoji, and a predictable second symbols page.
- Bottom row includes symbols, emoji/comma, language, space, punctuation, and Enter; sizing and placement must remain usable.
- Backspace stays on the agreed physical side in Arabic and English.
- Enter is visually distinct, sufficiently wide, separated from adjacent keys, and respects the target editor action (send/search/next/go/enter).
- Handle password, email, URL, numeric, phone, and other editor input types correctly.
- Language switching must support an enabled-language sequence, a language picker, and configurable key behavior. Immediate next-enabled-language switching is the default.
- Spacebar swipe can switch language and should show a subtle directional indication.
- Automatic multilingual typing should be added where reliable language identification supports it; it must not force manual switching when the user is clearly typing another enabled language.
- Support future languages without hard-coding all behavior to Arabic/English.

## 3. Touch, gestures, and editing

- Key touch response must be accurate, low-latency, and stable across screen sizes and densities.
- Long-press alternatives must track the finger while pressed; selection commits on release and cancels cleanly when appropriate.
- Popup alternatives must remain anchored, readable, and inside available screen bounds.
- Support glide/swipe typing where technically feasible and measurable.
- Support cursor movement, selection, deletion gestures, and a dedicated cursor/arrow control pad.
- Backspace supports repeat deletion while held, with correct cancellation and no stuck repeat state.
- Configurable long-press duration.
- Toolbar/key long-press alternate actions should expose useful editing actions, including clipboard/paste, copy/cut, select word/select all, cursor movement by word/page, and undo/redo where the editor supports them.
- Respect editor selection and composing regions; avoid duplicate text insertion when partial voice or translation results are replaced.

## 4. Suggestions, prediction, correction, and personal dictionary

- Provide local word suggestions and next-word/phrase prediction for supported languages.
- Suggestions must rank useful completions and preserve the ability to continue typing when a dictionary or model is unavailable.
- Provide inline completions and contextual emoji suggestions.
- Autocorrect must be conservative and user-configurable; do not rewrite URLs, email addresses, names, numbers, or other protected tokens.
- Support Arabic-specific normalization options without destructive changes to user intent.
- Personal dictionary supports add, inspect, edit where appropriate, remove, clear, enable/disable, and local learning controls.
- Explanations for correction decisions should be available where a correction is applied.
- Personal learning stays on-device by default and never processes password/secure fields.
- Email/phone learning requires a separate explicit opt-in.
- Incognito mode must prevent learning, recent-emoji updates, and clipboard capture as applicable.
- Users can exclude selected apps from learning and clipboard capture.
- Provide text shortcuts/replacement rules and import/export.

## 5. Toolbar and quick tools

- Keep a coherent toolbar with suggestions centered and tools at the opposite corners.
- Microphone placement: upper-left in Arabic, upper-right in English.
- Quick tools/settings placement: opposite corner, mirrored automatically for RTL/LTR.
- Provide working copy, cut, paste, clipboard, translation, voice, emoji, settings, text editing, saved snippets, and AI entry points as available.
- Provide a visible Edit action to add, remove, and reorder quick tools; changes persist.
- Toolbar actions must execute their named behavior; no inert decorative buttons.
- Support alternate actions on long press where specified.
- Maintain consistent icon style, accessible descriptions, and usable touch targets.

## 6. Clipboard Vault and smart notifications

- Store copied text locally with history, pin/favorites, folders/categories, search, editing, deletion, and insertion.
- Provide clipboard auto-expiry and user-configurable retention behavior.
- Add a unified local search across emoji, kaomoji, snippets, and clipboard entries.
- Save images selected by the user and allow attaching/sharing them from the keyboard where the target app supports content MIME types.
- Support pinned/favorite images and cleanup of unpinned content under storage limits.
- Smart notifications surface the latest relevant copied text, link, image, or screenshot in the keyboard suggestion strip.
- Tapping text/link inserts at the cursor; image insertion is offered only when the target editor supports it.
- Ordinary word suggestions return after the notification is handled, dismissed, or expires.
- Inspect the current clipboard when the keyboard opens, not only when clipboard contents change while it is already visible.
- Optional Gallery/MediaStore screenshot discovery requires a separate explicit user setting and Android-appropriate photo permissions.
- Use Android selected-photo access where available; do not claim it can guarantee automatic discovery of all future screenshots when the user grants only partial access.
- Never scan or copy the entire photo library by default. Allow disabling and revoking this feature.
- Do not capture clipboard data in sensitive fields or incognito/excluded apps.

## 7. Live translation

- Provide a compact translator panel above the toolbar while keeping toolbar and suggestions visible.
- Support source auto-detection, source/target selection, and language swap.
- Launch support includes Arabic, English, and French; expand only to languages supported by available models.
- Translate live while the user types, beginning with the first meaningful input.
- Replace the composing text in the target editor with the translated text; no extra Insert button is required.
- Preserve punctuation, line breaks, and basic formatting where possible.
- Prefer local/offline translation after the user downloads the relevant model.
- Show model-download, progress, error, and retry states clearly.
- Avoid endless retry loops and stale results overwriting newer text.
- Basic typing remains usable when translation is disabled or unavailable.

## 8. Voice Rambler / dictation

- Provide an in-keyboard microphone with explicit permission handling.
- Start and stop by tapping; cancel must discard the active composing transcript.
- Show partial transcript feedback and insert the final transcript at the current cursor.
- Support Arabic and English at launch; French can follow after quality validation.
- Provide local punctuation/formatting commands when the selected recognition engine supports them.
- Offer transcript formatting and correction without changing intended meaning.
- Do not promise offline recognition unless the active provider and language pack demonstrably support it.
- Voice is independent from AI Copilot; AI cleanup is optional and requires explicit user action.

## 9. AI Copilot

- Provide spelling/grammar review, improve/rewrite, tone changes, summarize, smart compose/continuation, and custom instructions.
- Operate on selected or current text with a clear preview before replacement.
- Provide insert/apply and undo paths.
- AI must be an explicit user action, never a hidden request on every keystroke.
- Keep normal typing and local suggestions working if AI is unavailable.
- Prefer on-device models where practical. Cloud providers require explicit consent, clear disclosure of the text sent, privacy protections, and a provider-independent adapter.
- Never embed private provider API keys in the APK.
- Do not transmit password or secure-field content.
- Do not add paid APIs/services to the launch scope without a separate product and cost decision.

## 10. Liquid Glass design system and brand

- Public brand is MOZERA; avoid reverting to a generic “Liquid Glass Keyboard” product identity.
- Maintain one coherent identity from launcher icon to settings, keyboard, toolbar, popups, and previews.
- Logo: original, simple, professional, flat/vector, linked to MOZERA and keyboard identity; not generic, not 3D, not over-decorated.
- Visual palette: charcoal/glass/silver/white with restrained red accent; avoid blue. App background may use a wine/purple gradient.
- Keys themselves must read as liquid-glass objects, not plain text placed over a transparent panel.
- Key tint blends with the surrounding background rather than appearing as opaque independent solid color.
- Preserve readable text through glass edges, reflections, depth, and contrast.
- Press response should feel gel-like and tactile; adjacent keys should visually flow/merge during drag, not merely change opacity or scale.
- Use haptics where enabled and supported.
- Extend the same material language to toolbar, suggestions, clipboard, translation, icons, and popups.
- Use Android-native blur/refraction only where supported. Do not promise live sampling of arbitrary underlying app pixels or compositor effects unavailable to an IME.
- Performance and legibility take priority over decorative effects.

## 11. Settings and live preview

- Organize settings into languages/layouts, suggestions, correction, key geometry, sound/haptics, appearance, clipboard, translation, AI/providers/models, privacy/personalization, microphone/dictation, gestures, language-key behavior, and advanced modes.
- Controls must persist, validate input, and affect the real keyboard.
- Provide layout/style profiles inspired by familiar conventions without copying protected assets or identity.
- Provide a fixed floating preview control at the bottom edge of every settings page, mirrored by RTL/LTR direction.
- Preview should reflect settings immediately without leaving the current settings page.
- Preview must be realistic enough to test typing and key behavior; it must not be mistaken for the actual active IME.
- Theme editor should support undo/redo.

## 12. Backup, restore, and cloud sync

- Provide local backup/restore and import/export for settings, personal dictionary, shortcuts, layouts, and themes.
- Cloud sync across multiple devices is an approved core feature.
- Initial preferred architecture: Google OAuth sign-in and the app-specific Google Drive `appDataFolder`; do not imply an email address alone authenticates the user.
- Do not build a custom MOZERA account/backend/storage service for the first release.
- Let users explicitly choose which categories sync.
- Encrypt sensitive sync payloads appropriately.
- Support manual and automatic sync, restore on a new device, conflict handling, and visible last-sync status.
- Clipboard text and images are not uploaded automatically by default.
- Local backup remains available independently of cloud sync.

## 13. Privacy, permissions, and security

- Request only permissions needed for a feature, at the time the user enables it.
- Explain microphone and photo/media access before requesting permission.
- Use selected-photo access where the Android version supports it.
- Secure local personal data and avoid logging typed text.
- Password/secure fields disable suggestions, learning, clipboard capture, translation, and voice actions as appropriate.
- Incognito and app exclusions must be enforced centrally across all relevant data paths, not only in the UI.
- Provide controls to disable/reset learning and clear local clipboard/dictionary data.
- Keep API keys out of the APK; use a secure backend or user-managed credentials only if a future approved feature requires cloud APIs.
- Ensure FileProvider access is narrow and temporary grants are used for shared content.

## 14. Accessibility, compatibility, and advanced layouts

- Support one-handed, draggable floating, and split keyboard modes.
- Adapt to tablets, foldables, and large screens.
- Support physical keyboards and relevant keyboard shortcuts.
- Ensure TalkBack semantics, meaningful content descriptions, focus navigation, and accessible touch targets.
- Respect reduced-motion and haptic preferences.
- Support Android versions covered by minSdk and verify OEM-specific behavior.
- Add word/character count and local kaomoji library as useful launch features.
- Provide a numpad/12-key layout where it materially benefits supported input contexts.

## 15. Quality, performance, and release

- Unit-test pure logic and policy decisions.
- Add Android instrumentation or repeatable integration tests for IME lifecycle, InputConnection, editor types, permissions, clipboard, and touch behavior.
- Run tests, Android Lint, build, APK signature checks, and CI after relevant code changes.
- Test Arabic/English correctness, typing latency, startup time, memory, battery, and crashes.
- Keep core typing offline and responsive.
- Verify privacy behavior in real apps and sensitive fields.
- Distinguish code presence, unit-test coverage, build/CI success, emulator/runtime checks, and physical-device verification.
- Do not mark any requirement complete until implementation and its relevant verification have passed.
- Keep a traceable requirement ID, implementation location, test evidence, status, and known limitations for every requirement.

## 16. Approved competitor-derived additions

The following are approved for the baseline where they are not already covered above:
- Automatic multilingual typing when reliable.
- Handwriting input using ML Kit Digital Ink, with Arabic recognition quality explicitly tested.
- Text shortcuts/replacement and import/export.
- Inline prediction/completion and correction explanations.
- Toolbar long-press alternate actions and cursor/arrow pad.
- Configurable long-press duration.
- Incognito and per-app learning/clipboard exclusions.
- Clipboard auto-expiry and unified local search.
- Local kaomoji library.
- Word/character counter.
- Additional 12-key/numpad layouts where justified.
- Physical keyboard support and shortcuts.
- TalkBack/accessibility compatibility.
- Local voice punctuation/format commands when supported.
- Theme editor undo/redo.
- Contextual emoji suggestions.
- Local backup/restore and import/export.
- Optional multi-device cloud sync using the approved Google Drive appDataFolder-first approach.

## 17. Deferred / not approved for launch by default

These ideas remain recorded for future review and must not be pulled into launch scope without a separate decision:
- Paid/cloud AI APIs and hosted language-model services.
- GIF search through external providers.
- Cloud sticker generation.
- Hosted theme marketplace/community.
- Dedicated MOZERA accounts and custom sync backend.
- Arabic OCR unless a suitable free, licensed, stable implementation is validated.
- Very large optional offline speech models.
- Unicode fancy fonts as a core feature.
- Video backgrounds.
- Contacts access for name suggestions.
- SMS read permission for OTP extraction.
- Full browser embedded inside the keyboard.
- Copying competitor artwork, branding, or protected assets.
- Any feature whose cost, licensing, privacy, or maintenance burden outweighs launch value.

## 18. Change-control rules

- This is the normalized cumulative baseline, not permission to skip technical review.
- If a new requirement conflicts with an earlier one, record the conflict and ask for a decision; do not silently delete either requirement.
- Feature counts must be calculated from enumerated, deduplicated requirement IDs. Do not report an estimated count as an audited exact total.
- Stage and legacy repair counters advance only when implementation and verification criteria are met.
