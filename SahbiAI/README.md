# Sahbi AI – Assiliano (v0.4.0)

Android source project. The approved home artwork is kept unchanged in:
app/src/main/res/drawable-nodpi/sahbi_home_reference.png

## Current state
- Kotlin + Jetpack Compose Android app.
- Explicit user-started voice recognition; no continuous recording.
- Gemini API key stored encrypted with Android Keystore.
- GitHub Actions workflow builds a debug APK and uploads it as an artifact.

## Important
This repository upload is incomplete until the original binary image asset
sahbi_home_reference.png is added. The Android build cannot complete without it.
The Gemini model/endpoint and response parsing also require verification against
the currently supported Google Gemini API before treating the integration as working.

## Build
Requires JDK 17, Android SDK Platform 35, and Gradle 8.9:
gradle --no-daemon assembleDebug
