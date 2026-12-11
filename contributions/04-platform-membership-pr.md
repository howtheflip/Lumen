# Index collection membership for large console libraries

Switching platform tabs in Spotlight filters the library through GameCollection.holds. Its linear scan compares every stored ID until a match, repeatedly splitting Steam-style IDs even for ROM-only collections. A 600-game console can therefore trigger hundreds of thousands of reads and temporary string/list allocations during navigation.

Build exact-ID and Steam-app-ID sets lazily per immutable collection. Membership queries then use indexed lookups, while equivalent GameNative/DroidDeck Steam copies still count as the same game. Collection copies receive fresh indexes. Persisted fields and game ordering do not change.

A regression test makes 1,200 membership queries against a 600-game ROM collection. It failed before the fix with 540,900 stored-ID reads (including initial warm-up); it passes after the fix with 600 reads total. Another test covers updates via copy and Steam-copy equivalence.

Device frame-time measurements are pending. This addresses a verified platform-filtering bottleneck, not every possible source of tile-navigation stutter. Final build/test results are recorded in VALIDATION.md.
