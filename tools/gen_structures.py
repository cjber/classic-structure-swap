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

    def hollow_box(self, x1, y1, z1, x2, y2, z2, wall):
        for x in range(x1, x2 + 1):
            for y in range(y1, y2 + 1):
                for z in range(z1, z2 + 1):
                    edge = x in (x1, x2) or y in (y1, y2) or z in (z1, z2)
                    self.set(x, y, z, wall if edge else AIR)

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


def spawner(b, x, y, z, mob):
    data = {"entity": {"id": mob}}
    b.set(x, y, z, "minecraft:spawner", {
        "id": "minecraft:mob_spawner",
        "SpawnData": data,
        "SpawnPotentials": [{"data": data, "weight": 1}],
        "SpawnCount": 4,
        "SpawnRange": 4,
        "Delay": 0,
        "MinSpawnDelay": 200,
        "MaxSpawnDelay": 800,
        "MaxNearbyEntities": 6,
        "RequiredPlayerRange": 16,
    })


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


def snow_layer():
    return ("minecraft:snow", {"layers": "1"})


def water():
    return ("minecraft:water", {"level": "0"})


def farmland():
    return ("minecraft:farmland", {"moisture": "7"})


def wheat():
    return ("minecraft:wheat", {"age": "7"})


def rail(shape):
    return ("minecraft:rail", {"shape": shape, "waterlogged": "false"})


def door(name, facing, half, hinge="left"):
    return (f"minecraft:{name}_door", {
        "facing": facing, "half": half, "hinge": hinge,
        "open": "false", "powered": "false",
    })


def ladder(facing):
    return ("minecraft:ladder", {"facing": facing, "waterlogged": "false"})


# ---------------------------------------------------------------- villages

PALETTES = {
    "plains": {
        "log": "oak_log", "wall": "oak_planks", "roof": "oak_planks",
        "stairs": "oak", "slab": "cobblestone", "base": "cobblestone",
        "floor": "cobblestone", "path": "gravel", "fence": "oak_fence",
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
        "floor": "cobblestone", "path": "coarse_dirt", "fence": "acacia_fence",
        "door": "acacia", "bed": "orange", "villager": "savanna", "farm_edge": "acacia_log", "loot": "minecraft:chests/village/village_savanna_house",
    },
    "taiga": {
        "log": "spruce_log", "wall": "spruce_planks", "roof": "spruce_planks",
        "stairs": "spruce", "slab": "spruce", "base": "cobblestone",
        "floor": "cobblestone", "path": "gravel", "fence": "spruce_fence",
        "door": "spruce", "bed": "brown", "villager": "taiga", "farm_edge": "spruce_log", "loot": "minecraft:chests/village/village_taiga_house",
    },
    "snowy": {
        "log": "spruce_log", "wall": "spruce_planks", "roof": "spruce_planks",
        "stairs": "spruce", "slab": "spruce", "base": "cobblestone",
        "floor": "cobblestone", "path": "gravel", "fence": "spruce_fence",
        "door": "spruce", "bed": "light_blue", "villager": "snowy",
        "farm_edge": "spruce_log", "loot": "minecraft:chests/village/village_snowy_house", "snow": True,
    },
}


def gable_roof(b, x1, z1, x2, z2, y, along_x, stair_block, fill_block, snow=False):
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
            if snow:
                for x in range(x1, x2 + 1):
                    for z in range(za, zb + 1):
                        if yk + 1 < b.size[1]:
                            b.set(x, yk + 1, z, snow_layer())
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
            if snow:
                for z in range(z1, z2 + 1):
                    for x in range(xa, xb + 1):
                        if yk + 1 < b.size[1]:
                            b.set(x, yk + 1, z, snow_layer())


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
    gable_roof(b, x, z, x2, z2, 4, along_x, p["stairs"], bname(p["roof"]),
               snow=p.get("snow", False))
    if torch_inside:
        tx, tz = x + w // 2, z + d // 2
        b.set(tx, 1, tz, "minecraft:torch")
    if loot and w >= 5 and d >= 5:
        chest(b, x + 1, 1, z + 1, loot)
    if bed and w >= 5 and d >= 5:
        place_bed(b, x, z, w, d, door_side, p)


def farm(b, x, z, w, d, p):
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
                    b.set(xx, 1, zz, wheat())
    # corner fence posts
    for xx in (x, x2):
        for zz in (z, z2):
            b.set(xx, 1, zz, bname(p["fence"]))
            b.set(xx, 2, zz, bname(p["fence"]))
    # composter beside the farm
    b.set(x + w, 0, z, bname(p["base"]))
    b.set(x + w, 1, z, ("minecraft:composter", {"level": "0"}))


def well(b, cx, cz, p):
    # 5x5 rim at ground, 3x3 water inside
    for x in range(cx - 2, cx + 3):
        for z in range(cz - 2, cz + 3):
            if max(abs(x - cx), abs(z - cz)) <= 2:
                b.set(x, 0, z, bname(p["base"]))
    b.fill(cx - 1, 0, cz - 1, cx + 1, 0, cz + 1, water())
    for dx, dz in ((-2, -2), (-2, 2), (2, -2), (2, 2)):
        for y in range(1, 4):
            b.set(cx + dx, y, cz + dz, bname(p["fence"]))
    # slab roof with an open centre
    b.fill(cx - 2, 4, cz - 2, cx + 2, 4, cz + 2, slab(p["slab"]))
    b.air(cx, 4, cz)
    b.set(cx, 1, cz - 2, "minecraft:torch")


def blacksmith(b, x, z, p, w=9, d=7):
    x2, z2 = x + w - 1, z + d - 1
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
    gable_roof(b, x, z, x2, z2, 4, True, p["stairs"], bname(p["roof"]),
               snow=p.get("snow", False))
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

HOUSE_POOL = [("small_house_1", 3), ("small_house_2", 3), ("small_house_3", 2),
              ("large_house", 2), ("library", 1), ("church", 1), ("butcher", 1),
              ("smithy", 2), ("farm_small", 3), ("farm_large", 2)]
STREET_POOL = [("street_long", 4), ("street_short", 2), ("street_crossing", 2)]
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


def building(w, d, p, height=None):
    """An empty building piece: the footprint plus the jigsaw row in front of the door."""
    b = Builder(w, height or piece_height(w, d), d + 1)
    b.clear(0, 1, 0, w - 1, b.size[1] - 1, d)
    return b


def entrance(b, x, z, p):
    jigsaw(b, x, z, "south", ENTRANCE, ENTRANCE, "minecraft:empty", p)


def street_lamp(b, x, z, p):
    b.set(x, 1, z, bname(p["fence"]))
    b.set(x, 2, z, bname(p["fence"]))
    b.set(x, 3, z, "minecraft:torch")


def town_center(p, biome, variant):
    size = 9 if variant == 1 else 11
    mid = size // 2
    b = Builder(size, 7, size)
    b.clear(0, 1, 0, size - 1, 6, size - 1)
    b.fill(0, 0, 0, size - 1, 0, size - 1, bname(p["path"]))
    well(b, mid, mid, p)
    if variant == 2:
        for cx, cz in ((1, 1), (size - 2, 1), (1, size - 2), (size - 2, size - 2)):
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
    b = Builder(3, 4, length)
    b.clear(0, 1, 0, 2, 3, length - 1)
    b.fill(0, 0, 0, 2, 0, length - 1, bname(p["path"]))
    jigsaw(b, 1, 0, "north", STREET, STREET, streets, p)
    jigsaw(b, 1, length - 1, "south", STREET, STREET, streets, p)
    rows = (3, length - 4) if length > 10 else (2,)
    for z in rows:
        jigsaw(b, 0, z, "west", ENTRANCE, ENTRANCE, houses, p)
        jigsaw(b, 2, z, "east", ENTRANCE, ENTRANCE, houses, p)
    street_lamp(b, 0, length // 2 + (1 if length > 10 else 2), p)
    return b


def street_end(p):
    b = Builder(3, 4, 3)
    b.clear(0, 1, 0, 2, 3, 2)
    b.fill(0, 0, 0, 2, 0, 2, bname(p["path"]))
    street_lamp(b, 1, 2, p)
    jigsaw(b, 1, 0, "north", STREET, STREET, "minecraft:empty", p)
    return b


def cottage(p, w, d, loot=None, extra=None):
    b = building(w, d, p)
    house(b, 0, 0, w, d, p, door_side="south", loot=loot)
    if extra:
        extra(b)
    villager(b, w - 2, d - 2, p)
    entrance(b, w // 2, d, p)
    return b


def large_house(p):
    w, d = 9, 7
    b = building(w, d, p)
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
    b = building(w, d, p)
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
    b = building(w, d, p)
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
    b = building(w, d, p, height=11)
    # bell tower at the back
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
    b = Builder(w, piece_height(w, d), d + 1)
    b.clear(0, 1, 0, w - 1, b.size[1] - 1, d)
    blacksmith(b, 0, 1, p, w, d)
    villager(b, 4, 4, p, profession="armorer")
    jigsaw(b, w // 2, 0, "north", ENTRANCE, ENTRANCE, "minecraft:empty", p)
    return b


def farm_piece(p, w, d):
    b = Builder(w + 1, 4, d + 1)
    b.clear(0, 1, 0, w, 3, d)
    farm(b, 0, 0, w, d, p)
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
        "street_long": street(p, biome, 15),
        "street_short": street(p, biome, 9),
        "street_crossing": street(p, biome, 3, crossing=True),
        "street_end": street_end(p),
        "small_house_1": cottage(p, 5, 5, extra=small_1),
        "small_house_2": cottage(p, 6, 5, loot=p["loot"]),
        "small_house_3": cottage(p, 7, 5, extra=small_3),
        "large_house": large_house(p),
        "library": library(p),
        "church": church(p),
        "butcher": butcher(p),
        "smithy": smithy(p),
        "farm_small": farm_piece(p, 7, 7),
        "farm_large": farm_piece(p, 9, 11),
    }


def write_villages():
    for biome, p in PALETTES.items():
        for name, b in village_pieces(biome, p).items():
            write(os.path.join(RES, "data", "classic_structures", "structure", "village",
                               biome, f"{name}.nbt"), b)


# ---------------------------------------------------------------- desert pyramid

def desert_pyramid():
    sx = sz = 21
    sy = 22
    b = Builder(sx, sy, sz)
    # base block from ground to y=5 (contains the treasure room)
    b.fill(0, 0, 0, 20, 5, 20, "minecraft:sandstone")
    # decorative terracotta bands on the base
    for x in range(0, 21):
        for z in range(0, 21):
            if x in (0, 20) or z in (0, 20):
                if (x + z) % 4 in (0, 1):
                    b.set(x, 5, z, "minecraft:orange_terracotta")
                elif (x + z) % 8 == 2:
                    b.set(x, 5, z, "minecraft:blue_terracotta")
    # treasure room
    b.clear(6, 1, 6, 14, 5, 14)
    b.fill(6, 0, 6, 14, 0, 14, "minecraft:sandstone")
    b.fill(6, 6, 6, 14, 6, 14, "minecraft:sandstone")
    # entrance corridor on the north side
    b.clear(9, 1, 0, 11, 4, 6)
    b.fill(9, 0, 0, 11, 0, 6, "minecraft:sandstone")
    # doorway frame
    for y in (1, 2, 3, 4):
        b.set(8, y, 0, "minecraft:chiseled_sandstone")
        b.set(12, y, 0, "minecraft:chiseled_sandstone")
    b.set(10, 4, 0, "minecraft:chiseled_sandstone")
    # inner pillars
    for x, z in ((6, 6), (14, 6), (6, 14), (14, 14)):
        b.fill(x, 1, z, x, 5, z, "minecraft:chiseled_sandstone")
    # tnt trap under the centre plate
    b.fill(9, 0, 9, 11, 0, 11, "minecraft:tnt")
    b.set(10, 1, 10, ("minecraft:stone_pressure_plate", {"powered": "false"}))
    # loot chests and gold blocks in the corners
    for x, z in ((7, 7), (13, 7), (7, 13), (13, 13)):
        b.set(x, 0, z, "minecraft:gold_block")
        chest(b, x, 1, z, "minecraft:chests/desert_pyramid")
    for tx, tz in ((8, 8), (12, 8), (8, 12), (12, 12)):
        b.set(tx, 1, tz, "minecraft:torch")
    # stepped pyramid above the room
    for i in range(0, 8):
        y = 6 + i
        r = 10 - i
        b.fill(10 - r, y, 10 - r, 10 + r, y, 10 + r, "minecraft:sandstone")
    b.fill(8, 13, 8, 12, 13, 12, "minecraft:sandstone")
    b.fill(8, 14, 8, 12, 15, 12, "minecraft:sandstone")
    b.fill(9, 16, 9, 11, 16, 11, "minecraft:sandstone")
    b.set(10, 17, 10, "minecraft:chiseled_sandstone")
    # four corner towers
    for tx in (2, 17):
        for tz in (2, 17):
            b.fill(tx, 6, tz, tx + 1, 18, tz + 1, "minecraft:sandstone")
            b.fill(tx, 19, tz, tx + 1, 19, tz + 1, "minecraft:chiseled_sandstone")
            b.set(tx, 19, tz, "minecraft:chiseled_sandstone")
            b.set(tx + 1, 19, tz + 1, "minecraft:chiseled_sandstone")
            # terracotta accent ring
            for y in (12, 13):
                b.set(tx, y, tz, "minecraft:orange_terracotta")
                b.set(tx + 1, y, tz + 1, "minecraft:blue_terracotta")
    # decorative crenellations around first tier edge
    for x in range(1, 20, 2):
        b.set(x, 7, 1, "minecraft:sandstone")
        b.set(x, 7, 19, "minecraft:sandstone")
    for z in range(1, 20, 2):
        b.set(1, 7, z, "minecraft:sandstone")
        b.set(19, 7, z, "minecraft:sandstone")
    out = os.path.join(RES, "data", "classic_structures", "structure", "desert_pyramid.nbt")
    write(out, b)


# ---------------------------------------------------------------- jungle pyramid

def jungle_pyramid():
    sx = sz = 17
    sy = 15
    b = Builder(sx, sy, sz)
    # solid stepped pyramid of mossy cobblestone
    for y in range(0, 8):
        r = 8 - y
        for x in range(8 - r, 8 + r + 1):
            for z in range(8 - r, 8 + r + 1):
                block = "minecraft:mossy_cobblestone" if (x * 3 + z * 5 + y) % 5 < 3 else "minecraft:cobblestone"
                b.set(x, y, z, block)
    # top platform and altar
    b.fill(7, 8, 7, 9, 8, 9, "minecraft:mossy_cobblestone")
    b.fill(7, 9, 7, 9, 10, 9, "minecraft:chiseled_stone_bricks")
    b.set(8, 9, 8, "minecraft:gold_block")
    b.fill(7, 11, 7, 9, 11, 9, "minecraft:mossy_cobblestone")
    b.set(8, 12, 8, "minecraft:chiseled_stone_bricks")
    # chamber and floor
    b.clear(5, 1, 5, 11, 4, 11)
    b.fill(5, 0, 5, 11, 0, 11, "minecraft:cobblestone")
    # entrance corridor north, opening through the wall at z=1
    b.clear(7, 1, 1, 9, 3, 5)
    b.clear(7, 4, 1, 9, 4, 2)
    for y in (1, 2, 3):
        b.set(6, y, 1, "minecraft:chiseled_stone_bricks")
        b.set(10, y, 1, "minecraft:chiseled_stone_bricks")
    b.set(8, 4, 1, "minecraft:chiseled_stone_bricks")
    b.set(8, 5, 1, "minecraft:chiseled_stone_bricks")
    b.set(8, 1, 3, stairs("stone_brick", "north"))
    b.set(8, 1, 2, stairs("stone_brick", "north"))
    # tripwire trap in front of the chests
    b.set(4, 3, 8, ("minecraft:tripwire_hook", {"attached": "false", "facing": "east", "powered": "false"}))
    b.set(12, 3, 8, ("minecraft:tripwire_hook", {"attached": "false", "facing": "west", "powered": "false"}))
    for x in (5, 6, 7, 8, 9, 10, 11):
        b.set(x, 3, 8, ("minecraft:tripwire", {
            "attached": "false", "disarmed": "false", "east": "true", "north": "false",
            "powered": "false", "south": "false", "west": "true", "waterlogged": "false"}))
    # dispenser traps in the chamber walls, behind the tripwire hooks
    for x, z, facing in ((3, 8, "east"), (13, 8, "west"), (8, 4, "south"), (8, 12, "north")):
        b.set(x, 3, z, ("minecraft:dispenser", {"facing": facing, "triggered": "false"}),
              {"id": "minecraft:dispenser", "LootTable": "minecraft:chests/jungle_temple_dispenser"})
    # chests in the chamber
    chest(b, 7, 1, 10, "minecraft:chests/jungle_temple")
    chest(b, 9, 1, 10, "minecraft:chests/jungle_temple")
    # floor torches
    for tx, tz in ((6, 6), (10, 6), (6, 9), (10, 9)):
        b.set(tx, 1, tz, "minecraft:torch")
    # mossy accents at the base
    for x, z in ((2, 3), (14, 6), (4, 14), (12, 13)):
        b.set(x, 0, z, "minecraft:mossy_cobblestone")
    out = os.path.join(RES, "data", "classic_structures", "structure", "jungle_pyramid.nbt")
    write(out, b)


# ---------------------------------------------------------------- swamp hut

def swamp_hut():
    sx = sz = 9
    sy = 12
    b = Builder(sx, sy, sz)
    # stilts
    for x, z in ((1, 1), (7, 1), (1, 7), (7, 7), (4, 1), (4, 7)):
        for y in range(0, 3):
            b.set(x, y, z, log("oak_log"))
    # platform
    b.fill(1, 3, 1, 7, 3, 7, "minecraft:oak_planks")
    # walls y=4..6
    for y in (4, 5, 6):
        for x in range(1, 8):
            for z in range(1, 8):
                if x in (1, 7) or z in (1, 7):
                    if x in (1, 7) and z in (1, 7):
                        b.set(x, y, z, log("oak_log"))
                    else:
                        b.set(x, y, z, "minecraft:oak_planks")
    # clear interior, doorway and exterior ladder on the north side
    b.clear(2, 4, 2, 6, 6, 6)
    b.clear(4, 4, 1, 4, 6, 1)
    for y in (0, 1, 2, 3):
        b.set(4, y, 0, ladder("north"))
    # window gaps
    b.set(1, 5, 4, "minecraft:glass_pane")
    b.set(7, 5, 4, "minecraft:glass_pane")
    b.air(4, 4, 1)
    b.air(4, 5, 1)
    # interior
    b.set(3, 4, 5, "minecraft:cauldron")
    b.set(5, 4, 5, ("minecraft:flower_pot", {}))
    b.set(2, 4, 2, "minecraft:crafting_table")
    chest(b, 6, 4, 2, "classic_structures:chests/swamp_hut")
    # roof
    gable_roof(b, 1, 1, 7, 7, 7, True, "spruce", "minecraft:spruce_planks")
    b.set(4, 11, 4, "minecraft:spruce_fence")
    out = os.path.join(RES, "data", "classic_structures", "structure", "swamp_hut.nbt")
    write(out, b)


# ---------------------------------------------------------------- mineshaft

def mineshaft_corridor_x(b, x1, x2, zc, y0=0, torch_step=9):
    for x in range(x1, x2 + 1):
        for z in range(zc - 1, zc + 2):
            b.set(x, y0, z, "minecraft:oak_planks")
            for y in range(y0 + 1, y0 + 4):
                b.set(x, y, z, AIR)
        b.set(x, y0 + 1, zc, rail("east_west"))
    for x in range(x1, x2 + 1):
        if (x - x1) % 6 == 0 and x not in (x1, x2):
            for z in (zc - 1, zc + 1):
                for y in range(y0 + 1, y0 + 4):
                    b.set(x, y, z, "minecraft:oak_fence")
            for z in range(zc - 1, zc + 2):
                b.set(x, y0 + 4, z, "minecraft:oak_planks")
    for x in range(x1 + 3, x2, torch_step):
        if not ((x - x1) % 6 == 0):
            b.set(x, y0 + 1, zc + 1, "minecraft:torch")


def mineshaft_corridor_z(b, z1, z2, xc, y0=0, torch_step=9):
    for z in range(z1, z2 + 1):
        for x in range(xc - 1, xc + 2):
            b.set(x, y0, z, "minecraft:oak_planks")
            for y in range(y0 + 1, y0 + 4):
                b.set(x, y, z, AIR)
        b.set(xc, y0 + 1, z, rail("north_south"))
    for z in range(z1, z2 + 1):
        if (z - z1) % 6 == 0 and z not in (z1, z2):
            for x in (xc - 1, xc + 1):
                for y in range(y0 + 1, y0 + 4):
                    b.set(x, y, z, "minecraft:oak_fence")
            for x in range(xc - 1, xc + 2):
                b.set(x, y0 + 4, z, "minecraft:oak_planks")
    for z in range(z1 + 3, z2, torch_step):
        if not ((z - z1) % 6 == 0):
            b.set(xc + 1, y0 + 1, z, "minecraft:torch")


def mineshaft_room(b, xc, zc, y0=0, w=7, d=7, spawn=None, loot=None):
    x1, z1 = xc - w // 2, zc - d // 2
    x2, z2 = x1 + w - 1, z1 + d - 1
    b.fill(x1, y0, z1, x2, y0, z2, "minecraft:oak_planks")
    b.clear(x1, y0 + 1, z1, x2, y0 + 3, z2)
    for x in (x1, x2):
        for z in (z1, z2):
            for y in range(y0 + 1, y0 + 4):
                b.set(x, y, z, "minecraft:oak_fence")
    for x in range(x1, x2 + 1, 3):
        for z in range(z1, z2 + 1, 3):
            b.fill(x, y0 + 4, z, x, y0 + 4, z, "minecraft:oak_planks")
    if spawn:
        spawner(b, xc, y0 + 1, zc, spawn)
    if loot:
        chest(b, x1 + 1, y0 + 1, z1 + 1, loot)
    for cx, cz in ((x1 + 1, z2 - 1), (x2 - 1, z1 + 1)):
        b.set(cx, y0 + 3, cz, "minecraft:cobweb")
    b.set(x1 + 1, y0 + 1, zc, "minecraft:torch")
    b.set(x2 - 1, y0 + 1, zc, "minecraft:torch")


def mineshaft_variant(name, variant):
    sx = sz = 64
    sy = 6
    b = Builder(sx, sy, sz)
    if variant == 1:
        mineshaft_corridor_x(b, 2, 61, 31)
        mineshaft_corridor_z(b, 2, 61, 31)
        mineshaft_room(b, 42, 31, spawn="minecraft:cave_spider")
        chest(b, 10, 1, 32, "minecraft:chests/abandoned_mineshaft")
        chest(b, 52, 1, 30, "minecraft:chests/abandoned_mineshaft")
        # support pillars in the junction room
        for x in (28, 34):
            for z in (28, 34):
                b.fill(x, 0, z, x, 4, z, "minecraft:oak_fence")
    elif variant == 2:
        mineshaft_corridor_x(b, 2, 61, 14)
        mineshaft_corridor_x(b, 2, 61, 48)
        mineshaft_corridor_z(b, 14, 48, 18)
        mineshaft_corridor_z(b, 14, 48, 46)
        mineshaft_room(b, 32, 48, spawn="minecraft:cave_spider")
        mineshaft_room(b, 32, 14)
        chest(b, 20, 1, 47, "minecraft:chests/abandoned_mineshaft")
        chest(b, 55, 1, 13, "minecraft:chests/abandoned_mineshaft")
        b.set(40, 1, 15, "minecraft:cobweb")
        b.set(41, 1, 15, "minecraft:cobweb")
    elif variant == 3:
        mineshaft_corridor_x(b, 2, 61, 22)
        mineshaft_corridor_z(b, 22, 58, 14)
        mineshaft_corridor_z(b, 6, 22, 46)
        mineshaft_corridor_x(b, 14, 46, 58)
        mineshaft_room(b, 46, 58, spawn="minecraft:cave_spider")
        mineshaft_room(b, 14, 58)
        chest(b, 30, 1, 21, "minecraft:chests/abandoned_mineshaft")
        chest(b, 45, 1, 12, "minecraft:chests/abandoned_mineshaft")
        for cx, cz in ((20, 22), (40, 58)):
            b.set(cx, 1, cz, "minecraft:cobweb")
            b.set(cx, 2, cz, "minecraft:cobweb")
    elif variant == 4:
        mineshaft_corridor_x(b, 2, 61, 20)
        mineshaft_corridor_z(b, 6, 58, 46)
        mineshaft_corridor_x(b, 14, 46, 58)
        mineshaft_corridor_z(b, 20, 58, 14)
        mineshaft_room(b, 30, 20, spawn="minecraft:cave_spider")
        mineshaft_room(b, 14, 58, loot="minecraft:chests/abandoned_mineshaft")
        chest(b, 50, 1, 19, "minecraft:chests/abandoned_mineshaft")
        chest(b, 20, 1, 57, "minecraft:chests/abandoned_mineshaft")
        for cx, cz in ((24, 20), (46, 34), (14, 38)):
            b.set(cx, 1, cz, "minecraft:cobweb")
    else:
        mineshaft_corridor_x(b, 2, 61, 12)
        mineshaft_corridor_x(b, 2, 61, 52)
        mineshaft_corridor_z(b, 12, 52, 10)
        mineshaft_corridor_z(b, 12, 52, 54)
        mineshaft_room(b, 32, 12, spawn="minecraft:cave_spider")
        mineshaft_room(b, 32, 52, loot="minecraft:chests/abandoned_mineshaft")
        chest(b, 8, 1, 50, "minecraft:chests/abandoned_mineshaft")
        chest(b, 56, 1, 14, "minecraft:chests/abandoned_mineshaft")
        for cx, cz in ((32, 6), (32, 58), (8, 32), (56, 32)):
            b.set(cx, 1, cz, "minecraft:cobweb")
    out = os.path.join(RES, "data", "classic_structures", "structure", "mineshaft", f"{name}.nbt")
    write(out, b)


# ---------------------------------------------------------------- json output

def write(path, builder):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    nbt.write_file(path, builder.to_nbt())


def write_json(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        json.dump(obj, f, indent=2)
        f.write("\n")


def swamp_hut_loot():
    def item(name, weight, min_count=None, max_count=None):
        entry = {"type": "minecraft:item", "name": f"minecraft:{name}", "weight": weight}
        if min_count is not None:
            entry["functions"] = [{
                "function": "minecraft:set_count",
                "add": False,
                "count": {
                    "type": "minecraft:uniform",
                    "min": float(min_count),
                    "max": float(max_count),
                },
            }]
        return entry

    return {
        "type": "minecraft:chest",
        "pools": [{
            "rolls": {"type": "minecraft:uniform", "min": 2.0, "max": 5.0},
            "bonus_rolls": 0.0,
            "entries": [
                item("slime_ball", 8, 1, 3),
                item("lily_pad", 8, 1, 4),
                item("spider_eye", 6, 1, 2),
                item("glow_berries", 6, 2, 5),
                item("emerald", 2, 1, 2),
                item("iron_ingot", 2, 1, 2),
                item("golden_apple", 1),
                item("name_tag", 1),
            ],
        }],
    }


def write_everything():
    generated_dirs = (
        os.path.join("data", "classic_structures", "structure"),
        os.path.join("data", "classic_structures", "worldgen", "template_pool"),
        os.path.join("data", "classic_structures", "loot_table"),
        os.path.join("data", "minecraft", "worldgen", "structure"),
    )
    for rel in generated_dirs:
        path = os.path.join(RES, rel)
        if os.path.isdir(path):
            shutil.rmtree(path)

    write_villages()
    desert_pyramid()
    jungle_pyramid()
    swamp_hut()
    for variant in range(1, 6):
        mineshaft_variant(f"shaft_{variant}", variant)

    write_json(os.path.join(RES, "data", "classic_structures", "loot_table",
                            "chests", "swamp_hut.json"), swamp_hut_loot())

    def pool_file(path, locs, projection="rigid", fallback="minecraft:empty"):
        write_json(os.path.join(RES, "data", "classic_structures", "worldgen",
                                "template_pool", path + ".json"), {
            "elements": [{
                "element": {
                    "element_type": "minecraft:legacy_single_pool_element",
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
        pool_file(f"village/{biome}/houses", [piece(n, w) for n, w in HOUSE_POOL])
    pool_file("mineshaft/start", [(f"classic_structures:mineshaft/shaft_{variant}", 1)
                                  for variant in range(1, 6)])
    single_pools = {
        "desert_pyramid": "classic_structures:desert_pyramid",
        "jungle_pyramid": "classic_structures:jungle_pyramid",
        "swamp_hut": "classic_structures:swamp_hut",
    }
    for key, loc in single_pools.items():
        pool_file(key, [(loc, 1)])

    structure_dir = os.path.join(RES, "data", "minecraft", "worldgen", "structure")

    for biome in PALETTES:
        write_json(os.path.join(structure_dir, f"village_{biome}.json"), {
            "type": "minecraft:jigsaw",
            "biomes": f"#minecraft:has_structure/village_{biome}",
            "max_distance_from_center": 80,
            "project_start_to_heightmap": "WORLD_SURFACE_WG",
            "size": 7,
            "spawn_overrides": {},
            "start_height": {"absolute": -1},
            "start_pool": village_pool(biome, "town_centers"),
            "step": "surface_structures",
            "terrain_adaptation": "beard_thin",
            "use_expansion_hack": True,
        })

    for name, biome in (("mineshaft", "mineshaft"), ("mineshaft_mesa", "mineshaft_mesa")):
        write_json(os.path.join(structure_dir, name + ".json"), {
            "type": "minecraft:jigsaw",
            "biomes": f"#minecraft:has_structure/{biome}",
            "liquid_settings": "ignore_waterlogging",
            "max_distance_from_center": 116,
            "size": 2,
            "spawn_overrides": {},
            "start_height": {
                "type": "minecraft:uniform",
                "max_inclusive": {"absolute": 10},
                "min_inclusive": {"absolute": -50},
            },
            "start_pool": "classic_structures:mineshaft/start",
            "step": "underground_structures",
            "terrain_adaptation": "none",
            "use_expansion_hack": False,
        })

    for name, biome in (("desert_pyramid", "desert_pyramid"),
                        ("jungle_pyramid", "jungle_temple"),
                        ("swamp_hut", "swamp_hut")):
        spec = {
            "type": "minecraft:jigsaw",
            "biomes": f"#minecraft:has_structure/{biome}",
            "max_distance_from_center": 80,
            "project_start_to_heightmap": "WORLD_SURFACE_WG",
            "size": 2,
            "spawn_overrides": {},
            "start_height": {"absolute": 0},
            "start_pool": f"classic_structures:{name}",
            "step": "surface_structures",
            "terrain_adaptation": "beard_thin",
            "use_expansion_hack": False,
        }
        if name == "swamp_hut":
            spec["spawn_overrides"] = {
                "creature": {
                    "bounding_box": "piece",
                    "spawns": [{"type": "minecraft:cat", "maxCount": 1, "minCount": 1, "weight": 1}],
                },
                "monster": {
                    "bounding_box": "piece",
                    "spawns": [{"type": "minecraft:witch", "maxCount": 1, "minCount": 1, "weight": 1}],
                },
            }
        write_json(os.path.join(structure_dir, name + ".json"), spec)


if __name__ == "__main__":
    write_everything()
    print("generated classic structure templates and data files")
