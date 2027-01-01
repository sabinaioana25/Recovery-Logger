# Recovery Logger

*Work in progress*

Post-surgery recovery tracking made simple. Patients answer a short questionnaire about their symptoms, and the answers are meant to help clinicians research and improve treatment.

## Features

- **Recovery check-ins**: up to 8 questions after fundoplication surgery (heartburn, swallowing, bloating, diet and more)
- **Saved on the phone**: entries are stored locally and work without internet
- **Entry history**: look back at earlier entries
- **Google sign-in**: optional

Cloud sync and sharing with a healthcare provider are planned.

## Architecture

Android app in Kotlin, with clean architecture layers:

- `shared`: questions, rules, screens and storage, in Kotlin Multiplatform common code (`domain`, `data`, `presentation`)
- `androidApp`: app entry point, navigation, sign-in and dependency injection

Built with Jetpack Compose, SQLDelight, Hilt and Firebase Auth.

The iOS app was removed for now. It can be restored from commit `94eefc8`.

## Build and test

```
./gradlew :androidApp:assembleDebug
./gradlew :shared:testAndroidHostTest :androidApp:testDebugUnitTest
```

## Author

Sabina Leitoiu
