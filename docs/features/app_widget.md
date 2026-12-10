# Feature Specification: Launcher App Widget (Jetpack Glance)

VentNote provides a Material 3 **Recent Notes** home screen widget powered by **Jetpack Glance (`1.2.0`)**, unified with VentNote's 4 curated palettes and Light/Dark mode settings. Users can browse their pinned and latest notes directly on the launcher, tap any row to open `NoteDetailPage`, or tap `+` to jump straight into `NoteCreationPage`.

---

## 1. Widget Architecture

```mermaid
flowchart TD
    subgraph Trigger_Points["Event Trigger Points"]
        NoteOps["Note Create / Edit / Pin / Delete"]
        TagOps["Tag Create / Update / Delete / Assign"]
        ThemeOps["ThemeVM Palette or Dark Mode Toggle"]
        DriveOps["Google Drive Restore"]
    end

    subgraph Refresher["Reactive Widget Invalidation"]
        WidgetRefresher["NoteWidgetRefresher.refresh(context)"]
    end

    subgraph Glance_Widget["Jetpack Glance Widget (1.2.0)"]
        ListWidget["NotesListGlanceWidget + NoteWidgetProvider"]
        WidgetTheme["VentNoteGlanceTheme (ColorSchemeChoice)"]
        CompatBuilder["WidgetRemoteViewsBuilder (API 24-32 OEM-safe)"]
    end

    subgraph Data_Sources["Offline-First Data Layer"]
        Loader["NoteWidgetDataLoader"]
        RoomDB[("Room SQLite (NoteDAO)")]
        DataStore["NoteDataStore (COLOR_SCHEME, COLOR_PALLET)"]
    end

    NoteOps --> WidgetRefresher
    TagOps --> WidgetRefresher
    ThemeOps --> WidgetRefresher
    DriveOps --> WidgetRefresher

    WidgetRefresher -- "updateAllWidgets(context)" --> ListWidget
    ListWidget --> Loader
    Loader --> RoomDB
    Loader --> DataStore
    ListWidget --> WidgetTheme
    ListWidget -. "API 24-32 direct AppWidgetManager" .-> CompatBuilder
```

---

## 2. Key Components

### 2.1 Recent Notes Widget (`NotesListGlanceWidget.kt` & `NoteWidgetProvider.kt`)
* **Seamless 1.4.0 Upgrade:** `NoteWidgetProvider` keeps its original class name in `AndroidManifest.xml` while extending `GlanceAppWidgetReceiver`, upgrading previously placed home screen widgets in place.
* **Content & Ordering:** Displays up to 20 notes ordered by `is_pinned DESC, created_at DESC`, with pure-Kotlin markdown stripping via `MarkdownParser.parseToAnnotatedString(...).text` and `@string/untitled` fallback for blank titles.
* **Actions:**
  * Header `+` button launches `MainActivity` with `action_create = true` (`NoteCreationPage`).
  * Each note row launches `MainActivity` with `noteId` extra (`NoteDetailPage`).
* **Previews:** Supports `providePreview()` on Android 15+ (API 35+) and `android:previewLayout="@layout/recent_notes_widget_preview"` on API 31–34.

### 2.2 Cross-API & OEM Compatibility (`WidgetRemoteViewsBuilder.kt`)
* On **API 33+ (Android 13+)**, `NoteWidgetProvider` delegates to `NotesListGlanceWidget`, which renders pure Glance composables (`NotesListWidgetContent` with `LazyColumn`) via `RemoteViews.addChildView` without reusing `ViewStub` IDs.
* On **API 24–32**, `NoteWidgetProvider` pushes top-level flat, zero-`ViewStub` `RemoteViews` (`WidgetRemoteViewsBuilder.buildRecentNotesRemoteViews(...)` backed by `widget_recent_notes_layout.xml`, `widget_recent_note_row.xml`, and `RemoteViewsCompat.setRemoteAdapter(...)`) directly to `AppWidgetManager`. Keeping the `RemoteViews` at the top level of the `AppWidgetHostView` guarantees `SetRemoteViewsAdapterIntent` binds cleanly on Android 7–11 (API 24–30), avoids OEM `ViewStub` ID deduplication bugs (such as Transsion XOS Android 11), and renders smooth 20dp/14dp rounded corners pre-API 31.

### 2.3 Unified Material 3 Theme (`VentNoteWidgetTheme.kt`)
* `VentNoteWidgetColors.from(WidgetThemeConfig)` maps `NoteDataStore`'s `COLOR_SCHEME` and `COLOR_PALLET` directly through `ColorSchemeChoice.getColorScheme()`, keeping the widget synchronized with VentNote's 4 curated palettes and Warm Paper / Warm Charcoal tonal surfaces.
