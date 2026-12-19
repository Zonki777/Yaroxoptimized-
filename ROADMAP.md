# Yaroxoptimized 2.0 roadmap

## Current baseline
- Existing implementation: Fabric client mod for Minecraft 26.3.
- Current behavior: applies configurable conservative client settings on world entry (fresh-install caps: render distance 6, simulation distance 4, entity distance scaling 0.5); optionally applies entity-distance culling and an FPS-aware render-distance controller (disabled by default).
- This is not yet a broad rendering/CPU/memory optimization engine.
- No FPS result is guaranteed.

## 2.0 goals
1. Keep an explicit, user-configurable performance profile rather than silently changing settings.
2. Measure frame-time and memory behavior before adding optimizations.
3. Add safe client-side optimizations in isolated, testable features.
4. Build and test each Minecraft/loader combination independently.
5. Publish only combinations that pass build and launch tests.

## Compatibility strategy
Compatibility is a target, not a current claim. The first supported baseline remains Fabric + Minecraft 26.3. Additional targets will be added in small groups after their mappings, loader APIs, Java requirements, and dependencies are verified.

Planned loader ports: Fabric first, then Quilt and NeoForge.

Planned Minecraft range: selected releases from 1.16.5 onward, including 1.20.x, 1.21.x, and 26.x where technically compatible. Not every point release can share one binary.

## Performance goals
The aspirational target is smooth frame pacing and improved FPS on hardware capable of benefiting from the selected settings. A 200–550 FPS result is not a realistic universal promise, especially on low-memory mobile devices. Results depend on device, GPU/CPU, drivers, resolution, settings, world, mods, thermals, and power limits. Testing will report average FPS and frame-time stability on named test configurations; no universal FPS promise will be made.

## Release gate
A build is not marked supported until it:
- compiles in CI,
- launches on the exact Minecraft and loader combination,
- reaches a test world without errors,
- is checked for conflicts with common rendering/performance mods,
- has its tested environment documented.


## Implemented but awaiting in-game validation
- FPS-aware adaptive render distance with a configurable target, minimum distance, two-second sampling interval, and hysteresis. Disabled by default.
- Deferred saving of adaptive video-option changes until leaving the world to avoid repeated disk writes during play.
- Defensive handling of invalid numeric configuration values.

## Next engineering priorities
1. Add automated unit-level tests for configuration parsing, clamping, and adaptive-distance decisions.
2. Add a reproducible in-game benchmark checklist and collect baseline/mod-on frame-time data.
3. Verify the entity render mixin against the exact 26.3 runtime and common rendering mods.
4. Only then evaluate a renderer-level optimization; do not imitate Sodium with superficial settings alone.
