# GERTIE-PT 🏕️
**Scout Camp Administration, Scoring & Program Management System**

**GERTIE-PT** is a modern Android application built for Scouting camp administration, live jury scoring, weighted leaderboards, program scheduling with automated reminders, mealbox management, and multi-camp edition administration (Based on the Regional Scouting Competitions / RSW from the Dutch Scout region Noord-Veluwe & Flevoland).

---

## ✨ Features

* 🗳️ **2-Stage Jury Scoring System:**
  * **Stage 1 (Jurymomenten):** Overview cards per jury moment with live progress badges.
  * **Stage 2 (Scoring View):** Focused scoring view displaying only the aspects for the selected jury moment.
  * **Batch & Single Saving:** Supports individual patrol saving or bulk saving per moment.

* 🏆 **Weighted Leaderboard & RSW Key (`Sleutel`):**
  * Official RSW weighted score calculation scaled to **1337 max points** across customizable category percentage weights.
  * **Manual Recalculation:** High-performance background calculation thread (`Dispatchers.Default`) with progress indicator.
  * **Transparent Timestamps:** Displays exact timestamp of the last calculated leaderboard state.

* 📅 **Program Schedule & 15-Minute Reminders:**
  * Interactive schedule with team filtering (*Spelteam*, *Kookstaf*, *Subkampleiding*, etc.).
  * **Dual Reminders:**
    1. **In-App Banners:** Live notification cards appearing at the top of the screen when a program item is starting within 15 minutes.
    2. **Android Push Notifications:** High-priority system notification channel with vibration and sound.

* 👥 **Patrols & Deelnemers Management:**
  * **Multi-File CSV Importer:** Upload one or multiple RSW `.csv` registration forms simultaneously to parse patrols, mealboxes, contact persons, and scout participants.
  * **Medical & Diet Notes:** Quick access to allergies, medical notes, diet preferences, and subcamp groupings.

* 🍳 **Kitchen Staff Dashboard:**
  * Subcamp mealbox pairing and aggregated overview of diet requirements (vegetarian, gluten, lactose, halal).

* 🛡️ **Multi-Edition Admin Panel:**
  * **Multiple Camp Editions:** Manage multiple camp years/editions (e.g. *RSW 2027*, *RSW 2028*) with deep edition deletion via atomic write batches.
  * **Role-Based Access Control:** Fine-grained permission toggles per team role.
  * **CSV Importers:** Program schedule and patrol batch importing.

* ⚡ **Offline-First Realtime Sync:**
  * Powered by Firebase Firestore with persistent local cache.
  * Instant offline loading on cold starts with automatic background delta synchronization.

---

## 🛠️ Architecture & Tech Stack

* **Language:** 100% Kotlin
* **UI Framework:** Jetpack Compose with Material 3 Design
* **Architecture:** MVVM (Model-View-ViewModel) + StateFlow & Coroutines
* **Database & Sync:** Firebase Firestore with persistent offline caching
* **Build System:** Gradle with Version Catalogs (`libs.versions.toml`) & AGP 9.5.1
* **Compatibility:** Android 8.0 (API level 26) and higher

---

## 🚀 Getting Started

### Prerequisites
* Android Studio (Ladybug 2024.2.1 or newer recommended)
* JDK 17 or higher
* Android SDK 35+

### Setup
1. Clone the repository:
   ```bash
   git clone https://github.com/your-username/Gertie.git
   ```
2. Place your `google-services.json` configuration file into the `app/` directory.
3. Open the project in Android Studio.
4. Sync Gradle and run the `:app:assembleDebug` task or launch directly onto an emulator/device.

---

## 📄 License & Attribution

Developed for Scouting Regionale Scouting Wedstrijden Noord-Veluwe Flevoland (#RSW_NVF). All rights reserved.
