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

`RuntimePackageInstaller` now provides a separate installation path for standalone `WINE` packages. It rechecks SHA-256 before extraction, stages the package, rejects path traversal, absolute paths, hard links and special tar entries, defers symbolic-link creation until regular files are extracted, validates that the package contains a 64-bit Wine executable and a non-empty runtime-generated `container-pattern.tzst`, and only then activates the installed directory.

The installer deliberately rejects `PROTON` and `GE_PROTON` descriptors. Those distributions need a dedicated compatibility/launch adapter and must not be treated as drop-in Wine directories. The expected archive layout is either `bin/wine` or `bin/wine64` at the archive root, or inside one top-level directory.

## Container selection persistence

Containers persist an optional `runtimeId` field. Existing container files without this field are interpreted as `builtin-wine`, so their existing `wineVersion` behavior is unchanged. Duplicating a container copies its runtime selection. If a saved external runtime id is not present or fails validation, the catalog resolver safely returns built-in Wine.

**Integration status:** The container settings screen now lists installed standalone `WINE` x86_64 runtimes and persists the selected `runtimeId`. The picker checks package presence and the installed 64-bit executable without hashing large archives on the UI thread. At installation, the package SHA-256 is verified before extraction. At launch, RootFS checks the descriptor, 64-bit executable, and matching prefix template without re-hashing a potentially large archive, then routes Wine's executable search path to the installed runtime. Invalid, missing, and unsupported selections retain built-in Wine. This is still an early integration: container creation uses the existing built-in Wine prefix template, so changing to a different Wine version may require prefix compatibility testing or recreation. Proton/GE-Proton adapters are not implemented. No Wine 11 payload or checksum is bundled by this change.


## Runtime-specific prefix templates

An external Wine runtime is launchable only when its installed directory contains
`container-pattern.tzst`. The template must be generated with the same Wine runtime
and packaged beside its `bin/` directory. Container creation extracts this template
instead of the built-in Winlator pattern. This prevents creating a prefix with one
Wine build and immediately running it with another. For external runtimes, selecting
a separate legacy `wineVersion` is rejected; use the runtime package's own template.
Proton and GE-Proton remain unavailable until dedicated launch adapters and their
prefix workflows are implemented.
