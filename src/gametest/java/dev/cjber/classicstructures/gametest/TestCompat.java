package dev.cjber.classicstructures.gametest;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.lang.reflect.Field;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.storage.loot.LootTable;

/** Version differences the gametests meet. */
public final class TestCompat {
    private TestCompat() {}

    public static Block blackWool() {
//? if >=26.4.1 {
/*        return Blocks.WOOL.black();
*///?} else {
        return Blocks.BLACK_WOOL;
//?}
    }

    public static Block whiteBed() {
//? if >=26.4.1 {
/*        return Blocks.BED.white();
*///?} else {
        return Blocks.WHITE_BED;
//?}
    }

    public static Block yellowBed() {
//? if >=26.4.1 {
/*        return Blocks.BED.yellow();
*///?} else {
        return Blocks.YELLOW_BED;
//?}
    }

    public static Block orangeBed() {
//? if >=26.4.1 {
/*        return Blocks.BED.orange();
*///?} else {
        return Blocks.ORANGE_BED;
//?}
    }

    public static Block brownBed() {
//? if >=26.4.1 {
/*        return Blocks.BED.brown();
*///?} else {
        return Blocks.BROWN_BED;
//?}
    }

    public static StructureTemplateManager structureTemplates(ServerLevel level) {
//? if >=26.4.1 {
/*        return level.getStructureTemplateManager();
*///?} else {
        return level.getStructureManager();
//?}
    }

    public static <T> T get(Registry<T> registry, ResourceLocation id) {
//? if >=1.21.11 {
/*        return registry.getValue(id);
*///?} else {
        return registry.get(id);
//?}
    }

    /** The loot table id of a container, or null when it has none. */
    public static String lootTable(BlockEntity entity) {
        if (!(entity instanceof RandomizableContainerBlockEntity container)) {
            return null;
        }
//? if >=1.21 {
        ResourceKey<LootTable> key = container.getLootTable();
        return key == null ? null : key.location().toString();
//?} else {
/*        try {
            Field field = RandomizableContainerBlockEntity.class.getDeclaredField("lootTable");
            field.setAccessible(true);
            Object value = field.get(container);
            return value == null ? null : value.toString();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
*///?}
    }

    public record CommandResult(boolean success, int value) {}

    public static CommandResult runCommand(CommandSourceStack source, String command) {
//? if >=26.4.1 {
/*        boolean[] success = {false};
        int[] value = {0};
        CommandSourceStack callbackSource =
            source.withCallback(
                (ran, result) -> {
                  success[0] = ran;
                  value[0] = result;
                });
        try {
          var parsed =
              source
                  .getServer()
                  .getCommands()
                  .parseBox()
                  .parse(command, net.minecraft.commands.ParseContext.of(callbackSource));
          parsed.unpack();
          net.minecraft.commands.Commands.performCommand(callbackSource, parsed, command);
        } catch (CommandSyntaxException error) {
          return new CommandResult(false, 0);
        }
        return new CommandResult(success[0], value[0]);
*///?} else {
        try {
            int value = source.getServer().getCommands().getDispatcher().execute(command, source);
            return new CommandResult(true, value);
        } catch (CommandSyntaxException error) {
            return new CommandResult(false, 0);
        }
//?}
    }
}
