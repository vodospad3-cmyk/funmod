package com.funmod.features;

import com.funmod.module.Features;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

/** Меняет параметры тумана. Аргументы: 2 = цвет, 3..8 = дистанции. */
public final class FogHelper {
    public static void apply(Args a) {
        if (!Features.FOG.isEnabled()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.gameRenderer == null) return;
        Camera cam = mc.gameRenderer.getMainCamera();
        // под водой, в лаве, в снегу - не трогаем
        if (!cam.getFluidInCamera().name().equals("NONE")) return;

        float envEnd = a.<Float>get(4);
        float rdEnd = a.<Float>get(6);
        if (envEnd > 1.0E7f && rdEnd > 1.0E7f) return; // "пустой" туман
        if (envEnd < 20f) return;                      // слепота, тьма и т.п.

        double start, end;
        if (Features.FOG_MODE.get() == 0) {
            start = 10;
            end = 85;
        } else {
            start = Features.FOG_START.get();
            end = Features.FOG_END.get();
        }
        if (end < start + 4) end = start + 4;
        float s = (float) start;
        float e = (float) end;

        a.set(3, s);
        a.set(4, Math.min(e, envEnd));
        a.set(5, Math.min(s, rdEnd * 0.9f));
        a.set(6, Math.min(e, rdEnd));

        int c = Features.FOG_COLOR.get();
        if (c == 1) a.set(2, new Vector4f(0.80f, 0.82f, 0.85f, 1f));
        else if (c == 2) a.set(2, new Vector4f(0.95f, 0.96f, 0.98f, 1f));
    }

    private FogHelper() {
    }
}
