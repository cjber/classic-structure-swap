package dev.cjber.classicstructures.client;

import net.fabricmc.api.ClientModInitializer;

public final class ClassicStructureSwapClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ScreenshotMode.init();
    }
}
