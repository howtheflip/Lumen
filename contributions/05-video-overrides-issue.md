# Override a game's preview with a local video or YouTube link

Automatic preview matching can select a remake or another title. Lumen's YouTube fallback searches by game name, not console, and currently offers no per-game video correction.

Requested UI: Game options > Preview video, with From device, YouTube link, Next automatic result, Choose Steam trailer when available, and Use automatic video. The player should be able to correct a preview once and keep the choice across refreshes and app updates.

Proposed behavior:

- A user override wins over automatic previews for that game only. Resetting restores the normal selection.
- From device uses Android's document picker with a retained read grant, or an explicitly documented internal copy. Handle removable storage and missing files without losing the user's library.
- YouTube link accepts validated youtube.com/youtu.be links or video IDs; continue using the official embed. No stream extraction.
- Store overrides independently of scraped metadata so refreshing artwork cannot overwrite them. Keep existing database compatibility unless a migration is explicitly needed.
- Respect trailer autoplay, sound, download consent, and reduced-motion settings. A local file should work offline and should not trigger a YouTube request.
- Update backup/restore semantics and privacy text; a content URI permission cannot be transferred to another app/device by JSON alone.
- Future ES-DE media import can populate local previews after explicit folder selection. A separate automatic-matching improvement can use console context and explicit candidate selection.

ES-DE reuse is now the preferred first source for ROM previews when the user already has scraped clips. Match by console and relative ROM basename/path within the selected media tree, not by display title alone. Modern ES-DE media may be stored by folder/file conventions without explicit video paths in gamelist.xml. Reuse files in place when possible, retain Android folder permissions, and fall back gracefully when external storage is absent. Direct ScreenScraper integration is a separate provider feature; it is not needed merely to play the existing ES-DE files.

Current behavior, confirmed from source: ROM metadata matching deliberately uses console-restricted IGDB searches, rather than Steam title matching. If the collected metadata has no trailer, the fallback YouTube search uses only the title. A selected YouTube ID can be reused for about 30 days; Refresh screenshots is not a next-video action. Steam video data comes from the matched Steam app's store details; a manual-match repository method exists but is not exposed as a video selector in the UI.

The YouTube embed already requests controls=0. The removed 1.16 CSS and 1.06 Compose zooms were explicitly intended to crop its UI; fitting the whole player makes the remaining startup overlays visible again. There is no guaranteed clean immediate playback through the exposed embed settings. A longer artwork hold is a separate optional tradeoff (later video reveal); local previews avoid YouTube's interface entirely.

Timing clarification: see 07-preview-timing.md. The existing dwell timer runs
before player startup, so it does not overlap YouTube's startup period. The
documented embed rules also make hidden autoplay/covering the playing player
unsuitable for an upstream solution. Use prepare-during-dwell for native
Steam/local videos; do not promise the same masking behavior for YouTube.

Tests should cover link validation, persistence, priority and reset, missing files, no network for local choices, and controller access to all choices. This is a proposal only; manual overrides are not implemented in fork.4.
