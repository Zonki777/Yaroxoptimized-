# Target matrix: Minecraft 1.21 through 26.4

This file records the requested coverage. Entries are targets, not claims of compatibility.

## Requested loaders

- Fabric
- Quilt
- Forge
- NeoForge

## Version coverage policy

The requested range is Minecraft Java Edition 1.21.x through 26.4. Build exact game versions as separate artifacts where required. Do not assume that a single jar or a single loader integration spans the entire range.

### Planned version groups

| Group | Target versions | Notes |
|---|---|---|
| 1.21 line | 1.21, 1.21.1, 1.21.2, 1.21.3, 1.21.4 | Older modern branch; separate mappings/API checks |
| 1.21.5 line | 1.21.5 | API and mappings checkpoint |
| 1.21.6–1.21.8 | 1.21.6, 1.21.7, 1.21.8 | Separate compile/runtime checks |
| 1.21.9–1.21.11 | 1.21.9, 1.21.10, 1.21.11 | Separate compile/runtime checks |
| 26.x | 26.1, 26.2, 26.3, 26.4 | New game-version family; verify exact official toolchain and mappings before enabling a target |

The list is an engineering target list. A target is not downloadable until its source set compiles and its artifact is produced. A target is not labelled tested until it launches in-game.

## Loader matrix

| Loader | Requested coverage | Current implementation |
|---|---|---|
| Fabric | All listed version groups where supported by the loader | Existing 26.3 baseline only |
| Quilt | All listed version groups where Quilt supports them | Not implemented |
| Forge | All listed version groups where Forge supports them | Not implemented |
| NeoForge | All listed version groups where NeoForge supports them | Not implemented |

Some loader/version combinations may not exist or may have been superseded. Do not publish unsupported combinations simply to fill the matrix.

## Implementation milestones

1. Extract configuration and adaptive-distance decision logic into a loader-neutral Java module with no Minecraft imports.
2. Preserve the current Fabric 26.3 implementation as the reference integration.
3. Add a separate Fabric module for each API/mapping compatibility family, then compile and launch-test it.
4. Add Quilt integration using its supported Fabric-compatibility layer where appropriate, but verify metadata and entrypoints independently.
5. Add Forge and NeoForge integrations with their own build plugins, metadata, lifecycle hooks, and rendering integration. Do not copy Fabric mixins blindly.
6. Add CI jobs for each supported tuple: Minecraft version + loader + Java toolchain.
7. Publish one clearly labelled JAR per supported tuple, with a compatibility table and test evidence.

## Release gates

A build artifact may be published as a development build after successful compilation and unit tests. It must not be described as runtime-tested until a clean client launches, joins a world, renders entities correctly, and exits without errors. Performance claims require before/after measurements on the same device, world, settings, and scene.

## Current state

- Verified baseline: Fabric 26.3 development build.
- Not yet implemented: other Minecraft versions, Quilt, Forge, NeoForge.
- No universal JAR exists.
- No fixed FPS gain is promised; the user's device, drivers, thermals, world, resolution, and other mods determine performance.
