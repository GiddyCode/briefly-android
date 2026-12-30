# Pocket Press · Designing for a dropped connection

**Design question** — If someone sees a headline just before entering a tunnel, can they tell what will still work? The original list gave every headline similar weight and offered no persistent clue that full stories were already local. This was a design review, without participant research.

## Three decisions
1. **Give the eye a starting point.** The newest story gets a wide illustration and larger type. Following stories use small prints and hairlines. The lead position reflects publication order, without implying an editorial ranking. The trade-off is fewer visible headlines above the fold.
2. **Separate availability from intention.** Offline availability belongs to every displayed story. Saved is a personal collection, signalled by green paper and folded corners. Back and Save or Remove stay visible while reading. The fold is decorative. Explicit text keeps removal discoverable without requiring readers to learn a gesture.
3. **Keep the same visual landmark.** A ferry stays a ferry across feed, reading and Saved, including after process death. Artwork.kt uses immutable edition IDs, then whole English headline words, then a stable category choice. The bundled illustrations are AI-generated editorial art, never photographs or evidence of events. New stories can reuse art. Ambiguous headlines can be mismatched, and changing the lookup table in an update can change assignments.

## What to validate next
Ask someone to find an unsaved story offline, save another, then remove its bookmark and find it again. Observe where they hesitate and ask what they think the folded corner means. Check large type, TalkBack and reach on a phone. Emulator tests verify behaviour, not comprehension, preference or speed of reading.
