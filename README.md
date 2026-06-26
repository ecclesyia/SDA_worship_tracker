# SDA Worship and Books Tracker

A premium, fully offline-capable Android application built with **Kotlin** and **Jetpack Compose** designed to help Seventh-day Adventists track church worship services and manage reading progress for spiritual books (such as Ellen G. White writings, hymnals, and devotionals).

---

## 🌟 Key Features

### 1. Devotional Dashboard
* **Sabbath Greeting**: Displays a custom "Happy Sabbath!" greeting on Saturdays.
* **Daily Inspiration**: Shows a rotating collection of inspiring quotes and scripture verses.
* **Next Service Card**: A quick-glance preview of the upcoming planned worship service.
* **Active Reading Tracker**: Shows your current book cover, page progress bar, and a quick `+1 Page` button to log pages easily.
* **Stats Counter**: Quick cards displaying the total number of worship services logged and books finished.

### 2. Worship Log
* Track past and upcoming services chronologically.
* Plan sermon titles, speaker names, scripture readings, special music, and link hymns.
* Full sermon note-taking editor to log notes during sermons.
* Search functionality to filter services by sermon title, speaker, or scripture passage.

### 3. Library Tracker
* **Reading Tabs**: Group books by status: *Reading*, *To Read*, and *Completed*.
* **Premium Virtual Book Covers**: Books are rendered as simulated 3D covers colored with unique gradient brushes matching their categories (*Spirit of Prophecy*, *Devotional*, *Theology*, etc.).
* **Reflection Logger**: Save your personal study notes and reflections for each book.
* **Quote Highlight Collector**: Log inspiring quote snippets matched to their page number.

### 4. Interactive Hymnal
* Search the pre-populated standard hymnal database by hymn number, title, or lyric keywords.
* Toggle hymns as favorites for quick access.
* **Premium Font Resizer**: Adjust font size dynamically in the lyrics reader (from 12sp up to 32sp) for easy reading in varying sanctuary lighting.

---

## 🛠️ Architecture & Tech Stack

* **Language**: Kotlin 2.3.x
* **UI Framework**: Jetpack Compose (Material 3)
* **Local Storage**: Room Database 2.8.x (with KSP compiler) for local-only, secure offline caching.
* **Navigation**: Jetpack Navigation 3 (Modular/Serializable type-safe routing)

---

## 🚀 Getting Started

### Prerequisites
* Android Studio (Koala/Ladybug or newer recommended)
* JDK 17

### Building the Project
To compile the debug APK, run:
```powershell
# Windows
.\gradlew.bat assembleDebug

# macOS/Linux
./gradlew assembleDebug
```

### Running the App
To run the app directly on a connected device or emulator:
```bash
android run
```
