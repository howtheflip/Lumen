# ROM formats recognized by Lumen Fork

This lists the local Android ROM scanner in build `2.1.1-fork.2`. Recognition
adds a library entry; playback also requires a compatible installed emulator,
core/BIOS where applicable, and that emulator's storage permissions.

| Console | Recognized folder names | Recognized extensions |
| --- | --- | --- |
| NES | `nes`, `famicom` | `.nes`, `.fds`, `.unf`, `.unif`, `.zip`, `.7z` |
| SNES | `snes`, `sfc`, `superfamicom` | `.sfc`, `.smc`, `.swc`, `.fig`, `.bs`, `.zip`, `.7z` |
| Nintendo 64 | `n64` | `.n64`, `.z64`, `.v64`, `.zip`, `.7z` |
| Game Boy | `gb` | `.gb`, `.zip`, `.7z` |
| Game Boy Color | `gbc` | `.gbc`, `.zip`, `.7z` |
| Game Boy Advance | `gba` | `.gba`, `.zip`, `.7z` |
| Nintendo DS | `nds` | `.nds`, `.zip`, `.7z` |
| Nintendo Switch | `switch`, `nx`, `nsw`, `nintendoswitch`, `banananative`, `peanutsnative` | `.nup`, `.nutshell`, `.nsp`, `.xci`, `.nsz`, `.xcz` |
| Nintendo 3DS | `n3ds`, `3ds` | `.3ds`, `.cci`, `.cxi`, `.3dsx`, `.app`, `.zcci`, `.zcxi`, `.z3dsx` |
| GameCube | `gc`, `gamecube` | `.iso`, `.gcm`, `.gcz`, `.rvz`, `.ciso` |
| Wii | `wii` | `.iso`, `.wbfs`, `.wad`, `.rvz` |
| PlayStation | `psx`, `ps1`, `playstation` | `.chd`, `.cue`, `.pbp`, `.m3u`, `.ccd`, `.iso`, `.img` |
| PlayStation 2 | `ps2` | `.chd`, `.iso`, `.cso`, `.gz` |
| PSP | `psp` | `.iso`, `.cso`, `.pbp`, `.chd` |
| Mega Drive | `megadrive`, `genesis` | `.md`, `.gen`, `.smd`, `.bin`, `.zip`, `.7z` |
| Master System | `mastersystem`, `sms` | `.sms`, `.zip`, `.7z` |
| Game Gear | `gamegear`, `gg` | `.gg`, `.zip`, `.7z` |
| Sega CD | `segacd`, `megacd` | `.chd`, `.cue` |
| Dreamcast | `dreamcast`, `dc` | `.chd`, `.cdi`, `.gdi` |
| PC Engine | `pcengine`, `tg16`, `turbografx16` | `.pce`, `.chd`, `.cue` |
| Atari 2600 | `atari2600` | `.a26`, `.bin`, `.zip`, `.7z` |
| Arcade | `arcade`, `fbneo`, `mame` | `.zip`, `.7z` |
| Neo Geo Pocket | `ngp`, `ngpc` | `.ngp`, `.ngc`, `.zip`, `.7z` |
| WonderSwan | `wonderswan`, `wonderswancolor`, `ws`, `wsc` | `.ws`, `.wsc`, `.zip`, `.7z` |

Names are case insensitive; spaces, hyphens, and underscores are removed before
matching folder aliases. Other folder names are skipped. Choose the ROM root
with these folders directly inside it, or choose a recognized system folder
itself. Inside a system folder, files are scanned through two subfolder levels.

Loose files in the selected ROM root are recognized only when their extension
uniquely identifies a console. ZIP/7z files require a recognized system folder;
the scanner does not inspect archive contents. Use one game per archive.

RetroArch handles archives for the cartridge systems; melonDS supports DS
ZIP/7z through its frontend interface. The 3DS ZCCI/ZCXI/Z3DSX formats are
Azahar's compressed formats. Generic ZIP/7z files are not enabled for 3DS or
disc-based consoles. CIA installation packages are not listed as playable ROMs.

If a discovered game has no recognized installed emulator, its install state is
Unknown. It appears under All games but is excluded by Installed. Built-in N64
launching currently uses RetroArch; built-in DS launching uses melonDS or
RetroArch. Other emulator apps can be assigned through Custom emulators.

Code path: SafTree.children reads document names and directory flags;
EmulationSource.scan determines the console from the folder (or unique loose
extension); collect checks Emulation.isGameFile against EmuSystem.extensions;
entry calls resolveEmulator, whose EmulatorLaunch.opens check applies emulator
format restrictions. The extension registry in PcFolderScan is for a remote PC
host and is not used to scan Android ROM folders.
