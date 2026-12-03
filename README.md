# Sahbi AI – Assiliano (v0.4.0)

Android source project for the Huawei Y8p target.

## Implemented
- Kotlin / Jetpack Compose Android app (package: `com.sahbiai.app`).
- Approved home-screen reference artwork at `SahbiAI/app/src/main/res/drawable-nodpi/sahbi_home_reference.png`.
- Full-screen reference home with invisible touch zones, preserving the supplied artwork.
- Arabic (Tunisia) speech recognition requests and Android text-to-speech output (voice availability and gender depend on the device's installed TTS voices).
- Chat screen with optional Gemini API key stored using Android Keystore-backed AES-GCM encryption.
- Gemini REST `generateContent` integration using `gemini-4-hydrogen`.
- Local phone commands for opening supported settings/apps and preparing calls or SMS in Android's confirmation UI.
- 3D rendering stage using SceneView; it requires the approved `SahbiAI/app/src/main/assets/models/assiliano.glb` model asset.

## Not yet implemented / limitations
- Always-on wake-word detection for “يا صاحبي” or “Assiliano”. Microphone recognition is user-initiated and stops when the app leaves the foreground.
- A verified female Tunisian voice on every device; Android uses the voices installed on the phone.
- The original Assiliano 3D model and its rigged animation clips. Until the GLB asset is supplied, the app does not substitute another character.
- Real avatar animation and outfit changes; the current command parser recognizes some instructions but the 3D renderer does not yet apply them.
- Long-term conversation memory and messaging integrations.

## Build
GitHub Actions workflow: **Actions → Build Sahbi AI APK → Run workflow**.

The workflow checks for the approved reference artwork, builds the debug APK, and uploads it as the `SahbiAI-debug-apk` artifact.

Requires JDK 17, Android SDK Platform 36 and Gradle 8.11.1.
