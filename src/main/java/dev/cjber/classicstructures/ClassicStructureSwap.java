package dev.cjber.classicstructures;

import java.util.List;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ClassicStructureSwap implements ModInitializer {
    public static final String MOD_ID = "classic-structure-swap";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(CommandManager.literal("classicswap")
                        .requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.literal("list").executes(context -> {
                            List<StructureCatalog.Entry> entries = StructureCatalog.ENTRIES;
                            MutableText message = Text.translatable("commands.classicswap.list");
                            for (int i = 0; i < entries.size(); i++) {
                                if (i > 0) {
                                    message.append(", ");
                                }
                                message.append(Text.translatable(entries.get(i).displayKey()));
                            }
                            context.getSource().sendFeedback(() -> message, false);
                            return entries.size();
                        }))));
        LOGGER.info("Classic Structure Swap loaded; replacing {} structures",
                StructureCatalog.ENTRIES.size());
    }
}
