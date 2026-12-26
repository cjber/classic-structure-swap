package dev.cjber.classicstructures.gametest;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.cjber.classicstructures.Compat;
import java.lang.reflect.Field;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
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

    public static <T> T get(Registry<T> registry, ResourceKey<T> key) {
//? if >=1.21.11 {
/*        return registry.getValueOrThrow(key);
*///?} else {
        return registry.get(key);
//?}
    }

    public static RandomState randomState(RegistryAccess registries, long seed) {
        var settings =
            get(
                registries.registryOrThrow(Registries.NOISE_SETTINGS),
                NoiseGeneratorSettings.OVERWORLD);
        var noise = registries.registryOrThrow(Registries.NOISE);
//? if >=26.4.1 {
/*        return RandomState.createForTesting(noise, seed, settings);
*///?} elif >=1.21.11 {
/*        return RandomState.create(settings, noise, seed);
*///?} else {
        return RandomState.create(settings, noise.asLookup(), seed);
//?}
    }

    public static StructureStart generateVillageStart(
        ServerLevel level,
        ChunkGenerator generator,
        RandomState randomState,
        LevelHeightAccessor heightAccessor,
        ChunkPos chunkPos,
        long seed) {
        RegistryAccess registries = level.registryAccess();
        StructureTemplateManager templates = structureTemplates(level);
        ResourceKey<Structure> key =
            ResourceKey.create(Registries.STRUCTURE, Compat.id("minecraft", "village_plains"));
//? if >=26.4.1 {
/*        var holder = registries.registryOrThrow(Registries.STRUCTURE).getOrThrow(key);
        var sampler =
            randomState.createClimateSampler(
                net.minecraft.world.level.levelgen.densityfunction.SamplerContext.builder()
                    .enableCaches()
                    .build());
        return holder
            .value()
            .generate(
                holder,
                Level.OVERWORLD,
                registries,
                generator,
                generator.getBiomeSource(),
                sampler,
                randomState,
                templates,
                seed,
                chunkPos,
                heightAccessor,
                biome -> true);
*///?} elif >=1.21.11 {
/*        var holder = registries.registryOrThrow(Registries.STRUCTURE).getOrThrow(key);
        return holder
            .value()
            .generate(
                holder,
                Level.OVERWORLD,
                registries,
                generator,
                generator.getBiomeSource(),
                randomState,
                templates,
                seed,
                chunkPos,
                0,
                heightAccessor,
                biome -> true);
*///?} else {
        Structure structure = get(registries.registryOrThrow(Registries.STRUCTURE), key);
        return structure.generate(
            registries,
            generator,
            generator.getBiomeSource(),
            randomState,
            templates,
            seed,
            chunkPos,
            0,
            heightAccessor,
            biome -> true);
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
