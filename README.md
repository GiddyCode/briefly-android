# Briefly
[![Android CI](https://github.com/GiddyCode/briefly-android/actions/workflows/android.yml/badge.svg)](https://github.com/GiddyCode/briefly-android/actions/workflows/android.yml)
![Android API 26+](https://img.shields.io/badge/Android-26%2B-00665C)
![Kotlin 2.1.20](https://img.shields.io/badge/Kotlin-2.1.20-553399)

A native Android reader for a fictional city news desk. Scroll for earlier stories, open the full text and save a favourite. Every downloaded story lives in Room, including stories you never bookmarked. The Saved tab filters that same collection.

Gideon Ogbonna · [Portfolio case study](https://gideonogbonna.dev/projects/briefly/) · [GitHub](https://github.com/GiddyCode)

## Pocket Press
A small illustrated newspaper for a patchy connection. The front page gives one story room to breathe. The same print follows a story into the reading view and the collection. Folded corners mean bookmarked. Every displayed story is already available offline.

The APK includes 31 AI-generated editorial illustrations and a bird mascot. The app chooses art locally by edition, headline or category. No image service or API key is involved. [Design rationale and trade-offs](DESIGN.md).

## Try it
Use JDK 17, Python 3.9+, Android SDK 35 with build tools 35.0.0, platform-tools and an Android emulator (API 26+). Set ANDROID_HOME and put platform-tools on PATH. Gradle needs access to Google Maven and Maven Central. No keys or accounts.

```sh
python3 wire.py
```

Keep that terminal open. From the project root in another terminal with one emulator running:

```sh
adb devices
./gradlew installDebug
adb shell am start -n dev.briefly/.MainActivity
```

The emulator reaches the local fixture through 10.0.2.2. On an authorized USB phone use `adb reverse tcp:8765 tcp:8765` and `./gradlew installDebug -PwireHost=127.0.0.1` instead. USB forwarding can survive airplane mode. Remove the reverse mapping for offline checks and restore it before enabling Wi-Fi again.

Use a fresh install for a demo. Save the ferry story, return to Saved and reopen it without connectivity. Run `mkdir -p work && touch work/publish` to expose the nineteenth story. Restore connectivity. The next successful head sync adds the footbridge story. Move the flag aside and use a fresh emulator to reset. Capture a screen with `adb exec-out screencap -p > screen.png`.

## Engineering
Compose and StateFlow present Room-backed Paging 3 lists. Retrofit coroutines load full pages. Hilt shares one repository between the ViewModel and WorkManager. See [architecture and decisions](ARCHITECTURE.md), [tests](TESTING.md), [gate report](EXECUTION_GATE_REPORT.md) and [security](SECURITY.md).

With the server running, use `./gradlew testDebugUnitTest lintDebug connectedDebugAndroidTest` on a clean target. GitHub Actions starts its own server. Generate a debug APK with `./gradlew assembleDebug`. The local wire is development-only. For distribution first replace it with an HTTPS endpoint, remove cleartext exceptions, review permissions, bump versionCode and run the gate again. Generate an unsigned bundle with `./gradlew bundleRelease`, sign using Android Studio with a private upload key outside Git and use an internal testing track only after authorization.

Backlog: support corrected articles, define cache eviction that preserves bookmarks, test larger data sets and additional Android versions. No open-source license has been selected.

## Emulator captures and portfolio
<img src="evidence/feed.png" width="225" alt="Latest city stories"> <img src="evidence/offline.png" width="225" alt="Saved ferry story open in airplane mode"> <img src="evidence/saved.png" width="225" alt="Folded corner on a saved story">

[Case study](CASE_STUDY.md) · [Performance](PERFORMANCE.md)
