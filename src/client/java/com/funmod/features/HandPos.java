package com.funmod.features;

import com.funmod.module.Features;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;

/** Положение рук от первого лица. Вызывается из миксина перед отрисовкой руки. */
public final class HandPos {
    // x, y, z, поворот X, поворот Y, поворот Z (градусы)
    private static final float[][] PRESETS = {
            {0f, 0f, 0f, 0f, 0f, 0f},               // Обычный
            {0.18f, -0.02f, 0f, 0f, -28f, 18f},     // Сбоку
            {0f, -0.28f, 0.02f, -12f, 0f, 0f},      // Низко
            {0f, -0.04f, 0.28f, 0f, 0f, 0f},        // Близко
            {0f, 0.02f, -0.28f, 0f, 0f, 0f},        // Далеко
            {0.05f, -0.18f, 0.05f, 62f, 0f, -8f},   // Лёжа
            {0.10f, -0.02f, 0f, 8f, -20f, -38f}     // Диагональ
    };

    public static void apply(AbstractClientPlayer player, InteractionHand hand, PoseStack pose) {
        if (!Features.HANDS.isEnabled()) return;

        boolean mainIsRight = player.getMainArm() == HumanoidArm.RIGHT;
        boolean right = (hand == InteractionHand.MAIN_HAND) == mainIsRight;
        float side = right ? 1f : -1f;

        float tx, ty, tz, rx = 0, ry = 0, rz = 0;
        if (right) {
            float[] p = PRESETS[Features.HANDS_MODE.get()];
            tx = p[0] + Features.HR_X.getF();
            ty = p[1] + Features.HR_Y.getF();
            tz = p[2] + Features.HR_Z.getF();
            rx = p[3];
            ry = p[4];
            rz = p[5];
        } else {
            tx = Features.HL_X.getF();
            ty = Features.HL_Y.getF();
            tz = Features.HL_Z.getF();
        }
        float s = Features.HANDS_SIZE.getF();

        pose.translate(tx, ty, tz);

        // поворот и размер вокруг того места, где обычно находится рука
        float px = 0.56f * side, py = -0.52f, pz = -0.72f;
        pose.translate(px, py, pz);
        if (rx != 0) pose.mulPose(Axis.XP.rotationDegrees(rx));
        if (ry != 0) pose.mulPose(Axis.YP.rotationDegrees(ry));
        if (rz != 0) pose.mulPose(Axis.ZP.rotationDegrees(rz));
        if (s != 1f) pose.scale(s, s, s);
        pose.translate(-px, -py, -pz);
    }

    private HandPos() {
    }
}
