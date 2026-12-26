package dev.cjber.classicstructures.gametest.fabric;

//? if <1.21.11 {
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
//?}
import net.minecraft.gametest.framework.GameTestHelper;

//? if <1.21.11 {
public final class ClassicStructureSwapFabricGameTests implements FabricGameTest {
//?} else {
/*public final class ClassicStructureSwapFabricGameTests {
*///?}
    private final dev.cjber.classicstructures.gametest.ClassicStructureSwapGameTest test =
            new dev.cjber.classicstructures.gametest.ClassicStructureSwapGameTest();

//? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
//?} else {
/*    @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "classicstructures_test:default")
*///?}
    public void structureOverridesAreActive(GameTestHelper helper) {
        test.structureOverridesAreActive(helper);
    }

//? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
//?} else {
/*    @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "classicstructures_test:default")
*///?}
    public void villagesStayAboutTheSizeOfA113Village(GameTestHelper helper) {
        test.villagesStayAboutTheSizeOfA113Village(helper);
    }

//? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
//?} else {
/*    @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "classicstructures_test:default")
*///?}
    public void templatesLoad(GameTestHelper helper) {
        test.templatesLoad(helper);
    }

//? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
//?} else {
/*    @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "classicstructures_test:default")
*///?}
    public void commandListsStructures(GameTestHelper helper) {
        test.commandListsStructures(helper);
    }

//? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 400)
//?} else {
/*    @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 400, environment = "classicstructures_test:default")
*///?}
    public void plainsVillageGeneratesClassicLayout(GameTestHelper helper) {
        test.plainsVillageGeneratesClassicLayout(helper);
    }

//? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 400)
//?} else {
/*    @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 400, environment = "classicstructures_test:default")
*///?}
    public void desertVillageGeneratesClassicLayout(GameTestHelper helper) {
        test.desertVillageGeneratesClassicLayout(helper);
    }

//? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 400)
//?} else {
/*    @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 400, environment = "classicstructures_test:default")
*///?}
    public void savannaVillageGeneratesClassicLayout(GameTestHelper helper) {
        test.savannaVillageGeneratesClassicLayout(helper);
    }

//? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 400)
//?} else {
/*    @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 400, environment = "classicstructures_test:default")
*///?}
    public void taigaVillageGeneratesClassicLayout(GameTestHelper helper) {
        test.taigaVillageGeneratesClassicLayout(helper);
    }

//? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 400)
//?} else {
/*    @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 400, environment = "classicstructures_test:default")
*///?}
    public void snowyVillageGeneratesClassicLayout(GameTestHelper helper) {
        test.snowyVillageGeneratesClassicLayout(helper);
    }

//? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 400)
//?} else {
/*    @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 400, environment = "classicstructures_test:default")
*///?}
    public void villageBuildingsHoldTheirFurnishings(GameTestHelper helper) {
        test.villageBuildingsHoldTheirFurnishings(helper);
    }

//? if <1.21.11 {
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 400)
//?} else {
/*    @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 400, environment = "classicstructures_test:default")
*///?}
    public void housesStandOnTheSurface(GameTestHelper helper) {
        test.housesStandOnTheSurface(helper);
    }
}
