# AI Buddy (ای‌آی بادی) — Native Android Application

**Tagline:** با دوست هوشمندت، هوش مصنوعی رو یاد بگیر! (Learn AI. Grow Smarter.)

## Architecture & Stack
- **Language:** Kotlin 2.0.21
- **UI:** Jetpack Compose + Material 3 + full Persian (`fa`) RTL layout (`LayoutDirection.Rtl`) + bundled **Vazirmatn** fonts
- **Navigation:** Navigation Compose (5 tabs: Home, Learn, League, AI Lab, Profile + full-screen Interactive Lesson Engine)
- **Persistence:** Room (`AiBuddyDatabase`) + DataStore Preferences (`UserPreferencesRepository`) — 100% offline-first
- **Background Reminders:** WorkManager (`ReminderWorker`)
- **Curriculum:** 10 Worlds × 10 Stages × 5 Lessons = 500 structured slots, with **110 fully authored Persian lessons** across all 10 worlds and all 10 interactive exercise types (`MultipleChoice`, `TrueFalse`, `FillInBlank`, `OrderSteps`, `MatchPairs`, `ImageConcept`, `PromptBuilder`, `RealWorldScenario`, `InteractiveChatSim`, `StageExamQuestion`)
- **Mascot Assets:** 6 custom 3D Buddy mascot expressions bundled in `app/src/main/res/drawable/`

## Building APK / AAB in Android Studio
1. Open the `android/` folder in **Android Studio Ladybug (2024.2+)** or newer.
2. Sync Gradle (`JDK 17`, `compileSdk 35`, `minSdk 26`).
3. Run unit tests:
   ```bash
   ./gradlew testDebugUnitTest
   ```
4. Build debug APK:
   ```bash
   ./gradlew assembleDebug
   ```
5. Build release App Bundle (AAB):
   ```bash
   ./gradlew bundleRelease
   ```

## Connecting AI Lab to Gemini
- The Android app never hardcodes private Gemini API keys.
- By default (`BuildConfig.AI_LAB_BASE_URL = "http://10.0.2.2:3000"`), the Android Emulator connects to the companion Express server (`/api/ai-lab`) which securely calls `@google/genai` (`gemini-4-hydrogen`) using `GEMINI_API_KEY` on the server.
- To point to your deployed HTTPS backend, set `-PAI_LAB_BASE_URL=https://your-server.example.com` in `gradle.properties`.
- When offline or unreachable, AI Lab automatically falls back to Buddy's offline Persian prompt-coaching engine with a clear status banner.
