# Yaroxoptimized 2.0 engineering plan

This document separates implemented code from planned work. Do not advertise a planned item as a released feature.

## Baseline
- Current source baseline: Fabric, Minecraft 26.3, Java 25.
- Implemented: configurable render-distance, simulation-distance, and entity-distance caps; tick-time diagnostics; renderer hook for configurable entity-distance culling.
- Build and in-game verification: not yet confirmed.

## Module A — Entity culling

### Implemented first step
- A client renderer mixin rejects entities beyond a configurable distance.
- The local player is exempt.
- The feature is controlled by the main `enabled` switch and `maxEntityRenderDistance` setting.

### Still required for true occlusion culling
- Determine whether entities are blocked by opaque world geometry; distance culling alone is not occlusion culling.
- Use a conservative visibility test; uncertain cases must render normally.
- Handle transparent blocks, fluids, moving entities, camera changes, chunk changes, and world changes.
- Add independent configuration and debug counters.
- Test dense scenes, special render layers, and multiplayer situations.

## Module B — Rendering efficiency
- Profile first; optimize measured hot paths only.
- Preserve compatibility with resource packs and other rendering mods where possible.
- Avoid replacing the renderer until there is a measured need and a complete compatibility plan.

## Module C — Client game-logic efficiency
- Reduce avoidable client-side work while preserving vanilla gameplay behavior.
- Do not alter authoritative server simulation.
- Benchmark before and after every patch.
- Avoid changing tick timing or game rules as an FPS shortcut.

## Module D — Memory and stability
- Track allocations and memory usage in repeatable scenes.
- Avoid unbounded caches.
- Clear world-specific state on disconnect.
- Add safe defaults and per-feature switches.

## Release gates
A feature is not complete until:
1. It compiles against the declared target.
2. It launches in a clean instance.
3. It is tested with the feature enabled and disabled.
4. It is checked for visual/gameplay regressions.
5. Compatibility is listed only for combinations actually tested.
6. A release artifact is produced and verified.

## Compatibility policy
A single universal JAR across Fabric, Quilt, NeoForge, and many Minecraft versions is not assumed. Each loader/version combination needs its own build and test matrix.
