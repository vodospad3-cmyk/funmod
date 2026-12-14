package com.funmod;

import com.funmod.features.Freecam;
import com.funmod.features.Hud;
import com.funmod.features.Storage;
import com.funmod.features.WorldVisuals;
import com.funmod.gui.ClickGui;
import com.funmod.module.Config;
import com.funmod.module.Feature;
import com.funmod.module.Features;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.Map;

public class FunModClient implements ClientModInitializer {
    private static boolean guiLatch;
    private final Map<Feature, Boolean> wasDown = new HashMap<>();

    /** Чтобы меню не открывалось заново, пока правый Shift ещё зажат. */
    public static void latchGuiKey() {
        guiLatch = true;
    }

    @Override
    public void onInitializeClient() {
        Config.load();

        Features.FREECAM.setListener(on -> {
            Minecraft mc = Minecraft.getInstance();
            if (on) {
                if (mc.player == null) {
                    Features.FREECAM.setEnabledQuiet(false);
                    return;
                }
                Freecam.enable(mc);
            } else {
                Freecam.disable(mc);
            }
        });

        // перед каждым тиком: пока включён фрикам, персонаж не двигается
        ClientTickEvents.START_CLIENT_TICK.register(mc -> {
            if (!Freecam.active) return;
            if (mc.player == null) {
                Features.FREECAM.setEnabled(false);
            } else {
                Freecam.suppressInput(mc);
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null || mc.level == null) return;
            long w = mc.getWindow().getWindow();

            boolean down = InputConstants.isKeyDown(w, GLFW.GLFW_KEY_RIGHT_SHIFT);
            if (!down) guiLatch = false;
            if (down && !guiLatch && mc.screen == null) {
                guiLatch = true;
                mc.setScreen(new ClickGui());
            }

            for (Feature f : Features.ALL) {
                if (f.key <= 0) continue;
                boolean d = InputConstants.isKeyDown(w, f.key);
                boolean prev = wasDown.getOrDefault(f, false);
                if (d && !prev && mc.screen == null) f.toggle();
                wasDown.put(f, d);
            }

            Storage.tick(mc);
        });

        HudRenderCallback.EVENT.register((graphics, tickCounter) -> Hud.render(graphics));
        WorldRenderEvents.AFTER_TRANSLUCENT.register(WorldVisuals::render);
        // убираем обычную чёрную обводку, когда включена наша
        WorldRenderEvents.BLOCK_OUTLINE.register((worldCtx, outlineCtx) -> !Features.OUTLINE.isEnabled());
    }
}
