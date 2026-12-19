# Yaroxoptimized 2.0 roadmap

## Current baseline
- Existing implementation: Fabric client mod for Minecraft 26.3.
- Current behavior: applies a conservative client video profile on world entry (render distance up to 8, simulation distance up to 5, entity distance scaling up to 0.75).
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
The aspirational target is 60–350 FPS on hardware capable of reaching it. Results depend on device, GPU/CPU, drivers, resolution, settings, world, mods, thermals, and power limits. Testing will report average FPS and frame-time stability on named test configurations; no universal FPS promise will be made.

## Release gate
A build is not marked supported until it:
- compiles in CI,
- launches on the exact Minecraft and loader combination,
- reaches a test world without errors,
- is checked for conflicts with common rendering/performance mods,
- has its tested environment documented.
