# Reproduce the gate
Use the environment in README and a fresh disposable emulator. Set ANDROID_SERIAL to its adb serial. Keep python3 wire.py running without work/publish. Commands run from repository root.

```sh
python3 checks/wire_check.py
./gradlew assembleDebug testDebugUnitTest lintDebug
./gradlew connectedDebugAndroidTest
./gradlew installDebug
python3 -u checks/device.py
```

The final script targets a 1080×2424 Pixel 9a emulator. It toggles airplane mode and restores Wi-Fi and cellular data, force-stops only Briefly, leaves the publish flag set and writes screenshots in work. Use a clean target with no saves or prior publication. Instrumentation can uninstall the app, so install again before the final script. For another run move work/publish aside and start a new disposable emulator.

* CursorTest exercises exclusive boundaries, reversed pages, invalid content, duplicates and termination on the JVM.
* StorageTest drives the actual mediator and disk Room instance with a deterministic Wire test double. It interrupts a multi-page catch-up and races four resumptions. This isolates cursor behaviour from OS scheduling.
* JourneyTest uses the local HTTP server, a real activity and Compose semantics to save, reopen and remove the ferry story.
* checks/device.py drives the visible Android UI, reads copies of the debug app's SQLite files including WAL and checks the WorkManager database for pending then successful work. This is version-specific diagnostic access. Keep it out of application code.

## Manual replication
1. Launch on a clean emulator. Open the ferry story and note the final sentence. Save, go back, scroll Latest to the rooftop rain story, then verify Saved contains the ferry.
2. Enable airplane mode, disable both Wi-Fi and mobile data and force-stop with `adb shell am force-stop dev.briefly`. Launch again from the icon. Open Saved and compare the final sentence. Check an unsaved article in Latest too.
3. Press Home, create work/publish and confirm no new request reaches wire.py while disconnected. Restore Wi-Fi and mobile data and disable airplane mode. Leave the app backgrounded. Watch for GET /stories?after=18 and inspect the news database using Android Studio Database Inspector. Expect 19 rows, 19 distinct IDs and one Saved record. Reopen twice and verify unchanged counts. Remove the bookmark and check the empty state.
4. Also check rotation, large system font and TalkBack focus and button names on target hardware. These supplemental checks are separate from the execution gate.

See EXECUTION_GATE_REPORT.md for observed outcomes. Generated local reports live under app/build/reports.

ArtworkTest checks editorial overrides, word matching and deterministic fallback variation. The device check also captures work/saved.png while disconnected. Compare the lead print across all three captures before updating public evidence.
