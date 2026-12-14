package com.funmod.features;

import com.funmod.gui.Ui;
import com.funmod.module.Config;
import com.funmod.module.Features;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.ArrayList;
import java.util.List;

/** Маленькая табличка с эффектами зелий. Можно перетаскивать в меню. */
public final class PotionHud {
    public static int bx, by, bw, bh; // границы для перетаскивания

    private static final String[] ROMAN = {"", "", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};

    public static void draw(GuiGraphics g, boolean preview) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        List<String[]> lines = new ArrayList<>(); // {имя, время}
        List<Integer> colors = new ArrayList<>();
        for (MobEffectInstance e : mc.player.getActiveEffects()) {
            String name = e.getEffect().value().getDisplayName().getString();
            if (Features.POTION_LEVEL.get() && e.getAmplifier() > 0) {
                int lvl = e.getAmplifier() + 1;
                name += " " + (lvl < ROMAN.length ? ROMAN[lvl] : String.valueOf(lvl));
            }
            String time;
            int color = Ui.WHITE;
            if (e.isInfiniteDuration()) {
                time = "∞";
            } else {
                int sec = e.getDuration() / 20;
                time = String.format("%d:%02d", sec / 60, sec % 60);
                if (sec < 10) color = 0xFFFF8A8A;
            }
            lines.add(new String[]{name, time});
            colors.add(color);
        }
        if (lines.isEmpty() && preview) {
            lines.add(new String[]{"Скорость II", "1:23"});
            colors.add(Ui.WHITE);
            lines.add(new String[]{"Сила", "0:08"});
            colors.add(0xFFFF8A8A);
        }

        int x = Config.hudX, y = Config.hudY;
        if (lines.isEmpty()) {
            if (preview) {
                bx = x; by = y; bw = 90; bh = 20;
            }
            return;
        }

        int w = Ui.width("Эффекты") + 20;
        for (String[] l : lines) w = Math.max(w, Ui.width(l[0]) + Ui.width(l[1]) + 26);
        int h = 16 + lines.size() * 11 + 4;
        bx = x; by = y; bw = w; bh = h;

        Ui.rr(g, x, y, w, h, 5, 0xB0121419);
        Ui.text(g, "Эффекты", x + 8, y + 5, Ui.DIM);
        for (int i = 0; i < lines.size(); i++) {
            int ly = y + 17 + i * 11;
            Ui.text(g, lines.get(i)[0], x + 8, ly, Ui.WHITE);
            String t = lines.get(i)[1];
            Ui.text(g, t, x + w - 8 - Ui.width(t), ly, colors.get(i));
        }
        if (preview) {
            int c = 0x80FFFFFF;
            g.fill(x - 1, y - 1, x + w + 1, y, c);
            g.fill(x - 1, y + h, x + w + 1, y + h + 1, c);
            g.fill(x - 1, y, x, y + h, c);
            g.fill(x + w, y, x + w + 1, y + h, c);
        }
    }

    private PotionHud() {
    }
}
