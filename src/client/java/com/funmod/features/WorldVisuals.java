package com.funmod.features;

import com.funmod.module.Features;
import com.funmod.render.BoxRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Всё, что рисуется внутри мира: обводка блока, рамки предметов, ESP сундуков, луч метки. */
public final class WorldVisuals {
    private static BoxRenderer wallsRenderer;  // видно сквозь блоки
    private static BoxRenderer normalRenderer; // обычное, с проверкой глубины

    public static void render(WorldRenderContext ctx) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        PoseStack ps = ctx.matrixStack();
        if (ps == null) return;

        if (wallsRenderer == null) {
            wallsRenderer = new BoxRenderer("walls", true);
            normalRenderer = new BoxRenderer("normal", false);
        }

        Vec3 cam = ctx.camera().getPosition();
        ps.pushPose();
        ps.translate(-cam.x, -cam.y, -cam.z);
        outline(mc, ps, cam);
        items(mc, ps, cam);
        storage(ps, cam);
        beam(ps, cam);
        ps.popPose();

        normalRenderer.flush(mc);
        wallsRenderer.flush(mc);
    }

    private static void outline(Minecraft mc, PoseStack ps, Vec3 cam) {
        if (!Features.OUTLINE.isEnabled() || Freecam.active) return;
        if (!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;

        BlockPos pos = hit.getBlockPos();
        BlockState state = mc.level.getBlockState(pos);
        if (state.isAir()) return;
        VoxelShape shape = state.getShape(mc.level, pos, CollisionContext.of(mc.player));
        if (shape.isEmpty()) return;

        float a = (float) (Features.OUTLINE_ALPHA.get() / 100.0);
        double dist = cam.distanceTo(Vec3.atCenterOf(pos));
        double t = 0.008 + dist * 0.0006;
        for (AABB b : shape.toAabbs()) {
            AABB bb = b.move(pos).inflate(0.002);
            if (Features.OUTLINE_FILL.get()) {
                normalRenderer.box(ps, bb.minX, bb.minY, bb.minZ, bb.maxX, bb.maxY, bb.maxZ, 1f, 1f, 1f, a * 0.14f);
            }
            normalRenderer.edges(ps, bb.minX, bb.minY, bb.minZ, bb.maxX, bb.maxY, bb.maxZ, t, 1f, 1f, 1f, a);
        }
    }

    private static void items(Minecraft mc, PoseStack ps, Vec3 cam) {
        if (!Features.ITEM_ESP.isEnabled()) return;
        BoxRenderer r = Features.ITEM_WALLS.get() ? wallsRenderer : normalRenderer;
        double range = Features.ITEM_RANGE.get();
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof ItemEntity)) continue;
            double d2 = e.distanceToSqr(cam);
            if (d2 > range * range) continue;
            double dist = Math.sqrt(d2);
            AABB bb = e.getBoundingBox().inflate(0.12);
            double t = 0.012 + dist * 0.0008;
            r.box(ps, bb.minX, bb.minY, bb.minZ, bb.maxX, bb.maxY, bb.maxZ, 0.85f, 0.92f, 1f, 0.12f);
            r.edges(ps, bb.minX, bb.minY, bb.minZ, bb.maxX, bb.maxY, bb.maxZ, t, 0.9f, 0.95f, 1f, 0.85f);
        }
    }

    private static void storage(PoseStack ps, Vec3 cam) {
        if (!Features.STORAGE.isEnabled()) return;
        double range = Features.STORAGE_RANGE.get();
        float fill = (float) (Features.STORAGE_FILL.get() / 100.0);
        for (Storage.Target t : Storage.targets) {
            if (!Storage.kindEnabled(t.kind())) continue;
            AABB b = t.box();
            double dist = b.getCenter().distanceTo(cam);
            if (dist > range) continue;
            float[] c = t.color();
            double th = Math.min(0.3, Math.max(0.02, 0.012 + dist * 0.0016));
            wallsRenderer.box(ps, b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ, c[0], c[1], c[2], fill);
            wallsRenderer.edges(ps, b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ, th, c[0], c[1], c[2], 1f);
        }
    }

    private static void beam(PoseStack ps, Vec3 cam) {
        if (!Features.BASE.isEnabled() || !Features.BASE_BEAM.get() || Freecam.active) return;
        Storage.Target t = Storage.nearest(cam, Features.BASE_RANGE.get());
        if (t == null) return;
        AABB b = t.box();
        Vec3 c = b.getCenter();
        double dist = c.distanceTo(cam);
        double w = Math.max(0.05, dist * 0.0012);
        wallsRenderer.box(ps, c.x - w, b.minY, c.z - w, c.x + w, b.maxY + 200, c.z + w, 0.35f, 0.90f, 1f, 0.55f);
    }

    private WorldVisuals() {
    }
}
