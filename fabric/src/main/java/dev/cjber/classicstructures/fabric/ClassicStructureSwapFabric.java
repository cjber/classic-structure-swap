package dev.cjber.classicstructures.fabric;

import dev.cjber.classicstructures.ClassicStructureSwap;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

public final class ClassicStructureSwapFabric implements ModInitializer {
  @Override
  public void onInitialize() {
    ClassicStructureSwap.init();
    CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
        ClassicStructureSwap.registerCommands(dispatcher));
  }
}
