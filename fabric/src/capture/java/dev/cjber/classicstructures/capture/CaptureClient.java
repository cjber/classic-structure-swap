package dev.cjber.classicstructures.capture;

import com.mojang.datafixers.util.Pair;
import dev.cjber.classicstructures.Compat;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Captures the screenshots in docs/screenshots when the CLASSIC_SCREENSHOT environment variable is
 * set. It creates a normal world from a fixed seed, locates a real village of each kind and frames
 * it from a point above the well. Test-only development aid; it stays out of the release jar and
 * inactive unless CLASSIC_SCREENSHOT is set.
 */
public final class CaptureClient implements ClientModInitializer {
  private static final Logger LOGGER = LoggerFactory.getLogger("classicstructures-capture");
  private static final double EYE_HEIGHT = 1.62;
  private static final long SEED = 4242L;
  private static final int LOCATE_RADIUS_CHUNKS = 300;

  /** A village to capture: the shot name and the structure to locate. */
  private record Shot(String name, String structure) {}

  private static final List<Shot> ALL_SHOTS =
      List.of(
          new Shot("plains-village", "minecraft:village_plains"),
          new Shot("desert-village", "minecraft:village_desert"),
          new Shot("savanna-village", "minecraft:village_savanna"),
          new Shot("taiga-village", "minecraft:village_taiga"),
          new Shot("snowy-village", "minecraft:village_snowy"));

  private static List<Shot> shots() {
    String wanted = System.getenv("CLASSIC_SHOTS");
    if (wanted == null || wanted.isBlank()) {
      return ALL_SHOTS;
    }
    List<String> names = Arrays.stream(wanted.split(",")).map(String::trim).toList();
    return ALL_SHOTS.stream().filter(shot -> names.contains(shot.name)).toList();
  }

  private List<Shot> selected;
  private int state;
  private int ticks;
  private int shotIndex;
  private int stage;
  private BlockPos centre;

  @Override
  public void onInitializeClient() {
    if (System.getenv("CLASSIC_SCREENSHOT") == null) {
      return;
    }
    selected = shots();
    ClientTickEvents.END_CLIENT_TICK.register(this::tick);
  }

  private void tick(Minecraft client) {
    ticks++;
    switch (state) {
      case 0 -> {
        if (ticks == 30) {
          client.getWindow().setWindowed(1920, 1080);
          client.options.hideGui = true;
        }
        if (ticks > 60
            && client.screen != null
            && client.getOverlay() == null
            && client.level == null) {
          try {
            client
                .createWorldOpenFlows()
                .createFreshLevel(
                    "classic-demo",
                    new LevelSettings(
                        "classic-demo",
                        GameType.CREATIVE,
                        false,
                        Difficulty.NORMAL,
                        true,
                        new GameRules(),
                        WorldDataConfiguration.DEFAULT),
                    new WorldOptions(SEED, true, false),
                    CaptureClient::dimensions,
                    null);
          } catch (RuntimeException exception) {
            LOGGER.error("Screenshot world could not be created", exception);
            client.stop();
          }
          state = 1;
          ticks = 0;
        }
      }
      case 1 -> {
        if (client.player != null
            && client.level != null
            && client.getSingleplayerServer() != null) {
          client.options.renderDistance().set(16);
          state = 2;
          ticks = 0;
        }
      }
      case 2 -> tickScene(client);
      default -> {}
    }
  }

  private static WorldDimensions dimensions(RegistryAccess registries) {
    return registries
        .registryOrThrow(Registries.WORLD_PRESET)
        .getHolderOrThrow(WorldPresets.NORMAL)
        .value()
        .createWorldDimensions();
  }

  private void tickScene(Minecraft client) {
    IntegratedServer server = client.getSingleplayerServer();
    if (server == null || client.player == null) {
      return;
    }
    if (shotIndex >= selected.size()) {
      LOGGER.info("Classic Structure Swap screenshots captured");
      client.stop();
      return;
    }
    Shot shot = selected.get(shotIndex);
    if (stage == 0 && ticks >= 10) {
      runLocate(server, shot);
      stage = 1;
      ticks = 0;
    } else if (stage == 1 && ticks >= 600) {
      runSetup(server);
      stage = 2;
      ticks = 0;
    } else if (stage == 2 && ticks >= 100) {
      runFrame(server);
      stage = 3;
      ticks = 0;
    } else if (stage == 3 && ticks >= 400) {
      Screenshot.grab(
          client.gameDirectory, shot.name() + ".png", client.getMainRenderTarget(), message -> {});
      stage = 4;
      ticks = 0;
    } else if (stage == 4 && ticks >= 10) {
      shotIndex++;
      stage = 0;
      ticks = 0;
    }
  }

  /** Finds the nearest village of the shot's kind, flies there and keeps its chunks loaded. */
  private void runLocate(IntegratedServer server, Shot shot) {
    server.executeBlocking(() -> {
      ServerLevel world = server.overworld();
      Registry<Structure> registry = world.registryAccess().registryOrThrow(Registries.STRUCTURE);
      String[] parts = shot.structure().split(":", 2);
      Holder<Structure> entry =
          registry.getHolderOrThrow(
              ResourceKey.create(Registries.STRUCTURE, Compat.id(parts[0], parts[1])));
      Pair<BlockPos, Holder<Structure>> found =
          world
              .getChunkSource()
              .getGenerator()
              .findNearestMapStructure(
                  world, HolderSet.direct(entry), BlockPos.ZERO, LOCATE_RADIUS_CHUNKS, false);
      if (found == null) {
        throw new IllegalStateException(
            "No "
                + shot.structure()
                + " within "
                + LOCATE_RADIUS_CHUNKS
                + " chunks of seed "
                + SEED);
      }
      centre = found.getFirst();
      LOGGER.info("{} found at {}", shot.name(), centre);
      runCommand(server, "gamemode spectator @a");
      runCommand(server, "forceload remove all");
      runCommand(
          server,
          "forceload add "
              + (centre.getX() - 80)
              + " "
              + (centre.getZ() - 80)
              + " "
              + (centre.getX() + 80)
              + " "
              + (centre.getZ() + 80));
      runCommand(server, "tp @a " + centre.getX() + " 200 " + centre.getZ());
    });
  }

  private static void runSetup(IntegratedServer server) {
    server.executeBlocking(() -> {
      for (String command :
          new String[] {
            "time set noon",
            "weather clear",
            "gamerule doDaylightCycle false",
            "gamerule doWeatherCycle false",
            "gamerule doMobSpawning false",
            "effect clear @a"
          }) {
        runCommand(server, command);
      }
    });
  }

  /** Puts the camera above and south of the well, looking down the village. */
  private void runFrame(IntegratedServer server) {
    server.executeBlocking(() -> {
      ServerLevel world = server.overworld();
      int ground =
          world
              .getHeightmapPos(
                  Heightmap.Types.WORLD_SURFACE, new BlockPos(centre.getX(), 0, centre.getZ()))
              .getY();
      runCommand(
          server,
          look(
              centre.getX() + 0.5,
              ground + 22,
              centre.getZ() + 34,
              centre.getX() + 0.5,
              ground,
              centre.getZ() - 4));
    });
  }

  /** Teleports the player so the camera (eye) sits at the first point, looking at the second. */
  private static String look(
      double x, double y, double z, double lookX, double lookY, double lookZ) {
    double dx = lookX - x;
    double dy = lookY - y;
    double dz = lookZ - z;
    double yaw = Math.toDegrees(Math.atan2(-dx, dz));
    double pitch = -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
    return String.format(
        Locale.ROOT, "tp @a %.2f %.2f %.2f %.2f %.2f", x, y - EYE_HEIGHT, z, yaw, pitch);
  }

  private static void runCommand(MinecraftServer server, String command) {
    server
        .getCommands()
        .performPrefixedCommand(
            server.createCommandSourceStack().withPermission(4).withSuppressedOutput(), command);
  }
}
