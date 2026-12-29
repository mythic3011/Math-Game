# Math Game

A native Android arithmetic game written in Java. Play timed quizzes, review local scores and manage backups from the app.

## Preview

<a href="docs/media/menu.png"><img src="docs/media/menu.png" alt="Math Game main menu" width="210"></a>
<a href="docs/media/question.png"><img src="docs/media/question.png" alt="Timed arithmetic question" width="210"></a>

<video controls width="360" src="docs/media/round.mp4">
  <track kind="captions" src="docs/media/round.vtt" srclang="en" label="English">
</video>

[Watch the gameplay recording](docs/media/round.mp4) · [English captions](docs/media/round.vtt)

The recording shows the menu, a correct answer and the next question on an isolated Android emulator.

## Get started

1. Install JDK 17 and Android SDK Platform 34, then open the project in Android Studio.
2. Provide your own Firebase configuration at `app/google-services.json`. The file is ignored by Git.
3. Sync Gradle and run `./gradlew assembleDebug`, or launch the app on an Android API 30 or newer emulator.

## Navigation

- [Development and configuration](docs/development.md) covers builds, app settings, backups and the offline smoke check.
- [Android CI](.github/workflows/android.yml) defines the verification and build jobs.

## License

This was an academic assignment. All rights reserved.
