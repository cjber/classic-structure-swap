package dev.cjber.classicstructures;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.gen.structure.JigsawStructure;
import net.minecraft.world.gen.structure.Structure;

public class ClassicStructureSwapGameTest implements FabricGameTest {
    private static final List<String> SWAPPED = ClassicStructureSwap.SWAPPED_STRUCTURES;

    private static final Map<String, String> EXPECTED_POOLS = Map.ofEntries(
            Map.entry("minecraft:village_plains", "classic_structures:village/town_centers"),
            Map.entry("minecraft:village_desert", "classic_structures:village/town_centers"),
            Map.entry("minecraft:village_savanna", "classic_structures:village/town_centers"),
            Map.entry("minecraft:village_snowy", "classic_structures:village/town_centers"),
            Map.entry("minecraft:village_taiga", "classic_structures:village/town_centers"),
            Map.entry("minecraft:mineshaft", "classic_structures:mineshaft/start"),
            Map.entry("minecraft:mineshaft_mesa", "classic_structures:mineshaft/start"),
            Map.entry("minecraft:desert_pyramid", "classic_structures:desert_pyramid"),
            Map.entry("minecraft:jungle_pyramid", "classic_structures:jungle_pyramid"),
            Map.entry("minecraft:swamp_hut", "classic_structures:swamp_hut"));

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
                "mineshaft/shaft_1",
                "mineshaft/shaft_2",
                "mineshaft/shaft_3",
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

    private static boolean areaContains(TestContext test, int x, int y, int z,
                                        int rx, int ry, int rz, Block block) {
        for (int bx = x - rx; bx <= x + rx; bx++) {
            for (int by = y - ry; by <= y + ry; by++) {
                for (int bz = z - rz; bz <= z + rz; bz++) {
                    if (test.getWorld().getBlockState(new BlockPos(bx, by, bz)).isOf(block)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean areaContainsAll(TestContext test, int x, int y, int z,
                                           int rx, int ry, int rz, Block... blocks) {
        for (Block block : blocks) {
            if (!areaContains(test, x, y, z, rx, ry, rz, block)) {
                return false;
            }
        }
        return true;
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void villageGeneratesClassicLayout(TestContext test) {
        int x = 400;
        int z = 400;
        int y = place(test, "minecraft:village_plains", x, z);
        boolean found = areaContainsAll(test, x, y, z, 45, 14, 45,
                Blocks.GRAVEL, Blocks.COBBLESTONE_SLAB, Blocks.OAK_FENCE, Blocks.OAK_PLANKS);
        test.assertTrue(found, "Classic village blocks were not generated");
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void desertPyramidGeneratesClassicLayout(TestContext test) {
        int x = 400;
        int z = 608;
        int y = place(test, "minecraft:desert_pyramid", x, z);
        boolean found = areaContainsAll(test, x, y, z, 25, 26, 25,
                Blocks.SANDSTONE, Blocks.ORANGE_TERRACOTTA, Blocks.BLUE_TERRACOTTA,
                Blocks.GOLD_BLOCK, Blocks.TNT);
        test.assertTrue(found, "Classic desert pyramid blocks were not generated");
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void junglePyramidGeneratesClassicLayout(TestContext test) {
        int x = 608;
        int z = 400;
        int y = place(test, "minecraft:jungle_pyramid", x, z);
        boolean found = areaContainsAll(test, x, y, z, 20, 20, 20,
                Blocks.MOSSY_COBBLESTONE, Blocks.CHISELED_STONE_BRICKS,
                Blocks.DISPENSER, Blocks.GOLD_BLOCK);
        test.assertTrue(found, "Classic jungle pyramid blocks were not generated");
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void swampHutGeneratesClassicLayout(TestContext test) {
        int x = 608;
        int z = 608;
        int y = place(test, "minecraft:swamp_hut", x, z);
        boolean found = areaContainsAll(test, x, y, z, 14, 16, 14,
                Blocks.OAK_PLANKS, Blocks.OAK_LOG, Blocks.CAULDRON, Blocks.SPRUCE_PLANKS);
        test.assertTrue(found, "Classic swamp hut blocks were not generated");
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void mineshaftGeneratesClassicLayout(TestContext test) {
        int x = 400;
        int z = 800;
        place(test, "minecraft:mineshaft", x, z);
        // The mineshaft start height is random between -50 and 10, independent of the surface.
        boolean found = areaContainsAll(test, x, -20, z, 70, 38, 70,
                Blocks.OAK_PLANKS, Blocks.RAIL, Blocks.OAK_FENCE, Blocks.COBWEB);
        test.assertTrue(found, "Classic mineshaft blocks were not generated");
        test.complete();
    }
}
