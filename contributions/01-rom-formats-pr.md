# Recognize archived cartridge ROMs and Azahar compressed games

Games such as `n64/Game.7z`, `nds/Game.zip`, and `3ds/Game.zcci` are skipped even though the configured emulators can open them. Extend the existing per-system extension lists to recognize ZIP/7z for cartridge systems and ZCCI/ZCXI/Z3DSX for Azahar. Archives still require a recognized system folder, and emulators handle decompression.

Regression tests cover mixed libraries, uppercase extensions, individual system folders, ambiguous loose archives, excluded disc-system archives, and preserved document paths through emulator selection. No database or launch protocol changes.

Validation: 22 targeted scanner/emulator-selection tests passed; debug APK built and signature verified. The contributor tested the fork on an Odin 3 and confirmed the missing games now appear. Playback of every listed format/core has not been tested. The full core suite passed (590 tests). APK build and lint passed (lint reports warnings, no errors). The combined full repository run reached 12 Quick Panel layout failures and was stopped; one failure was independently reproduced in an untouched export of upstream commit c029306. See VALIDATION.md.
