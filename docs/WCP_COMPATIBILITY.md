# Experimental WCP runtime compatibility audit

This document records the compatibility boundary for the CachyOS Wine 11 Android
package published by the third-party Winlator skyNET components project. It is
not an enablement switch: WCP packages remain rejected by the current importer
until the dedicated Proton adapter and prefix workflow are implemented and tested.

## Audited release

- Release: `proton-cachyos-11.0-20261005`
- Package: `exp-cachyos-11.0-20261005-x86_64.wcp`
- Download: https://github.com/skynetigor/winlator-skynet-components/releases/download/proton-cachyos-11.0-20261005/exp-cachyos-11.0-20261005-x86_64.wcp
- SHA-256: `36de3c0418ac93267ff1df1cdca911b2c725bd8ad6af5b0c664659c2387296f7`
- Published size: 60,715,604 bytes
- Runtime type in the source app: Proton, version code 3
- Intended guest architecture: x86_64 through Box64
- Android userspace: bionic; the release notes explicitly say the stock Linux CachyOS build does not start in Winlator and this package was rebuilt for Android.

Do not select the ARM64EC asset for this project. The x86_64 asset is the only candidate aligned with this project's Box64 path.

## Known package contents

The release notes describe a package containing:

- `profile.json`
- `bin/`
- `lib/`
- `share/`
- `prefixPack.txz`

The release notes also identify Android's `/system/bin/linker64` as the ELF interpreter
for its x86_64 Wine binaries, and report x86_64 ELF executables/libraries. This is
not interchangeable with the current standalone Wine archive layout.

## Why the current importer must reject it

The current `RuntimePackageInstaller` accepts a Zstandard-compressed tar archive
(`.tzst`) and requires `bin/wine`, a validated x86_64 Wine entry point, and a
non-empty `container-pattern.tzst`. The WCP release instead supplies a Proton
profile and `prefixPack.txz`; the release notes do not document the complete
`profile.json` schema or all launch-time environment requirements.

Renaming `.wcp` to `.tzst`, extracting it as a standalone Wine package, or
synthesizing a `container-pattern.tzst` would be unsafe and can produce a runtime
that appears installed but cannot initialize a container.

## Required implementation before enabling import

1. Inspect the actual WCP archive and validate its checksum before parsing.
2. Define a strict, versioned parser for `profile.json`; reject unknown or missing
   required fields rather than guessing executable paths.
3. Safely extract only regular files/directories and validated symlinks; reject
   traversal, absolute paths, hard links, device nodes, duplicate normalized paths,
   and archive expansion beyond configured limits.
4. Validate the runtime's Android x86_64 ELF interpreter, ELF machine, executable
   entry points, and every required library directory.
5. Add a Proton-specific runtime descriptor/launcher adapter. Do not route it
   through the existing Wine-only `RootFS.setWinePath` path.
6. Add a dedicated `prefixPack.txz` installation and container-creation flow.
   Keep the prefix tied to the runtime version and never silently substitute the
   built-in Wine prefix.
7. Add unit tests with synthetic WCP fixtures for malformed profile data,
   traversal, invalid ELF architecture/interpreter, missing libraries, and
   interrupted installation.
8. Run CI, then test container creation and startup on the target Android device.
   Until device testing succeeds, mark the runtime experimental.

## Current status

- Existing `.tzst` standalone Wine import: supported.
- WCP import: not supported.
- Proton launch adapter: not implemented.
- WCP prefix installation: not implemented.
- Device validation on Infinix Hot 50 4G: not performed.

Source of package metadata and compatibility notes:
https://github.com/skynetigor/winlator-skynet-components/releases/tag/proton-cachyos-11.0-20261005
