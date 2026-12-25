# Liminal Horror — Minecraft Forge 1.20.1

A psychological / liminal horror survival mod for **Minecraft 1.20.1** and **Forge 47.x**.

## Requirements

- Minecraft 1.20.1
- Minecraft Forge 47.x (project is configured for 47.4.0)
- GeckoLib for Forge 1.20.1 (project is configured for 4.8.4)
- Java 17 for development/building

## Build

The GitHub Actions workflow builds the mod automatically on pushes to `main` and can also be run manually from the **Actions** tab. It generates the project's data assets with `tools/gen.py`, runs `gradle build`, and uploads the result as the `liminal-horror-forge-1.20.1` artifact.

For a local build:

```bash
python -m pip install Pillow
python tools/gen.py
gradle build --no-daemon
```

The built JAR is written to `build/libs/`.

## Current project scope

- 25 liminal dimensions with custom dimension and dimension-type data.
- 19 horror / neutral / friendly entity types with GeckoLib geometry and animation assets.
- Procedural liminal dimension layouts and travel / portal systems.
- Survival equipment, wards, puzzle blocks, recipes and Thai / English localization.
- Director pacing, protection, haunting, lore and multiple ending systems.

## Important

The codebase is an initial implementation and still needs a successful CI build plus in-game testing. A successful JAR build alone does not guarantee every dimension, entity AI, animation, sound or ending has been fully play-tested. Report problems through GitHub Issues with the Minecraft, Forge and GeckoLib versions plus the full log.
