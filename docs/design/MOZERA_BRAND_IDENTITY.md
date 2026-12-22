# MOZERA Brand Identity — Foundation

Status: **Stage 5 implementation draft; visual QA still required**

## Brand idea

MOZERA is a premium, intelligent writing surface. The identity should communicate precision, calm confidence, fluid interaction, and privacy-conscious utility. It must feel like a product brand rather than a generic keyboard utility.

## Logo concept

The primary symbol is a continuous ribbon forming an uppercase **M**. Its rounded, uninterrupted stroke references:
- the MOZERA name;
- a fluid glass surface;
- the movement between keys while typing.

Three small lights above the mark hint at keys and intelligent suggestions. A single muted-wine cursor point is the signature accent. The symbol is designed to remain legible without the wordmark at launcher-icon sizes.

## Core palette

| Token | Hex | Role |
|---|---|---|
| Ink | #19151D | Main dark foundation |
| Deep ink | #100E14 | Deep surfaces |
| Plum | #342536 | Secondary dark surface |
| Wine | #552A3D | Brand atmosphere |
| Deep wine | #3D2434 | System bars / dark framing |
| MOZERA accent | #C65369 | Restrained interaction accent |
| Soft accent | #D87585 | Highlight states |
| Glass edge | #AEB7C2 | Glass boundaries |
| Glass highlight | #F1EEF3 | Primary logo / key highlights |
| Primary text | #F4F0F5 | High-contrast text |
| Secondary text | #C3BBC7 | Supporting text |

## Usage rules

- Use ink/plum/wine as the base; use the red-wine accent sparingly for focus, selection, and cursor states.
- Keep glass surfaces translucent. Do not turn the palette into opaque silver or flat black keycaps.
- No blue/cyan accent, rainbow gradients, heavy neon glow, bevelled 3D logo, or generic keyboard glyph.
- Keep the mark monochrome on small surfaces; preserve the wine cursor accent only where it remains visible.
- Maintain strong contrast for text and keyboard labels. Decorative glass effects must never reduce key readability.
- The main app may use a deep wine-to-plum gradient, but panels and controls should remain restrained and layered.

## Launcher icon

- Primary launcher icon: adaptive icon with a solid deep-ink background and the isolated M ribbon foreground.
- Dark variant: near-black background, quiet silver mark, muted wine accent.
- Accent variant: deep-wine background, brighter warm accent; avoid electric neon.
- Keep generous clear space around the M. Do not add a wordmark inside the launcher icon.
- Do not use the foreground vector as a standalone launcher icon; use the adaptive icon resource.

## Typography and voice

- Prefer a modern, neutral sans-serif already supported by Android system typography.
- Use medium/semibold weights for short labels; avoid decorative display fonts in settings.
- Product voice: concise, capable, calm. Avoid exaggerated claims such as “perfect AI” or “100% accurate”.

## Scope and QA

This foundation updates the launcher mark, core color tokens, app system-bar colors, main background gradient, settings hero header, and the keyboard's primary wine/accent surfaces so the app and IME share the same brand language. It does not yet claim that every hard-coded color in the keyboard engine has been migrated to tokens. That migration must be audited separately and must preserve the user's Liquid Glass material requirements.

Before closing Stage 5:
1. Run Android resource compilation and the full CI workflow.
2. Inspect launcher rendering at multiple icon densities and adaptive masks.
3. Inspect the mark at small sizes and against light/dark launcher backgrounds.
4. Verify dark/accent icon switching if the existing settings expose it.
5. Audit app screens and keyboard surfaces for off-brand blue, excessive opacity, and inconsistent red tones.
