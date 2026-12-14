package com.funmod.features;

import com.funmod.module.Features;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayList;
import java.util.List;

/** Раз в секунду сканирует загруженные чанки и запоминает сундуки, бочки, шалкеры, спавнеры. */
public final class Storage {
    public static final int CHEST = 0, BARREL = 1, SHULKER = 2, SPAWNER = 3, ENDER = 4;

    public record Target(BlockPos pos, AABB box, int kind) {
        public String kindName() {
            return switch (kind) {
                case CHEST -> "Сундук";
                case BARREL -> "Бочка";
                case SHULKER -> "Шалкер";
                case SPAWNER -> "Спавнер";
                default -> "Эндер-сундук";
            };
        }

        /** {r, g, b} - оранжевый сундуки, фиолетовый шалкеры, салатовый спавнеры. */
        public float[] color() {
            return switch (kind) {
                case CHEST -> new float[]{1.0f, 0.55f, 0.05f};
                case BARREL -> new float[]{1.0f, 0.68f, 0.18f};
                case SHULKER -> new float[]{0.68f, 0.30f, 1.0f};
                case SPAWNER -> new float[]{0.45f, 1.0f, 0.20f};
                default -> new float[]{0.95f, 0.25f, 0.90f};
            };
        }
    }

    public static volatile List<Target> targets = List.of();
    private static int timer;

    private static int kindOf(BlockEntity be) {
        if (be instanceof EnderChestBlockEntity) return ENDER;
        if (be instanceof ChestBlockEntity) return CHEST;
        if (be instanceof BarrelBlockEntity) return BARREL;
        if (be instanceof ShulkerBoxBlockEntity) return SHULKER;
        if (be instanceof SpawnerBlockEntity) return SPAWNER;
        return -1;
    }

    public static void tick(Minecraft mc) {
        if (!Features.STORAGE.isEnabled() && !Features.BASE.isEnabled()) return;
        if (timer-- > 0) return;
        timer = 20;

        ClientLevel level = mc.level;
        LocalPlayer p = mc.player;
        if (level == null || p == null) return;

        int r = Math.min(mc.options.renderDistance().get(), 32);
        int pcx = p.blockPosition().getX() >> 4;
        int pcz = p.blockPosition().getZ() >> 4;

        List<Target> out = new ArrayList<>();
        for (int cx = pcx - r; cx <= pcx + r; cx++) {
            for (int cz = pcz - r; cz <= pcz + r; cz++) {
                LevelChunk chunk = level.getChunk(cx, cz);
                if (chunk == null) continue;
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    int kind = kindOf(be);
                    if (kind < 0) continue;
                    BlockPos pos = be.getBlockPos();
                    VoxelShape shape = be.getBlockState().getShape(level, pos);
                    AABB box = shape.isEmpty() ? new AABB(pos) : shape.bounds().move(pos);
                    out.add(new Target(pos.immutable(), box, kind));
                }
            }
        }
        targets = out;
    }

    public static boolean kindEnabled(int kind) {
        return switch (kind) {
            case CHEST -> Features.ST_CHEST.get();
            case BARREL -> Features.ST_BARREL.get();
            case SHULKER -> Features.ST_SHULKER.get();
            case SPAWNER -> Features.ST_SPAWNER.get();
            default -> Features.ST_ENDER.get();
        };
    }

    /** Ближайший контейнер для метки базы. */
    public static Target nearest(Vec3 from, double maxRange) {
        boolean any = Features.BASE_TARGET.get() == 1;
        Target best = null;
        double bd = maxRange * maxRange;
        for (Target t : targets) {
            boolean ok = t.kind() == CHEST || t.kind() == BARREL || (any && t.kind() == SHULKER);
            if (!ok) continue;
            double d = t.box().getCenter().distanceToSqr(from);
            if (d < bd) {
                bd = d;
                best = t;
            }
        }
        return best;
    }

    private Storage() {
    }
}
