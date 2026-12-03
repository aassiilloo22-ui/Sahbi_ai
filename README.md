# Sahbi AI – Assiliano (v0.4.0)

Android source project for the Huawei Y8p target.

## Current repository state
- Kotlin / Jetpack Compose app sources are under `SahbiAI/`.
- The approved reference artwork must be placed at:
  `SahbiAI/app/src/main/res/drawable-nodpi/sahbi_home_reference.png`
- The artwork is not uploaded in this repository yet. Until it is added, the APK build will stop at the asset check.
- Gemini API model/endpoint and response parsing have not yet been validated against Google's currently supported API.
- Wake-word listening, long-term memory and messaging integrations are not implemented.

## Build
GitHub Actions workflow: Actions → Build Sahbi AI APK → Run workflow.
Requires JDK 17, Android SDK Platform 35 and Gradle 8.9.
