# Yaroxoptimized 2.0 engineering plan

This document separates implemented code from planned work. Do not advertise a planned item as a released feature.

## Baseline
- Current source baseline: Fabric, Minecraft 26.3, Java 25.
- Implemented in source: configurable video-distance profile, client tick diagnostics, distance-based entity culling, experimental conservative multi-point block occlusion checks, bounded entity visibility cache.
- Build verification: the occlusion and FPS-diagnostics source compiled successfully in GitHub Actions (commit `166b01e`). A later documentation-only commit also passed CI. In-game visual/performance testing remains outstanding.

## Module A — Entity culling

### Implemented first milestone
- Client renderer mixin rejects entities beyond a configurable distance.
- Local player is exempt.
- Optional occlusion ray checks sample the entity bounding box at seven points.
- Only hides an entity when all sample rays hit blocks whose states can occlude.
- Any ray miss or non-occluding hit keeps the entity visible.
- Ray checks start beyond 12 blocks and are cached per entity, game tick, and quantized camera/entity positions.
- A configurable per-game-tick ray-check budget (default 32, range 0-512) bounds worst-case CPU work; entities beyond the budget remain visible.
- Occlusion is disabled by default until visual regression testing is complete.

### Still required
- Test glass panes, leaves, fences, fluids, partial blocks, moving entities, third-person camera, spectator camera, and resource packs.
- Verify the cache invalidates correctly on dimension/world changes and rapid camera motion.
- Basic distance-cull, occlusion-check, and occlusion-cull counters are now logged with performance diagnostics; a detailed tested/visible breakdown remains future work.
- Consider a section-level visibility cache to avoid multiple ray checks per entity.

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


## Low-memory profile defaults

Fresh configs now start at render distance 6, simulation distance 4, entity distance scaling 0.5, and max entity render distance 64. Existing user-specified properties remain unchanged. These reduce workload in some scenes but must be benchmarked on target hardware; they do not guarantee 200–550 FPS.


## FPS-aware adaptive render distance

An optional controller can lower render distance by one step when FPS remains below the configured target and restore it gradually when FPS has headroom. A two-second sampling interval and separate down/up thresholds provide hysteresis. It is disabled by default pending in-game device testing; it must never exceed the user's pre-profile render-distance cap.
