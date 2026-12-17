package dev.cjber.classicstructures.client;

import dev.cjber.classicstructures.ClassicStructureSwap;
import java.util.List;
import java.util.Locale;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;
import net.minecraft.world.level.LevelInfo;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.gen.WorldPresets;
import net.minecraft.world.dimension.DimensionOptionsRegistryHolder;
import net.minecraft.resource.DataConfiguration;

/**
 * Captures the screenshots in docs/screenshots when the CLASSIC_SCREENSHOT environment variable is
 * set. Development aid only; it stays inactive otherwise.
 */
public final class ScreenshotMode {
    private static final double EYE_HEIGHT = 1.62;
    private static final int CELL_SPACING = 320;
    private static final int CELL_Z = 192;

    /**
     * One captured scene. The template is placed at the cell origin on a ground of the given block;
     * the camera eye and target are offsets from that origin.
     */
    private record Shot(String name, String template, int width, int depth, int height,
            String ground, boolean nightVision, boolean carve, double[] eye, double[] target) {}

    private static final String STRUCTURE = "structure:";

    private static final double[] VILLAGE_EYE = {60, 40, 112};
    private static final double[] VILLAGE_TARGET = {60, 0, 62};

    private static final List<Shot> ALL_SHOTS = List.of(
            village("plains-village", "village_plains", "minecraft:grass_block"),
            village("desert-village", "village_desert", "minecraft:sand"),
            village("savanna-village", "village_savanna", "minecraft:grass_block"),
            village("taiga-village", "village_taiga", "minecraft:podzol"),
            village("snowy-village", "village_snowy", "minecraft:snow_block"),
            new Shot("desert-pyramid", "desert_pyramid", 21, 21, 22, "minecraft:sand",
                    false, false, new double[] {10, 15, -26}, new double[] {10, 8, 10}),
            new Shot("jungle-pyramid", "jungle_pyramid", 21, 21, 22, "minecraft:grass_block",
                    false, false, new double[] {13, 9, -15}, new double[] {10, 6, 10}),
            new Shot("swamp-hut", "swamp_hut", 21, 21, 14, "minecraft:grass_block",
                    false, false, new double[] {10, 9, -14}, new double[] {10, 4, 10}),
            new Shot("mineshaft", "mineshaft/shaft_1", 64, 64, 6, "minecraft:stone",
                    true, true, new double[] {27, 3, 31.5}, new double[] {44, 1.5, 31.5}));

    /** The scenes to capture: all of them, or the comma-separated names in CLASSIC_SHOTS. */
    private static final List<Shot> SHOTS = selectedShots();

    private static Shot village(String name, String structure, String ground) {
        return new Shot(name, STRUCTURE + "minecraft:" + structure, 120, 120, 12, ground, false,
                false, VILLAGE_EYE, VILLAGE_TARGET);
    }

    private static List<Shot> selectedShots() {
        String wanted = System.getenv("CLASSIC_SHOTS");
        if (wanted == null || wanted.isBlank()) {
            return ALL_SHOTS;
        }
        List<String> names = List.of(wanted.split(","));
        return ALL_SHOTS.stream().filter(shot -> names.contains(shot.name)).toList();
    }

    private static int state;
    private static int ticks;
    private static int shotIndex;
    private static int stage;
    private static int groundY;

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
                                new GeneratorOptions(4242L, false, false),
                                ScreenshotMode::flatDimensions,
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
                    state = 2;
                    ticks = 0;
                }
            }
            case 2 -> tickScene(client);
            default -> {
            }
        }
    }

    private static DimensionOptionsRegistryHolder flatDimensions(DynamicRegistryManager registries) {
        return registries.get(RegistryKeys.WORLD_PRESET).entryOf(WorldPresets.FLAT).value()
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
        int originX = shotIndex * CELL_SPACING;
        if (stage == 0 && ticks >= 10) {
            client.options.hudHidden = true;
            runLoad(server, shot, originX);
            stage = 1;
            ticks = 0;
        } else if (stage == 1 && ticks >= 100) {
            runSetup(server, shot, originX);
            stage = 2;
            ticks = 0;
        } else if (stage == 2 && ticks >= 500) {
            runFrame(server, shot, originX);
            stage = 3;
            ticks = 0;
        } else if (stage == 3 && ticks >= 500) {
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

    /** Keeps every chunk of the scene loaded, because the fill command skips unloaded chunks. */
    private static void runLoad(IntegratedServer server, Shot shot, int originX) {
        server.execute(() -> {
            runCommand(server, "gamemode spectator @a");
            runCommand(server, "tp @a " + (originX + shot.width / 2) + " 0 " + (CELL_Z + 8));
            runCommand(server, "forceload remove all");
            runCommand(server, "forceload add " + (originX - 48) + " " + (CELL_Z - 58) + " "
                    + (originX + shot.width + 48) + " " + (CELL_Z + shot.depth + 48));
        });
    }

    private static void runSetup(IntegratedServer server, Shot shot, int originX) {
        server.execute(() -> {
            ServerWorld world = server.getOverworld();
            groundY = findGround(world, originX, CELL_Z);
            int x2 = originX + shot.width - 1;
            int z2 = CELL_Z + shot.depth - 1;
            for (String command : new String[] {
                    "time set noon",
                    "weather clear",
                    "gamerule doDaylightCycle false",
                    "gamerule doWeatherCycle false",
                    "gamerule doMobSpawning false",
                    "kill @e[type=!player]"}) {
                runCommand(server, command);
            }
            fill(server, originX - 8, groundY + 1, CELL_Z - 8, x2 + 8, groundY + 30, z2 + 8,
                    "minecraft:air");
            fill(server, originX - 45, groundY - 2, CELL_Z - 55, x2 + 45, groundY, z2 + 45,
                    shot.ground);
            if (shot.carve) {
                // Mineshaft: bury the tunnels in a block of stone, then place the template into it.
                fill(server, originX, groundY, CELL_Z, x2, groundY + 7, z2, "minecraft:stone");
            }
            int y = shot.carve ? groundY + 1 : groundY;
            if (shot.template.startsWith(STRUCTURE)) {
                runCommand(server, "place structure " + shot.template.substring(STRUCTURE.length())
                        + " " + (originX + shot.width / 2) + " " + y + " " + (CELL_Z + shot.depth / 2));
            } else {
                runCommand(server, "place template classic_structures:" + shot.template + " "
                        + originX + " " + y + " " + CELL_Z);
            }
        });
    }

    /** Fills a box in slabs, because the fill command refuses more than 32768 blocks at once. */
    private static void fill(MinecraftServer server, int x1, int y1, int z1, int x2, int y2, int z2,
            String block) {
        int slab = Math.max(1, 32768 / ((x2 - x1 + 1) * (y2 - y1 + 1)));
        for (int z = z1; z <= z2; z += slab) {
            runCommand(server, "fill " + x1 + " " + y1 + " " + z + " " + x2 + " " + y2 + " "
                    + Math.min(z2, z + slab - 1) + " " + block);
        }
    }

    private static int findGround(ServerWorld world, int x, int z) {
        for (int y = 64; y >= world.getBottomY(); y--) {
            if (!world.getBlockState(new BlockPos(x, y, z)).isAir()) {
                return y;
            }
        }
        return 64;
    }

    private static void runFrame(IntegratedServer server, Shot shot, int originX) {
        server.execute(() -> {
            int y = shot.carve ? groundY + 1 : groundY;
            runCommand(server, shot.nightVision
                    ? "effect give @a minecraft:night_vision infinite 0 true"
                    : "effect clear @a");
            runCommand(server, look(originX + shot.eye[0], y + shot.eye[1], CELL_Z + shot.eye[2],
                    originX + shot.target[0], y + shot.target[1], CELL_Z + shot.target[2]));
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
