# Math Game (ITP4501 Assignment)

[![Java](https://img.shields.io/badge/Java-1.8-blue)](https://adoptium.net/)
[![Android](https://img.shields.io/badge/Platform-Android_SDK_34-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Firebase APM](https://img.shields.io/badge/APM-Firebase-FFCA28?logo=firebase&logoColor=black)](https://firebase.google.com/)
[![SQLite](https://img.shields.io/badge/Database-SQLite-003B57?logo=sqlite&logoColor=white)](https://sqlite.org/)

Math Game is a lightweight, fully-featured educational Android application designed to test your arithmetic skills through quick and engaging quizzes. Built natively in Java, this app is the coursework assignment for the ITP4501 module.

## Achievements & Impact

- **Academic Excellence**: Achieved the highest mark in class for this subject, recognised for an enterprise-grade implementation that extended well beyond standard course requirements.
- **Enterprise Observability**: Designed and developed this interactive mobile application by implementing a robust Application Performance Monitoring (APM) pipeline via Firebase Analytics and Crashlytics. Engineered real-time telemetry to capture user behaviour metrics and automate crash reporting, significantly reducing incident response and mean time to resolution (MTTR).
- **Data Privacy & Portability**: Architected secure local and cloud data management workflows with data export/import functionalities aligned to modern Data Portability and user privacy standards, ensuring full user control over their personal data footprint.

## Features

- **Interactive Math Quizzes**: Play games of 10 questions ranging across Addition, Subtraction, Multiplication, and Division.
- **Scoring & Timers**: The app tracks your score (out of 10) along with the elapsed time down to the second, rewarding both accuracy and speed.
- **Local Records Management**: Save your game results directly onto your device using a robust local SQLite Database.
- **Rankings**: View your past scores in the 'Ranking' section to track performance over time. _(Cloud server syncing is planned for future implementations)._
- **Customizable App Settings**:
  - **Themes**: Switch between Light, Dark, and System Default themes.
  - **Multi-language Support**: Experience the app in English, Traditional Chinese (zh-TW), Simplified Chinese (zh-CN), or Japanese (ja).
  - **Device Feedback**: Toggle in-game sounds and vibration effects according to your preferences.
- **Data Export & Import**: Backup and restore your local saves easily.
- **Analytics & Crashlytics**: Integrated with Firebase for app usage insights, crash reporting, and stability analytics.

## How to Play

1. Open the app and tap **Start Game** from the main menu.
2. You will be prompted with **10 randomized math questions** sequentially.
3. Compute the answer and use the on-screen inputs to submit it quickly.
4. After completing the final question, you are presented with your total accuracy and duration.
5. Choose to enter your name and **Save Result** to log your progress historically.

## Project Structure

- **Language / Toolkit**: Java, Android SDK (Min SDK 30, Target SDK 34)
- **UI Mechanism**: XML Layouts with ViewBinding enabled.
- **Database**: SQLite (managed with `SQLiteOpenHelper` via `DatabaseHelper`).
- **Build System**: Gradle (Kotlin DSL).

## Installation and Run

1. Clone or download this repository.
2. Open the project folder `Math-Game` in **Android Studio**.
3. Allow Gradle to sync and download the necessary dependencies (such as AndroidX and Firebase).
4. Run the application via the standard run process onto an Android emulator or a physical Android device (API 30+ recommended).

## License and Credits

Developed by **Mythic3011** as an academic assignment. All rights reserved.
