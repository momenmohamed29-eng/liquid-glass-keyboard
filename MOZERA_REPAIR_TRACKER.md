# MOZERA Repair Tracker

Branch: dev/keyboard-foundation
Policy: cumulative requirements; an item is closed only after implementation and verification. CI success alone does not prove device behavior.

## Open repair groups

1. [ ] Arabic/English layout correctness — row order, key placement, language mirroring, Backspace spacing and Enter target.
2. [ ] Long-press alternatives — readability, finger tracking, release/cancel behavior and popup positioning on device.
3. [ ] Floating keyboard mode — actual draggable floating IME, not the settings preview.
4. [ ] Split and one-handed modes — functional layouts and mode switching.
5. [ ] Live settings preview — complete keyboard/toolbar preview, all settings reflected immediately, correct RTL/LTR anchoring.
6. [ ] Toolbar — icon legibility, touch targets, RTL placement, suggestions and functional actions.
7. [ ] Quick tools customization — add/remove/reorder persistence and reliable navigation.
8. [ ] Clipboard Vault — history, pinned items, folders, search, editing, deletion, persistence and image attachment. Search UI/filtering and saved-snippet editing have been added; folders remain open, and both changes still need CI/device verification.
9. [ ] Translation composer — live partial translation, source detection, language picker stability, composing-text replacement, send behavior and failure/retry handling.
10. [ ] Voice Rambler — permission flow, live partial results, stop/cancel, cursor insertion and Arabic/English accuracy.
11. [ ] Typing suggestions — Arabic/English prediction quality, candidate ranking, emoji suggestions and sensitive-field behavior.
12. [ ] Autocorrect and personal dictionary — correction safety, learning policy, encrypted persistence, management and reset.
13. [ ] Liquid Glass rendering — actual key material, press response, edge/refraction effects, contrast and performance.
14. [ ] Settings completeness — every visible control works, persists and has a live preview.
15. [ ] Stability and compatibility — lifecycle leaks, crashes, editor types, accessibility, performance and regression coverage.

## Verification rules

- Unit tests and Android build must pass after code changes.
- Runtime behavior must be tested separately from CI.
- Physical-device-only behavior must remain marked unverified until tested on a device.
- Do not close an item based only on a commit message or successful build.
