# Yaroxoptimized

Yaroxoptimized is an independent client-side Minecraft optimization project. Its long-term goal is to combine practical improvements inspired by renderer optimizers, game-logic optimizers, and visibility-culling mods.

## Current development build

The 2.0 development branch currently targets:
- Minecraft Java Edition 26.3
- Fabric Loader 0.20.1
- Fabric API 0.166.2+26.3
- Java 25

### Implemented now
- Editable `config/yaroxoptimized.properties` configuration.
- A conservative client performance profile applied after entering a world.
- Configurable maximum render distance, simulation distance, and entity distance scaling.
- Safe fallback values and bounds checking for malformed config values.
- Logging of the profile values applied.
- Optional low-allocation client tick-time monitor (100-sample rolling window, reported every five seconds). It reports client tick duration, not rendered FPS.

Default configuration:
```properties
enabled=true
maxRenderDistance=8
maxSimulationDistance=5
maxEntityDistance=0.75
logPerformanceStats=true
```

Set `enabled=false` to disable automatic profile changes. The profile only lowers a setting when its current value is above the configured maximum.

## Current performance diagnostics

Set `logPerformanceStats=true` in `config/yaroxoptimized.properties` to log average and maximum client tick duration. This helps identify CPU-side stalls; it is not an FPS counter and does not itself increase performance.

## Planned optimization modules

These are development goals, not features in the current JAR:
1. **Visibility / entity culling:** skip rendering eligible entities that are proven hidden from the camera, with conservative fallbacks to avoid incorrectly hiding visible entities.
2. **Rendering efficiency:** investigate batching, allocation reduction, and render-path improvements using supported Minecraft/Fabric APIs.
3. **Game-logic efficiency:** profile expensive client-side work and reduce avoidable allocations or repeated calculations without changing gameplay results.
4. **Memory efficiency:** reduce avoidable temporary allocations and measure memory pressure.
5. **Compatibility and configuration:** keep risky optimizations individually switchable and test each supported game/loader version separately.

## Important limitations

This milestone is a settings-based optimization helper, not a replacement renderer or a complete FPS optimization engine. It does not currently contain Sodium-style renderer replacement, Lithium-style game-logic patches, or Entity Culling-style occlusion checks. It does not promise a particular FPS. Actual performance depends on hardware, drivers, resolution, world, other mods, and thermal limits.

Only combinations listed in a tested release should be considered supported. Fabric 26.3 is the current development baseline. Quilt, NeoForge, and other Minecraft versions require separate compatibility work and testing.

## Build

Use Java 25 and the repository's Gradle wrapper, then run:
```sh
./gradlew build
```
On Windows:
```bat
gradlew.bat build
```
The mod JAR is written to `build/libs/`.
