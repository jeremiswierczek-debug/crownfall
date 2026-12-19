package com.crownfall.client;

import com.crownfall.Crownfall;
import com.crownfall.logic.SmokeTest;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;

/** Client half of the automated GitHub test: takes screenshots of the staged scenes, then quits. */
public final class ClientSmokeTest {
    private static int ticks = -1;

    public static void init() {
        if (!SmokeTest.ENABLED) return;
        ScreenEvents.AFTER_INIT.register((mc, screen, w, h) -> {
            if (screen instanceof TitleScreen) Crownfall.LOGGER.info("[smoke] reached title screen");
        });
        ClientTickEvents.END_CLIENT_TICK.register(ClientSmokeTest::tick);
    }

    private static void tick(Minecraft mc) {
        if (mc.player == null || mc.level == null) return;
        ticks++;
        if (ticks == 0) Crownfall.LOGGER.info("[smoke] client joined the world");
        int rel = ticks - SmokeTest.FIRST_SCENE;
        if (rel < 0) return;
        int scene = rel / SmokeTest.SCENE_TICKS;
        int within = rel % SmokeTest.SCENE_TICKS;
        if (scene < SmokeTest.SCENES.length) {
            if (within == 2) {
                mc.options.setCameraType(scene == 10 ? CameraType.THIRD_PERSON_FRONT : CameraType.FIRST_PERSON);
            }
            if (within == SmokeTest.shotTime(scene)) {
                String name = SmokeTest.SCENES[scene] + ".png";
                Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(),
                        msg -> Crownfall.LOGGER.info("[smoke] screenshot {}: {}", name, msg.getString()));
            }
        } else if (scene == SmokeTest.SCENES.length && within == 10) {
            Crownfall.LOGGER.info("[smoke] CROWNFALL_SMOKE_CLIENT_DONE");
            mc.stop();
        }
    }
}
