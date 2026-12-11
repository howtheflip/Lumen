# Lumen request checklist

Updated December 11, 2026. GitHub account: `howtheflip`.
Local branch: `codex/lumen-fixes`, based on upstream `c029306`.

**Submitted upstream: none.** No pushes, issues, or PRs have been made for this
work. GitHub searches also returned no issues or PRs by `howtheflip` in
`mattxslv/Lumen` when checked today. Draft text in `contributions/` is local only.

A checked, struck-through item means an implementation is committed locally.
It does **not** mean submitted, merged, or exhaustively device-tested. We will
add the issue/PR links when those actions actually occur. One commit per focused
change lets us cherry-pick each into a separate PR branch later.

## Implemented and committed locally

- [x] **R01** ~~Recognize ZIP/7z cartridge ROMs, including N64/GBA/DS archives.~~
  Commit `cacc504`. Confirmed by scanner tests and the user's Odin check.
- [x] **R02** ~~Recognize Azahar ZCCI/ZCXI/Z3DSX files.~~
  Same format-registry commit `cacc504`. The user confirmed the missing 3DS games appear.
- [x] **R03** ~~Preserve preview aspect ratio and remove forced video cropping.~~
  Commit `09494ec`. Covers direct streams and YouTube; startup interface remains R09.
- [x] **R04** ~~Remove repeated platform/collection membership scans for large libraries.~~
  Commit `ad70c3e`. A 600-ROM regression changes 540,900 stored-ID reads to 600.
  Device frame-time improvement still needs confirmation; remaining stutter is R16.
- [x] **R05** ~~Distinguish the test install as Lumen Fork and preserve it across fork updates.~~
  Commit `6aee568`. Personal debug branding; exclude from upstream bug-fix PRs.

## Requested, not implemented

- [ ] **R06 — Individual home-section visibility across all layouts.** Hide All
  games, Favourites/Recently played, Android/PC, sources, individual consoles,
  and unwanted duplicate sections without deleting games. Preserve focus,
  search, game moving, and a usable fallback. Local proposal:
  `contributions/03-home-visibility-issue.md`.
- [ ] **R07 — Per-game preview selection.** Select a local video file, paste a
  YouTube link, and reset to automatic selection. Keep choices across refreshes
  and app updates. Local proposal: `contributions/05-video-overrides-issue.md`.
- [ ] **R08 — More online preview choices.** Next automatic result, a candidate
  chooser, and Steam trailer selection when available. No such control is in
  the current app; this extends R07 rather than refreshing artwork repeatedly.
- [ ] **R09 — Cleaner YouTube startup.** Investigate supported ways to reduce
  startup controls without zooming/cropping again. A fully chrome-free instant
  embed is not guaranteed by the exposed API. Local/native clips avoid that UI.
- [ ] **R10 — Reuse the selected preview hold/dwell interval.** Prepare native
  Steam/local video while the user rests on a game, then reveal when both the
  hold and frame readiness are satisfied. The current timer waits before
  loading. Hidden YouTube autoplay is not the proposed upstream approach; see
  `contributions/07-preview-timing.md`.
- [ ] **R11 — Reuse ES-DE video clips.** Grant access to the media folder and
  match by console and ROM-relative path/name, avoiding duplicate downloads.
- [ ] **R12 — Import ES-DE text metadata and artwork.** Descriptions, release
  information, covers, backgrounds, logos, and screenshots; define local-media
  precedence and keep manual overrides. Current import only applies flags.
- [ ] **R13 — Improve automatic preview matching.** Add console/context and
  explicit choices to avoid remakes or similarly named games. The current
  YouTube fallback is title-based and keeps a selected result for about 30 days.
- [ ] **R14 — Full library export/import.** Transfer scraped metadata, provider
  matches, artwork, and usable video references/media rather than fetching
  everything again. Exclude credentials and handle path rewriting and folder
  grants. The existing official install needs an export/sharing capability;
  changing only the fork cannot read its private data. Local proposal:
  `contributions/06-full-library-backup-issue.md`.
- [ ] **R15 — Decide whether a System sort mode is still needed.** The original
  request was to sort/group ROMs by system. Console/platform navigation now
  exists upstream; a new System ordering mode has not been added by this work.
- [ ] **R16 — Profile any remaining large-library navigation stutter.** Measure
  console switching and tile navigation after R04. Investigate metadata update
  churn, image decoding, and player startup; add targeted nearby prefetch only
  if measurements support it. Do not treat R04 as an exhaustive performance fix.

## Exploratory ideas, not implemented or submitted

- [ ] **R17 — ScreenScraper integration.** Evaluate a console-aware gameplay
  video/metadata provider after local ES-DE reuse and manual preview choices.
- [ ] **R18 — ES-DE/CoinOPS-style custom layout or theme support.** Explore the
  marquee/video-focused presentation discussed in the earlier chat, separately
  from aspect-ratio correctness. Existing ES-DE themes cannot simply be loaded.
- [ ] **R19 — DroidDeck/Xbox catalog and cloud integration.** Investigate shared
  catalog/artwork and launch capabilities; may need changes to DroidDeck's
  public discovery and launch interfaces as well as Lumen.

## Existing upstream behavior or current workaround

- **R20 — Multiple ROM roots / Switch on internal storage.** Current upstream
  supports multiple folders and recognizes Switch dumps including NSZ/XCZ.
  Select the internal and external roots as appropriate; no new commit here.
- **R21 — DroidDeck installed-only view.** Current upstream supports installed
  state from the frontend export folder plus the Installed filter. No new
  installed-only filter has been implemented by this work.
- **R22 — Tile/background image cropping or incorrect artwork.** The user found
  that manually choosing a better source image fixes the immediate concern.
  No blanket cover-fit/layout change was added. Metadata/media reuse remains R12.

## Development and contribution status

- Source checkout, Java/Android build tooling, signed debug APK generation, and
  Odin testing workflow are in place. Future updates over the same fork keep
  its private data; the official and fork installs remain separate.
- GitHub CLI is authenticated as `howtheflip`; repository-local commit identity
  uses `368015269+howtheflip@users.noreply.github.com`. Global Git identity was
  not changed. No personal remote fork or upstream submission was created here.
- Final combined check before committing: 22 core plus 107 app targeted tests
  passed (129 total), APK build passed, and lint passed with warnings/no errors.
- Full-suite limitation: a previous full run encountered Quick Panel layout
  failures, one independently reproduced on untouched upstream. See
  `contributions/VALIDATION.md`; do not claim a clean full-suite run.
- Keep personal branding and planning documentation out of focused upstream
  code PRs. Larger feature proposals should be discussed in an issue first, as
  CONTRIBUTING.md requests. New PRs should start as drafts.
