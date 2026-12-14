package com.funmod.features;

import com.funmod.module.Features;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

/** Свободная камера: летаешь отдельно от персонажа, сквозь блоки. */
public final class Freecam {
    public static boolean active;
    public static double x, y, z;
    public static float yaw, pitch;
    private static long last;

    public static void enable(Minecraft mc) {
        Camera cam = mc.gameRenderer.getMainCamera();
        Vec3 p = cam.getPosition();
        x = p.x;
        y = p.y;
        z = p.z;
        yaw = cam.getYRot();
        pitch = cam.getXRot();
        last = System.nanoTime();
        active = true;
        mc.smartCull = false; // не прятать невидимые чанки -> видно сквозь землю
    }

    public static void disable(Minecraft mc) {
        active = false;
        mc.smartCull = true;
    }

    public static void rotate(double dYaw, double dPitch) {
        yaw += (float) (dYaw * 0.15);
        pitch = Mth.clamp(pitch + (float) (dPitch * 0.15), -90f, 90f);
    }

    /** Каждый тик: персонаж стоит на месте, пока летит камера. */
    public static void suppressInput(Minecraft mc) {
        Options o = mc.options;
        o.keyUp.setDown(false);
        o.keyDown.setDown(false);
        o.keyLeft.setDown(false);
        o.keyRight.setDown(false);
        o.keyJump.setDown(false);
        o.keyShift.setDown(false);
        o.keySprint.setDown(false);
        o.keyAttack.setDown(false);
        o.keyUse.setDown(false);
    }

    private static boolean down(long w, int key) {
        return InputConstants.isKeyDown(w, key);
    }

    /** Каждый кадр: двигаем камеру. */
    public static void update(Minecraft mc) {
        long now = System.nanoTime();
        double dt = Math.min(0.1, (now - last) / 1.0e9);
        last = now;
        if (mc.screen != null) return;

        long w = mc.getWindow().getWindow();
        double speed = Features.FREECAM_SPEED.get() * (down(w, GLFW.GLFW_KEY_LEFT_CONTROL) ? 3.0 : 1.0);

        double yr = Math.toRadians(yaw);
        double pr = Math.toRadians(pitch);
        double fx = -Math.sin(yr) * Math.cos(pr);
        double fy = -Math.sin(pr);
        double fz = Math.cos(yr) * Math.cos(pr);
        double rx = -Math.cos(yr);
        double rz = -Math.sin(yr);

        double mx = 0, my = 0, mz = 0;
        if (down(w, GLFW.GLFW_KEY_W)) { mx += fx; my += fy; mz += fz; }
        if (down(w, GLFW.GLFW_KEY_S)) { mx -= fx; my -= fy; mz -= fz; }
        if (down(w, GLFW.GLFW_KEY_D)) { mx += rx; mz += rz; }
        if (down(w, GLFW.GLFW_KEY_A)) { mx -= rx; mz -= rz; }
        if (down(w, GLFW.GLFW_KEY_SPACE)) my += 1;
        if (down(w, GLFW.GLFW_KEY_LEFT_SHIFT)) my -= 1;

        double len = Math.sqrt(mx * mx + my * my + mz * mz);
        if (len > 1.0e-6) {
            x += mx / len * speed * dt;
            y += my / len * speed * dt;
            z += mz / len * speed * dt;
        }
    }

    private Freecam() {
    }
}
