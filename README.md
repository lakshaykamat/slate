# Slate

A minimal Android notes app built with Kotlin, Jetpack Compose, and Material 3.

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
