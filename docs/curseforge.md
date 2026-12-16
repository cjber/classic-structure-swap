# Classic Structure Swap

Replaces modern generated structures with classic layouts: villages, mineshafts, desert and jungle pyramids, and swamp huts.

## What it changes

- **Villages** in every village biome become classic oak and cobblestone villages with a well, gravel roads, small houses, farms and a blacksmith.
- **Mineshafts**, both stone and mesa, become classic oak-framed tunnels with rails, torches, cobwebs, cave spider spawners and loot chests.
- **Desert pyramids** become stepped sandstone temples with corner towers, terracotta bands and a trapped treasure room.
- **Jungle pyramids** become mossy cobblestone step temples with a chamber, trap dispensers and a gold altar.
- **Swamp huts** become small stilted oak huts with a ladder, cauldron and chest.

Biome placement, spacing and locating rules stay the same as vanilla, so structures still appear in the same places. Only their layout changes.

## Screenshots

![A classic village generated in game](screenshots/classic-village.png)

A classic village generated in game.

![A classic desert pyramid generated in game](screenshots/classic-desert-pyramid.png)

A classic desert pyramid generated in game.

## Install

1. Install Fabric Loader for Minecraft 1.21.1.
2. Put Fabric API and Classic Structure Swap in your `mods` folder.
3. Start a new world or explore new chunks. Existing chunks keep the structures already generated in them.

Works in singleplayer and on Fabric servers. Players joining a server do not need the mod installed for the structures to appear.

## Notes

- Generation is data-driven, so datapacks that change structure placement still apply.
- Modded biomes that include the vanilla village, mineshaft, pyramid or swamp hut biomes tags also receive the classic layouts.
