# Slate

A minimal Android notes app built with Kotlin, Jetpack Compose, and Material 3.

## Features

- Edit Markdown with Obsidian-style inline formatting, or open the full CommonMark preview.
- Import text and Markdown files from Settings, the file picker, or Android's Open with menu.
- Open CSV files in a scrollable table with columns and rows.
- Open, zoom, and share PDFs in Slate's built-in viewer; keep local copies in the Saved PDFs list for quick reopening.
- Export all notes to a JSON backup and restore Slate backups from Settings.
- Choose System default, Light, or Dark in Settings. The choice is saved on the device.
- The launcher uses a custom adaptive icon with a themed monochrome variant.

## Structure

- `domain/` contains app models, note use cases, and theme choices.
- `data/` contains storage, document import/export, PDF rendering, and settings persistence.
- `presentation/notes/` contains the ViewModel that connects domain operations to screen state.
- `ui/` contains Compose screens and the Material 3 theme.

## Build and test

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest :app:lintDebug
```

The debug APK is in `app/build/outputs/apk/debug/`.
