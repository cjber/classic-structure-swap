package dev.cjber.classicstructures.gametest.neoforge;

import net.minecraft.gametest.framework.GameTestHelper;

//? if <1.21.11 {
@net.neoforged.neoforge.gametest.PrefixGameTestTemplate(false)
//?}
public final class ClassicStructureSwapNeoForgeGameTests {
    private final dev.cjber.classicstructures.gametest.ClassicStructureSwapGameTest test =
            new dev.cjber.classicstructures.gametest.ClassicStructureSwapGameTest();

//? if <1.21.11 {
    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
//?}
    public void structureOverridesAreActive(GameTestHelper helper) {
        test.structureOverridesAreActive(helper);
    }

//? if <1.21.11 {
    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
//?}
    public void villagesStayAboutTheSizeOfA113Village(GameTestHelper helper) {
        test.villagesStayAboutTheSizeOfA113Village(helper);
    }

//? if <1.21.11 {
    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
//?}
    public void templatesLoad(GameTestHelper helper) {
        test.templatesLoad(helper);
    }

//? if <1.21.11 {
    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
//?}
    public void commandListsStructures(GameTestHelper helper) {
        test.commandListsStructures(helper);
    }

//? if <1.21.11 {
    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 400)
//?}
    public void plainsVillageGeneratesClassicLayout(GameTestHelper helper) {
        test.plainsVillageGeneratesClassicLayout(helper);
    }

//? if <1.21.11 {
    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 400)
//?}
    public void desertVillageGeneratesClassicLayout(GameTestHelper helper) {
        test.desertVillageGeneratesClassicLayout(helper);
    }

//? if <1.21.11 {
    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 400)
//?}
    public void savannaVillageGeneratesClassicLayout(GameTestHelper helper) {
        test.savannaVillageGeneratesClassicLayout(helper);
    }

//? if <1.21.11 {
    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 400)
//?}
    public void taigaVillageGeneratesClassicLayout(GameTestHelper helper) {
        test.taigaVillageGeneratesClassicLayout(helper);
    }

//? if <1.21.11 {
    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 400)
//?}
    public void snowyVillageGeneratesClassicLayout(GameTestHelper helper) {
        test.snowyVillageGeneratesClassicLayout(helper);
    }

//? if <1.21.11 {
    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 400)
//?}
    public void villageBuildingsHoldTheirFurnishings(GameTestHelper helper) {
        test.villageBuildingsHoldTheirFurnishings(helper);
    }

//? if <1.21.11 {
    @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 400)
//?}
    public void housesStandOnTheSurface(GameTestHelper helper) {
        test.housesStandOnTheSurface(helper);
    }
}
