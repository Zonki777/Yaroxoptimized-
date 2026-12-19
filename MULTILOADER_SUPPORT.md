# Multi-loader and multi-version support

## Goal

Expand Yaroxoptimized beyond the current Fabric 26.3 development build. The intended loader families are Fabric, Quilt, Forge, and NeoForge, with the widest practical Minecraft version coverage.

"Every version" is a long-term compatibility goal, not a claim that one binary can run on every release. Minecraft internals, Java requirements, loader APIs, mappings, and rendering hooks change between versions. Each published artifact must declare its exact Minecraft version or supported version range and loader.

## Current verified baseline

| Loader | Minecraft | Status |
|---|---:|---|
| Fabric | 26.3 | Existing development baseline; build and unit tests pass |
| Quilt | — | Not implemented or tested |
| Forge | — | Not implemented or tested |
| NeoForge | — | Not implemented or tested |
| Older Minecraft releases | — | Not implemented or tested |

A successful Gradle build is not the same as an in-game compatibility test. A release is only marked tested after it launches in the corresponding game/loader environment.

## Planned project architecture

- `common`: loader-neutral configuration, profiling utilities, and pure Java algorithms.
- `fabric`: Fabric entrypoints, metadata, and Fabric-specific mixins.
- `quilt`: Quilt metadata, entrypoints, and Quilt-specific integration.
- `forge`: Forge mod metadata, lifecycle integration, and Forge-specific hooks.
- `neoforge`: NeoForge metadata, lifecycle integration, and NeoForge-specific hooks.
- Version-specific source sets or subprojects where Minecraft API changes make a shared implementation unsafe.

The existing Fabric 26.3 implementation remains the reference baseline until each feature is ported and verified for another target.

## Compatibility strategy

1. Preserve the existing Fabric 26.3 build while extracting loader-neutral code.
2. Add automated compile jobs for each supported loader/version combination.
3. Port only features whose required hooks exist on the target version; do not ship no-op compatibility stubs as working optimizations.
4. Keep risky rendering/occlusion hooks disabled by default until tested in-game.
5. Publish separate JARs with explicit filenames and metadata for each supported loader/version.
6. Maintain a tested compatibility table and record launch, crash, and visual-regression results.

## Release acceptance checklist

- [ ] Correct loader metadata and dependencies.
- [ ] Compiles against the exact Minecraft and loader version.
- [ ] Automated unit tests pass.
- [ ] Launches in a clean client instance.
- [ ] Enters and leaves a world without errors.
- [ ] No missing entities, invisible visible entities, or rendering corruption.
- [ ] Benchmark recorded against the same world/settings with the mod off and on.
- [ ] Artifact filename and release notes identify loader and Minecraft version.

## Important limits

The practical starting point is to support maintained modern version families first, then work backwards in version groups. Very old releases may require different Java toolchains, Gradle/Loom or ForgeGradle versions, mappings, and separate code. No fixed FPS gain is guaranteed; performance must be measured on actual hardware.
