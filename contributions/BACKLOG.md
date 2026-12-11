# Contribution stages

Target upstream: mattxslv/Lumen. Personal GitHub account: howtheflip.
No issues, comments, forks, or pull requests have been published from this checkout.
GitHub CLI is authenticated as `howtheflip`. See `../REQUESTS.md` for the
authoritative request checklist, local commit hashes, and submission status.

1. **ROM formats:** 01-rom-formats.patch and 01-rom-formats-pr.md. Focused existing-registry change, 22 targeted tests passed, and the contributor confirmed the fix on an Odin 3. Excludes personal fork branding and local notes. Run the repository checks before submitting; their current result is recorded separately when complete.
2. **Video sizing:** 02-video-fit.patch and 02-video-fit-pr.md. Independent change to the shared ExoPlayer trailer Surface. Fifteen targeted tests cover trailer backends, sizing, responsive YouTube embedding, and player lifecycle. Needs device verification with a visibly cropped console preview and a 16:9 PC preview.
3. **Home section visibility:** 03-home-visibility-issue.md. Shared across all layouts, as requested. Issue/proposal first because it changes settings, navigation, focus restoration, backup/restore, and explicit All-games workflows. Implementation is deliberately separate from the two bug fixes.
4. **ES-DE metadata and media:** import text/art/video from the existing scraped library, define local-versus-online precedence, keep SAF permissions and user art overrides. Larger issue/design first.
5. **Tile art:** user found that choosing a better source image fixes the immediate concern. No blanket crop/fit change planned; compare cover vs landscape assets before changing layout behavior.
6. **Custom themes/video presentation:** explore an ES-DE/CoinOPS-style layout separately from video aspect-ratio correctness. Importing a theme is broader than the current hard-coded Art Book implementation.
7. **DroidDeck/Xbox:** future catalog/streaming integration may require a public discovery/launch interface in DroidDeck. Separate cross-project design. Current installed-only filtering already exists in Lumen.

Already present in current upstream: multiple ROM roots, console filters, and NSZ/XCZ recognition. Recheck the user's installed version before filing these as missing features.

The upstream issue list includes #1 Customizable Main Hub and #2 Better Android Section Filtering; read their full discussions before creating a potentially overlapping visibility issue. The issue list was visible during review, but the full issue pages were unavailable through web access in this session.

Submission process:

- New focused performance patch: 04-platform-membership.patch / 04-platform-membership-pr.md. Its regression test demonstrates removal of repeated scans for a 600-ROM platform; all 92 targeted tests, build, and lint pass. Device navigation validation pending.
- Video correction options: 05-video-overrides-issue.md. Both local video and YouTube link were requested. This remains a proposal, with source priority, URI permissions, persistence, and automatic-reset behavior to implement separately.
- Full library transfer: 06-full-library-backup-issue.md. Include scraped metadata and artwork to avoid fetching a large library again. The existing official app must cooperate to export its private data; adding code only to the fork cannot unlock that storage.

- Done: signed into GitHub CLI as howtheflip and set a repository-local noreply identity.
- Create a personal fork and a separate branch per contribution. Keep the branding patch in the personal testing branch only.
- For each small bug, a focused PR with reproduction, tests, and device results is sufficient; an issue can be linked if it already exists. Use an issue first for the larger visibility and ES-DE designs, as CONTRIBUTING.md requests.
- Review the exact diff and validation results before publishing. New PRs should be drafts until device checks are complete.
