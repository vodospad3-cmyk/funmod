package com.funmod.features;

import com.funmod.gui.ClickGui;
import com.funmod.gui.Ui;
import com.funmod.module.Features;
import com.funmod.render.Projector;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Всё, что рисуется поверх экрана: эффекты, инвентарь, подписи предметов, метка базы. */
public final class Hud {

    public static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        // когда открыто наше меню, эти две панели рисует само меню (чтобы их можно было таскать)
        boolean inGui = mc.screen instanceof ClickGui;
        if (!inGui) {
            if (Features.POTIONS.isEnabled()) PotionHud.draw(g, false);
            if (Features.INVENTORY.isEnabled()) InventoryHud.draw(g, false);
        }
        itemLabels(g, mc);
        baseMarker(g, mc);
    }

    private static void itemLabels(GuiGraphics g, Minecraft mc) {
        if (!Features.ITEM_ESP.isEnabled() || !Features.ITEM_LABELS.get()) return;
        Vec3 cam = mc.gameRenderer.getMainCamera().getPosition();
        double range = Features.ITEM_RANGE.get();
        int w = mc.getWindow().getGuiScaledWidth();
        int h = mc.getWindow().getGuiScaledHeight();
        int shown = 0;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof ItemEntity ie)) continue;
            if (e.distanceToSqr(cam) > range * range) continue;
            Projector.Result r = Projector.project(mc, e.position().add(0, e.getBbHeight() + 0.45, 0));
            if (!r.onScreen(w, h, 4)) continue;
            ItemStack st = ie.getItem();
            String text = st.getHoverName().getString() + (st.getCount() > 1 ? " x" + st.getCount() : "");
            Ui.label(g, text, (int) r.sx(), (int) r.sy(), 0xFFFFFFFF);
            if (++shown >= 40) break;
        }
    }

    private static void baseMarker(GuiGraphics g, Minecraft mc) {
        if (!Features.BASE.isEnabled() || Freecam.active) return;
        Vec3 cam = mc.gameRenderer.getMainCamera().getPosition();
        Storage.Target t = Storage.nearest(cam, Features.BASE_RANGE.get());
        if (t == null) return;

        Vec3 c = t.box().getCenter();
        double dist = Math.sqrt(c.distanceToSqr(cam));
        String text = t.kindName() + " · " + (int) Math.round(dist) + " м";
        int w = mc.getWindow().getGuiScaledWidth();
        int h = mc.getWindow().getGuiScaledHeight();

        Projector.Result r = Projector.project(mc, c.add(0, 0.9, 0));
        int accent = 0xFF5CE1FF;
        if (r.onScreen(w, h, 14)) {
            int x = (int) r.sx(), y = (int) r.sy();
            Ui.rr(g, x - 4, y - 4, 8, 8, 3, 0xFFFFFFFF);
            Ui.rr(g, x - 3, y - 3, 6, 6, 2, accent);
            Ui.label(g, text, x, y - 18, 0xFFFFFFFF);
        } else {
            double dx = r.dx(), dy = r.dy();
            double len = Math.sqrt(dx * dx + dy * dy);
            if (len < 1.0e-4) {
                dx = 0;
                dy = -1;
                len = 1;
            }
            dx /= len;
            dy /= len;
            double cx = w / 2.0, cy = h / 2.0, m = 34;
            double sx = dx == 0 ? 1.0e9 : (cx - m) / Math.abs(dx);
            double sy = dy == 0 ? 1.0e9 : (cy - m) / Math.abs(dy);
            double s = Math.min(sx, sy);
            int px = (int) (cx + dx * s), py = (int) (cy + dy * s);

            String[] arrows = {"→", "↘", "↓", "↙", "←", "↖", "↑", "↗"};
            double ang = Math.atan2(dy, dx); // 0 = вправо, y вниз
            int idx = (int) Math.round(ang / (Math.PI / 4)) & 7;
            Ui.rr(g, px - 9, py - 9, 18, 18, 6, 0xC0101319);
            Ui.centered(g, arrows[idx], px, py - 4, accent);
            Ui.label(g, text, px, py + 11, 0xFFFFFFFF);
        }
    }

    private Hud() {
    }
}
