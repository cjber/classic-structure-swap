package dev.cjber.classicstructures.neoforge;

import dev.cjber.classicstructures.ClassicStructureSwap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@Mod(ClassicStructureSwap.MOD_ID)
public final class ClassicStructureSwapNeoForge {
  public ClassicStructureSwapNeoForge(IEventBus modBus) {
    ClassicStructureSwap.init();
    NeoForge.EVENT_BUS.addListener(
        RegisterCommandsEvent.class,
        event -> ClassicStructureSwap.registerCommands(event.getDispatcher()));
  }
}
