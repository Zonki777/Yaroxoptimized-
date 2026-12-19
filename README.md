# Yaroxoptimized

Yaroxoptimized is an independent client-side Minecraft optimization project. Its long-term goal is to combine practical improvements inspired by renderer optimizers, game-logic optimizers, and visibility-culling mods.

## Current development build

The 2.0 development branch currently targets:
- Minecraft Java Edition 26.3
- Fabric Loader 0.20.1
- Fabric API 0.166.2+26.3
- Java 25

### Implemented in source
- Editable `config/yaroxoptimized.properties` configuration.
- A conservative client performance profile applied after entering a world.
- Configurable maximum render distance, simulation distance, and entity distance scaling.
- A renderer mixin that applies an optional maximum entity render distance before vanilla entity rendering.
- Safe fallback values and bounds checking for malformed config values.
- Optional low-allocation client tick-time monitor (100-sample rolling window, reported every five seconds). It reports client tick duration, not rendered FPS.

Default configuration:
```properties
enabled=true
maxRenderDistance=8
maxSimulationDistance=5
maxEntityDistance=0.75
logPerformanceStats=true
maxEntityRenderDistance=96
```

Set `enabled=false` to disable the profile and extra entity-distance culling. The profile only lowers a setting when its current value is above the configured maximum.

## Current performance diagnostics

Set `logPerformanceStats=true` to log average and maximum client tick duration. This helps identify CPU-side stalls; it is not an FPS counter and does not itself increase performance.

## Entity culling limitation

The current renderer mixin performs **distance culling only**. It does not trace blocks or detect whether an entity is hidden behind walls. The local player is exempt. This feature can reduce rendering work in crowded scenes, but it can also make distant entities disappear sooner. Set `maxEntityRenderDistance` between 16 and 256 blocks to adjust the cutoff.

## Next optimization modules

These remain development goals, not implemented features:
1. **Occlusion culling:** conservative block-visibility checks with transparent-block and fluid handling.
2. **Rendering efficiency:** profile CPU overhead, batching, and allocations using supported APIs.
3. **Game-logic efficiency:** reduce repeated client-side work without changing gameplay results.
4. **Memory efficiency:** measure and reduce avoidable allocations.
5. **Compatibility:** test each Minecraft/Fabric version and optional rendering-mod combination separately.

## Important limitations

This milestone is not a replacement renderer and does not contain Sodium-style renderer replacement or Lithium-style game-logic patches. It does not promise a particular FPS. Actual performance depends on hardware, drivers, resolution, world, other mods, and thermal limits.

Only combinations listed in a tested release should be considered supported. Fabric 26.3 is the current development baseline. Quilt, NeoForge, and other Minecraft versions require separate compatibility work and testing.

## Build

Use Java 25 and Gradle 9.7.1:
```sh
gradle build --no-daemon
```
The mod JAR should be written to `build/libs/` after a successful build.
