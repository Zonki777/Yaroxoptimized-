# Yaroxoptimized

Fabric client mod project targeting Minecraft Java Edition 26.3.

## Requirements
- Java 25
- Gradle 9.7.1
- Fabric Loader 0.20.1
- Fabric API 0.166.2+26.3

## Current performance profile
When a world is entered, the client applies these conservative settings if the current values are higher:
- Render distance: maximum 8 chunks
- Simulation distance: maximum 5 chunks
- Entity distance scaling: maximum 75%

These settings can reduce client workload on some devices, but the actual FPS change depends on the device, world, and other mods. No FPS number is guaranteed.

## Build
Run `gradle build`. The mod JAR is created in `build/libs/`.
