package com.funmod.render;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Переводит точку мира в координаты на экране (для подписей и метки). */
public final class Projector {

    public record Result(boolean front, double sx, double sy, double dx, double dy) {
        public boolean onScreen(int w, int h, int margin) {
            return front && sx > margin && sx < w - margin && sy > margin && sy < h - margin;
        }
    }

    public static Result project(Minecraft mc, Vec3 world) {
        Camera cam = mc.gameRenderer.getMainCamera();
        Vec3 c = cam.getPosition();
        Vector3f v = new Vector3f((float) (world.x - c.x), (float) (world.y - c.y), (float) (world.z - c.z));
        new Quaternionf(cam.rotation()).conjugate().transform(v);

        int w = mc.getWindow().getGuiScaledWidth();
        int h = mc.getWindow().getGuiScaledHeight();
        double fov = Math.toRadians(mc.options.fov().get());
        double f = 1.0 / Math.tan(fov / 2.0);
        double aspect = (double) mc.getWindow().getWidth() / (double) mc.getWindow().getHeight();

        if (v.z >= -0.05f) {
            // позади камеры: возвращаем только направление
            return new Result(false, 0, 0, v.x, -v.y);
        }
        double nx = (v.x / -v.z) * f / aspect;
        double ny = (v.y / -v.z) * f;
        double sx = (nx * 0.5 + 0.5) * w;
        double sy = (0.5 - ny * 0.5) * h;
        return new Result(true, sx, sy, sx - w / 2.0, sy - h / 2.0);
    }

    private Projector() {
    }
}
