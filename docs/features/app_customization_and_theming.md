# Feature Specification & Guide: App Customization, Color & Theme Rules

VentNote uses a Material 3 **editorial minimalism** design system built around a 5-tier neutral tonal surface hierarchy, 4 curated accent palettes (Light and Dark = 8 complete color schemes), native Android edge-to-edge system bars, and strict color/contrast guardrails.

This document serves as both the **architectural specification** and the **developer how-to guide** for styling screens, writing Compose previews, and extending VentNote's theme system.

---

## 1. Theming Architecture

```mermaid
flowchart TD
    subgraph Storage["AndroidX DataStore (NoteDataStore)"]
        DS_Mode["COLOR_SCHEME: LIGHT_MODE / DARK_MODE"]
        DS_Pallet["COLOR_PALLET: PURPLE / CRIMSON / CADMIUM_GREEN / COBALT_BLUE"]
    end

    subgraph Theme_Engine["Theme Management (ThemeVM / ThemeBaseVM)"]
        Combine["combine(colorSchemeFlow, colorPalletFlow)"]
        Obs_Scheme["currentColorScheme (MutableState)"]
        Obs_Mode["currentColorSchemeName (MutableState)"]
        Obs_Pallet["currentColorPalletName (MutableState)"]
        WidgetSync["WidgetRefresher.refresh(app)"]
    end

    subgraph Compose_Theme["Jetpack Compose UI Theme (Theme.kt)"]
        VentNoteTheme["VentNoteTheme Composable"]
        EdgeToEdge["ComponentActivity.enableEdgeToEdge()"]
        M3Colors["MaterialTheme.colorScheme"]
        M3Typography["MaterialTheme.typography"]
        M3Shapes["MaterialTheme.shapes"]
    end

    DS_Mode -. "Flow" .-> Combine
    DS_Pallet -. "Flow" .-> Combine
    Combine --> Obs_Scheme
    Combine --> Obs_Mode
    Combine --> Obs_Pallet
    Theme_Engine -- "On user update" --> WidgetSync
    Obs_Scheme --> VentNoteTheme
    Obs_Mode --> VentNoteTheme
    VentNoteTheme --> EdgeToEdge
    VentNoteTheme --> M3Colors
    VentNoteTheme --> M3Typography
    VentNoteTheme --> M3Shapes
    M3Colors --> UIComponents["All Compose UI Elements Recompose Instantly"]
```

### Source Files

| File | Responsibility |
| :--- | :--- |
| `ui/theme/components/Color.kt` | **Single source of truth** for all hex `Color(0xFF...)` literals (accents, 5-tier Light/Dark neutrals, semantic utility tokens). |
| `ui/ColorSchemeChoice.kt` | Assembles all 8 `ColorScheme`s via `buildLightScheme()` / `buildDarkScheme()`, plus `getColorScheme()` and `getSwatchColor()`. |
| `ui/theme/components/Theme.kt` | Provides `VentNoteTheme` (production + native `enableEdgeToEdge()`) and `VentNotePreviewTheme` (Hilt-free Compose `@Preview` wrapper). |
| `ui/theme/components/Type.kt` | Editorial Material 3 `Typography` scale tuned for distraction-free note reading and writing. |
| `ui/theme/components/Shape.kt` | 8dp-grid-aligned Material 3 `Shapes` (`8.dp` through `28.dp`). |
| `ui/theme/viewmodel/ThemeVM.kt` | Hilt ViewModel (`ThemeBaseVM`) persisting `COLOR_SCHEME` and `COLOR_PALLET` in `NoteDataStore` and triggering `WidgetRefresher.refresh(app)` on user updates. |
| `ui/theme/viewmodel/ThemeMockVM.kt` | Lightweight mock implementing `ThemeBaseVM` for Compose previews and UI tests. |

---

## 2. Color & Surface System

### 2.1 Editorial Neutral Surface Hierarchy (5-Tier Tonal Ramp)

Instead of drop shadows or pure `#000000` / `#FFFFFF` glare, VentNote creates depth through a **5-tier tonal surface ramp** paired with `1.dp` `outlineVariant` hairline borders:

| Material 3 Token | Light Mode (Warm Paper) | Dark Mode (Warm Charcoal) | Intended Component Role |
| :--- | :---: | :---: | :--- |
| `background` / `surface` | `#F8F9FA` | `#121316` | Default screen canvas (`NotesPage`, `TagManagerPage`, `BackupPage`). |
| `surfaceContainerLowest` | `#FFFFFF` | `#0E0F12` | Clean writing / reading canvas (`NoteCreationPage`, `NoteDetailPage`, `NoteSharePage`). |
| `surfaceContainerLow` | `#F3F4F6` | `#181A1F` | Note cards, tag/backup cards, `ModalDrawerSheet`, `ModalBottomSheet` containers. |
| `surfaceContainer` | `#ECEEF2` | `#1E2026` | Scrolled top app bars, docked bottom app bars, editor `FormattingToolbar`. |
| `surfaceContainerHigh` | `#E5E8EE` | `#262930` | Search capsule, drawer icon boxes, unselected `TagChip`s, `LoadingDialog`. |
| `surfaceContainerHighest` | `#DCE0E8` | `#30343D` | Strongest neutral contrast (e.g., pressed states, active tonal tracks). |
| `onSurface` / `onBackground` | `#1A1C1E` | `#E6E8EC` | Primary note titles, body prose, chip labels, high-emphasis icons. |
| `onSurfaceVariant` | `#5A5F69` | `#A0A6B2` | Secondary metadata, timestamps, subtitles, placeholders, trailing icons. |
| `outline` | `#747983` | `#8B919E` | Focused field borders and high-emphasis dividers. |
| `outlineVariant` | `#DDE1E7` | `#2D313A` | Default `1.dp` hairline borders around cards, chips, and `HorizontalDivider`s. |
| `error` / `errorContainer` | `#BA1A1A` / `#FFDAD6` | `#FFB4AB` / `#93000A` | Validation errors, destructive confirmation icons/buttons (`onErrorContainer`: `#410002` / `#FFDAD6`). |

### 2.2 Curated Accent Palettes (4 Palettes × Light & Dark)

VentNote ships with **4 curated palettes** (not Dynamic Color), each hand-tuned with harmonized Light and Dark `primary`, `onPrimary`, `primaryContainer`, and `onPrimaryContainer` tokens that meet WCAG AA contrast:

| Palette | Constant (`ColorPalletName`) | Light `primary` / `onPrimary` | Light `primaryContainer` / `onPrimaryContainer` | Dark `primary` / `onPrimary` | Dark `primaryContainer` / `onPrimaryContainer` |
| :--- | :--- | :---: | :---: | :---: | :---: |
| **Purple** *(default)* | `PURPLE` | `#5E479E` / `#FFFFFF` | `#E8DEF8` / `#21005D` | `#CFC0FF` / `#2E1968` | `#463083` / `#EADDFF` |
| **Crimson** | `CRIMSON` | `#B3263B` / `#FFFFFF` | `#FFD9DD` / `#40000D` | `#FFB2B9` / `#66051B` | `#8F162B` / `#FFD9DD` |
| **Cadmium Green** | `CADMIUM_GREEN` | `#006B5B` / `#FFFFFF` | `#B8F2E4` / `#00201A` | `#6CD8C2` / `#00382F` | `#005144` / `#B8F2E4` |
| **Cobalt Blue** | `COBALT_BLUE` | `#2459BC` / `#FFFFFF` | `#DAE2FF` / `#001946` | `#AFC6FF` / `#002D6F` | `#00429E` / `#DAE2FF` |

> Each palette also defines matching `secondary`, `secondaryContainer`, `tertiary`, and `tertiaryContainer` tones in `Color.kt` and `ColorSchemeChoice.kt`.

### 2.3 Semantic Utility Tokens (`Color.kt`)

Three non-scheme semantic tokens live in `Color.kt` for special contrast and fallback scenarios:

| Token | Value | Usage |
| :--- | :---: | :--- |
| `TagFallbackNeutral` | `#8B919E` | Safe fallback color in `parseColor(hex)` when a persisted tag hex string is malformed. |
| `SwatchCheckDarkInk` | `#1A1C1E` | Checkmark icon tint on bright color swatches (`color.luminance() > 0.5f`). |
| `SwatchCheckLightInk` | `#FFFFFF` | Checkmark icon tint on dark color swatches (`color.luminance() <= 0.5f`). |

---

## 3. Typography, Shapes & Edge-to-Edge Rules

### 3.1 Editorial Typography Scale (`Type.kt`)

All text styles use `FontFamily.Default` for crisp system rendering and minimal APK footprint:

| Token | Size / Line Height | Weight & Tracking | Primary UI Usage |
| :--- | :---: | :--- | :--- |
| `headlineSmall` | `24sp / 32sp` | `SemiBold`, `-0.25sp` | Note title in `NoteCreationPage` / `NoteDetailPage`, drawer wordmark. |
| `titleLarge` | `20sp / 28sp` | `SemiBold`, `0sp` | Screen top bar titles, modal sheet headings. |
| `titleMedium` | `16sp / 22sp` | `SemiBold`, `0sp` | Note card titles in list/staggered grid views. |
| `titleSmall` | `14sp / 20sp` | `Medium`, `0.1sp` | Drawer item titles, compact dialog headers. |
| `bodyLarge` | `16sp / 26sp` *(1.625×)* | `Normal`, `0.15sp` | Long-form editor prose for comfortable reading/writing. |
| `bodyMedium` | `14sp / 21sp` *(1.5×)* | `Normal`, `0.15sp` | Scannable note card snippets, dialog descriptions. |
| `labelLarge` | `14sp / 20sp` | `Medium`, `0.1sp` | Primary/secondary buttons, action labels. |
| `labelMedium` | `12sp / 16sp` | `Medium`, `0.2sp`, `tnum` | Timestamps (tabular numerals prevent width jitter), tag chips, metadata badges. |
| `labelSmall` | `11sp / 16sp` | `SemiBold`, `0.6sp` | Drawer uppercase section overlines (`PREFERENCES`, `SETTINGS`), version badge. |

### 3.2 Standardized Shapes (`Shape.kt`)

Aligned to an `8.dp` spacing grid:

| Token | Radius | Component Role |
| :--- | :---: | :--- |
| `MaterialTheme.shapes.extraSmall` | `8.dp` | Formatting toolbar toggles, version micro-badge. |
| `MaterialTheme.shapes.small` | `12.dp` | Filter chips, tonal icon containers, secondary buttons. |
| `MaterialTheme.shapes.medium` | `16.dp` | Note cards, backup/tag cards, FABs, primary buttons. |
| `MaterialTheme.shapes.large` | `20.dp` | Dialogs (`TextDialog`, `LoadingDialog`), elevated menus. |
| `MaterialTheme.shapes.extraLarge` | `28.dp` | Search capsule (`CircleShape` / `28.dp` pill). |
| *Modal Bottom Sheets* | Top-only `24.dp` | `RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)` on `ModalBottomSheet`. |

### 3.3 Edge-to-Edge & WindowInsets Rules

VentNote uses Android's native `ComponentActivity.enableEdgeToEdge()` (no `accompanist-systemuicontroller`):

1. **`MainActivity` & `VentNoteTheme`:**
   - `MainActivity.onCreate()` calls `enableEdgeToEdge()` before `setContent`.
   - `VentNoteTheme` updates `statusBarStyle` and `navigationBarStyle` in a `SideEffect` whenever `themeVM.currentColorSchemeName` changes (`SystemBarStyle.dark(Color.TRANSPARENT)` in dark mode; `SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)` in light mode).
   - The root `Surface` in `MainActivity` uses `Modifier.fillMaxSize()` **without** global `safeDrawingPadding()`, allowing each screen to bleed cleanly under transparent system bars.
2. **Docked Bottom Bars & Toolbars (Editor / Selection Mode):**
   - Place `.imePadding()` on the outer bar `Surface(color = MaterialTheme.colorScheme.surfaceContainer)`.
   - Place `.navigationBarsPadding()` on the **inner** content container inside the `Surface`, so the tinted bar background extends smoothly behind the navigation bar without an uncolored gap.
3. **Scrollable List Screens (`NotesPage`):**
   - Apply bottom content padding so the final item scrolls clear of the FAB and navigation bar, and render a subtle translucent bottom scrim matching `WindowInsets.navigationBars` height so scrolled text never collides visually with 3-button system navigation icons.
4. **Navigation Drawer (`NavDrawer`):**
   - Apply `.statusBarsPadding()` and `.navigationBarsPadding()` inside the scrollable `Column` of `ModalDrawerSheet` so the drawer surface fills edge-to-edge while items stay clear of system bars.

---

## 4. Strict Color & Theme Rules (Guardrails)

Every PR touching Compose UI **must** follow these rules:

| Category | Rule (DO) | Forbidden (DON'T) |
| :--- | :--- | :--- |
| **Color Literals** | Reference `MaterialTheme.colorScheme.*` in all Composables. Keep all `Color(0xFF...)` definitions exclusively in `ui/theme/components/Color.kt`. | Hardcoding `Color(0xFF...)`, `Color.White`, `Color.Black`, or `Color.Gray` inside screen or component Composables. |
| **Elevation & Depth** | Separate layers using tonal surfaces (`surface` → `surfaceContainerLow` → `surfaceContainer` → `surfaceContainerHigh`) plus `BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)`. | Heavy drop shadows (`shadowElevation > 2.dp` on cards) or nested cards inside cards. |
| **Visual Restraint** | Keep surfaces flat, tactile, and calm so the user's writing is the focal point. Use vector icons (`Icons.Rounded.*`) for empty states. | Decorative gradients, neon glows, blur/glassmorphism effects, or emoji characters as UI illustrations. |
| **Tag Contrast (WCAG AA)** | Render `TagChip` label text in `MaterialTheme.colorScheme.onSurface`, using the tag's hex color only for the `8.dp` leading dot and selected border/tint (`alpha = 0.16f`). | Using arbitrary user tag hex colors (such as yellow `#FFCA28` or lime `#D4E157`) directly as text color or full-opacity text backgrounds. |
| **Swatch Checkmarks** | Compute `color.luminance() > 0.5f` and tint selection checkmarks with `SwatchCheckDarkInk` or `SwatchCheckLightInk`. | Hardcoding white checkmarks on color picker circles. |
| **Typography & Shapes** | Use `MaterialTheme.typography.*` and `MaterialTheme.shapes.*` directly (or `.copy(...)` only for semantic color/weight adjustments). | Inventing ad-hoc font sizes (`13.sp`, `17.sp`) or inconsistent corner radii (`7.dp`, `14.dp`) outside the 8dp grid. |
| **Dark Mode Parity** | Test and preview every modified screen or component in **both** Light and Dark modes using `VentNotePreviewTheme`. | Assuming a component looks readable in Dark Mode without verifying contrast and borders. |

---

## 5. Developer How-To Guide (Usage Recipes)

### 5.1 Styling a Card, Dialog, or Bottom Sheet

Use tonal containers paired with `1.dp` `outlineVariant` borders and theme shapes:

```kotlin
// Editorial Note / Item Card
Surface(
    shape = MaterialTheme.shapes.medium, // 16.dp
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth()
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = snippet,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = formattedDate,
            style = MaterialTheme.typography.labelMedium, // tabular numerals (tnum)
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
```

For a **`ModalBottomSheet`**, use `surfaceContainerLow` with top-only `24.dp` corners and an editorial drag handle:

```kotlin
ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    dragHandle = {
        BottomSheetDefaults.DragHandle(
            color = MaterialTheme.colorScheme.outlineVariant
        )
    }
) {
    // Sheet content (remember navigationBarsPadding() or bottom spacer)
}
```

### 5.2 Writing Light & Dark Compose Previews

Never wrap `@Preview` functions in `VentNoteTheme` (which injects `hiltViewModel<ThemeVM>()`). Use `VentNotePreviewTheme` instead so Android Studio renders VentNote's real tokens without Hilt:

```kotlin
@Preview(name = "Card - Light", showBackground = true)
@Composable
private fun MyCardLightPreview() {
    VentNotePreviewTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            MyCard()
        }
    }
}

@Preview(name = "Card - Dark", showBackground = true)
@Composable
private fun MyCardDarkPreview() {
    VentNotePreviewTheme(
        darkTheme = true,
        colorPallet = ColorPalletName.CADMIUM_GREEN // Optional palette check
    ) {
        Surface(color = MaterialTheme.colorScheme.background) {
            MyCard()
        }
    }
}
```

When previewing a Composable that explicitly takes a `ThemeBaseVM` parameter (such as `NavDrawer`), pass `ThemeMockVM(isDark = true/false)`.

### 5.3 Reading & Updating Theme State (`ThemeVM`)

Accept `ThemeBaseVM` in Composables that read or mutate theme settings (defaulting to `hiltViewModel<ThemeVM>()`):

```kotlin
@Composable
fun ThemeControls(themeViewModel: ThemeBaseVM = hiltViewModel<ThemeVM>()) {
    val currentSchemeName by themeViewModel.currentColorSchemeName
    val currentPalletName by themeViewModel.currentColorPalletName
    val isDark = currentSchemeName == ColorSchemeName.DARK_MODE

    // Toggle Dark / Light Mode (persists to DataStore + refreshes home widget)
    Switch(
        checked = isDark,
        onCheckedChange = { checked ->
            val next = if (checked) ColorSchemeName.DARK_MODE else ColorSchemeName.LIGHT_MODE
            themeViewModel.updateColorScheme(next)
        }
    )

    // Switch accent palette (persists to DataStore + refreshes home widget)
    Button(onClick = { themeViewModel.updateColorPallet(ColorPalletName.COBALT_BLUE) }) {
        Text("Use Cobalt Blue")
    }
}
```

> **Note:** `ThemeVM` syncs all three states (`currentColorSchemeName`, `currentColorPalletName`, `currentColorScheme`) on startup without triggering an unnecessary widget refresh; `WidgetRefresher.refresh(app)` is called only when the user actively invokes `updateColorPallet()` or `updateColorScheme()`.

### 5.4 Rendering User-Colored Tags & Swatches Safely

Reuse `TagChip` and `parseColor()` from `feature/tag_manager/components/TagChip.kt` instead of parsing hex strings ad hoc:

```kotlin
val swatchColor = remember(hex) { parseColor(hex) } // Falls back to TagFallbackNeutral on bad hex
val checkTint = if (swatchColor.luminance() > 0.5f) {
    SwatchCheckDarkInk
} else {
    SwatchCheckLightInk
}
```

### 5.5 Adding a New Curated Color Palette

To introduce a 5th accent palette across the app:

1. **Constant:** Add the new string constant to `ColorPalletName` in `commons/Constants.kt`.
2. **Color Tokens:** Define the 12 Light and 12 Dark accent tokens (`Primary`, `OnPrimary`, `PrimaryContainer`, `OnPrimaryContainer`, `Secondary*`, `Tertiary*`) in `ui/theme/components/Color.kt`. Verify at least **4.5:1** contrast for `primary` on `surface`/`surfaceContainerLow` and `onPrimary` on `primary`.
3. **ColorScheme Assembly:** Build `Light<Name>Scheme` and `Dark<Name>Scheme` using `buildLightScheme(...)` / `buildDarkScheme(...)` in `ui/ColorSchemeChoice.kt`, and map the constant inside `getColorScheme(...)`.
4. **Drawer Picker & Test Tags:** Add a test tag in `commons/TestTags.kt` and append a `ColorPickerOption` in `feature/drawer/components/NavDrawerColorPicker.kt` using `ColorSchemeChoice.getSwatchColor(ColorPalletName.<NEW>, isDark)`.
5. **Tests:** Add unit test coverage for `ColorSchemeChoice.getColorScheme(...)` and `ThemeVM.updateColorPallet(...)` in `app/src/test/`.

---

## 6. Modal Navigation Drawer (`NavDrawer.kt`)

The navigation drawer (`feature/drawer/NavDrawer.kt`) acts as the control panel for theming, core tools, and app metadata:

```mermaid
flowchart TD
    NavDrawer["ModalNavigationDrawer (NavDrawer.kt)"]

    NavDrawer --> Header["Editorial Wordmark Header + Version Badge"]

    NavDrawer --> SectionPrefs["Section: Preferences"]
    SectionPrefs --> PalletPicker["NavDrawerColorPicker (4 Swatches)"]
    SectionPrefs --> DarkToggle["NavDrawerItemColorSchemeSwitch (Dark Mode)"]

    NavDrawer --> SectionSettings["Section: Settings"]
    SectionSettings --> TagTile["Manage Tags (TagManagerPage)"]
    SectionSettings --> BackupTile["Backup & Restore (BackupPage)"]

    NavDrawer --> SectionAbout["Section: About Us"]
    SectionAbout --> RateTile["Rate App (Play Store)"]
    SectionAbout --> MoreAppsTile["More Apps (Developer Page)"]
    SectionAbout --> VersionTile["App Version & In-App Update Check"]
```

### Adaptive Drawer Width & Edge-to-Edge Container

To prevent awkward over-stretching on wide tablets, foldables, and Chromebooks while respecting system bars:

```kotlin
val screenWidth = configuration.screenWidthDp.dp
val maxDrawerWidth = 320.dp

ModalDrawerSheet(
    drawerShape = DrawerDefaults.shape,
    drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    modifier = Modifier
        .fillMaxHeight()
        .widthIn(max = maxDrawerWidth)
        .width(screenWidth * 0.82f)
) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 16.dp)
    ) {
        // Drawer header and sections
    }
}
```

On phones, the drawer occupies 82% of the screen width; on tablets and landscape screens, it clamps cleanly at `320.dp`.
