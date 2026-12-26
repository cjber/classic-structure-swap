# Changelog

## [Unreleased]

### Fixed

- Village houses in new chunks no longer generate sealed underground when the road in front of them crosses a narrow cave opening.

## [1.3.0] - 2026-12-25

### Added

- Fabric and Forge for Minecraft 1.20.1, and Fabric and NeoForge for Minecraft 1.21.1, 1.21.11 and 26.4.1, every jar built from the same source.

### Fixed

- Village houses clear space inside rooms and at doors, and farms clear space above crops, so villagers can breathe on existing terrain.

## [1.2.0] - 2026-12-17

### Added

- Villages now grow outward from a well along branching path streets with lamp posts. The streets are dirt path, or sandstone in the desert. Plains, desert, savanna, taiga and snowy villages each have huts, small houses, a large house, a library, a church with a bell tower, a butcher, a smithy and farms.

### Changed

- Villages are small and built along a few streets instead of one fixed crossroads with four buildings.
- The mod icon is now pixel art of a village well.

### Removed

- The mineshaft, desert pyramid, jungle pyramid and swamp hut swaps. The mod now changes villages only. Chunks that already generated keep what they have.

## [1.1.0] - 2026-12-17

### Added

- Villages in plains, desert, savanna, taiga and snowy biomes now use matching wood and stone palettes, with beds, workstations, composters, villagers and biome-matched loot chests.
- Mineshafts now generate in five layouts instead of three.
- Swamp huts now have a chest with swamp-themed loot.
- The `/classicswap list` command reports the replaced structures with translated names.
- `scripts/capture.sh` regenerates the documentation screenshots in a headless client.

### Fixed

- Jungle pyramid tripwire traps keep their hooks instead of having them overwritten by dispensers.
- Swamp hut chests keep their loot table.
- Mineshaft cave spider spawners now generate.
- The mod icon now loads from the jar.

## [1.0.0]

### Added

- Villages, mineshafts, desert and jungle pyramids and swamp huts now generate with classic layouts.
