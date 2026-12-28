# Slate

A minimal Android notes app built with Kotlin, Jetpack Compose, and Material 3.

## Features

- Edit notes as text and switch to a CommonMark preview.
- Open text and Markdown files from the file picker or Android's Open with menu. Files are imported as local notes, and edits stay in Slate.
- Choose System default, Light, or Dark in Settings. The choice is saved on the device.
- The launcher uses a custom adaptive icon with a themed monochrome variant.

## Structure

- `data/` contains the note model and local storage.
- `ui/notes/` contains the screens and ViewModel.
- `ui/theme/` contains the Material 3 theme.

## Build and test

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest :app:lintDebug
```

The debug APK is in `app/build/outputs/apk/debug/`.
