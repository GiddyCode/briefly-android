# Development API timing
With python3 wire.py serving 18 fictional stories on macOS 26.6 arm64, Python 3.13.1, run python3 checks/wire_check.py. After contract requests, 50 sequential loopback requests fetched and decoded the first six records. perf_counter_ns includes opening the connection, JSON parsing and extracting IDs. Median 0.813 ms, nearest-rank p95 1.674 ms. This single local run does not measure internet latency, phone rendering or Android database performance. The six-row limit bounds normal page sizes. No baseline comparison or speedup claimed.

## Native system check
Run checks/device.py as described in TESTING.md. First successful run on a disposable Pixel 9a API 36 arm64 emulator, software graphics, debug APK and local development wire. Android am start -W reported cold TotalTime of 1,888 ms for the empty install, 1,210 ms for the cached offline launch and 1,527 ms after the update. Each is one sample in a different state. These timings do not establish a causal cache benefit or time to readable content.

The host monotonic timer started immediately before disabling airplane mode and ended on observing WorkManager SUCCEEDED. The 2.66 s sample includes networking commands, scheduling and approximately one-second polling. The app was backgrounded, with 18 rows and one bookmark before reconnect and 19 rows with the same bookmark afterward. See evidence/device-run-1.txt. There was no controlled baseline or physical-device benchmark.

A second clean run recorded 2,583 / 1,136 / 1,191 ms in the same launch order and 2.69 s to observe background completion. See evidence/clean-run.txt. Two trials are descriptive only.

Pocket Press rerun (same protocol, API 36) recorded 4,025 / 2,183 / 2,997 ms cold launches and 3.43 s to observe recovery. Debug APK increased from approximately 9.9 to 16 MiB with bundled artwork. No controlled startup comparison.
