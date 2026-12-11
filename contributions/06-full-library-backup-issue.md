# Export and restore scraped library metadata and artwork

The existing JSON backup restores settings and user library flags, but a second
installation must fetch the same metadata/artwork again. This is costly for
console libraries with hundreds of games.

Proposed optional library archive:

- A versioned manifest with game identifiers, metadata, provider matches,
  selected trailer IDs/URLs, and the existing settings/user-state backup.
- Downloaded artwork from files/art and manually selected artwork from
  files/user_art, stored under archive-relative paths.
- On restore, rewrite local media references to the receiving app's storage,
  merge records transactionally, preserve history/profiles, and handle missing
  games/storage without erasing existing data. Validate archive paths and sizes.
- Optional direct-video cache migration only if the player cache can be copied
  consistently and usefully; it consists of playback cache data, not necessarily
  complete standalone movies. YouTube videos themselves are not downloaded into
  this managed cache, so their stored IDs and metadata can transfer but not an
  offline movie file.
- Keep account credentials, Android Keystore material, tokens, and transferable
  permission claims out of the archive. Folder grants must be reselected.
- Show archive scope/size before exporting; allow metadata/art without videos.

Current primary-user storage roots are normally
`/data/user/0/dev.odinportal.lumen.home/` (official) and the same package name
with `.dev` appended (our fork). Main data locations are databases/lumen.db,
files/art, files/user_art, and cache/trailers. They are private to each app.

Important migration limit: adding an importer/exporter to the fork cannot make
it read an existing official installation's private files on stock Android. The
official app needs to provide a suitable export or explicit sharing interface.
The current public backup does not include scraped metadata/artwork. Future
updates installed over the same fork preserve the fork's own existing storage.

This document is a feature proposal, not an implemented export option.
