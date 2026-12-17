package dev.cjber.classicstructures;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.inventory.LootableInventory;
import net.minecraft.loot.LootTable;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.gen.structure.JigsawStructure;
import net.minecraft.world.gen.structure.Structure;

public class ClassicStructureSwapGameTest implements FabricGameTest {
    private static final List<String> SWAPPED = StructureCatalog.SWAPPED_STRUCTURES;

    private static final Map<String, String> EXPECTED_POOLS = Map.ofEntries(
            Map.entry("minecraft:village_plains", "classic_structures:village/plains/town_centers"),
            Map.entry("minecraft:village_desert", "classic_structures:village/desert/town_centers"),
            Map.entry("minecraft:village_savanna", "classic_structures:village/savanna/town_centers"),
            Map.entry("minecraft:village_snowy", "classic_structures:village/snowy/town_centers"),
            Map.entry("minecraft:village_taiga", "classic_structures:village/taiga/town_centers"),
            Map.entry("minecraft:mineshaft", "classic_structures:mineshaft/start"),
            Map.entry("minecraft:mineshaft_mesa", "classic_structures:mineshaft/start"),
            Map.entry("minecraft:desert_pyramid", "classic_structures:desert_pyramid"),
            Map.entry("minecraft:jungle_pyramid", "classic_structures:jungle_pyramid"),
            Map.entry("minecraft:swamp_hut", "classic_structures:swamp_hut"));

    private static final List<String> BIOMES =
            List.of("plains", "desert", "savanna", "taiga", "snowy");
    private static final List<String> VILLAGE_PIECES = List.of(
            "town_center_1", "town_center_2", "street_long", "street_short", "street_crossing",
            "street_end", "small_house_1", "small_house_2", "small_house_3", "large_house",
            "library", "church", "butcher", "smithy", "farm_small", "farm_large");

    private record Scan(Set<Block> blocks, Set<String> lootTables) {}

    private static String startPool(Structure structure) {
        try {
            Field field = JigsawStructure.class.getDeclaredField("startPool");
            field.setAccessible(true);
            Object entry = field.get(structure);
            return (String) entry.getClass().getMethod("getIdAsString").invoke(entry);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void structureOverridesAreActive(TestContext test) {
        Registry<Structure> registry =
                test.getWorld().getRegistryManager().get(RegistryKeys.STRUCTURE);
        for (String id : SWAPPED) {
            Structure structure = registry.get(Identifier.of(id));
            test.assertTrue(structure != null, "Missing structure " + id);
            test.assertTrue(
                    structure instanceof JigsawStructure,
                    id + " should use the classic jigsaw structure, was "
                            + (structure == null ? "null" : structure.getClass().getName()));
            String pool = startPool(structure);
            test.assertEquals(pool, EXPECTED_POOLS.get(id), "Start pool for " + id);
        }
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void templatesLoad(TestContext test) {
        List<String> templates = new java.util.ArrayList<>();
        for (String biome : BIOMES) {
            for (String piece : VILLAGE_PIECES) {
                templates.add("village/" + biome + "/" + piece);
            }
        }
        templates.addAll(List.of(
                "mineshaft/shaft_1",
                "mineshaft/shaft_2",
                "mineshaft/shaft_3",
                "mineshaft/shaft_4",
                "mineshaft/shaft_5",
                "desert_pyramid",
                "jungle_pyramid",
                "swamp_hut"));
        for (String template : templates) {
            Identifier id = Identifier.of("classic_structures", template);
            var loaded = test.getWorld().getServer().getStructureTemplateManager()
                    .getTemplate(id);
            test.assertTrue(loaded.isPresent(), "Template did not load: " + id);
        }
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void lootTablesLoad(TestContext test) {
        RegistryKey<LootTable> key = RegistryKey.of(
                RegistryKeys.LOOT_TABLE, Identifier.of("classic_structures", "chests/swamp_hut"));
        LootTable table = test.getWorld().getServer().getReloadableRegistries().getLootTable(key);
        test.assertTrue(table != null, "Swamp hut loot table did not load");
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void commandListsStructures(TestContext test) {
        var server = test.getWorld().getServer();
        var source = server.getCommandSource().withWorld(test.getWorld());
        var dispatcher = server.getCommandManager().getDispatcher();
        int result;
        try {
            result = dispatcher.execute(dispatcher.parse("classicswap list", source));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        test.assertEquals(result, 10, "classicswap list result");
        test.complete();
    }

    private static void loadChunks(TestContext test, int x, int z) {
        loadChunks(test, x, z, 8);
    }

    private static void loadChunks(TestContext test, int x, int z, int radius) {
        int chunkX = x >> 4;
        int chunkZ = z >> 4;
        for (int cx = chunkX - radius; cx <= chunkX + radius; cx++) {
            for (int cz = chunkZ - radius; cz <= chunkZ + radius; cz++) {
                test.getWorld().getChunk(cx, cz);
            }
        }
    }

    private static int place(TestContext test, String structureType, int x, int z) {
        loadChunks(test, x, z);
        int y = test.getWorld().getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
        String command = "place structure " + structureType + " " + x + " " + y + " " + z;
        var server = test.getWorld().getServer();
        server.getCommandManager().executeWithPrefix(
                server.getCommandSource().withWorld(test.getWorld()).withPosition(Vec3d.ofCenter(new BlockPos(x, y, z))),
                command);
        return y;
    }

    private static Scan scan(TestContext test, int x, int y, int z, int rx, int ry, int rz) {
        Set<Block> blocks = new HashSet<>();
        Set<String> lootTables = new HashSet<>();
        for (int bx = x - rx; bx <= x + rx; bx++) {
            for (int by = y - ry; by <= y + ry; by++) {
                for (int bz = z - rz; bz <= z + rz; bz++) {
                    BlockPos pos = new BlockPos(bx, by, bz);
                    BlockState state = test.getWorld().getBlockState(pos);
                    Block block = state.getBlock();
                    blocks.add(block);
                    if (state.isOf(Blocks.CHEST) || state.isOf(Blocks.DISPENSER)) {
                        BlockEntity entity = test.getWorld().getBlockEntity(pos);
                        if (entity instanceof LootableInventory inventory) {
                            RegistryKey<LootTable> key = inventory.getLootTable();
                            if (key != null) {
                                lootTables.add(key.getValue().toString());
                            }
                        }
                    }
                }
            }
        }
        return new Scan(blocks, lootTables);
    }

    private static void assertHas(TestContext test, Scan scan, String label, Block... expected) {
        for (Block block : expected) {
            test.assertTrue(scan.blocks().contains(block),
                    label + " missing " + block.getTranslationKey());
        }
    }

    private static void assertLoot(TestContext test, Scan scan, String label, String... expected) {
        for (String table : expected) {
            test.assertTrue(scan.lootTables().contains(table),
                    label + " missing loot table " + table + ", found " + scan.lootTables());
        }
    }

    private static <T extends Entity> int countEntities(TestContext test, int x, int y, int z,
                                                       int rx, int ry, int rz, Class<T> type) {
        Box box = new Box(x - rx, y - ry, z - rz, x + rx, y + ry, z + rz);
        return test.getWorld().getEntitiesByClass(type, box, entity -> true).size();
    }

    private static Scan checkVillage(TestContext test, String structure, int x, int z, Block... expected) {
        int y = place(test, structure, x, z);
        Scan scan = scan(test, x, y - 4, z, 90, 18, 90);
        assertHas(test, scan, structure, expected);
        int villagers = countEntities(test, x, y, z, 90, 18, 90, VillagerEntity.class);
        test.assertTrue(villagers >= 3, structure + " generated " + villagers + " villagers");
        return scan;
    }

    @GameTest(templateName = EMPTY_STRUCTURE, tickLimit = 400)
    public void plainsVillageGeneratesClassicLayout(TestContext test) {
        checkVillage(test, "minecraft:village_plains", 400, 400,
                Blocks.GRAVEL, Blocks.COBBLESTONE_SLAB, Blocks.OAK_PLANKS, Blocks.OAK_LOG,
                Blocks.OAK_FENCE, Blocks.OAK_STAIRS, Blocks.OAK_DOOR, Blocks.WATER, Blocks.TORCH);
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE, tickLimit = 400)
    public void desertVillageGeneratesClassicLayout(TestContext test) {
        checkVillage(test, "minecraft:village_desert", 1000, 400,
                Blocks.SANDSTONE, Blocks.SMOOTH_SANDSTONE, Blocks.CUT_SANDSTONE,
                Blocks.SANDSTONE_STAIRS, Blocks.ACACIA_FENCE, Blocks.ACACIA_DOOR,
                Blocks.WATER, Blocks.SANDSTONE_SLAB);
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE, tickLimit = 400)
    public void savannaVillageGeneratesClassicLayout(TestContext test) {
        checkVillage(test, "minecraft:village_savanna", 1000, 600,
                Blocks.ACACIA_PLANKS, Blocks.ACACIA_LOG, Blocks.ACACIA_STAIRS,
                Blocks.ACACIA_FENCE, Blocks.ACACIA_DOOR, Blocks.COARSE_DIRT, Blocks.WATER);
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE, tickLimit = 400)
    public void taigaVillageGeneratesClassicLayout(TestContext test) {
        checkVillage(test, "minecraft:village_taiga", 1000, 800,
                Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_LOG, Blocks.SPRUCE_STAIRS,
                Blocks.SPRUCE_FENCE, Blocks.SPRUCE_DOOR, Blocks.GRAVEL, Blocks.WATER);
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE, tickLimit = 400)
    public void snowyVillageGeneratesClassicLayout(TestContext test) {
        checkVillage(test, "minecraft:village_snowy", 1000, 1000,
                Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_LOG, Blocks.SNOW, Blocks.SPRUCE_FENCE,
                Blocks.SPRUCE_DOOR, Blocks.GRAVEL, Blocks.WATER);
        test.complete();
    }

    private static Scan checkPiece(TestContext test, String biome, String piece, int x, int z,
            Block... expected) {
        loadChunks(test, x, z, 2);
        int y = test.getWorld().getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
        var server = test.getWorld().getServer();
        server.getCommandManager().executeWithPrefix(
                server.getCommandSource().withWorld(test.getWorld())
                        .withPosition(Vec3d.ofCenter(new BlockPos(x, y, z))),
                "place template classic_structures:village/" + biome + "/" + piece + " " + x + " "
                        + y + " " + z);
        Scan scan = scan(test, x + 6, y + 5, z + 6, 8, 8, 8);
        assertHas(test, scan, biome + " " + piece, expected);
        return scan;
    }

    @GameTest(templateName = EMPTY_STRUCTURE, tickLimit = 400)
    public void villageBuildingsHoldTheirFurnishings(TestContext test) {
        record Palette(String biome, Block door, Block bed, Block fence, String loot) {}
        List<Palette> palettes = List.of(
                new Palette("plains", Blocks.OAK_DOOR, Blocks.WHITE_BED, Blocks.OAK_FENCE,
                        "village_plains_house"),
                new Palette("desert", Blocks.ACACIA_DOOR, Blocks.YELLOW_BED, Blocks.ACACIA_FENCE,
                        "village_desert_house"),
                new Palette("savanna", Blocks.ACACIA_DOOR, Blocks.ORANGE_BED, Blocks.ACACIA_FENCE,
                        "village_savanna_house"),
                new Palette("taiga", Blocks.SPRUCE_DOOR, Blocks.BROWN_BED, Blocks.SPRUCE_FENCE,
                        "village_taiga_house"),
                new Palette("snowy", Blocks.SPRUCE_DOOR, Blocks.LIGHT_BLUE_BED, Blocks.SPRUCE_FENCE,
                        "village_snowy_house"));
        int x = 200;
        for (Palette p : palettes) {
            int z = 1400;
            Scan house = checkPiece(test, p.biome(), "small_house_2", x, z += 24, p.door(),
                    p.bed(), Blocks.CHEST, Blocks.GLASS_PANE, Blocks.TORCH);
            assertLoot(test, house, p.biome() + " house", "minecraft:chests/village/" + p.loot());
            checkPiece(test, p.biome(), "large_house", x, z += 24, p.door(), p.bed(),
                    Blocks.FURNACE, Blocks.CHEST);
            checkPiece(test, p.biome(), "library", x, z += 24, Blocks.BOOKSHELF, Blocks.LECTERN,
                    Blocks.CRAFTING_TABLE);
            Scan butcher = checkPiece(test, p.biome(), "butcher", x, z += 24, Blocks.SMOKER,
                    Blocks.HAY_BLOCK, Blocks.CAULDRON);
            assertLoot(test, butcher, p.biome() + " butcher",
                    "minecraft:chests/village/village_butcher");
            Scan smithy = checkPiece(test, p.biome(), "smithy", x, z += 24, Blocks.BLAST_FURNACE,
                    Blocks.GRINDSTONE, Blocks.SMITHING_TABLE, Blocks.LAVA, Blocks.FURNACE);
            assertLoot(test, smithy, p.biome() + " smithy",
                    "minecraft:chests/village/village_weaponsmith");
            checkPiece(test, p.biome(), "church", x, z += 24, Blocks.BELL, Blocks.BREWING_STAND);
            checkPiece(test, p.biome(), "farm_small", x, z += 24, Blocks.FARMLAND, Blocks.WHEAT,
                    Blocks.WATER, Blocks.COMPOSTER, p.fence());
            checkPiece(test, p.biome(), "farm_large", x, z += 24, Blocks.FARMLAND, Blocks.WHEAT,
                    Blocks.WATER, Blocks.COMPOSTER);
            x += 24;
        }
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void desertPyramidGeneratesClassicLayout(TestContext test) {
        int x = 400;
        int z = 608;
        int y = place(test, "minecraft:desert_pyramid", x, z);
        Scan scan = scan(test, x, y, z, 25, 26, 25);
        assertHas(test, scan, "desert pyramid", Blocks.SANDSTONE, Blocks.CHISELED_SANDSTONE,
                Blocks.ORANGE_TERRACOTTA, Blocks.BLUE_TERRACOTTA, Blocks.GOLD_BLOCK,
                Blocks.TNT, Blocks.STONE_PRESSURE_PLATE, Blocks.CHEST, Blocks.TORCH);
        assertLoot(test, scan, "desert pyramid", "minecraft:chests/desert_pyramid");
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void junglePyramidGeneratesClassicLayout(TestContext test) {
        int x = 608;
        int z = 400;
        int y = place(test, "minecraft:jungle_pyramid", x, z);
        Scan scan = scan(test, x, y, z, 20, 20, 20);
        assertHas(test, scan, "jungle pyramid", Blocks.MOSSY_COBBLESTONE,
                Blocks.CHISELED_STONE_BRICKS, Blocks.DISPENSER, Blocks.TRIPWIRE,
                Blocks.TRIPWIRE_HOOK, Blocks.GOLD_BLOCK, Blocks.CHEST, Blocks.TORCH);
        assertLoot(test, scan, "jungle pyramid",
                "minecraft:chests/jungle_temple",
                "minecraft:chests/jungle_temple_dispenser");
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void swampHutGeneratesClassicLayout(TestContext test) {
        int x = 608;
        int z = 608;
        int y = place(test, "minecraft:swamp_hut", x, z);
        Scan scan = scan(test, x, y, z, 14, 16, 14);
        assertHas(test, scan, "swamp hut", Blocks.OAK_PLANKS, Blocks.OAK_LOG,
                Blocks.SPRUCE_PLANKS, Blocks.LADDER, Blocks.CAULDRON,
                Blocks.CRAFTING_TABLE, Blocks.CHEST);
        assertLoot(test, scan, "swamp hut", "classic_structures:chests/swamp_hut");
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void mineshaftGeneratesClassicLayout(TestContext test) {
        int x = 400;
        int z = 800;
        place(test, "minecraft:mineshaft", x, z);
        // The mineshaft start height is random between -50 and 10, independent of the surface.
        Scan scan = scan(test, x, -20, z, 70, 38, 70);
        assertHas(test, scan, "mineshaft", Blocks.OAK_PLANKS, Blocks.RAIL,
                Blocks.OAK_FENCE, Blocks.COBWEB, Blocks.SPAWNER, Blocks.CHEST);
        assertLoot(test, scan, "mineshaft", "minecraft:chests/abandoned_mineshaft");
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void mesaMineshaftGeneratesClassicLayout(TestContext test) {
        int x = 400;
        int z = 1000;
        place(test, "minecraft:mineshaft_mesa", x, z);
        Scan scan = scan(test, x, -20, z, 70, 38, 70);
        assertHas(test, scan, "mesa mineshaft", Blocks.OAK_PLANKS, Blocks.RAIL,
                Blocks.OAK_FENCE, Blocks.COBWEB, Blocks.SPAWNER, Blocks.CHEST);
        assertLoot(test, scan, "mesa mineshaft", "minecraft:chests/abandoned_mineshaft");
        test.complete();
    }
}
