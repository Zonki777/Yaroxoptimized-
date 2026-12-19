# Yaroxoptimized 2.0 engineering plan

This document separates implemented code from planned work. Do not advertise a planned item as a released feature.

## Baseline
- Current source baseline: Fabric, Minecraft 26.3, Java 25.
- Current implementation: configurable render-distance, simulation-distance, and entity-distance caps.
- Build and in-game verification: not yet confirmed.

## Module A — Entity visibility culling
Goal: avoid submitting entities for rendering when they are definitely occluded from the camera.

Requirements:
- Use a conservative visibility test; uncertain cases must render normally.
- Respect entity render distance, camera/frustum checks, spectator/camera behavior, and special render layers.
- Never use stale visibility results after camera movement, chunk changes, or world changes.
- Provide an independent config toggle and debug counters.
- Test dense scenes, transparent blocks, fluids, moving entities, particles, and multiplayer situations.

## Module B — Rendering efficiency
Goal: reduce CPU overhead and avoid unnecessary work without replacing Minecraft's renderer prematurely.
- Profile first; optimize measured hot paths only.
- Preserve compatibility with resource packs and other rendering mods where possible.
- Keep optional integrations isolated.

## Module C — Client game-logic efficiency
Goal: reduce avoidable client-side work while preserving vanilla gameplay behavior.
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
