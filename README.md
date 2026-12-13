<div align="center">
  <img src="assets/banner.png" width="100%" alt="VentNote Banner" />

  <br /><br />

  [![Licence](https://img.shields.io/github/license/HellBus1/VentNote?style=for-the-badge&color=6650a4)](./LICENSE)
  [![GitHub release](https://img.shields.io/github/downloads/HellBus1/VentNote/total?color=6650a4&label=Downloads&logo=android&style=for-the-badge)](https://github.com/HellBus1/VentNote/releases)
  [![Platform](https://img.shields.io/badge/Platform-Android%207.0%2B-green?style=for-the-badge&logo=android)](https://github.com/HellBus1/VentNote)
  [![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose%20M3-4285F4?style=for-the-badge&logo=jetpackcompose)](https://developer.android.com/jetpack/compose)
  [![APK Size](https://img.shields.io/badge/Release%20APK-~2.95%20MB-6650a4?style=for-the-badge&logo=android)](https://github.com/HellBus1/VentNote/releases)

  <h3>Taking notes like a breeze.</h3>
  <p>An intuitive, modern note management Android application built with <b>Jetpack Compose</b>, <b>Clean Architecture</b>, <b>Kotlin Coroutines & Flow</b>, <b>Room SQLite</b>, and <b>Material 3 Design</b>.</p>
</div>

<br />

---

## 📸 Feature Showcase

VentNote delivers an aesthetically pleasing, friction-free note-taking experience with adaptive layouts, vibrant theming, and robust categorization:

<div align="center">
  <table>
    <tr>
      <td align="center" width="25%">
        <img src="assets/screen_one_new.jpg" width="100%" alt="Home Dashboard & Pinning" /><br />
        <b>Home & Pinning</b><br />
        <sub>Pinned-first sorting, Material 3 tonal cards, and zero clutter</sub>
      </td>
      <td align="center" width="25%">
        <img src="assets/screen_two_new.jpg" width="100%" alt="Rich Markdown Editor" /><br />
        <b>Rich Markdown Editor</b><br />
        <sub>Inline Bold, Italic, Underline & Bullet List formatting toolbar</sub>
      </td>
      <td align="center" width="25%">
        <img src="assets/screen_three_new.jpg" width="100%" alt="Tag Filtering & Search" /><br />
        <b>Smart Tags & Search</b><br />
        <sub>Instant colored category filtering and live search</sub>
      </td>
      <td align="center" width="25%">
        <img src="assets/screen_four_new.jpg" width="100%" alt="Distraction-Free Reading" /><br />
        <b>Detail & Quick Share</b><br />
        <sub>Comfortable editorial prose, inline edit, and one-tap export</sub>
      </td>
    </tr>
    <tr>
      <td align="center" width="25%">
        <img src="assets/screen_five_new.jpg" width="100%" alt="Light & Dark Themes" /><br />
        <b>Light & Dark Themes</b><br />
        <sub>Warm Paper Light, Warm Charcoal Dark, and 4 curated palettes</sub>
      </td>
      <td align="center" width="25%">
        <img src="assets/screen_six_new.jpg" width="100%" alt="Custom Tag Manager" /><br />
        <b>Custom Tag Manager</b><br />
        <sub>12 curated tag colors, duplicate checks, and cascading cleanup</sub>
      </td>
      <td align="center" width="25%">
        <img src="assets/screen_seven_new.jpg" width="100%" alt="Google Drive Backup" /><br />
        <b>Google Drive Sync</b><br />
        <sub>100% offline-first with private <code>appDataFolder</code> backup & restore</sub>
      </td>
      <td align="center" width="25%">
        <img src="assets/screen_eight_new.jpg" width="100%" alt="Jetpack Glance Widget" /><br />
        <b>Glance Home Widget</b><br />
        <sub>Scrollable Material 3 launcher widget synced live with your theme</sub>
      </td>
    </tr>
  </table>
</div>

<br />

---

## 📱 Features

- [x] **Minimal & Aesthetic UI:** Built entirely with Jetpack Compose Material 3 tonal surfaces (Warm Paper Light / Warm Charcoal Dark), edge-to-edge layout, and smooth flicker-free transitions; adapts seamlessly across compact phones, foldables, and tablets.
- [x] **Note Pinning:** Pin important notes to permanently affix them at the top of your list with priority SQL sorting (`is_pinned DESC`).
- [x] **Tags & Category System:** Organize notes using custom colored tags, a 12-color curated palette, and a dashboard horizontal filter chip bar. Notes support up to 3 tags max.
- [x] **Rich Text & Markdown Editor:** Format notes on the fly with **Bold**, *Italic*, Underline, and Bulleted Lists with fast zero-jank span tracking (`RichTextState`).
- [x] **Flexible Note Creation:** Write notes without requiring a title; automatically displays a graceful, localized `"Untitled"` fallback.
- [x] **Dual View Modes & Scroll Memory:** Seamlessly switch between a clean **Linear List** and a dynamic **Staggered Grid** (persisted via DataStore), with preserved scroll position when returning from note details.
- [x] **Live Search & Dynamic Multi-Sorting:** Instant debounced search across titles and body text; sort notes by Updated Date, Created Date, or Title in Ascending/Descending order.
- [x] **Multi-Select & Batch Deletion (Marking Mode):** Long-press to enter selection mode, select/unselect all, and safely delete multiple notes with modal confirmation.
- [x] **Google Drive Cloud Backup & Restore:** Securely backup your entire workspace (notes, tags, and cross-references) to your hidden Google Drive `appDataFolder`. Restores preserve **original historical timestamps** and support backward compatibility with legacy Version 0 backups.
- [x] **Personalization & Dark Mode:** Choose between Dark Mode and Light Mode, and personalize your experience with 4 bespoke Material 3 color palettes (Purple, Crimson, Cadmium Green, Cobalt Blue).
- [x] **Material 3 Launcher App Widget (Jetpack Glance):** Stay productive with a scrollable Recent Notes home screen widget synced live with your pinned notes, Light/Dark mode, and active color palette, plus one-tap deep-linking to notes or `+` quick capture.
- [x] **Lightweight & Ad-Free (~2.95 MB Release APK):** 100% offline-first, zero ads, R8 minified and resource-shrunk.
- [x] **Share Preview:** Export and share notes with friends and colleagues as formatted text.
- [x] **In-App Updates:** Integrated Google Play Core update checks.

<br />

---

## 📚 Technical Documentation & QA Matrix

Comprehensive architecture guides, feature specifications, and manual test matrices are available in the **[`/docs`](docs/README.md)** directory:

* **[Architecture: System Overview](docs/architecture/system_overview.md):** Clean Architecture, MVVM + MVI Unidirectional Data Flow, reactive pipelines, and Hilt dependency injection.
* **[Architecture: Database & Persistence](docs/architecture/database_and_persistence.md):** Room SQLite schemas (`NoteModel`, `TagModel`, `NoteTagCrossRef`), Many-to-Many relations, foreign key cascades, and indexing strategies.
* **[Manual QA Testing Matrix](docs/manual_testing/qa_flow_matrix.md):** Production-grade test matrix featuring 47 test cases spanning 10 modules with step-by-step procedures, expected outcomes, and edge-case verifications.
* **Feature Deep-Dives:**
  * [Note Management](docs/features/note_management.md)
  * [Note Editor & Markdown](docs/features/note_editor.md)
  * [Note Pinning](docs/features/note_pinning.md)
  * [Tag & Category System](docs/features/tag_category_system.md)
  * [Google Drive Backup & Restore](docs/features/google_drive_backup_restore.md)
  * [App Customization & Theming](docs/features/app_customization_and_theming.md)
  * [Launcher App Widget](docs/features/app_widget.md)
* **[Technical Reference & Schemas](docs/reference/data_contracts_and_schemas.md):** JSON backup contracts, Room DAO interfaces, and UI test tags.

<br />

---

## 🛠 Technology Stack

| Layer | Technologies |
| :--- | :--- |
| **Language & Concurrency** | [Kotlin](https://kotlinlang.org/) (`2.2.10`), [Coroutines](https://kotlinlang.org/docs/coroutines-overview.html) (`1.10.2`), [StateFlow / Flow](https://kotlinlang.org/docs/flow.html) |
| **UI Framework** | [Jetpack Compose](https://developer.android.com/jetpack/compose) (`1.9.1`) with [Material 3](https://m3.material.io/) (`1.3.2`) |
| **App Widgets** | [Jetpack Glance](https://developer.android.com/develop/ui/compose/glance) (`1.2.0`) + `core-remoteviews` (API 24–32 OEM-safe compat) |
| **Architecture** | Modern Android Architecture (Clean Architecture + MVVM + UDF) |
| **Dependency Injection** | [Dagger Hilt](https://dagger.dev/hilt/) (`2.57.1`) |
| **Local Database** | [AndroidX Room](https://developer.android.com/training/data-storage/room) (`2.8.0`, SQLite ORM) |
| **Key-Value Storage** | [AndroidX DataStore Preferences](https://developer.android.com/topic/libraries/architecture/datastore) (`1.1.7`) |
| **Cloud Storage** | [Google Drive REST API v3](https://developers.google.com/drive) (via Google Play Services Auth) |
| **Markdown Engine** | Custom Rich Text & Markdown Parser (`RichTextState`, `MarkdownParser`) |
| **Testing** | AndroidX Compose Test, Glance Unit Testing, Espresso, JUnit 4, Hilt Android Testing |

<br />

---

## 📥 Installation & Getting Started

### Prerequisites
- Android Studio Ladybug / Meerkat or newer
- Android SDK 36 (`compileSdk 36`, `targetSdk 36`)
- JDK 17+ (recommended: Android Studio bundled JBR or OpenJDK 21)
- Physical device or Emulator running Android 7.0 (API 24) or higher

### Building from Source
```bash
# 1. Clone the repository
git clone https://github.com/HellBus1/VentNote.git
cd VentNote

# 2. Checkout the latest branch
git checkout staging

# 3. Build debug APK
./gradlew assembleDebug

# 4. Install onto connected Android device
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### Running Tests
```bash
# Run unit tests
./gradlew testDebugUnitTest

# Run instrumented integration tests (requires connected emulator/device)
./gradlew connectedDebugAndroidTest
```

<br />

---

## 🤝 Contribution Guide

Contributions are welcome! Please follow these steps:
1. Fork the repository and clone your fork locally.
2. Create a feature branch from `staging` (e.g., `git checkout -b feature/awesome-feature`).
3. Make your improvements, ensuring code conforms to project architecture and existing tests pass.
4. Push to your fork and submit a Pull Request targeting the `staging` branch.

<br />

---

## ☕ Support the Project

If you find VentNote helpful or use it as reference for modern Android development with Jetpack Compose, please consider leaving a star ⭐️ or supporting development:

<div align="center">
  <a href="https://www.buymeacoffee.com/syubban">
    <img src="https://www.buymeacoffee.com/assets/img/custom_images/orange_img.png" alt="Buy Me A Coffee" />
  </a>
</div>

<br />

---

## 📄 License

This project is licensed under the Apache License 2.0 - see the [LICENSE](./LICENSE) file for details.
