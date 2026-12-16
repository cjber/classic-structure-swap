# Classic Structure Swap

Classic Structure Swap changes Minecraft's generated villages, mineshafts, desert and jungle pyramids and swamp huts into older-style layouts. Structures appear in the same biomes and places as vanilla; only their buildings change.

## What changes

- **Villages** in plains, desert, savanna, taiga and snowy biomes are built with that biome's wood and stone, with a well, paths, houses, beds, farms, workstations, composters, villagers and loot chests.
- **Mineshafts**, both stone and mesa, are oak-framed tunnels in five layouts with rails, torches, cobwebs, cave spider spawners and loot chests.
- **Desert pyramids** are stepped sandstone temples with corner towers, terracotta bands and a TNT trap under the treasure room.
- **Jungle pyramids** are mossy cobblestone step temples with a chamber, tripwire traps, loot dispensers and a gold altar.
- **Swamp huts** are stilted oak huts with a ladder, cauldron, crafting table and a chest of swamp loot.

Biome placement, spacing and locating rules stay the same as vanilla, so structures still appear in the same places. Only their layout changes.

## Screenshots

![A plains village with oak houses, a central well and gravel paths](screenshots/classic-village.png)

A plains village generated in game from the classic layout.

![A stepped sandstone pyramid with four corner towers and terracotta bands](screenshots/classic-desert-pyramid.png)

A desert pyramid generated in game from the classic layout.

## Install

1. Install Fabric Loader 0.20.1 or later for Minecraft 1.21.1.
2. Put Fabric API and Classic Structure Swap in your `mods` folder.
3. Start a new world or explore new chunks. Existing chunks keep the structures already generated in them.

Works in singleplayer and on Fabric servers. Players joining a server do not need the mod installed to see the structures; vanilla clients see them too.

## Notes

- Generation uses world data, so datapacks that change structure placement still apply.
- Modded biomes that include the vanilla village, mineshaft, pyramid or swamp hut biome tags also receive the classic layouts.
