# Play Store Screenshot & Marketing Design — Adjustable Prompt Playbook

This guide teaches **how to prompt an AI agent (or designer)** to produce cohesive, studio-grade Google Play Store / App Store screenshots — like VentNote's unified organic-curve gallery — instead of plain, generic, or inconsistent slides.

---

## 1. Why Most Design Prompts Fail (and How to Fix Them)

| Common Mistake | What Goes Wrong | How to Prompt Instead |
| :--- | :--- | :--- |
| **"Make cool Play Store screenshots"** | Generic neon gradients, mismatched colors per slide, cliché stock icons ("AI slop"). | Lock **1 brand color + 1 neutral studio canvas** with exact hex codes and explicit *"Do NOT"* guardrails. |
| **Asking for all 8 screens in one shot** | If the vibe misses the mark, you waste time fixing 8 files at once. | Always prompt **"Start with Screen 1 only, give me 3–4 visual vibe options, then roll out the full set once approved."** |
| **Using raw device captures as-is** | Cluttered carrier icons, notification badges, side handles, and 3-button nav bars make mockups look amateur. | Explicitly ask for a **clean studio status bar (`9:41`, Wi-Fi, full battery)** and a **modern gesture pill** (or tablet/desktop chrome). |
| **Repeating the exact same layout 8 times** | Flat, monotonous thumbnail strip that users scroll right past. | Keep **colors 100% consistent**, but ask for **alternating layout geometry** (top wave, bottom dome, mirrored tilt, dual-device, pop-out UI callouts). |
| **Writing 3-line subtitle paragraphs** | Nobody reads paragraphs inside tiny Play Store thumbnails. | Cap headlines to **3–5 bold words** + **1 concise eyebrow pill** + **1 floating pop-out UI card** that shows the feature visually. |

---

## 2. The 6-Part Design Prompt Formula

Whenever you prompt for app store visuals (for VentNote or any future app), include these 6 blocks:

1. **Role & Aesthetic North Star:** Name the role (Senior ASO / Brand Designer) and point to 1–3 concrete visual references (`@[assets/inspo]`).
2. **Locked Brand System (Non-Negotiable):** Give exact hex codes for Primary Brand Color, Deep Accent, Soft Tint, and Studio Neutral so every slide looks like one unmistakable brand.
3. **Layout Rhythm Matrix:** Define how layouts alternate across slides while colors stay locked.
4. **Device & Screen Hygiene:** Specify raw screenshot source paths, frame style (matte obsidian / silver-white Pixel / tablet / desktop window), and clean status bar rules.
5. **Anti-Slop Guardrails:** Explicitly forbid neon glow, cluttered text paragraphs, duplicate UI elements, or unaligned pop-outs.
6. **Staged Workflow + Visual Self-Audit:** Ask for **Screen 1 options first → iterate → render full set → visually inspect every generated image** for overlaps, clipping, or unreadable contrast.

---

## 3. Adjustable Master Prompt Template (Copy & Customize)

Replace the bracketed `[PLACEHOLDERS]` for any app, release version, or form factor:

```markdown
Act as a Senior Mobile Brand Designer & ASO Specialist. Design a cohesive set of Google Play Store screenshots for **[APP_NAME]** ([APP_ONE_LINER]).

### 1. Reference & Aesthetic Direction
- **Visual Inspiration:** Study the layouts and energy in `@[PATH/TO/INSPO_FOLDER]` (organic sweeping color-blocking curves, angled device mockups, crisp floating pop-out UI callout cards, subtle floating accent dots).
- **Source App Screenshots:** Use real captures from `@[PATH/TO/RAW_SCREENSHOTS]`.

### 2. Locked Brand System (MUST stay consistent across ALL slides)
- **Canvas Neutral:** `[#F7F8FC]` (crisp studio white)
- **Primary Brand Color:** `[#624AAE]` (main organic wave & bottom dome)
- **Deep Brand Accent:** `[#523A9E]` (layered tonal shadow curve & eyebrow pills)
- **Soft Brand Tint:** `[#E8E2FA]` (secondary subtle corner accents)
- **Typography:** Clean geometric sans-serif (Helvetica Neue / SF Pro / Inter). Bold 2-line headlines (3–5 words max), short optional subline, crisp pill eyebrows.
- **Strict Consistency Rule:** Do NOT switch the main background color between slides. Every slide must share the exact same brand color + white canvas so the store strip reads as one unified brand.

### 3. Alternating Layout Rhythm (Prevent Monotony)
Keep colors locked, but alternate geometry across slides:
- **Layout A (Top Wave + Angled Device):** Sweeping brand wave top-left, bold white headline, `+10°` tilted silver-white frame bottom-right, upright floating pop-out UI card on left.
- **Layout B (Top-Bleed Device + Bottom Dome):** Large straight device emerging from top edge, floating UI callout breaking over the bezel, bold curved brand dome anchoring white headline at bottom.
- **Layout C (Mirrored Wave + Left-Tilted Device):** Top-right sweeping brand wave, `-10°` tilted device bottom-left, floating UI card on right.
- **Layout D (Dual Overlapping Diagonal Devices):** Clean light canvas with brand corner arcs and two `-17°` overlapping devices (e.g., Light + Dark mode).

### 4. Device Hygiene & Anti-Slop Guardrails
- Clean every raw screenshot: replace cluttered carrier/notification icons with a crisp `9:41` status bar (signal, Wi-Fi, full battery), remove side-panel handles, and replace 3-button nav bars with a sleek gesture pill.
- Every pop-out card must depict an authentic UI element from the app (e.g., a pinned card, toolbar, tag filter, or backup badge) with realistic multi-layer soft shadows — NO fake UI, NO generic stock photos, NO neon sci-fi glows, NO text paragraphs longer than 2 short lines.
- Ensure zero overlap between decorative dots, pop-out cards, and headlines.

### 5. Target Form Factors & Slide Plan
- **Form Factor:** `[Phone: 1080x1920 (9:16) | 7-inch Tablet: 1080x1920 (9:16) | 10-inch Tablet: 1920x1080 (16:9) | Desktop: 1920x1080 (16:9) — strict 16:9 / 9:16 RGB JPEG or 24-bit RGB PNG]`
- **Slides to produce:**
  1. `[Screen 1 — Hero Value Prop + Raw Screenshot]` (Layout A)
  2. `[Screen 2 — Key Feature 2 + Raw Screenshot]` (Layout B)
  3. `[Screen 3 — Key Feature 3 + Raw Screenshot]` (Layout C)
  4. `[Screen 4 — Key Feature 4 + Raw Screenshot]` (Layout D)
  *(Add up to 8 slides as needed)*

### 6. Execution Workflow (Mandatory)
1. **First, design Screen 1 ONLY** and present **3–4 distinct visual vibe variations** side-by-side so we can pick the exact look before rolling out the full set.
2. Once I approve Screen 1, render all remaining slides into `[OUTPUT_DIR]`.
3. **Self-audit visually:** Generate a contact sheet of all rendered slides, inspect every image yourself for text clipping, dot overlaps, unreadable pill contrast, or duplicate elements, fix any flaws, and show me the final gallery.
```

---

## 4. Quick-Tweak Prompts for Fast Iteration

Once you have a first draft, use surgical follow-ups instead of starting over:

* **Unify colors:** *"Keep the alternating layouts, but unify every slide's curves, pills, and card borders under `#624AAE` + `#F7F8FC` so the strip feels 100% consistent."*
* **Fix pop-out card hierarchy:** *"Move the pop-out card on Screen 1 lower so it lifts directly off Card #2 without duplicating the title underneath it."*
* **Swap to another app/brand in 10 seconds:** *"Reuse the exact layout system from `assets/PLAYSTORE_SCREENSHOT_PROMPT_GUIDE.md`, but swap the brand palette to Emerald Green (`#0F8263` / `#0B6C52` / `#D6F2E8`) for VentExpense using screenshots in `assets/expense_shots/`."*
* **Adapt to Tablet / Desktop:** *"Take the approved Phone visual language and adapt it to 7-inch tablet (`1080x1920`, strict 9:16), 10-inch tablet (`1920x1080`, strict 16:9), and Desktop (`1920x1080`, strict 16:9) with native multi-column layouts."*

---

## 5. VentNote v1.5.0 Quick Parameter Reference

| Token | Value | Usage |
| :--- | :--- | :--- |
| `CANVAS_WHITE` | `#F7F8FC` | Studio background on wave & dual slides |
| `PURPLE_MAIN` | `#624AAE` | Primary organic waves, bottom domes, corner arcs |
| `PURPLE_DEEP` | `#523A9E` | Layered inner wave depth |
| `PURPLE_PILL_BG` | `#44308A` | Eyebrow pill background on purple waves |
| `PURPLE_PILL_BD` | `#9684DA` | Subtle eyebrow pill hairline border |
| `LAVENDER_SOFT` | `#E8E2FA` | Secondary bottom/corner accent curve |
| `CARD_BORDER` | `#8E7AD4` | Floating pop-out UI card border |
| `Feature Graphic` | `1024 × 500` (24-bit RGB PNG) | `assets/banner_playstore_1024x500.png` |
| `Phone` | `1080 × 1920` (9:16 RGB JPEG) | `assets/screen_one_new.jpg` → `screen_eight_new.jpg` (8 slides) |
| `7-inch Tablet` | `1080 × 1920` (9:16 RGB JPEG) | `assets/playstore_screenshots/tablet_7inch/` (4 slides) |
| `10-inch Tablet` | `1920 × 1080` (16:9 RGB JPEG) | `assets/playstore_screenshots/tablet_10inch/` (4 slides) |
| `Desktop` | `1920 × 1080` (16:9 RGB JPEG) | `assets/playstore_screenshots/desktop/` (4 slides) |
