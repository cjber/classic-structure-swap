package dev.cjber.classicstructures.gametest.forge;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@PrefixGameTestTemplate(false)
public final class ClassicStructureSwapForgeGameTests {
  private final dev.cjber.classicstructures.gametest.ClassicStructureSwapGameTest test =
      new dev.cjber.classicstructures.gametest.ClassicStructureSwapGameTest();

  @GameTest(template = "empty", timeoutTicks = 100)
  public void structureOverridesAreActive(GameTestHelper helper) {
    test.structureOverridesAreActive(helper);
  }

  @GameTest(template = "empty", timeoutTicks = 100)
  public void villagesStayAboutTheSizeOfA113Village(GameTestHelper helper) {
    test.villagesStayAboutTheSizeOfA113Village(helper);
  }

  @GameTest(template = "empty", timeoutTicks = 100)
  public void templatesLoad(GameTestHelper helper) {
    test.templatesLoad(helper);
  }

  @GameTest(template = "empty", timeoutTicks = 100)
  public void commandListsStructures(GameTestHelper helper) {
    test.commandListsStructures(helper);
  }

  @GameTest(template = "empty", timeoutTicks = 400)
  public void plainsVillageGeneratesClassicLayout(GameTestHelper helper) {
    test.plainsVillageGeneratesClassicLayout(helper);
  }

  @GameTest(template = "empty", timeoutTicks = 400)
  public void desertVillageGeneratesClassicLayout(GameTestHelper helper) {
    test.desertVillageGeneratesClassicLayout(helper);
  }

  @GameTest(template = "empty", timeoutTicks = 400)
  public void savannaVillageGeneratesClassicLayout(GameTestHelper helper) {
    test.savannaVillageGeneratesClassicLayout(helper);
  }

  @GameTest(template = "empty", timeoutTicks = 400)
  public void taigaVillageGeneratesClassicLayout(GameTestHelper helper) {
    test.taigaVillageGeneratesClassicLayout(helper);
  }

  @GameTest(template = "empty", timeoutTicks = 400)
  public void snowyVillageGeneratesClassicLayout(GameTestHelper helper) {
    test.snowyVillageGeneratesClassicLayout(helper);
  }

  @GameTest(template = "empty", timeoutTicks = 400)
  public void villageBuildingsHoldTheirFurnishings(GameTestHelper helper) {
    test.villageBuildingsHoldTheirFurnishings(helper);
  }

  @GameTest(template = "empty", timeoutTicks = 400)
  public void housesStandOnTheSurface(GameTestHelper helper) {
    test.housesStandOnTheSurface(helper);
  }
}
