package dev.cjber.classicstructures.gametest;

import dev.cjber.classicstructures.Compat;
import dev.cjber.classicstructures.GroundHeight;
import dev.cjber.classicstructures.StructureCatalog;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ClassicStructureSwapGameTest {
  private static final List<String> SWAPPED = StructureCatalog.SWAPPED_STRUCTURES;

  private static final Map<String, String> EXPECTED_POOLS =
      Map.ofEntries(
          Map.entry("minecraft:village_plains", "classic_structures:village/plains/town_centers"),
          Map.entry("minecraft:village_desert", "classic_structures:village/desert/town_centers"),
          Map.entry("minecraft:village_savanna", "classic_structures:village/savanna/town_centers"),
          Map.entry("minecraft:village_snowy", "classic_structures:village/snowy/town_centers"),
          Map.entry("minecraft:village_taiga", "classic_structures:village/taiga/town_centers"));

  private static final List<String> BIOMES =
      List.of("plains", "desert", "savanna", "taiga", "snowy");
  private static final List<String> VILLAGE_PIECES =
      List.of(
          "town_center_1",
          "town_center_2",
          "street_long",
          "street_short",
          "street_crossing",
          "street_end",
          "hut",
          "small_house_1",
          "small_house_2",
          "small_house_3",
          "large_house",
          "library",
          "church",
          "butcher",
          "smithy",
          "farm_small",
          "farm_large");

  private record Scan(Set<Block> blocks, Set<String> lootTables) {}

  private static ResourceLocation id(String namespace, String path) {
    return Compat.id(namespace, path);
  }

  private static Registry<Structure> structures(ServerLevel level) {
    return level.registryAccess().registryOrThrow(Registries.STRUCTURE);
  }

  private static String startPool(Structure structure) {
    try {
      Field field = JigsawStructure.class.getDeclaredField("startPool");
      field.setAccessible(true);
      Holder<?> holder = (Holder<?>) field.get(structure);
      return holder.unwrapKey().orElseThrow().location().toString();
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException(e);
    }
  }

  private static int intField(Structure structure, String name) {
    try {
      Field field = JigsawStructure.class.getDeclaredField(name);
      field.setAccessible(true);
      return field.getInt(structure);
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException(e);
    }
  }

  private static int maxDistanceFromCenter(Structure structure) {
    try {
      Field field = JigsawStructure.class.getDeclaredField("maxDistanceFromCenter");
      field.setAccessible(true);
      Object value = field.get(structure);
      if (value instanceof Integer distance) {
        return distance;
      }
      return (int) value.getClass().getMethod("horizontal").invoke(value);
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException(e);
    }
  }

  public void structureOverridesAreActive(GameTestHelper test) {
    Registry<Structure> registry = structures(test.getLevel());
    for (String structureId : SWAPPED) {
      Structure structure =
          TestCompat.get(registry, id("minecraft", structureId.substring("minecraft:".length())));
      test.assertTrue(structure != null, "Missing structure " + structureId);
      test.assertTrue(
          structure instanceof JigsawStructure,
          structureId
              + " should use the classic jigsaw structure, was "
              + (structure == null ? "null" : structure.getClass().getName()));
      String pool = startPool(structure);
      test.assertTrue(
          EXPECTED_POOLS.get(structureId).equals(pool),
          "Start pool for "
              + structureId
              + ": expected "
              + EXPECTED_POOLS.get(structureId)
              + " but was "
              + pool);
    }
    test.succeed();
  }

  public void villagesStayAboutTheSizeOfA113Village(GameTestHelper test) {
    Registry<Structure> registry = structures(test.getLevel());
    for (String structureId : SWAPPED) {
      Structure structure =
          TestCompat.get(registry, id("minecraft", structureId.substring("minecraft:".length())));
      test.assertTrue(intField(structure, "maxDepth") <= 4, structureId + " jigsaw depth");
      test.assertTrue(
          maxDistanceFromCenter(structure) <= 48, structureId + " distance from centre");
    }
    test.succeed();
  }

  public void templatesLoad(GameTestHelper test) {
    List<String> templates = new ArrayList<>();
    for (String biome : BIOMES) {
      for (String piece : VILLAGE_PIECES) {
        templates.add("village/" + biome + "/" + piece);
      }
    }
    var manager = TestCompat.structureTemplates(test.getLevel());
    for (String template : templates) {
      ResourceLocation templateId = id("classic_structures", template);
      var loaded = manager.get(templateId);
      test.assertTrue(loaded.isPresent(), "Template did not load: " + templateId);
    }
    test.succeed();
  }

  public void commandListsStructures(GameTestHelper test) {
    ServerLevel level = test.getLevel();
    MinecraftServer server = level.getServer();
    CommandSourceStack source = server.createCommandSourceStack().withLevel(level);
    int result = TestCompat.runCommand(source, "classicswap list").value();
    test.assertTrue(result == 5, "classicswap list result was " + result);
    test.succeed();
  }

  private static void loadChunks(GameTestHelper test, int x, int z) {
    loadChunks(test, x, z, 8);
  }

  private static void loadChunks(GameTestHelper test, int x, int z, int radius) {
    int chunkX = x >> 4;
    int chunkZ = z >> 4;
    ServerLevel level = test.getLevel();
    for (int cx = chunkX - radius; cx <= chunkX + radius; cx++) {
      for (int cz = chunkZ - radius; cz <= chunkZ + radius; cz++) {
        level.getChunk(cx, cz);
      }
    }
  }

  private static void place(GameTestHelper test, String structureType, int x, int z) {
    loadChunks(test, x, z);
    ServerLevel level = test.getLevel();
    int y = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE_WG, new BlockPos(x, 0, z)).getY();
    String command = "place structure " + structureType + " " + x + " " + y + " " + z;
    MinecraftServer server = level.getServer();
    TestCompat.runCommand(
        server
            .createCommandSourceStack()
            .withLevel(level)
            .withPosition(Vec3.atCenterOf(new BlockPos(x, y, z))),
        command);
  }

  private static Scan scan(GameTestHelper test, int x, int y, int z, int rx, int ry, int rz) {
    Set<Block> blocks = new HashSet<>();
    Set<String> lootTables = new HashSet<>();
    ServerLevel level = test.getLevel();
    for (int bx = x - rx; bx <= x + rx; bx++) {
      for (int by = y - ry; by <= y + ry; by++) {
        for (int bz = z - rz; bz <= z + rz; bz++) {
          BlockPos pos = new BlockPos(bx, by, bz);
          BlockState state = level.getBlockState(pos);
          Block block = state.getBlock();
          blocks.add(block);
          if (state.is(Blocks.CHEST) || state.is(Blocks.DISPENSER)) {
            BlockEntity entity = level.getBlockEntity(pos);
            String table = TestCompat.lootTable(entity);
            if (table != null) {
              lootTables.add(table);
            }
          }
        }
      }
    }
    return new Scan(blocks, lootTables);
  }

  private static void assertHas(GameTestHelper test, Scan scan, String label, Block... expected) {
    for (Block block : expected) {
      test.assertTrue(
          scan.blocks().contains(block), label + " missing " + block.getName().getString());
    }
  }

  private static void assertLoot(GameTestHelper test, Scan scan, String label, String... expected) {
    for (String table : expected) {
      test.assertTrue(
          scan.lootTables().contains(table),
          label + " missing loot table " + table + ", found " + scan.lootTables());
    }
  }

  private static <T extends Entity> int countEntities(
      GameTestHelper test, int x, int y, int z, int rx, int ry, int rz, Class<T> type) {
    AABB box = new AABB(x - rx, y - ry, z - rz, x + rx, y + ry, z + rz);
    return test.getLevel().getEntitiesOfClass(type, box).size();
  }

  private static Scan checkVillage(
      GameTestHelper test, String structure, int x, int z, Block... expected) {
    place(test, structure, x, z);
    // The world seed is random, so the village may sit on a slope. Scan every surface height in the
    // area: a box around one column's height misses a town centre further up or down the hill.
    int low = Integer.MAX_VALUE;
    int high = Integer.MIN_VALUE;
    for (int bx = x - 64; bx <= x + 64; bx++) {
      for (int bz = z - 64; bz <= z + 64; bz++) {
        int surface = test.getLevel().getHeight(Heightmap.Types.WORLD_SURFACE, bx, bz);
        low = Math.min(low, surface);
        high = Math.max(high, surface);
      }
    }
    int y = (low + high) / 2;
    int ry = (high - low) / 2 + 8;
    Scan scan = scan(test, x, y, z, 64, ry, 64);
    assertHas(test, scan, structure, expected);
    int villagers = countEntities(test, x, y, z, 64, ry, 64, Villager.class);
    test.assertTrue(villagers >= 3, structure + " generated " + villagers + " villagers");
    return scan;
  }

  public void plainsVillageGeneratesClassicLayout(GameTestHelper test) {
    checkVillage(
        test,
        "minecraft:village_plains",
        400,
        400,
        Blocks.DIRT_PATH,
        Blocks.COBBLESTONE_SLAB,
        Blocks.OAK_PLANKS,
        Blocks.OAK_LOG,
        Blocks.OAK_FENCE,
        Blocks.OAK_STAIRS,
        Blocks.OAK_DOOR,
        Blocks.WATER,
        Blocks.TORCH,
        TestCompat.blackWool());
    test.succeed();
  }

  public void desertVillageGeneratesClassicLayout(GameTestHelper test) {
    checkVillage(
        test,
        "minecraft:village_desert",
        1000,
        400,
        Blocks.SANDSTONE,
        Blocks.SMOOTH_SANDSTONE,
        Blocks.CUT_SANDSTONE,
        Blocks.SANDSTONE_STAIRS,
        Blocks.ACACIA_FENCE,
        Blocks.ACACIA_DOOR,
        Blocks.WATER,
        Blocks.SANDSTONE_SLAB,
        TestCompat.blackWool());
    test.succeed();
  }

  public void savannaVillageGeneratesClassicLayout(GameTestHelper test) {
    checkVillage(
        test,
        "minecraft:village_savanna",
        1000,
        600,
        Blocks.ACACIA_PLANKS,
        Blocks.ACACIA_LOG,
        Blocks.ACACIA_STAIRS,
        Blocks.ACACIA_FENCE,
        Blocks.ACACIA_DOOR,
        Blocks.DIRT_PATH,
        Blocks.WATER,
        TestCompat.blackWool());
    test.succeed();
  }

  public void taigaVillageGeneratesClassicLayout(GameTestHelper test) {
    checkVillage(
        test,
        "minecraft:village_taiga",
        1000,
        800,
        Blocks.SPRUCE_PLANKS,
        Blocks.SPRUCE_LOG,
        Blocks.SPRUCE_STAIRS,
        Blocks.SPRUCE_FENCE,
        Blocks.SPRUCE_DOOR,
        Blocks.DIRT_PATH,
        Blocks.WATER,
        TestCompat.blackWool());
    test.succeed();
  }

  public void snowyVillageGeneratesClassicLayout(GameTestHelper test) {
    checkVillage(
        test,
        "minecraft:village_snowy",
        1000,
        1000,
        Blocks.OAK_PLANKS,
        Blocks.OAK_LOG,
        Blocks.OAK_FENCE,
        Blocks.OAK_DOOR,
        Blocks.DIRT_PATH,
        Blocks.WATER,
        TestCompat.blackWool());
    test.succeed();
  }

  private static Scan checkPiece(
      GameTestHelper test, String biome, String piece, int x, int z, Block... expected) {
    loadChunks(test, x, z, 2);
    ServerLevel level = test.getLevel();
    int y = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE_WG, new BlockPos(x, 0, z)).getY();
    // Place the piece as village generation does: known shape, no neighbour updates. /place
    // template
    // runs those updates while the light engine is still working, which can pop newly placed crops.
    BlockPos origin = new BlockPos(x, y, z);
    TestCompat.structureTemplates(level)
        .get(id("classic_structures", "village/" + biome + "/" + piece))
        .orElseThrow()
        .placeInWorld(
            level,
            origin,
            origin,
            new StructurePlaceSettings().setKnownShape(true),
            level.getRandom(),
            Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    Scan scan = scan(test, x + 6, y + 5, z + 6, 8, 8, 8);
    assertHas(test, scan, biome + " " + piece, expected);
    return scan;
  }

  public void villageBuildingsHoldTheirFurnishings(GameTestHelper test) {
    record Palette(String biome, Block door, Block bed, Block fence, String loot) {}
    List<Palette> palettes =
        List.of(
            new Palette(
                "plains",
                Blocks.OAK_DOOR,
                TestCompat.whiteBed(),
                Blocks.OAK_FENCE,
                "village_plains_house"),
            new Palette(
                "desert",
                Blocks.ACACIA_DOOR,
                TestCompat.yellowBed(),
                Blocks.ACACIA_FENCE,
                "village_desert_house"),
            new Palette(
                "savanna",
                Blocks.ACACIA_DOOR,
                TestCompat.orangeBed(),
                Blocks.ACACIA_FENCE,
                "village_savanna_house"),
            new Palette(
                "taiga",
                Blocks.SPRUCE_DOOR,
                TestCompat.brownBed(),
                Blocks.SPRUCE_FENCE,
                "village_taiga_house"),
            new Palette(
                "snowy",
                Blocks.OAK_DOOR,
                TestCompat.whiteBed(),
                Blocks.OAK_FENCE,
                "village_snowy_house"));
    int x = 200;
    for (Palette p : palettes) {
      int z = 1400;
      Scan house =
          checkPiece(
              test,
              p.biome(),
              "small_house_2",
              x,
              z += 24,
              p.door(),
              p.bed(),
              Blocks.CHEST,
              Blocks.GLASS_PANE,
              Blocks.TORCH);
      assertLoot(test, house, p.biome() + " house", "minecraft:chests/village/" + p.loot());
      checkPiece(
          test,
          p.biome(),
          "large_house",
          x,
          z += 24,
          p.door(),
          p.bed(),
          Blocks.FURNACE,
          Blocks.CHEST);
      checkPiece(
          test,
          p.biome(),
          "library",
          x,
          z += 24,
          Blocks.BOOKSHELF,
          Blocks.LECTERN,
          Blocks.CRAFTING_TABLE);
      Scan butcher =
          checkPiece(
              test,
              p.biome(),
              "butcher",
              x,
              z += 24,
              Blocks.SMOKER,
              Blocks.HAY_BLOCK,
              Blocks.CAULDRON);
      assertLoot(test, butcher, p.biome() + " butcher", "minecraft:chests/village/village_butcher");
      Scan smithy =
          checkPiece(
              test,
              p.biome(),
              "smithy",
              x,
              z += 24,
              Blocks.BLAST_FURNACE,
              Blocks.GRINDSTONE,
              Blocks.SMITHING_TABLE,
              Blocks.LAVA,
              Blocks.FURNACE);
      assertLoot(
          test, smithy, p.biome() + " smithy", "minecraft:chests/village/village_weaponsmith");
      checkPiece(test, p.biome(), "church", x, z += 24, Blocks.BELL, Blocks.BREWING_STAND);
      checkPiece(test, p.biome(), "hut", x, z += 24, p.door(), Blocks.GLASS_PANE);
      checkPiece(
          test,
          p.biome(),
          "farm_small",
          x,
          z += 24,
          Blocks.FARMLAND,
          Blocks.WHEAT,
          Blocks.CARROTS,
          Blocks.WATER,
          Blocks.COMPOSTER,
          p.fence());
      checkPiece(
          test,
          p.biome(),
          "farm_large",
          x,
          z += 24,
          Blocks.FARMLAND,
          Blocks.WHEAT,
          Blocks.POTATOES,
          Blocks.WATER,
          Blocks.COMPOSTER);
      x += 24;
    }
    test.succeed();
  }

  public void housesStandOnTheSurface(GameTestHelper test) {
    RegistryAccess registries = test.getLevel().registryAccess();
    WorldPreset preset =
        TestCompat.get(registries.registryOrThrow(Registries.WORLD_PRESET), WorldPresets.NORMAL);
    ChunkGenerator generator = preset.createWorldDimensions().overworld();
    LevelHeightAccessor heightAccessor =
        LevelHeightAccessor.create(generator.getMinY(), generator.getGenDepth());
    RandomState randomState = TestCompat.randomState(registries, 1234L);
    ChunkPos chunk = new ChunkPos(-60, 11);
    StructureStart start =
        TestCompat.generateVillageStart(
            test.getLevel(), generator, randomState, heightAccessor, chunk, 1234L);
    test.assertTrue(!start.getPieces().isEmpty(), "No village starts at " + chunk);
    for (StructurePiece piece : start.getPieces()) {
      if (!(piece instanceof PoolElementStructurePiece poolPiece)) {
        continue;
      }
      if (poolPiece.getElement().getProjection() != StructureTemplatePool.Projection.RIGID) {
        continue;
      }
      BoundingBox box = poolPiece.getBoundingBox();
      BlockPos centre = box.getCenter();
      int ground =
          GroundHeight.around(
              centre.getX(),
              centre.getZ(),
              (x, z) ->
                  generator.getFirstFreeHeight(
                      x, z, Heightmap.Types.WORLD_SURFACE_WG, heightAccessor, randomState));
      // Walls are about four blocks tall, so a floor deeper than this hides the house.
      test.assertTrue(
          ground - box.minY() <= 5, poolPiece + " is buried: ground " + ground + ", box " + box);
    }
    test.succeed();
  }
}
