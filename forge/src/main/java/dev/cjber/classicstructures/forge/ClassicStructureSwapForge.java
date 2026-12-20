package dev.cjber.classicstructures.forge;

import dev.cjber.classicstructures.ClassicStructureSwap;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.fml.common.Mod;

@Mod(ClassicStructureSwap.MOD_ID)
public final class ClassicStructureSwapForge {
  public ClassicStructureSwapForge() {
    ClassicStructureSwap.init();
    MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent event) ->
        ClassicStructureSwap.registerCommands(event.getDispatcher()));
  }
}
