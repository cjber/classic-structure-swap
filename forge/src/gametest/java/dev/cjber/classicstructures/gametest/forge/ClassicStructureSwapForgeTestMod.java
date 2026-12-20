package dev.cjber.classicstructures.gametest.forge;

import net.minecraftforge.event.RegisterGameTestsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod("classicstructures_test")
public final class ClassicStructureSwapForgeTestMod {
  @SuppressWarnings("removal")
  public ClassicStructureSwapForgeTestMod() {
    IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
    modBus.addListener(this::onRegisterGameTests);
  }

  private void onRegisterGameTests(RegisterGameTestsEvent event) {
    event.register(ClassicStructureSwapForgeGameTests.class);
  }
}
