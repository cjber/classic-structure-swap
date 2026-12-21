package dev.cjber.classicstructures;

import com.mojang.brigadier.CommandDispatcher;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ClassicStructureSwap {
  public static final String MOD_ID = "classicstructures";
  public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

  private ClassicStructureSwap() {}

  public static void init() {
    LOGGER.info(
        "Classic Structure Swap loaded; replacing {} structures", StructureCatalog.ENTRIES.size());
  }

  public static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
    dispatcher.register(
        Commands.literal("classicswap")
            .requires(Compat.commandRequirement(2))
            .then(
                Commands.literal("list")
                    .executes(context -> {
                      List<StructureCatalog.Entry> entries = StructureCatalog.ENTRIES;
                      MutableComponent message =
                          Component.translatable("commands.classicswap.list");
                      for (int i = 0; i < entries.size(); i++) {
                        if (i > 0) {
                          message.append(", ");
                        }
                        message.append(Component.translatable(entries.get(i).displayKey()));
                      }
                      context.getSource().sendSuccess(() -> message, false);
                      return entries.size();
                    })));
  }
}
