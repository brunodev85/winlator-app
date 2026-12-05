# WCP integration findings from Winlator skyNET source

This is a source-level comparison, not a port and not a claim that WCP is
compatible with this repository yet.

## Upstream implementation inspected

Repository: https://github.com/skynetigor/Winlator-skyNET

Relevant source:
- `app/src/main/java/com/winlator/cmod/core/ProtonPackageManager.java`
- `app/src/main/java/com/winlator/cmod/xenvironment/ImageFsInstaller.java`

The upstream package manager identifies Proton packages by runtime identifier
and metadata, including the package filename, byte size, direct download URL,
and SHA-256. It exposes a distinct Proton installation directory under
`opt/<identifier>`. Its installer calls `TarCompressorUtils.extract` first
with Zstandard and then with XZ. Therefore, the `.wcp` extension alone does
not define the compression algorithm; the actual archive stream must be
validated before extraction.

The selected release is registered upstream as:
- identifier: `exp-cachyos-11.0-20261005-x86_64`
- type: Proton
- version code: 3
- size: 60,715,604 bytes
- SHA-256: `36de3c0418ac93267ff1df1cdca911b2c725bd8ad6af5b0c664659c2387296f7`

The release notes state that this x86_64 build targets Android bionic and
Box64, and that its x86_64 ELF files use `/system/bin/linker64`. The same
notes report successful prefix initialization and launching a game on one
Samsung Galaxy Z Fold8 Ultra using Winlator skyNET 2.0.0 and Box64 0.4.4.
They explicitly say other devices, games, audio, graphics, and 32-bit games
were not comprehensively tested.

## Additional launch-path inspection

The upstream `WineInfo` model resolves installed runtime identifiers to `opt/<identifier>` and distinguishes `x86_64` from `arm64ec`. Its `GuestProgramLauncherComponent` builds the runtime `PATH` from `ImageFs.getWinePath()/bin`, adds Proton-related environment defaults, and launches non-ARM64EC guests through Box64. The upstream `ImageFsInstaller.installWineArchive` extracts into `opt/<identifier>` using Zstandard first and XZ as fallback.

The inspected launcher source does not, by itself, document a complete WCP `profile.json` schema or prove how the selected CachyOS package's `prefixPack.txz` is consumed. A safe port still needs the exact package contents and the full call chain that selects the Wine/Proton profile and initializes the prefix. This gap is why the WCP importer remains disabled.

## Implications for this repository

1. Keep the current standalone Wine `.tzst` path unchanged.
2. Add WCP as a separate Proton package format and runtime type workflow.
3. Verify the exact SHA-256 and size before extracting.
4. Detect supported compression from the archive stream (Zstandard or XZ);
   do not infer it from the filename.
5. Reuse the upstream concepts of a dedicated Proton install directory and
   prefix archive, but implement extraction with this repository's stricter
   path, link, file-type, and resource-limit validation.
6. Port only after inspecting the exact WCP `profile.json` and the upstream
   launch/runtime selection code. The package manager alone does not provide
   enough information to reproduce launch environment, Box64 variables,
   Proton paths, or prefix creation.
7. Keep the runtime hidden from the launchable picker until its Proton adapter,
   prefix creation, and startup tests pass.

## Validation boundary

The upstream report is useful evidence that this package can start on one
specific device/configuration. It is not evidence that it starts on the
Infinix Hot 50 4G / MediaTek Mali target. Device validation remains required.

This document complements `WCP_COMPATIBILITY.md`; it does not enable WCP
import or change application code.
