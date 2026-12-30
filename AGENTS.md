# Briefly maintenance
* Read ACCEPTANCE_CRITERIA.md, STATUS.md and EXECUTION_GATE_REPORT.md first. Keep the single app module and Kotlin sources under app/src/main/java/dev/briefly. Use four spaces and Android Studio formatting. Commit focused changes such as fix: preserve cursor on failed append.
* Treat Room as the only source for visible articles. Keep local saves separate. Preserve coroutine cancellation, mutex scope and exclusive cursor ordering. Add migrations and disk tests for schema changes. Maintain wire.py and checks/wire_check.py together.
* Run ./gradlew assembleDebug testDebugUnitTest lintDebug, then TESTING.md on a disposable emulator with the local server. Refresh Gradle locks with --write-locks only after intentional dependency changes. Review generated schema diffs.
* Never check in local.properties, secrets, user data, signing files or debug database dumps. Do not expose the fixture outside loopback. Avoid real device connectivity changes without consent.
* Update the report, status and relevant docs after behaviour changes. Keep pending checks explicit. Never fabricate device behaviour, metrics, screenshots or career claims.
