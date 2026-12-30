# Briefly · COMPLETE
29 December 2026 · Local Android 16 / API 36 Pixel 9a arm64 emulator, 1080×2424, macOS arm64, JDK 17, Gradle 8.12, SDK 35. Synthetic local news, real Android networking, Room and WorkManager. No physical-device claim.

## Reproduction
Use a fresh emulator, JDK 17 and the SDK setup in README. Start python3 wire.py in its own terminal. Ensure work/publish is absent. Substitute the serial printed by adb devices.

```sh
export ANDROID_SERIAL=emulator-5582
python3 checks/wire_check.py
./gradlew clean assembleDebug testDebugUnitTest lintDebug connectedDebugAndroidTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
python3 -u checks/device.py
```

The script changes networking on a disposable emulator and publishes a synthetic story. TESTING.md gives manual steps. Source filenames below resolve under app/src/main/java/dev/briefly. Tests live under app/src/test and app/src/androidTest. The [clean log](evidence/clean-run.txt) covers the build, installation and system test. [JUnit results](evidence/tests.txt) list case names, durations and suite counts.

ID | Requirement and implementation | Command or check | Observed evidence | Status
---|---|---|---|---
B | Build debug APK · app/build.gradle | ./gradlew assembleDebug | Clean build succeeded, 92 tasks including checks, 45 s | PASS
R | Launch native app · MainActivity.kt | adb install and checks/device.py launch | Cold start OK, newest headline visible in [capture](evidence/feed.png) | PASS
P | Page through feed · Feed.kt | checks/device.py scroll and StorageTest.pagination | [Wire log](evidence/wire.txt) shows exclusive boundaries. Reached last headline and 18 unique rows | PASS
S | Read and toggle bookmarks · MainActivity.kt and Articles | connectedDebugAndroidTest JourneyTest.bookmarkRoundTrip | Saved, reopened from Saved, removed and observed empty state | PASS
O | Read after disconnection and restart · NewsDb and Detail | checks/device.py airplane mode, force-stop and reopen | Both runs matched all 240 characters and retained saved ID 18. [Offline capture](evidence/offline.png) | PASS
W | Resume pending sync · Briefly.kt SyncWorker | checks/device.py job and snapshot | Work state changed from enqueued to succeeded while backgrounded. New story stored before reopening in both runs | PASS
D | No duplicate records · Repository.download and Articles.insert | checks/device.py replay | 19 rows, 19 distinct IDs and bookmark 18 retained after relaunch | PASS
T1 | Pagination automation · validate and Feed.load | testDebugUnitTest and connectedDebugAndroidTest | Three CursorTest checks and Room pagination test passed, including terminal replay | PASS
T2 | Cache automation · NewsDb | connectedDebugAndroidTest StorageTest.diskReopen | Full row and bookmark survived closing and reopening disk DB | PASS
T3 | Sync automation · Repository and SyncWorker | connectedDebugAndroidTest StorageTest.interruptedCatchUpAndConcurrentReplay and checks/device.py | Interrupted at 20, recovered through 28 with four callers. Independent OS recovery also passed | PASS

## Measurements and audit
Three JVM and four instrumented tests, zero failures, errors or skips. Two device checks exited successfully. From network restoration commands to observing worker success took 2.66 s and 2.69 s. Offline cold launch TotalTime was 1,210 ms and 1,136 ms. Host loopback median 0.813 ms and p95 1.674 ms over 50 reads. [Method and limitations](PERFORMANCE.md) · [First device run](evidence/device-run-1.txt).

Resolved during verification: ambiguous Query import, missing edge-to-edge import, concurrent build output interference, missing network configuration attributes and a cold list positioning defect. Clean sequential verification used the generated Gradle dependency lock. No known unresolved gate defect or blocked mandatory check. Lint reported [zero errors and 15 warnings](evidence/lint.txt) about target API, dependency versions and backup policy. Gradle reports deprecated features ahead of version 9.

The development wire accepts only local synthetic use. The feed assumes immutable articles. Android controls background timing. The periodic fallback was not separately observed over a full interval. No release signing, physical phone, TalkBack or large-font validation. Recommended next check is TESTING.md on a physical phone with battery restrictions and accessibility enabled before recording a portfolio demo.

## Hosted verification · 30 December 2026
[GitHub Actions](https://github.com/GiddyCode/briefly-android/actions/runs/52767669602) passed the debug build, JVM tests, lint and connected Android tests on the API 35 emulator. The separate airplane-mode recovery check above ran locally.

## Pocket Press · 30 December 2026 · PASS
The earlier results above describe the original build. Repeated the TESTING.md sequence on a fresh API 36 emulator. Debug build, six JVM tests (including three ArtworkTest cases), four connected tests and lint passed with 15 warnings. Restored the original Saved empty-state sentence after JourneyTest detected a copy regression. No test was relaxed. All ten gate criteria remain satisfied. The [run log](evidence/pocket-press.txt) shows identical text after offline restart, 3.43 s to observe recovery and 19 distinct rows with one bookmark after replay. Inspected feed, saved and offline PNGs for the shared ferry print. Physical accessibility and comprehension remain untested.
