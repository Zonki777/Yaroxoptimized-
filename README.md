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
- Experimental optional entity occlusion checks using multiple sample rays; only entities whose sample points are all blocked by occluding blocks are hidden.
- A bounded per-entity visibility cache to avoid repeating the ray checks every rendered frame.
- Safe fallback: a miss, non-occluding block, or uncertain result keeps the entity visible.
- Optional low-allocation client tick-time monitor (100-sample rolling window, reported every five seconds), including current FPS, frame time, and entity-culling counters.
- World-specific visibility cache is cleared on disconnect; failed ray queries safely fall back to rendering.

Default configuration:
```properties
enabled=true
maxRenderDistance=6
maxSimulationDistance=4
maxEntityDistance=0.5
logPerformanceStats=true
maxEntityRenderDistance=64
enableEntityOcclusionCulling=false
maxOcclusionChecksPerTick=32
```

Set `enabled=false` to disable the profile and extra entity-distance/occlusion culling. The profile only lowers a setting when its current value is above the configured maximum.

## Performance diagnostics

Set `logPerformanceStats=true` to log current FPS, frame time, average/maximum client tick duration, and culling counters every five seconds. These are diagnostics, not a performance boost by themselves.

## Entity occlusion culling

Set `enableEntityOcclusionCulling=true` to enable the experimental block ray checks. It is off by default until it has been tested in-game across different blocks and scenes. It checks multiple points on an entity's bounding box and only hides it if every tested point is blocked by a block state marked as solid-rendering. Glass and other non-occluding hits are treated as visible. The test begins only beyond 12 blocks and caches results per entity for the current game tick and quantized camera/entity positions.

This is a conservative first implementation, not a GPU occlusion-query system. Some entities partially behind walls may still render, which is intentional to avoid incorrectly hiding visible entities. Ray checks also have CPU cost, so benchmark with the option off and on. `maxOcclusionChecksPerTick` (0-512, default 32) caps uncached ray-check work each game tick; when the budget is exhausted, untested entities remain visible to avoid a sudden CPU spike.

## Important limitations

This milestone is not a replacement renderer and does not contain Sodium-style renderer replacement or Lithium-style game-logic patches. It does not promise a particular FPS. Actual performance depends on hardware, drivers, resolution, world, other mods, and thermal limits.

Only combinations listed in a tested release should be considered supported. Fabric 26.3 is the current development baseline. Quilt, NeoForge, and other Minecraft versions require separate compatibility work and testing.

## Build

Use Java 25 and Gradle 9.7.1:
```sh
gradle build --no-daemon
```
The mod JAR should be written to `build/libs/` after a successful build.


### Low-memory default profile

New installations default to render distance 6, simulation distance 4, entity distance scaling 0.5, and an additional 64-block entity render cap. These are conservative starting points for memory-limited devices, not a promise of a specific FPS. Players can raise the values if visibility or gameplay is more important than performance. Existing explicit config values are preserved.


### Optional adaptive render distance

Set `adaptiveRenderDistance=true` in `config/yaroxoptimized.properties` to let the client adjust render distance gradually. It checks FPS every two seconds, lowers distance when FPS is more than 8 below `targetFps`, and raises it when FPS is more than 12 above the target. It never exceeds the render-distance cap applied from the user's existing setting, and it respects `minRenderDistance`. This is disabled by default and may reduce visual range while active; test it on your device before keeping it enabled.
