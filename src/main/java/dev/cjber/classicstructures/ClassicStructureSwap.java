package dev.cjber.classicstructures;

import java.util.List;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.text.Text;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ClassicStructureSwap implements ModInitializer {
    public static final String MOD_ID = "classic-structure-swap";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final List<String> SWAPPED_STRUCTURES = List.of(
            "minecraft:village_plains",
            "minecraft:village_desert",
            "minecraft:village_savanna",
            "minecraft:village_snowy",
            "minecraft:village_taiga",
            "minecraft:mineshaft",
            "minecraft:mineshaft_mesa",
            "minecraft:desert_pyramid",
            "minecraft:jungle_pyramid",
            "minecraft:swamp_hut");

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(CommandManager.literal("classicswap")
                        .requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.literal("list").executes(context -> {
                            String names = String.join(", ", SWAPPED_STRUCTURES);
                            context.getSource().sendFeedback(
                                    () -> Text.literal("Classic Structure Swap replaces: " + names), false);
                            return SWAPPED_STRUCTURES.size();
                        }))));
        LOGGER.info("Classic Structure Swap loaded; replacing {} structures", SWAPPED_STRUCTURES.size());
    }
}
