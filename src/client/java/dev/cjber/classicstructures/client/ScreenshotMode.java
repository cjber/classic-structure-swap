package dev.cjber.classicstructures.client;

import dev.cjber.classicstructures.ClassicStructureSwap;
import java.util.List;
import java.util.Locale;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import com.mojang.datafixers.util.Pair;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;
import net.minecraft.world.Heightmap;
import net.minecraft.world.level.LevelInfo;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.WorldPresets;
import net.minecraft.world.dimension.DimensionOptionsRegistryHolder;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.resource.DataConfiguration;

/**
 * Captures the screenshots in docs/screenshots when the CLASSIC_SCREENSHOT environment variable is
 * set. It creates a normal world from a fixed seed, locates a real village of each kind and frames
 * it from a point above the well. Development aid only; it stays inactive otherwise.
 */
public final class ScreenshotMode {
    private static final double EYE_HEIGHT = 1.62;
    private static final long SEED = 4242L;
    private static final int LOCATE_RADIUS_CHUNKS = 300;

    /** A village to capture: the shot name and the structure to locate. */
    private record Shot(String name, String structure) {}

    private static final List<Shot> ALL_SHOTS = List.of(
            new Shot("plains-village", "minecraft:village_plains"),
            new Shot("desert-village", "minecraft:village_desert"),
            new Shot("savanna-village", "minecraft:village_savanna"),
            new Shot("taiga-village", "minecraft:village_taiga"),
            new Shot("snowy-village", "minecraft:village_snowy"));

    /** The scenes to capture: all of them, or the comma-separated names in CLASSIC_SHOTS. */
    private static final List<Shot> SHOTS = selectedShots();

    private static List<Shot> selectedShots() {
        String wanted = System.getenv("CLASSIC_SHOTS");
        if (wanted == null || wanted.isBlank()) {
            return ALL_SHOTS;
        }
        List<String> names = java.util.Arrays.stream(wanted.split(",")).map(String::trim).toList();
        return ALL_SHOTS.stream().filter(shot -> names.contains(shot.name)).toList();
    }

    private static int state;
    private static int ticks;
    private static int shotIndex;
    private static int stage;
    private static BlockPos centre;

    private ScreenshotMode() {}

    public static void init() {
        if (System.getenv("CLASSIC_SCREENSHOT") != null) {
            ClientTickEvents.END_CLIENT_TICK.register(ScreenshotMode::tick);
        }
    }

    private static void tick(MinecraftClient client) {
        ticks++;
        switch (state) {
            case 0 -> {
                if (ticks == 30) {
                    client.getWindow().setWindowedSize(1920, 1080);
                }
                if (ticks > 60 && client.currentScreen != null && client.getOverlay() == null
                        && client.world == null) {
                    try {
                        client.createIntegratedServerLoader().createAndStart(
                                "classic-demo",
                                new LevelInfo("classic-demo", GameMode.CREATIVE, false,
                                        Difficulty.NORMAL, true, new GameRules(),
                                        DataConfiguration.SAFE_MODE),
                                new GeneratorOptions(SEED, true, false),
                                ScreenshotMode::defaultDimensions,
                                null);
                    } catch (RuntimeException exception) {
                        ClassicStructureSwap.LOGGER.error("Screenshot world could not be created",
                                exception);
                        client.scheduleStop();
                    }
                    state = 1;
                    ticks = 0;
                }
            }
            case 1 -> {
                if (client.player != null && client.world != null) {
                    client.options.getViewDistance().setValue(16);
                    state = 2;
                    ticks = 0;
                }
            }
            case 2 -> tickScene(client);
            default -> {
            }
        }
    }

    private static DimensionOptionsRegistryHolder defaultDimensions(DynamicRegistryManager registries) {
        return registries.get(RegistryKeys.WORLD_PRESET).entryOf(WorldPresets.DEFAULT).value()
                .createDimensionsRegistryHolder();
    }

    private static void tickScene(MinecraftClient client) {
        IntegratedServer server = client.getServer();
        if (server == null || client.player == null) {
            return;
        }
        if (shotIndex >= SHOTS.size()) {
            ClassicStructureSwap.LOGGER.info("Screenshots captured");
            client.scheduleStop();
            return;
        }
        Shot shot = SHOTS.get(shotIndex);
        if (stage == 0 && ticks >= 10) {
            client.options.hudHidden = true;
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
            ScreenshotRecorder.saveScreenshot(client.runDirectory, shot.name + ".png",
                    client.getFramebuffer(), message -> {});
            stage = 4;
            ticks = 0;
        } else if (stage == 4 && ticks >= 10) {
            shotIndex++;
            stage = 0;
            ticks = 0;
        }
    }

    /** Finds the nearest village of the shot's kind, flies there and keeps its chunks loaded. */
    private static void runLocate(IntegratedServer server, Shot shot) {
        server.execute(() -> {
            ServerWorld world = server.getOverworld();
            var registry = world.getRegistryManager().get(RegistryKeys.STRUCTURE);
            RegistryEntry<Structure> entry = registry.getEntry(RegistryKey.of(
                    RegistryKeys.STRUCTURE, Identifier.of(shot.structure))).orElseThrow();
            Pair<BlockPos, RegistryEntry<Structure>> found =
                    world.getChunkManager().getChunkGenerator().locateStructure(world,
                            RegistryEntryList.of(entry), BlockPos.ORIGIN, LOCATE_RADIUS_CHUNKS,
                            false);
            if (found == null) {
                throw new IllegalStateException("No " + shot.structure + " within "
                        + LOCATE_RADIUS_CHUNKS + " chunks of seed " + SEED);
            }
            centre = found.getFirst();
            ClassicStructureSwap.LOGGER.info("{} found at {}", shot.name, centre);
            runCommand(server, "gamemode spectator @a");
            runCommand(server, "forceload remove all");
            runCommand(server, "forceload add " + (centre.getX() - 80) + " " + (centre.getZ() - 80)
                    + " " + (centre.getX() + 80) + " " + (centre.getZ() + 80));
            runCommand(server, "tp @a " + centre.getX() + " 200 " + centre.getZ());
        });
    }

    private static void runSetup(IntegratedServer server) {
        server.execute(() -> {
            for (String command : new String[] {
                    "time set noon",
                    "weather clear",
                    "gamerule doDaylightCycle false",
                    "gamerule doWeatherCycle false",
                    "gamerule doMobSpawning false",
                    "effect clear @a"}) {
                runCommand(server, command);
            }
        });
    }

    /** Puts the camera above and south of the well, looking down the village. */
    private static void runFrame(IntegratedServer server) {
        server.execute(() -> {
            ServerWorld world = server.getOverworld();
            int ground = world.getTopY(Heightmap.Type.WORLD_SURFACE, centre.getX(), centre.getZ());
            runCommand(server, look(centre.getX() + 0.5, ground + 22, centre.getZ() + 34,
                    centre.getX() + 0.5, ground, centre.getZ() - 4));
        });
    }

    /** Teleports the player so the camera (eye) sits at the first point, looking at the second. */
    private static String look(double x, double y, double z, double lookX, double lookY,
            double lookZ) {
        double dx = lookX - x;
        double dy = lookY - y;
        double dz = lookZ - z;
        double yaw = Math.toDegrees(Math.atan2(-dx, dz));
        double pitch = -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
        return String.format(Locale.ROOT, "tp @a %.2f %.2f %.2f %.2f %.2f", x, y - EYE_HEIGHT, z,
                yaw, pitch);
    }

    private static void runCommand(MinecraftServer server, String command) {
        server.getCommandManager().executeWithPrefix(server.getCommandSource().withSilent(),
                command);
    }
}
