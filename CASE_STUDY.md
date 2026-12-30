# Briefly | Keeping the last edition readable
Gideon Ogbonna · Independent Android project

A commuter can lose coverage between choosing a headline and opening it. A feed that caches only previews leaves that reader stranded. Briefly downloads the body with the headline and lets readers keep a separate list of favourites.

## The consistency problem
Background updates and scrolling both change the visible collection. If the feed used page numbers, a new headline could shift the boundary of an older page. If an update replaced a combined article and bookmark record, it could undo a local action.

I chose a small append-only city wire with monotonically increasing IDs. The Kotlin repository asks for older rows below the minimum ID and new rows above the maximum. New stories arrive in ascending order during catch-up. If a request fails after the first batch, that committed maximum is a safe place to resume. Hilt shares the repository across a Paging 3 mediator and WorkManager. Room transactions and primary keys protect stored data. A separate Saved table gives the user control over bookmark changes.

## What the tests revealed
The first cold-start check found an unexpected mid-feed position. I removed the empty list footer and widened the initial local paging window. The same check then found the ferry headline at the top without scrolling. The [feed capture](evidence/feed.png) and [offline detail](evidence/offline.png) show the actual emulator.

Three JVM tests cover response validation. Four Android tests cover Room, paging, interruption and the Compose journey. An additional system check compared 240 characters across an offline process restart. On the first successful Android 16 run, the worker finished within the 2.66-second observation interval following network restoration commands. The database grew from 18 to 19 distinct stories and retained the bookmark through replay.

## Boundaries
The exercise demonstrates Kotlin concurrency, native lifecycle handling, local persistence and reproducible device testing under controlled conditions. Loopback and an emulator cannot predict field latency or vendor battery restrictions. A real publisher would need an HTTPS feed and a revision protocol. Storage eviction would also need durable cursor state to avoid gaps. See [measurements](PERFORMANCE.md) and [decisions](ARCHITECTURE.md).

## Designing the reading experience
The most important distinction in Briefly is between “I can read this offline” and “I want to find this again.” The first is automatic. The second is a reader’s choice. I made availability explicit above the feed and gave saved stories folded paper corners. The article keeps its illustration when opened, while the bottom navigation disappears to leave room for reading. [Design decisions and trade-offs](DESIGN.md).
