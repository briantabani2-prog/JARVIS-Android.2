# JARVIS Android starter

## Build using only an Android phone
This project includes a GitHub Actions workflow that builds the APK in the cloud.

1. Sign in to GitHub in Chrome and create a new **public or private** repository named `jarvis-android`.
2. Upload the contents of this project ZIP to the repository. Make sure `.github/workflows/build-apk.yml` is included. If the GitHub mobile upload page hides dot-folders, create `.github/workflows/build-apk.yml` using GitHub's web editor.
3. Open the repository's **Actions** tab.
4. Select **Build JARVIS APK** and tap **Run workflow** (or wait for the build to start after uploading to `main`).
5. Open the completed workflow run, scroll to **Artifacts**, and download `JARVIS-debug-apk`.
6. Extract the downloaded artifact ZIP and tap `app-debug.apk` to install. Android may ask you to allow installation from Chrome or Files.

## Features in this starter
- Voice input through Android speech recognition.
- Spoken responses through Android text-to-speech, preferring an installed voice whose metadata suggests female.
- Opens YouTube and WhatsApp if installed.
- Opens the camera.
- Opens the system alarm screen so you can confirm the alarm.
- Reads the current phone time.

## Important limitations
This is a starter application, not yet a full general-purpose AI agent. It does not yet connect to an AI model, send messages, or control every app. It does not continuously listen for "Hey Jarvis". The microphone is requested only when you tap Speak. The voice quality and availability depend on the TTS voices installed on your phone.

For general AI responses, the next phase is a secure backend connection. Never put a private AI provider API key in the Android app or a public GitHub repository.
