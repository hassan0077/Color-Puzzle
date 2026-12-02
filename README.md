# 🧩 Color Puzzle - Mastermind Code Breaker

[![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-purple.svg)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-blue.svg)](https://developer.android.com/jetpack/compose)

A modern, privacy-focused, and vibrant **Mastermind-style color code breaking puzzle game** built natively for Android using **Kotlin** and **Jetpack Compose (Material 3)**.

---

## 📸 Features

- 🎮 **Classic Code-Breaker Mechanics**: Deduce secret color code sequences using exact & partial match feedback pins.
- ⚡ **3 Difficulty Levels**:
  - **Easy**: 4 colors, 10 attempts
  - **Medium**: 4 colors with duplicates allowed, 8 attempts
  - **Hard**: 5 colors, 8 attempts
- 📊 **Statistics Tracking**: Track your total games, win percentage, winning streaks, and best attempt records stored locally.
- 🎨 **Persistent Theme Support**: Seamless support for Light Mode, Dark Mode, and System Default themes saved across launches.
- 🔊 **Sound & Haptics**: Interactive tap/win/loss sounds and feedback vibrations.
- 🔒 **100% Offline & Private**: Zero data collection, no account required, completely offline.

---

## 🛠️ Tech Stack & Architecture

- **Language**: [Kotlin](https://kotlinlang.org/)
- **UI Toolkit**: [Jetpack Compose](https://developer.android.com/jetpack/compose) with Material 3 Design
- **Architecture**: MVVM (Model-View-ViewModel) + StateFlow
- **Storage**: Android `SharedPreferences`
- **Build System**: Gradle with Kotlin DSL (`build.gradle.kts`)

---

## 🚀 Getting Started

### Prerequisites
- **Android Studio**: Jellyfish (2023.3.1) or newer recommended.
- **JDK**: JDK 17+
- **Android SDK**: Min SDK 24 (Android 7.0), Target SDK 34/35.

### Installation & Run

1. **Clone the repository:**
   ```bash
   git clone https://github.com/YOUR_USERNAME/ColorPuzzle.git
   cd ColorPuzzle
   ```

2. **Open in Android Studio:**
   - Open Android Studio and select **Open**.
   - Select the `ColorPuzzle` project directory.
   - Wait for Gradle sync to complete.

3. **Build & Run:**
   - Connect an Android device or start an emulator.
   - Click the **Run** ▶️ button in Android Studio or run via terminal:
     ```bash
     ./gradlew assembleDebug
     ```

---

## 📄 License

This project is open source and available under the [MIT License](LICENSE).
