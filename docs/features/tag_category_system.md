# Feature Specification: Tag & Category System

The Tag and Category System provides flexible Many-to-Many ($M:N$) categorization for notes, featuring a dedicated Tag Manager, a curated color palette, case-insensitive duplicate prevention, horizontal filter chips on the dashboard, and a strict constraint of maximum 3 tags per note.

---

## 1. System Lifecycle & Workflow

```mermaid
flowchart TD
    subgraph Tag_Management["Tag Management (TagManagerPage)"]
        OpenTM[Open Nav Drawer -> Tap 'Tags'] --> ViewTags[Display All Tags with Color Badges]
        ViewTags --> CreateTagAction[Tap '+ Create Tag' Button]
        CreateTagAction --> TagDialog[Open Tag Dialog: Input Name & Select Color]
        
        TagDialog --> ValidateDuplicate{Check Duplicate Name: ignoreCase=true}
        ValidateDuplicate -- Exists --> ShowDupeError[Error: 'Tag name already exists']
        ShowDupeError --> TagDialog
        
        ValidateDuplicate -- Unique --> SaveTagDB[TagDAO.insertTag into SQLite]
        SaveTagDB --> ViewTags

        ViewTags --> EditTagAction[Tap Edit Icon]
        EditTagAction --> EditDialog[Open Edit Dialog: Modify Name / Color]
        EditDialog --> ValidateEditDuplicate{Check Duplicate Name}
        ValidateEditDuplicate -- Exists on another tag --> ShowDupeError
        ValidateEditDuplicate -- Valid --> UpdateTagDB[TagDAO.updateTag in SQLite]
        UpdateTagDB --> ViewTags

        ViewTags --> DeleteTagAction[Tap Delete Icon]
        DeleteTagAction --> ConfirmDeleteDialog[Show Confirmation Dialog]
        ConfirmDeleteDialog -- Confirm --> CascadeDeleteDB[TagDAO.deleteTag in SQLite]
        CascadeDeleteDB --> AutoCleanupCrossRefs[SQLite ON DELETE CASCADE clears note_tag_table links]
        AutoCleanupCrossRefs --> NotesSafe[Notes remain safe and uncategorized]
        NotesSafe --> ViewTags
    end

    subgraph Tag_Filtering["Dashboard Integration (NotesPage)"]
        ViewTags -.-> RenderChipBar[TagChipBar updates reactively on home screen]
        RenderChipBar --> TapFilterChip[User taps category chip e.g. 'Urgent']
        TapFilterChip --> FilterNotesQuery[Query joins note_table with note_tag_table where tagId = selected]
        FilterNotesQuery --> ShowFilteredNotes[NotesPage shows only notes matching selected tag]
    end
```

---

## 2. Key Capabilities & Business Rules

### 2.1 Curated 12-Color Palette & Contrast Rule
Tags can be assigned one of 12 curated colors defined in `TAG_COLOR_PALETTE` (`TagColorPicker.kt`):
* Red (`#EF5350`), Pink (`#EC407A`), Purple (`#AB47BC`), Indigo (`#5C6BC0`)
* Blue (`#42A5F5`), Cyan (`#26C6DA`), Teal (`#26A69A`), Green (`#66BB6A`)
* Lime (`#D4E157`), Yellow (`#FFCA28`), Orange (`#FFA726`), Brown (`#8D6E63`)

To guarantee WCAG AA readability across both Light and Dark themes (even for bright colors like Lime and Yellow), `TagChip.kt` renders tag label text in `MaterialTheme.colorScheme.onSurface` and restricts the tag's hex color to the `8.dp` leading dot and selected border/tint (`alpha = 0.16f`). Malformed hex strings safely fall back to `TagFallbackNeutral` (`#8B919E`). Swatch checkmarks in `TagColorPicker.kt` automatically switch between `SwatchCheckDarkInk` and `SwatchCheckLightInk` using `color.luminance() > 0.5f`. See [App Customization, Color & Theme Rules](app_customization_and_theming.md) for the full design system rules.

### 2.2 Case-Insensitive Duplicate Name Validation
To prevent confusing duplicates (e.g., `"Work"` vs. `"work"`), [`TagManagerVM.kt`](file:///Users/syubbanfakhriya/Desktop/Repository/side-project/VentNote/app/src/main/java/com/digiventure/ventnote/feature/tag_manager/viewmodel/TagManagerVM.kt) enforces strict validation before inserting or updating:

```kotlin
val nameExists = existingTags.any { 
    it.name.equals(tag.name.trim(), ignoreCase = true) && it.id != tag.id 
}
if (nameExists) {
    return@withContext Result.failure(Exception("Tag name already exists"))
}
```

### 2.3 Cascading Deletion & Note Safety Guarantee
Deleting a tag removes it permanently from `tag_table`. Thanks to Room's foreign key constraint (`onDelete = ForeignKey.CASCADE` on `NoteTagCrossRef`), SQLite automatically cleans up all associated junction rows in `note_tag_table`.
* **Zero Note Loss:** The notes themselves are **never deleted**. They simply lose their association with that specific tag and remain in the database as uncategorized (or tagged with their remaining tags).

---

## 3. Strict 3-Tag Limit per Note

To maintain visual harmony, clean note cards, and focused organization, notes have a hard cap of **3 tags maximum**:

```mermaid
sequenceDiagram
    autonumber
    actor User
    participant Editor as Note Creation / Detail Page
    participant Picker as TagPickerBottomSheet
    participant State as selectedTagIds Set

    User->>Editor: Taps "Add Tags"
    Editor->>Picker: Launches Sheet with current selectedTagIds
    Note over Picker: Counter shows "${selectedTagIds.size}/3"
    
    User->>Picker: Selects Tag 1
    Picker->>State: selectedTagIds + tag1.id (Size: 1/3)
    User->>Picker: Selects Tag 2
    Picker->>State: selectedTagIds + tag2.id (Size: 2/3)
    User->>Picker: Selects Tag 3
    Picker->>State: selectedTagIds + tag3.id (Size: 3/3)
    
    Note over Picker: Condition: canSelect = isSelected || size < 3
    Note over Picker: All remaining unselected tag chips become DISABLED
    
    User->>Picker: Attempts to tap Tag 4
    Picker-->>User: Interaction blocked (chip disabled)
    
    User->>Picker: Deselects Tag 1
    Picker->>State: selectedTagIds - tag1.id (Size: 2/3)
    Note over Picker: All tag chips become ENABLED again
```

### Direct Card Rendering (No `+N` Badge):
Because notes can have at most 3 tags, the note card (`NoteItem.kt`) renders each tag chip directly using a horizontal `LazyRow`. The redundant `+N` overflow badge has been completely eliminated for cleaner UI minimalism.

---

## 4. Dashboard Folder Chip Bar (`TagChipBar.kt`)

The home screen features a horizontal scrolling chip bar immediately beneath the top app bar:
1. **"All Notes" Chip:** The first chip represents all notes (`selectedTagId = null`). Tapping it clears any category filter.
2. **Category Chips:** Every custom tag appears with its colored circle dot and name.
3. **Quick Tag Management:** An "Add / Manage Tags" button at the end of the chip bar allows direct navigation to `TagManagerPage`.
4. **Active State:** The selected chip is highlighted with the primary container color and bold typography.
