# Yaroxoptimized

Yaroxoptimized is a client-side Minecraft optimization project.

## Current development build

The 2.0 development branch is being built against the repository's existing baseline:
- Minecraft Java Edition 26.3
- Fabric Loader 0.20.1
- Fabric API 0.166.2+26.3
- Java 25

### Implemented in this development milestone
- An editable `config/yaroxoptimized.properties` file.
- A conservative client performance profile applied once after entering a world.
- Configurable maximum render distance, simulation distance, and entity distance scaling.
- Safe fallback values and bounds checking for malformed config values.
- Logging that reports the values applied.

Default configuration:
```properties
enabled=true
maxRenderDistance=8
maxSimulationDistance=5
maxEntityDistance=0.75
```

Set `enabled=false` to disable automatic profile changes. The profile only lowers a setting when its current value is above the configured maximum; it does not increase settings.

## Important limitations
This milestone is a settings-based optimization helper, not a replacement renderer or a complete FPS optimization engine. It does not promise 60–350 FPS. Actual performance depends on device hardware, drivers, resolution, world, other mods, and thermal limits.

## Compatibility
Only the exact Minecraft/loader combinations listed in a tested release should be considered supported. Fabric 26.3 is the current development baseline. Quilt and NeoForge ports, and older/newer Minecraft versions, remain future work until separately built and launch-tested.

## Build
Use Java 25 and Gradle 9.7.1, then run:
```sh
gradle build
```
The mod JAR is written to `build/libs/`.
