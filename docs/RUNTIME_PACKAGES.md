# External runtime package format

Winlator's built-in Wine remains the default and fallback runtime. Optional x86_64 runtime archives are stored outside the APK.

## Directory layout

```text
<installed-wine-dir>/runtimes/
  wine-11-x86_64.tzst
  wine-11.runtime.properties
```

## Metadata

Each package has a sibling `.runtime.properties` file:

```properties
id=wine-11-x86_64
name=Wine 11 (x86_64)
type=WINE
architecture=x86_64
package=wine-11-x86_64.tzst
sha256=<64-character SHA-256 digest>
```

Supported descriptor types are `WINE`, `PROTON`, and `GE_PROTON`. The catalog accepts only `x86_64` packages. Package filenames must be simple `.tzst` filenames in the runtime directory, and the SHA-256 digest must match before a package is listed.

## Installer status

`RuntimePackageInstaller` now provides a separate installation path for standalone `WINE` packages. It rechecks SHA-256 before extraction, stages the package, rejects path traversal, absolute paths, hard links and special tar entries, defers symbolic-link creation until regular files are extracted, validates that the package contains a 64-bit Wine executable, and only then activates the installed directory.

The installer deliberately rejects `PROTON` and `GE_PROTON` descriptors. Those distributions need a dedicated compatibility/launch adapter and must not be treated as drop-in Wine directories. The expected archive layout is either `bin/wine` or `bin/wine64` at the archive root, or inside one top-level directory.

## Container selection persistence

Containers persist an optional `runtimeId` field. Existing container files without this field are interpreted as `builtin-wine`, so their existing `wineVersion` behavior is unchanged. Duplicating a container copies its runtime selection. If a saved external runtime id is not present or fails validation, the catalog resolver safely returns built-in Wine.

**Integration status:** RootFS now reads the active container's `runtimeId` and routes Wine's executable search path to an already-installed, checksum-validated standalone `WINE` runtime when its 64-bit executable is present. Invalid, missing, and unsupported selections retain built-in Wine. This is launch-path routing, not complete runtime lifecycle integration: there is no runtime picker yet, no runtime-specific prefix/container-pattern generation, and no Proton/GE-Proton adapter. Existing prefixes may need runtime-specific validation before changing Wine versions. No Wine 11 payload or checksum is bundled by this change.
