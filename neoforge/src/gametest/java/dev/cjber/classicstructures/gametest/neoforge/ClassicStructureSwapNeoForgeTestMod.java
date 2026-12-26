package dev.cjber.classicstructures.gametest.neoforge;

//? if >=1.21.11 {
/*import com.mojang.serialization.MapCodec;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Rotation;
*///?}
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

@Mod("classicstructures_test")
public final class ClassicStructureSwapNeoForgeTestMod {
    public ClassicStructureSwapNeoForgeTestMod(IEventBus modBus) {
        modBus.addListener(this::onRegisterGameTests);
    }

//? if >=1.21.11 {
/*    @SuppressWarnings({"rawtypes", "unchecked"})
    private void onRegisterGameTests(RegisterGameTestsEvent event) {
        Holder environment = event.registerEnvironment(
                Identifier.fromNamespaceAndPath("classicstructures_test", "default"),
                new TestEnvironmentDefinition.AllOf());
        ClassicStructureSwapNeoForgeGameTests test = new ClassicStructureSwapNeoForgeGameTests();
        register(event, environment, "structure_overrides_are_active", 100,
                test::structureOverridesAreActive);
        register(event, environment, "villages_stay_about_the_size_of_a113_village", 100,
                test::villagesStayAboutTheSizeOfA113Village);
        register(event, environment, "templates_load", 100, test::templatesLoad);
        register(event, environment, "command_lists_structures", 100,
                test::commandListsStructures);
        register(event, environment, "plains_village_generates_classic_layout", 400,
                test::plainsVillageGeneratesClassicLayout);
        register(event, environment, "desert_village_generates_classic_layout", 400,
                test::desertVillageGeneratesClassicLayout);
        register(event, environment, "savanna_village_generates_classic_layout", 400,
                test::savannaVillageGeneratesClassicLayout);
        register(event, environment, "taiga_village_generates_classic_layout", 400,
                test::taigaVillageGeneratesClassicLayout);
        register(event, environment, "snowy_village_generates_classic_layout", 400,
                test::snowyVillageGeneratesClassicLayout);
        register(event, environment, "village_buildings_hold_their_furnishings", 400,
                test::villageBuildingsHoldTheirFurnishings);
        register(event, environment, "houses_stand_on_the_surface", 400,
                test::housesStandOnTheSurface);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void register(RegisterGameTestsEvent event, Holder environment, String name,
            int maxTicks, Consumer<GameTestHelper> body) {
        TestData data = new TestData(environment,
                Identifier.fromNamespaceAndPath("minecraft", "empty"), maxTicks, 0, true,
                Rotation.NONE);
        event.registerTest(
                Identifier.fromNamespaceAndPath("classicstructures_test", name),
                testData -> new MethodGameTest(testData, body), data);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static final class MethodGameTest extends GameTestInstance {
        private final Consumer<GameTestHelper> body;

        private MethodGameTest(TestData data, Consumer<GameTestHelper> body) {
            super(data);
            this.body = body;
        }

        @Override
        public void run(GameTestHelper helper) {
            body.accept(helper);
        }

        @Override
        public MapCodec<? extends GameTestInstance> codec() {
            return FunctionGameTestInstance.CODEC;
        }

        @Override
        protected MutableComponent typeDescription() {
            return Component.literal("Classic Structure Swap game test");
        }
    }
*///?} else {
    private void onRegisterGameTests(RegisterGameTestsEvent event) {
        event.register(ClassicStructureSwapNeoForgeGameTests.class);
    }
//?}
}
