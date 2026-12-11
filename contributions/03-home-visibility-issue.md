# Choose which home sections appear in every layout

I use an Odin 3 and would like to hide navigation sections I do not use: for example All games, Favourites, duplicate Android/PC sections, individual game sources, or individual consoles. The library should stay intact, and the choice should apply in Spotlight, Library, Shelf, and Art Book.

Art Book currently has all-or-nothing switches for source panels and console panels. The other layouts have tab ordering, but no corresponding individual visibility controls.

Proposed approach:

- A controller-accessible Home sections settings screen, with individual visibility switches for sources, built-in filters, consoles, automatic platforms, and custom collections/platforms.
- Store stable section identifiers in typed UI preferences, with the default showing existing sections. Include the selection in settings backup/restore and preserve existing choices when importing older backups.
- Keep navigation presentation separate from game discovery and source enablement. Hiding a section must not hide its games from search or delete data.
- Share the same visibility policy between the standard tab/filter navigation and Art Book's section builder; keep the existing broad Art Book source/console switches working.
- Handle an empty library, disconnected sources, a hidden current/start-up selection, and an attempt to hide the last usable section without leaving the home empty or losing controller focus.
- Preserve explicit flows that open All games internally: search results, Game options > Move, and returning from Art Book. These need tests before the feature is ready.

Would you prefer a shared Home sections screen, or another settings location/design? I can implement this as a separate contribution after the approach is agreed.

This is an implementation proposal; no visibility feature code is included in the ROM-format or video PR.
