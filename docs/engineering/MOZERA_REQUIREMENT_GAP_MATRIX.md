# MOZERA Requirement-to-Code Gap Matrix — Stage 3

Baseline branch: `dev/keyboard-foundation`
Baseline code HEAD before this matrix: `86ec6d06a209aff99d8a4c3a01136d63cd4b0408`
Requirements source: `docs/engineering/MOZERA_REQUIREMENTS_MASTER.md`
Audit source: `docs/engineering/PROJECT_AUDIT_STAGE_1.md`

## Status definitions

- **PRESENT / VERIFY** — relevant implementation exists; behavior is not considered complete until its specified runtime/device checks pass.
- **PARTIAL** — some of the requirement exists, but an approved behavior, coverage, privacy control, or quality condition is missing.
- **MISSING** — no implementation was found in the audited source tree/dependencies.
- **RISK / REVIEW** — implementation exists but has a material architectural, privacy, reliability, or reproducibility concern.

No item below is marked fully complete solely from code presence or CI success.

## A. Keyboard foundation and layouts

| ID | Requirement group | Current evidence | Status |
|---|---|---|---|
| KBD-01 | Android IME foundation and editor integration | `LiquidGlassImeService`, manifest IME declaration, `InputConnection` usage | PRESENT / VERIFY |
| KBD-02 | Arabic agreed physical layout | `KeyboardLanguages.arabicRows`, RTL/LTR rendering; existing layout tests | PRESENT / VERIFY |
| KBD-03 | English QWERTY and regional layouts | QWERTY, AZERTY, QWERTZ and other language profiles | PRESENT / VERIFY |
| KBD-04 | Additional language profiles | Regional Arabic, European, Cyrillic, Persian, Urdu, Hindi, Bengali layouts | PARTIAL — quality and completeness vary; not all have dedicated dictionaries |
| KBD-05 | Number row and Arabic digit preference | Number row and digit settings in IME/settings | PRESENT / VERIFY |
| KBD-06 | Symbols, emoji, Enter/editor actions | Symbols pages, emoji panel, editor action mapping | PRESENT / VERIFY |
| KBD-07 | Sensitive editor type handling | Password and no-personalized-learning checks | PARTIAL — audit all email/URL/phone/numeric variants and every feature entry point |
| KBD-08 | Automatic multilingual typing | Manual language state and picker only | MISSING |
| KBD-09 | Enabled-language cycling | Current switch helper toggles Arabic/English; picker lists more locales | PARTIAL — not a general next-enabled-language cycle |

## B. Touch, gestures, and editing

| ID | Requirement group | Current evidence | Status |
|---|---|---|---|
| INT-01 | Long-press alternate characters | Popup selection/tracking logic exists in IME service | PRESENT / VERIFY on device |
| INT-02 | Release/cancel and popup layout race handling | Deferred popup layout and release handling exists | PRESENT / VERIFY on device |
| INT-03 | Repeat backspace | Touch-up/cancel clears repeat runnable | PRESENT / VERIFY |
| INT-04 | Spacebar swipe language switching | Pointer tracking and distance threshold exist | PRESENT / VERIFY |
| INT-05 | Glide typing | No glide decoder/gesture engine found | MISSING |
| INT-06 | Cursor pad and arrow controls | No dedicated cursor-control panel found | MISSING |
| INT-07 | Full cursor/selection/deletion gesture set | No complete gesture subsystem found | MISSING |
| INT-08 | Configurable long-press duration | No preference/control found | MISSING |
| INT-09 | Long-press toolbar alternate actions and undo/redo | Some toolbar actions exist; no complete alternate-action map or undo/redo layer found | PARTIAL |

## C. Suggestions, correction, and personal data

| ID | Requirement group | Current evidence | Status |
|---|---|---|---|
| TXT-01 | Local word/phrase suggestions | `SmartSuggestionEngine` and `KeyboardDictionary` | PRESENT / VERIFY quality |
| TXT-02 | Frequency dictionary completions | Build-time downloaded Arabic/English word lists and async prefix index | RISK / REVIEW — clean build depends on external network |
| TXT-03 | Next-word/contextual prediction | Phrase maps and prefix suggestions exist | PARTIAL — not a broad language model or mature context ranker |
| TXT-04 | Contextual emoji suggestions | Arabic/English keyword maps exist | PRESENT / VERIFY quality |
| TXT-05 | Conservative autocorrect | `AutocorrectEngine` and editor integration | PARTIAL — protected tokens and correction explanations need full validation |
| TXT-06 | Personal dictionary management | Add/list/remove/clear and encrypted local store | PRESENT / VERIFY |
| TXT-07 | Personal-data opt-in | Separate email/phone learning toggle | PRESENT / VERIFY all capture paths |
| TXT-08 | Correction explanations | No explanation UI or decision trace found | MISSING |
| TXT-09 | Text shortcuts/replacement/import-export | No shortcut model or manager found | MISSING |
| TXT-10 | Incognito and app exclusions | No mode or per-app exclusion policy found | MISSING |

## D. Toolbar and clipboard

| ID | Requirement group | Current evidence | Status |
|---|---|---|---|
| BAR-01 | Direction-aware microphone/tools placement | Top bar direction changes with active language | PRESENT / VERIFY physical placement |
| BAR-02 | Quick tool customization | Add/remove/reorder and visible count preferences exist | PRESENT / VERIFY persistence/navigation |
| BAR-03 | Core text editing actions | Copy/cut/paste and text edit actions exist | PRESENT / VERIFY across editors |
| CLP-01 | Text clipboard history | Local history codec and history panel | PRESENT / VERIFY |
| CLP-02 | Pinned snippets, folders, edit/delete | Saved snippet/folder policy and UI exist | PRESENT / VERIFY |
| CLP-03 | Image import and insertion | Document picker, app-private storage, FileProvider, MIME support check | PARTIAL — target-app compatibility needs device testing |
| CLP-04 | Initial clipboard snapshot on keyboard open | Listener is registered in `onStartInputView`; inspected path does not immediately capture the existing clip | MISSING / DEFECT |
| CLP-05 | Clipboard auto-expiry | No expiry policy or retention setting found | MISSING |
| CLP-06 | Gallery screenshot/MediaStore discovery | Only explicit document picker and clipboard URI import found; no MediaStore discovery or photo permission flow | MISSING |
| CLP-07 | Smart notification strip for text/link/image/screenshot | Suggestions strip exists, but no notification priority/consume/dismiss lifecycle found | MISSING |
| CLP-08 | Unified search across emoji, kaomoji, snippets, clipboard | Clipboard search exists; no unified search or kaomoji catalog found | PARTIAL |

## E. Translation and voice

| ID | Requirement group | Current evidence | Status |
|---|---|---|---|
| LNG-01 | In-keyboard translation panel | Translation composer and toolbar entry exist | PRESENT / VERIFY |
| LNG-02 | Model download/status/retry | ML Kit model lifecycle and retry UI exist | PRESENT / VERIFY offline behavior |
| LNG-03 | Source auto-detection | Current IME resolves source mainly by script/current locale before controller call | PARTIAL — not full robust multilingual identification |
| LNG-04 | Live composing-text replacement | Uses `setComposingText` and `finishComposingText` | PRESENT / VERIFY across editors |
| LNG-05 | Arabic/English/French quality | Model language support is checked; no language-specific quality suite found | PARTIAL |
| VOI-01 | In-keyboard voice permission/start/stop | MainActivity permission flow and inline recognizer controls | PRESENT / VERIFY |
| VOI-02 | Partial/final transcript and cursor insertion | SpeechRecognizer partial callbacks and composing/final commit path | PRESENT / VERIFY |
| VOI-03 | Arabic/English recognition quality | Locale tag passed to Android SpeechRecognizer | PARTIAL — device provider and language packs determine quality |
| VOI-04 | Guaranteed offline voice | No bundled/local speech engine found | MISSING |
| VOI-05 | Local transcript punctuation formatting | Conservative formatter exists | PARTIAL — no spoken command grammar found |

## F. AI, design, settings, sync, and advanced modes

| ID | Requirement group | Current evidence | Status |
|---|---|---|---|
| AI-01 | AI Copilot and provider abstraction | No AI module, provider interface, or AI dependencies found | MISSING |
| VIS-01 | Shared glass materials and press states | `GlassMaterial`, state drawables, API-33 shader path, IME blur | PRESENT / VERIFY |
| VIS-02 | Flowing adjacent liquid keys and complete visual identity | Some glass effects exist; no evidence of full adjacent-key merge behavior | PARTIAL |
| SET-01 | Core keyboard settings | Many settings and SharedPreferences exist | PRESENT / VERIFY each control |
| SET-02 | Realistic complete live preview | Mock keyboard preview exists but omits several behaviors and reflects only selected settings | PARTIAL |
| SET-03 | Floating preview on every settings page | One settings activity with one floating preview control | PARTIAL |
| SYN-01 | Local backup/restore and import/export | No backup/export/import module found | MISSING |
| SYN-02 | Google OAuth + Drive appDataFolder sync | No Google sign-in or Drive dependency/integration found | MISSING |
| ADV-01 | Floating, split, one-handed modes | No mode implementation or settings found | MISSING |
| ADV-02 | Handwriting / ML Kit Digital Ink | No Digital Ink dependency or handwriting UI found | MISSING |
| ADV-03 | Physical keyboard shortcuts | No dedicated handler or shortcut map found | MISSING |
| ADV-04 | Kaomoji, word/character count, 12-key/numpad | No corresponding modules/UI found | MISSING |
| ACC-01 | TalkBack and accessibility validation | Some content descriptions exist; no dedicated accessibility suite or audit found | PARTIAL |
| QA-01 | JVM unit tests | 11 test files cover pure logic/policies | PRESENT |
| QA-02 | Android instrumentation tests | No `src/androidTest` suite found | MISSING |
| QA-03 | IME device/OEM compatibility | No physical-device evidence in repository audit | NOT VERIFIED |
| QA-04 | Repeatable offline clean build | Dictionary downloads are mandatory at `preBuild` | RISK / REVIEW |

## G. Priority order derived from the gap matrix

### P0 — Stabilize before adding major features
1. Audit and test all sensitive-field gates across suggestions, autocorrect, learning, clipboard, translation, and voice.
2. Fix initial clipboard snapshot and establish a centralized clipboard/privacy policy.
3. Make dictionary assets reproducible without mandatory network access during every clean build.
4. Add IME lifecycle and InputConnection integration coverage.
5. Validate Arabic/English layout, Enter, Backspace, long-press, and spacebar gestures.

### P1 — Complete the core keyboard
1. Finish cursor/selection controls, configurable long-press, glide typing feasibility, and toolbar alternate actions.
2. Improve suggestion/correction quality and protected-token handling.
3. Complete clipboard retention, unified search, smart notifications, and selected-photo screenshot discovery.
4. Complete translation/voice failure handling and verify supported languages.
5. Finish design-system and live-preview requirements.

### P2 — Approved major product features
1. Local backup/restore and shortcuts.
2. Handwriting input after Arabic quality tests.
3. Incognito and per-app exclusions.
4. Floating/split/one-handed modes, physical keyboard, accessibility.
5. Google sign-in and Drive appDataFolder sync.
6. AI Copilot only after privacy/provider architecture is approved.

## H. Verification and closure rules

- The matrix describes the audited source tree, not a claim that every behavior has been exercised.
- Any **PRESENT / VERIFY** item remains open until the relevant tests and runtime checks pass.
- **MISSING** items are not to be implemented opportunistically; use the priority order and the approved requirements baseline.
- No legacy repair group is closed by this matrix.
- Current legacy repair closure count remains 0/15.
