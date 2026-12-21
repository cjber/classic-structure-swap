#!/usr/bin/env python3
"""Generate the classic structure templates, template pools and structure overrides.

Run from the repository root: python3 tools/gen_structures.py
All templates are original builds made from classic-era block palettes.
"""
import json
import os
import shutil
import sys

sys.path.insert(0, os.path.dirname(__file__))
import nbt  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "src", "main", "resources")
DATA_VERSION = 3955
AIR = "minecraft:air"


def norm(block):
    if isinstance(block, str):
        return (block, ())
    name, props = block
    return (name, tuple(sorted((k, str(v)) for k, v in props.items())))


class Builder:
    def __init__(self, sx, sy, sz):
        self.size = (sx, sy, sz)
        self.blocks = {}
        self.nbts = {}
        self.entities = []

    def check(self, x, y, z):
        sx, sy, sz = self.size
        if not (0 <= x < sx and 0 <= y < sy and 0 <= z < sz):
            raise ValueError(f"block {(x, y, z)} outside {self.size}")

    def set(self, x, y, z, block, nbt_data=None):
        self.check(x, y, z)
        self.blocks[(x, y, z)] = norm(block)
        if nbt_data is not None:
            self.nbts[(x, y, z)] = dict(nbt_data)

    def air(self, x, y, z):
        self.set(x, y, z, AIR)

    def fill(self, x1, y1, z1, x2, y2, z2, block):
        for x in range(x1, x2 + 1):
            for y in range(y1, y2 + 1):
                for z in range(z1, z2 + 1):
                    self.set(x, y, z, block)

    def clear(self, x1, y1, z1, x2, y2, z2):
        self.fill(x1, y1, z1, x2, y2, z2, AIR)

    def entity(self, x, y, z, nbt_data):
        self.check(x, y, z)
        self.entities.append({
            "pos": [float(x) + 0.5, float(y), float(z) + 0.5],
            "blockPos": [x, y, z],
            "nbt": dict(nbt_data),
        })

    def to_nbt(self):
        palette = [norm(AIR)]
        index = {norm(AIR): 0}
        entries = []
        for pos in sorted(self.blocks):
            spec = self.blocks[pos]
            if spec not in index:
                index[spec] = len(palette)
                palette.append(spec)
            entry = {"pos": list(pos), "state": index[spec]}
            if pos in self.nbts:
                entry["nbt"] = self.nbts[pos]
            entries.append(entry)
        pal_json = []
        for name, props in palette:
            item = {"Name": name}
            if props:
                item["Properties"] = dict(props)
            pal_json.append(item)
        return {
            "__name__": "",
            "DataVersion": DATA_VERSION,
            "size": list(self.size),
            "palette": pal_json,
            "blocks": entries,
            "entities": nbt.TypedList(10, self.entities),
        }


def chest(b, x, y, z, loot):
    b.set(x, y, z, "minecraft:chest",
          {"id": "minecraft:chest", "LootTable": loot})


def bname(name):
    return name if name.startswith("minecraft:") else f"minecraft:{name}"


def stairs(name, facing, half="bottom"):
    return (f"minecraft:{name}_stairs",
            {"facing": facing, "half": half, "shape": "straight", "waterlogged": "false"})


def slab(name, kind="bottom"):
    return (f"minecraft:{name}_slab", {"type": kind, "waterlogged": "false"})


def log(name="oak_log", axis="y"):
    return (bname(name), {"axis": axis})


def pillar(name):
    return log(name) if name.endswith("_log") else (bname(name), {})


def bed(colour, facing, part):
    return (f"minecraft:{colour}_bed", {
        "facing": facing, "part": part, "occupied": "false",
    })


def water():
    return ("minecraft:water", {"level": "0"})


def farmland():
    return ("minecraft:farmland", {"moisture": "7"})


def crop(name):
    return (f"minecraft:{name}", {"age": "7"})


def door(name, facing, half, hinge="left"):
    return (f"minecraft:{name}_door", {
        "facing": facing, "half": half, "hinge": hinge,
        "open": "false", "powered": "false",
    })


# ---------------------------------------------------------------- villages

PALETTES = {
    "plains": {
        "log": "oak_log", "wall": "oak_planks", "roof": "oak_planks",
        "stairs": "oak", "slab": "cobblestone", "base": "cobblestone",
        "floor": "cobblestone", "path": "dirt_path", "fence": "oak_fence",
        "door": "oak", "bed": "white", "villager": "plains", "farm_edge": "oak_log", "loot": "minecraft:chests/village/village_plains_house",
    },
    "desert": {
        "log": "cut_sandstone", "wall": "sandstone", "roof": "smooth_sandstone",
        "stairs": "sandstone", "slab": "sandstone", "base": "sandstone",
        "floor": "smooth_sandstone", "path": "sandstone", "fence": "acacia_fence",
        "door": "acacia", "bed": "yellow", "villager": "desert", "farm_edge": "cut_sandstone", "loot": "minecraft:chests/village/village_desert_house",
    },
    "savanna": {
        "log": "acacia_log", "wall": "acacia_planks", "roof": "acacia_planks",
        "stairs": "acacia", "slab": "acacia", "base": "cobblestone",
        "floor": "cobblestone", "path": "dirt_path", "fence": "acacia_fence",
        "door": "acacia", "bed": "orange", "villager": "savanna", "farm_edge": "acacia_log", "loot": "minecraft:chests/village/village_savanna_house",
    },
    "taiga": {
        "log": "spruce_log", "wall": "spruce_planks", "roof": "spruce_planks",
        "stairs": "spruce", "slab": "spruce", "base": "cobblestone",
        "floor": "cobblestone", "path": "dirt_path", "fence": "spruce_fence",
        "door": "spruce", "bed": "brown", "villager": "taiga", "farm_edge": "spruce_log", "loot": "minecraft:chests/village/village_taiga_house",
    },
    "snowy": {
        "log": "oak_log", "wall": "oak_planks", "roof": "oak_planks",
        "stairs": "oak", "slab": "cobblestone", "base": "cobblestone",
        "floor": "cobblestone", "path": "dirt_path", "fence": "oak_fence",
        "door": "oak", "bed": "white", "villager": "snowy", "farm_edge": "oak_log",
        "loot": "minecraft:chests/village/village_snowy_house",
    },
}


def gable_roof(b, x1, z1, x2, z2, y, along_x, stair_block, fill_block):
    w = x2 - x1 + 1
    d = z2 - z1 + 1
    if along_x:
        half = d // 2
        for k in range(half + 1):
            yk = y + k
            za = z1 + k
            zb = z2 - k
            if za > zb:
                break
            for x in range(x1, x2 + 1):
                if za == zb:
                    b.set(x, yk, za, fill_block)
                else:
                    b.set(x, yk, za, stairs(stair_block, "south"))
                    b.set(x, yk, zb, stairs(stair_block, "north"))
                    if za + 1 <= zb - 1:
                        for z in range(za + 1, zb):
                            b.set(x, yk, z, fill_block)
    else:
        half = w // 2
        for k in range(half + 1):
            yk = y + k
            xa = x1 + k
            xb = x2 - k
            if xa > xb:
                break
            for z in range(z1, z2 + 1):
                if xa == xb:
                    b.set(xa, yk, z, fill_block)
                else:
                    b.set(xa, yk, z, stairs(stair_block, "east"))
                    b.set(xb, yk, z, stairs(stair_block, "west"))
                    if xa + 1 <= xb - 1:
                        for x in range(xa + 1, xb):
                            b.set(x, yk, z, fill_block)


def place_bed(b, x, z, w, d, door_side, p):
    if door_side == "south":
        fx, fz, facing = x + 2, z + 1, "east"
    elif door_side == "north":
        fx, fz, facing = x + 2, z + d - 2, "east"
    elif door_side == "east":
        fx, fz, facing = x + 1, z + 2, "south"
    else:
        fx, fz, facing = x + w - 2, z + 2, "south"
    if facing == "east":
        hx, hz = fx + 1, fz
    else:
        hx, hz = fx, fz + 1
    b.set(fx, 1, fz, bed(p["bed"], facing, "foot"))
    b.set(hx, 1, hz, bed(p["bed"], facing, "head"))


def house(b, x, z, w, d, p, door_side="south", loot=None, torch_inside=True, bed=True):
    x2, z2 = x + w - 1, z + d - 1
    # foundation and floor
    b.clear(x + 1, 1, z + 1, x2 - 1, 3, z2 - 1)
    b.fill(x, 0, z, x2, 0, z2, bname(p["floor"]))
    # walls
    for yy in (1, 2, 3):
        for xx in range(x, x2 + 1):
            for zz in range(z, z2 + 1):
                if xx in (x, x2) or zz in (z, z2):
                    if (xx in (x, x2)) and (zz in (z, z2)):
                        b.set(xx, yy, zz, pillar(p["log"]))
                    else:
                        b.set(xx, yy, zz, bname(p["wall"]))
    # windows
    if w >= 5 and d >= 5:
        b.set(x + 1, 2, z, "minecraft:glass_pane")
        b.set(x2 - 1, 2, z, "minecraft:glass_pane")
        b.set(x + 1, 2, z2, "minecraft:glass_pane")
        b.set(x2 - 1, 2, z2, "minecraft:glass_pane")
        b.set(x, 2, z + 1, "minecraft:glass_pane")
        b.set(x, 2, z2 - 1, "minecraft:glass_pane")
        b.set(x2, 2, z + 1, "minecraft:glass_pane")
        b.set(x2, 2, z2 - 1, "minecraft:glass_pane")
    # door
    if door_side == "south":
        dx, dz = x + w // 2, z2
        b.set(dx, 1, dz, door(p["door"], "south", "lower"))
        b.set(dx, 2, dz, door(p["door"], "south", "upper"))
        b.air(dx, 3, dz)
    elif door_side == "north":
        dx, dz = x + w // 2, z
        b.set(dx, 1, dz, door(p["door"], "north", "lower"))
        b.set(dx, 2, dz, door(p["door"], "north", "upper"))
        b.air(dx, 3, dz)
    elif door_side == "east":
        dx, dz = x2, z + d // 2
        b.set(dx, 1, dz, door(p["door"], "east", "lower"))
        b.set(dx, 2, dz, door(p["door"], "east", "upper"))
        b.air(dx, 3, dz)
    else:
        dx, dz = x, z + d // 2
        b.set(dx, 1, dz, door(p["door"], "west", "lower"))
        b.set(dx, 2, dz, door(p["door"], "west", "upper"))
        b.air(dx, 3, dz)
    # roof
    along_x = w >= d
    gable_roof(b, x, z, x2, z2, 4, along_x, p["stairs"], bname(p["roof"]))
    if torch_inside:
        tx, tz = x + w // 2, z + d // 2
        b.set(tx, 1, tz, "minecraft:torch")
    if loot and w >= 5 and d >= 5:
        chest(b, x + 1, 1, z + 1, loot)
    if bed and w >= 5 and d >= 5:
        place_bed(b, x, z, w, d, door_side, p)


def farm(b, x, z, w, d, p, crops=("wheat", "carrots")):
    x2, z2 = x + w - 1, z + d - 1
    for xx in range(x, x2 + 1):
        for zz in range(z, z2 + 1):
            if xx in (x, x2) or zz in (z, z2):
                b.set(xx, 0, zz, pillar(p["farm_edge"]))
            else:
                if (w >= 5 and xx == x + w // 2) or (d >= 5 and zz == z + d // 2 and xx != x + w // 2):
                    b.set(xx, 0, zz, water())
                else:
                    b.set(xx, 0, zz, farmland())
                    b.set(xx, 1, zz, crop(crops[0] if xx < x + w // 2 else crops[1]))
    # corner fence posts
    for xx in (x, x2):
        for zz in (z, z2):
            b.set(xx, 1, zz, bname(p["fence"]))
            b.set(xx, 2, zz, bname(p["fence"]))
    # composter beside the farm
    b.set(x + w, 0, z, bname(p["base"]))
    b.set(x + w, 1, z, ("minecraft:composter", {"level": "0"}))


def well(b, x0, z0, p):
    """The 1.13 well: a 2x2 pool in a cobblestone rim, fence posts and a small roof."""
    b.fill(x0, 0, z0, x0 + 3, 0, z0 + 3, bname(p["base"]))
    b.fill(x0 + 1, 0, z0 + 1, x0 + 2, 0, z0 + 2, water())
    for x, z in ((x0, z0), (x0 + 3, z0), (x0, z0 + 3), (x0 + 3, z0 + 3)):
        b.set(x, 1, z, bname(p["fence"]))
        b.set(x, 2, z, bname(p["fence"]))
    b.fill(x0, 3, z0, x0 + 3, 3, z0 + 3, slab(p["slab"]))


def blacksmith(b, x, z, p, w=9, d=7):
    x2, z2 = x + w - 1, z + d - 1
    b.clear(x + 1, 1, z + 1, x2 - 1, 3, z2 - 1)
    b.fill(x, 0, z, x2, 0, z2, bname(p["floor"]))
    for yy in (1, 2, 3):
        for xx in range(x, x2 + 1):
            for zz in range(z, z2 + 1):
                if xx in (x, x2) or zz in (z, z2):
                    if xx in (x, x2) and zz in (z, z2):
                        b.set(xx, yy, zz, pillar(p["log"]))
                    else:
                        b.set(xx, yy, zz, bname(p["base"]) if yy == 1 else bname(p["wall"]))
    # open front doorway (north)
    b.air(x + w // 2, 1, z)
    b.air(x + w // 2, 2, z)
    # lava pool corner inside, walled on every side
    b.set(x + 1, 0, z2 - 1, "minecraft:stone")
    b.set(x + 1, 1, z2 - 1, "minecraft:lava")
    b.set(x + 2, 1, z2 - 1, "minecraft:stone")
    b.set(x + 1, 1, z2 - 2, "minecraft:stone")
    b.set(x + 2, 1, z2 - 2, "minecraft:stone")
    chest(b, x + w - 2, 1, z + 1, "minecraft:chests/village/village_weaponsmith")
    b.set(x + 1, 1, z + 1, ("minecraft:furnace", {"facing": "south", "lit": "false"}))
    b.set(x + 2, 1, z + 1, "minecraft:crafting_table")
    b.set(x + w - 4, 1, z + 1, ("minecraft:grindstone", {"face": "floor", "facing": "south"}))
    b.set(x + w - 3, 1, z + 1, "minecraft:smithing_table")
    b.set(x + w - 2, 1, z + 2, ("minecraft:blast_furnace", {"facing": "north", "lit": "false"}))
    gable_roof(b, x, z, x2, z2, 4, True, p["stairs"], bname(p["roof"]))
    b.set(x + w // 2, 1, z + 4, "minecraft:torch")


def villager(b, x, z, p, profession="none", baby=False):
    nbt_data = {
        "id": "minecraft:villager",
        "VillagerData": {
            "type": f"minecraft:{p['villager']}",
            "profession": f"minecraft:{profession}",
            "level": 1,
        },
    }
    if baby:
        nbt_data["Age"] = -24000
    b.entity(x, 1, z, nbt_data)


# ---------------------------------------------------------------- villages
# A village is a jigsaw: a town centre with a well, streets that branch at crossings, and
# buildings that hang off the street sides. Every building has its door on the south face and a
# jigsaw one row in front of it; the street side jigsaws join to that.

HOUSE_POOL = [("hut", 3), ("small_house_1", 4), ("small_house_2", 4), ("small_house_3", 3),
              ("large_house", 3), ("library", 2), ("church", 2), ("butcher", 2),
              ("smithy", 2), ("farm_small", 3), ("farm_large", 3)]
STREET_POOL = [("street_long", 4), ("street_short", 3), ("street_crossing", 1)]
TOWN_CENTERS = [("town_center_1", 1), ("town_center_2", 1)]
ENTRANCE = "classic_structures:building_entrance"
STREET = "classic_structures:street"


def village_pool(biome, kind):
    return f"classic_structures:village/{biome}/{kind}"


def jigsaw(b, x, z, facing, name, target, pool, p):
    b.set(x, 0, z, ("minecraft:jigsaw", {"orientation": f"{facing}_up"}), {
        "id": "minecraft:jigsaw",
        "name": name,
        "target": target,
        "pool": pool,
        "final_state": bname(p["path"]),
        "joint": "aligned",
    })


def piece_height(w, d):
    return 4 + min(w, d) // 2 + 3


def building(w, d, height=None):
    """An empty building piece: the footprint plus the jigsaw row in front of the door."""
    return Builder(w, height or piece_height(w, d), d + 1)


def entrance(b, x, z, p):
    b.clear(x, 1, z, x, 2, z)
    jigsaw(b, x, z, "south", ENTRANCE, ENTRANCE, "minecraft:empty", p)


def street_lamp(b, x, z, p):
    """A fence post topped with black wool and a torch on each free side."""
    b.set(x, 1, z, bname(p["fence"]))
    b.set(x, 2, z, bname(p["fence"]))
    b.set(x, 3, z, "minecraft:black_wool")
    b.set(x, 4, z, "minecraft:torch")
    for dx, dz, facing in ((1, 0, "east"), (-1, 0, "west"), (0, 1, "south"), (0, -1, "north")):
        if 0 <= x + dx < b.size[0] and 0 <= z + dz < b.size[2]:
            b.set(x + dx, 3, z + dz, ("minecraft:wall_torch", {"facing": facing}))


def town_center(p, biome, variant):
    size = 9 if variant == 1 else 11
    mid = size // 2
    b = Builder(size, 6, size)
    b.clear(0, 1, 0, size - 1, 5, size - 1)
    b.fill(0, 0, 0, size - 1, 0, size - 1, bname(p["path"]))
    well(b, mid - 2, mid - 2, p)
    for cx, cz in ((1, 1), (size - 2, size - 2)) if variant == 1 else ((1, 1), (size - 2, 1), (1, size - 2), (size - 2, size - 2)):
        street_lamp(b, cx, cz, p)
    for facing, x, z in (("north", mid, 0), ("south", mid, size - 1),
                         ("west", 0, mid), ("east", size - 1, mid)):
        jigsaw(b, x, z, facing, STREET, STREET, village_pool(biome, "streets"), p)
    villager(b, mid, 2 if variant == 1 else 3, p)
    return b


def street(p, biome, length, crossing=False):
    streets = village_pool(biome, "streets")
    houses = village_pool(biome, "houses")
    if crossing:
        b = Builder(3, 1, 3)
        b.fill(0, 0, 0, 2, 0, 2, bname(p["path"]))
        jigsaw(b, 1, 0, "north", STREET, STREET, streets, p)
        jigsaw(b, 1, 2, "south", STREET, STREET, streets, p)
        jigsaw(b, 0, 1, "west", STREET, STREET, streets, p)
        jigsaw(b, 2, 1, "east", STREET, STREET, streets, p)
        return b
    b = Builder(3, 5, length)
    b.clear(0, 1, 0, 2, 4, length - 1)
    b.fill(0, 0, 0, 2, 0, length - 1, bname(p["path"]))
    jigsaw(b, 1, 0, "north", STREET, STREET, streets, p)
    jigsaw(b, 1, length - 1, "south", STREET, STREET, streets, p)
    row = length // 2
    jigsaw(b, 0, row, "west", ENTRANCE, ENTRANCE, houses, p)
    jigsaw(b, 2, row, "east", ENTRANCE, ENTRANCE, houses, p)
    street_lamp(b, 0, 1, p)
    return b


def street_end(p):
    b = Builder(3, 5, 3)
    b.clear(0, 1, 0, 2, 4, 2)
    b.fill(0, 0, 0, 2, 0, 2, bname(p["path"]))
    street_lamp(b, 1, 2, p)
    jigsaw(b, 1, 0, "north", STREET, STREET, "minecraft:empty", p)
    return b


def cottage(p, w, d, loot=None, extra=None):
    b = building(w, d)
    house(b, 0, 0, w, d, p, door_side="south", loot=loot)
    if extra:
        extra(b)
    villager(b, w - 2, d - 2, p)
    entrance(b, w // 2, d, p)
    return b


def hut(p):
    """The 1.13 farm shack: a small log and plank hut with a villager."""
    w, d = 4, 5
    b = building(w, d)
    house(b, 0, 0, w, d, p, door_side="south", bed=False)
    b.set(0, 2, 2, "minecraft:glass_pane")
    b.set(w - 1, 2, 2, "minecraft:glass_pane")
    villager(b, 1, 2, p, profession="farmer")
    entrance(b, w // 2, d, p)
    return b


def large_house(p):
    w, d = 9, 7
    b = building(w, d)
    house(b, 0, 0, w, d, p, door_side="south", loot=p["loot"])
    b.set(w - 5, 1, 1, bed(p["bed"], "east", "foot"))
    b.set(w - 4, 1, 1, bed(p["bed"], "east", "head"))
    b.set(w - 2, 1, 3, ("minecraft:furnace", {"facing": "west", "lit": "false"}))
    villager(b, 3, 4, p)
    villager(b, 5, 4, p, baby=True)
    entrance(b, w // 2, d, p)
    return b


def library(p):
    w, d = 9, 7
    b = building(w, d)
    house(b, 0, 0, w, d, p, door_side="south", bed=False)
    for x in range(1, w - 1):
        for y in (1, 2):
            b.set(x, y, 1, "minecraft:bookshelf")
    for z in (3, 4):
        for y in (1, 2):
            b.set(w - 2, y, z, "minecraft:bookshelf")
    b.set(w // 2, 1, 3, ("minecraft:lectern", {"facing": "south", "has_book": "false", "powered": "false"}))
    b.set(2, 1, 4, "minecraft:crafting_table")
    villager(b, w // 2, 4, p, profession="librarian")
    entrance(b, w // 2, d, p)
    return b


def butcher(p):
    w, d = 7, 7
    b = building(w, d)
    house(b, 0, 0, w, d, p, door_side="south", bed=False)
    b.set(1, 1, 1, ("minecraft:smoker", {"facing": "south", "lit": "false"}))
    b.set(2, 1, 1, ("minecraft:smoker", {"facing": "south", "lit": "false"}))
    b.set(w - 2, 1, 1, ("minecraft:cauldron"))
    b.set(w - 2, 1, 3, bname("hay_block"))
    chest(b, 1, 1, 3, "minecraft:chests/village/village_butcher")
    villager(b, 3, 4, p, profession="butcher")
    entrance(b, w // 2, d, p)
    return b


def church(p):
    w, tower, nave = 5, 5, 6
    d = tower + nave
    b = building(w, d, height=11)
    # bell tower at the back
    b.clear(1, 1, 1, w - 2, 7, tower - 2)
    for y in range(1, 8):
        for x in range(w):
            for z in range(tower):
                if x in (0, w - 1) or z in (0, tower - 1):
                    corner = x in (0, w - 1) and z in (0, tower - 1)
                    b.set(x, y, z, pillar(p["log"]) if corner else bname(p["base"]))
    b.fill(0, 0, 0, w - 1, 0, tower - 1, bname(p["floor"]))
    b.set(2, 5, 0, "minecraft:glass_pane")
    b.set(0, 5, 2, "minecraft:glass_pane")
    b.set(w - 1, 5, 2, "minecraft:glass_pane")
    b.fill(0, 8, 0, w - 1, 8, tower - 1, slab(p["slab"]))
    b.set(2, 9, 2, slab(p["slab"]))
    b.set(2, 1, 2, ("minecraft:bell", {"attachment": "floor", "facing": "north"}))
    # nave
    house(b, 0, tower, w, nave, p, door_side="south", bed=False)
    for y in (1, 2):
        b.air(2, y, tower)
        b.air(2, y, tower - 1)
    b.set(2, 1, tower + 1, ("minecraft:brewing_stand", {"has_bottle_0": "false", "has_bottle_1": "false", "has_bottle_2": "false"}))
    for z in (tower + 2, tower + 4):
        b.set(1, 1, z, stairs(p["stairs"], "east"))
        b.set(3, 1, z, stairs(p["stairs"], "west"))
    villager(b, 2, tower + 4, p, profession="cleric")
    entrance(b, 2, d, p)
    return b


def smithy(p):
    w, d = 9, 7
    b = building(w, d)
    blacksmith(b, 0, 1, p, w, d)
    villager(b, 4, 4, p, profession="armorer")
    b.clear(w // 2, 1, 0, w // 2, 2, 0)
    jigsaw(b, w // 2, 0, "north", ENTRANCE, ENTRANCE, "minecraft:empty", p)
    return b


def farm_piece(p, w, d, crops):
    b = Builder(w + 1, 4, d + 1)
    b.clear(0, 1, 0, w - 1, 2, d - 1)
    farm(b, 0, 0, w, d, p, crops)
    villager(b, w // 2, d // 2, p, profession="farmer")
    entrance(b, w // 2, d, p)
    return b


def village_pieces(biome, p):
    def small_1(b):
        b.set(1, 1, 3, ("minecraft:crafting_table"))

    def small_3(b):
        b.set(1, 1, 3, ("minecraft:furnace", {"facing": "east", "lit": "false"}))

    return {
        "town_center_1": town_center(p, biome, 1),
        "town_center_2": town_center(p, biome, 2),
        "street_long": street(p, biome, 13),
        "street_short": street(p, biome, 9),
        "street_crossing": street(p, biome, 3, crossing=True),
        "street_end": street_end(p),
        "hut": hut(p),
        "small_house_1": cottage(p, 5, 5, extra=small_1),
        "small_house_2": cottage(p, 6, 5, loot=p["loot"]),
        "small_house_3": cottage(p, 7, 5, extra=small_3),
        "large_house": large_house(p),
        "library": library(p),
        "church": church(p),
        "butcher": butcher(p),
        "smithy": smithy(p),
        "farm_small": farm_piece(p, 7, 7, ("wheat", "carrots")),
        "farm_large": farm_piece(p, 9, 11, ("potatoes", "wheat")),
    }


def write_villages():
    for biome, p in PALETTES.items():
        for name, b in village_pieces(biome, p).items():
            for entity in b.entities:
                x, y, z = entity["blockPos"]
                for height in (y, y + 1):
                    if b.blocks.get((x, height, z)) != norm(AIR):
                        raise ValueError(f"{biome}/{name} needs air at {(x, height, z)} for a villager")
            write(os.path.join(RES, "data", "classic_structures", "structure", "village",
                               biome, f"{name}.nbt"), b)


def write(path, builder):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    nbt.write_file(path, builder.to_nbt())


def write_json(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        json.dump(obj, f, indent=2)
        f.write("\n")


def write_everything():
    generated_dirs = (
        os.path.join("data", "classic_structures", "structure"),
        os.path.join("data", "classic_structures", "worldgen", "template_pool"),
        os.path.join("data", "minecraft", "worldgen", "structure"),
    )
    for rel in generated_dirs:
        path = os.path.join(RES, rel)
        if os.path.isdir(path):
            shutil.rmtree(path)

    write_villages()

    def pool_file(path, locs, projection="rigid", fallback="minecraft:empty",
                  element_type="minecraft:legacy_single_pool_element"):
        write_json(os.path.join(RES, "data", "classic_structures", "worldgen",
                                "template_pool", path + ".json"), {
            "elements": [{
                "element": {
                    "element_type": element_type,
                    "location": loc,
                    "processors": {"processors": []},
                    "projection": projection,
                },
                "weight": weight,
            } for loc, weight in locs],
            "fallback": fallback,
        })

    for biome in PALETTES:
        def piece(name, weight):
            return (f"classic_structures:village/{biome}/{name}", weight)

        pool_file(f"village/{biome}/town_centers", [piece(n, w) for n, w in TOWN_CENTERS])
        pool_file(f"village/{biome}/streets", [piece(n, w) for n, w in STREET_POOL],
                  "terrain_matching", village_pool(biome, "terminators"))
        pool_file(f"village/{biome}/terminators", [piece("street_end", 1)], "terrain_matching")
        # Legacy elements skip air, leaving villagers inside terrain in existing chunks.
        pool_file(f"village/{biome}/houses", [piece(n, w) for n, w in HOUSE_POOL],
                  element_type="minecraft:single_pool_element")

    structure_dir = os.path.join(RES, "data", "minecraft", "worldgen", "structure")

    for biome in PALETTES:
        write_json(os.path.join(structure_dir, f"village_{biome}.json"), {
            "type": "minecraft:jigsaw",
            "biomes": f"#minecraft:has_structure/village_{biome}",
            "max_distance_from_center": 48,
            "project_start_to_heightmap": "WORLD_SURFACE_WG",
            "size": 4,
            "spawn_overrides": {},
            "start_height": {"absolute": -1},
            "start_pool": village_pool(biome, "town_centers"),
            "step": "surface_structures",
            "terrain_adaptation": "beard_thin",
            "use_expansion_hack": True,
        })


if __name__ == "__main__":
    write_everything()
    print("generated classic structure templates and data files")
