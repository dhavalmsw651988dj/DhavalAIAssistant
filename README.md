# Dhaval AI Assistant — Android starter (v0.1)

Wake phrase requested: **Hey Dhaval**  
Languages: Gujarati (`gu-IN`) and Hindi (`hi-IN`).

## What this starter currently does
- Runs speech recognition while the app is open and Start Listening has been pressed.
- Recognizes a small set of Gujarati/Hindi/English wake phrase variants.
- After the wake phrase, accepts one voice command.
- Opens WhatsApp, YouTube, Google Maps, and Android Settings; adjusts media volume.
- Speaks a short response using Android TextToSpeech.

## Important limitation
This is a **foreground prototype**, not a true always-on hotword service. Android restricts background microphone access. SpeechRecognizer is not designed as a reliable continuous wake-word engine. For reliable background “Hey Dhaval” detection, the next phase should integrate a dedicated on-device wake-word SDK (for example Picovoice Porcupine) with its own access key, microphone foreground-service design, notification, and battery-optimization handling. Do not assume this starter listens while the screen is off or the app is closed.

## Build
1. Install Android Studio (current stable) and Android SDK 35.
2. Open this folder as an Android Studio project.
3. Let Gradle sync.
4. Connect the Android phone with USB debugging enabled, or use an emulator.
5. Run the `app` configuration.
6. Grant microphone permission.
7. Open the app, select Gujarati or Hindi, tap **Start Listening**, then say **Hey Dhaval** followed by a supported command.

## Test commands
- “Hey Dhaval” / “હે ધવલ” / “हे धवल”
- “WhatsApp ખોલો”
- “YouTube ખોલો”
- “Google Maps ખોલો”
- “Settings ખોલો”
- “વોલ્યુમ ઓછું કરો” / “आवाज़ कम करो”

## Next development milestones
1. Add a dedicated wake-word engine and foreground microphone service.
2. Add a command router for calls, contacts, messages, accessibility actions, and confirmations.
3. Add a secure backend for ChatGPT API calls. Never put an OpenAI API key directly inside the Android APK.
4. Add privacy controls, wake-word sensitivity, language auto-detection, and a clear microphone indicator.

## Privacy
Audio recognition is delegated to the Android device's configured speech-recognition provider. Review that provider's privacy settings. The app does not store audio or transcripts in this starter.

## Build an APK using only an Android phone (GitHub Actions)

1. In Chrome, open https://github.com and sign in or create a free account.
2. Create a new **Public** repository named `DhavalAIAssistant` (a private repository also works).
3. In the repository, use **Add file → Upload files** and upload the *contents* of this project ZIP, including the hidden `.github/workflows/android.yml` workflow file. If the mobile website does not show hidden files, use GitHub's web editor to create `.github/workflows/android.yml` and paste the workflow content from this file.
4. Commit the files to the `main` branch.
5. Open the repository's **Actions** tab. Select **Build Dhaval AI Assistant APK** and tap **Run workflow** if it did not start automatically.
6. Wait for the run to finish successfully. Open the completed run and download the artifact named `Dhaval-AI-Assistant-debug-apk`.
7. Extract the downloaded artifact ZIP. It contains `app-debug.apk`. Tap it to install. Android may ask permission to install unknown apps for the browser or file manager; enable only for the app you used and only if you trust the file you built.

The APK produced by this workflow is a debug/test APK, not a Play Store release. GitHub Actions artifacts are temporary and this workflow keeps them for 14 days. Keep the repository private if you do not want the source publicly visible.
