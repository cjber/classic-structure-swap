package dev.cjber.classicstructures;

import java.util.List;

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

    private static int place(TestContext test, String structureType, int x, int z) {
        int y = test.getWorld().getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
        String command = "place structure " + structureType + " " + x + " " + y + " " + z;
        var server = test.getWorld().getServer();
        int result = server.getCommandManager().executeWithPrefix(
                server.getCommandSource().withWorld(test.getWorld()).withPosition(Vec3d.ofCenter(new BlockPos(x, y, z))),
                command);
        test.assertTrue(result > 0, "place structure failed: " + command);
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
        boolean found = areaContainsAll(test, x, y, z, 30, 14, 30,
                Blocks.GRAVEL, Blocks.COBBLESTONE_SLAB, Blocks.OAK_FENCE, Blocks.OAK_PLANKS);
        test.assertTrue(found, "Classic village blocks were not generated");
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void desertPyramidGeneratesClassicLayout(TestContext test) {
        int x = 400;
        int z = 600;
        int y = place(test, "minecraft:desert_pyramid", x, z);
        boolean found = areaContainsAll(test, x, y, z, 22, 26, 22,
                Blocks.SANDSTONE, Blocks.ORANGE_TERRACOTTA, Blocks.BLUE_TERRACOTTA,
                Blocks.GOLD_BLOCK, Blocks.TNT);
        test.assertTrue(found, "Classic desert pyramid blocks were not generated");
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void junglePyramidGeneratesClassicLayout(TestContext test) {
        int x = 600;
        int z = 400;
        int y = place(test, "minecraft:jungle_pyramid", x, z);
        boolean found = areaContainsAll(test, x, y, z, 18, 20, 18,
                Blocks.MOSSY_COBBLESTONE, Blocks.CHISELED_STONE_BRICKS,
                Blocks.DISPENSER, Blocks.GOLD_BLOCK);
        test.assertTrue(found, "Classic jungle pyramid blocks were not generated");
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void swampHutGeneratesClassicLayout(TestContext test) {
        int x = 600;
        int z = 600;
        int y = place(test, "minecraft:swamp_hut", x, z);
        boolean found = areaContainsAll(test, x, y, z, 12, 16, 12,
                Blocks.OAK_PLANKS, Blocks.OAK_LOG, Blocks.CAULDRON, Blocks.SPRUCE_PLANKS);
        test.assertTrue(found, "Classic swamp hut blocks were not generated");
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void mineshaftGeneratesClassicLayout(TestContext test) {
        int x = 400;
        int z = 800;
        int y = place(test, "minecraft:mineshaft", x, z);
        boolean found = areaContainsAll(test, x, y, z, 70, 40, 70,
                Blocks.OAK_PLANKS, Blocks.RAIL, Blocks.OAK_FENCE, Blocks.COBWEB);
        test.assertTrue(found, "Classic mineshaft blocks were not generated");
        test.complete();
    }
}
