# External runtime package format

Winlator's built-in Wine remains the fallback runtime. Optional x86_64 runtimes are discovered from a dedicated runtime directory and are never bundled into the APK.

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

Supported descriptor types are `WINE`, `PROTON`, and `GE_PROTON`. The catalog currently accepts only `x86_64` packages. Package filenames must be simple `.tzst` filenames in the runtime directory, and the SHA-256 digest must match before a package is listed.

## Compatibility status

This commit adds the descriptor model and package catalog only. It does not yet install or launch these packages, add a runtime picker, or claim Proton/GE-Proton compatibility. Those require runtime-specific extraction, prefix setup, launch integration, and device testing. Existing containers continue using their existing Wine version setting.

## Container selection persistence

Containers now persist an optional `runtimeId` field. Existing container files without this field are interpreted as `builtin-wine`, so their existing `wineVersion` behavior is unchanged. Duplicating a container copies its runtime selection. If a saved external runtime id is not present or fails validation, the catalog resolver safely returns built-in Wine.

This is persistence and catalog resolution only. It does not yet route Wine process launch, prefix creation, or container-pattern extraction through an external runtime. Do not select or advertise external packages as launch-ready until those adapters and installer paths are implemented and tested.
