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
            Map.entry("minecraft:village_plains", "classic_structures:village/plains"),
            Map.entry("minecraft:village_desert", "classic_structures:village/desert"),
            Map.entry("minecraft:village_savanna", "classic_structures:village/savanna"),
            Map.entry("minecraft:village_snowy", "classic_structures:village/snowy"),
            Map.entry("minecraft:village_taiga", "classic_structures:village/taiga"),
            Map.entry("minecraft:mineshaft", "classic_structures:mineshaft/start"),
            Map.entry("minecraft:mineshaft_mesa", "classic_structures:mineshaft/start"),
            Map.entry("minecraft:desert_pyramid", "classic_structures:desert_pyramid"),
            Map.entry("minecraft:jungle_pyramid", "classic_structures:jungle_pyramid"),
            Map.entry("minecraft:swamp_hut", "classic_structures:swamp_hut"));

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
        String[] templates = {
                "village/plains_hub_1",
                "village/plains_hub_2",
                "village/plains_hub_3",
                "village/desert_hub_1",
                "village/desert_hub_2",
                "village/desert_hub_3",
                "village/savanna_hub_1",
                "village/savanna_hub_2",
                "village/savanna_hub_3",
                "village/taiga_hub_1",
                "village/taiga_hub_2",
                "village/taiga_hub_3",
                "village/snowy_hub_1",
                "village/snowy_hub_2",
                "village/snowy_hub_3",
                "mineshaft/shaft_1",
                "mineshaft/shaft_2",
                "mineshaft/shaft_3",
                "mineshaft/shaft_4",
                "mineshaft/shaft_5",
                "desert_pyramid",
                "jungle_pyramid",
                "swamp_hut",
        };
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
        int chunkX = x >> 4;
        int chunkZ = z >> 4;
        for (int cx = chunkX - 5; cx <= chunkX + 5; cx++) {
            for (int cz = chunkZ - 5; cz <= chunkZ + 5; cz++) {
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
        Scan scan = scan(test, x, y, z, 45, 14, 45);
        assertHas(test, scan, structure, expected);
        int villagers = countEntities(test, x, y, z, 45, 14, 45, VillagerEntity.class);
        test.assertTrue(villagers > 0, structure + " generated no villagers");
        return scan;
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void plainsVillageGeneratesClassicLayout(TestContext test) {
        Scan scan = checkVillage(test, "minecraft:village_plains", 400, 400,
                Blocks.GRAVEL, Blocks.COBBLESTONE, Blocks.COBBLESTONE_SLAB,
                Blocks.OAK_PLANKS, Blocks.OAK_LOG, Blocks.OAK_FENCE, Blocks.OAK_STAIRS,
                Blocks.OAK_DOOR, Blocks.WHITE_BED, Blocks.WATER, Blocks.FARMLAND,
                Blocks.WHEAT, Blocks.CHEST, Blocks.CRAFTING_TABLE, Blocks.FURNACE,
                Blocks.BLAST_FURNACE, Blocks.GRINDSTONE, Blocks.SMITHING_TABLE,
                Blocks.COMPOSTER, Blocks.TORCH, Blocks.GLASS_PANE);
        assertLoot(test, scan, "plains village",
                "minecraft:chests/village/village_plains_house",
                "minecraft:chests/village/village_weaponsmith");
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void desertVillageGeneratesClassicLayout(TestContext test) {
        Scan scan = checkVillage(test, "minecraft:village_desert", 1000, 400,
                Blocks.SANDSTONE, Blocks.SMOOTH_SANDSTONE, Blocks.CUT_SANDSTONE,
                Blocks.SANDSTONE_STAIRS, Blocks.ACACIA_FENCE, Blocks.ACACIA_DOOR,
                Blocks.YELLOW_BED, Blocks.WATER, Blocks.FARMLAND, Blocks.WHEAT,
                Blocks.CHEST, Blocks.COMPOSTER, Blocks.SANDSTONE_SLAB);
        assertLoot(test, scan, "desert village", "minecraft:chests/village/village_desert_house");
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void savannaVillageGeneratesClassicLayout(TestContext test) {
        Scan scan = checkVillage(test, "minecraft:village_savanna", 1000, 600,
                Blocks.ACACIA_PLANKS, Blocks.ACACIA_LOG, Blocks.ACACIA_STAIRS,
                Blocks.ACACIA_FENCE, Blocks.ACACIA_DOOR, Blocks.COARSE_DIRT,
                Blocks.ORANGE_BED, Blocks.FARMLAND, Blocks.CHEST, Blocks.COMPOSTER);
        assertLoot(test, scan, "savanna village", "minecraft:chests/village/village_savanna_house");
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void taigaVillageGeneratesClassicLayout(TestContext test) {
        Scan scan = checkVillage(test, "minecraft:village_taiga", 1000, 800,
                Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_LOG, Blocks.SPRUCE_STAIRS,
                Blocks.SPRUCE_FENCE, Blocks.SPRUCE_DOOR, Blocks.BROWN_BED,
                Blocks.FARMLAND, Blocks.CHEST, Blocks.COMPOSTER);
        assertLoot(test, scan, "taiga village", "minecraft:chests/village/village_taiga_house");
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void snowyVillageGeneratesClassicLayout(TestContext test) {
        Scan scan = checkVillage(test, "minecraft:village_snowy", 1000, 1000,
                Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_LOG, Blocks.SNOW,
                Blocks.LIGHT_BLUE_BED, Blocks.SPRUCE_FENCE, Blocks.FARMLAND,
                Blocks.CHEST, Blocks.COMPOSTER);
        assertLoot(test, scan, "snowy village", "minecraft:chests/village/village_snowy_house");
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
