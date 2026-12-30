# How a story reaches the reader

```mermaid
flowchart LR
  UI[Compose] --> VM[Reader]
  VM --> Pager --> Feed
  Worker[SyncWorker] --> Repository
  Feed --> Repository --> Wire[Retrofit GET /stories]
  Repository --> Room
  VM -->|save or remove| Room
  Room -->|PagingSource and Flow| UI
```

The Hilt application owns one Repository and supplies it to the default WorkManager worker through Application context. Reader keeps the tab and selected ID in SavedStateHandle StateFlows. Compose collects while started, keeps a scroll position per tab and observes article and saved state by ID. ViewModel scope caches paging streams across rotation. A cancelled call propagates cancellation. Only the network mediator can fail while displaying cached pages. Saved has no mediator.

## ADR 1 · Keep the cache authoritative
Serving network lists directly would require merging transient UI results with disk on each retry. Instead Room persists complete immutable Story rows and separate Saved IDs. Primary keys provide ordered lookup and uniqueness. IGNORE makes a repeated insert harmless. The DAO inserts one list per Room transaction. The UI can always read committed pages. This assumes no corrections or deletions and accepts unbounded storage for the small wire.

## ADR 2 · Use the stored range as the cursor
Offset pagination can skip stories when a new headline appears. GET /stories returns up to six descending rows, before=N strictly older descending or after=N strictly newer ascending. The latter commits the nearest missing IDs first. A short page ends that direction. The database extrema double as restart checkpoints, avoiding a separate keys table. A singleton mutex serializes range selection through commit in this single-process app. A slow refresh can delay an append. Saves bypass that lock. This depends on a consistent, append-only server that never hides intermediate records.

## ADR 3 · Schedule persistent catch-up
A UI connectivity callback dies with the process. Schedule unique connected work on process creation plus a 15-minute periodic fallback. WorkManager controls timing and retry backoff. If initial work already succeeded before disconnection, a subsequent update may wait for periodic work or relaunch. Force-stopped apps require reopening. Work requests and foreground paging can both check the head, but the second reads the latest committed cursor. No continuously running service.

## ADR 4 · Local editorial illustrations
Artwork.kt resolves drawable IDs from the immutable Room story. This keeps the same art across surfaces without image downloads or schema changes. Bundling increases APK size and limits variety. A future editable wire would need explicit versioned art IDs for long-term stability.
