package com.funmod.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/** Мелкие помощники для рисования интерфейса. */
public final class Ui {
    public static final int ACCENT = 0xFF8F9BFF;
    public static final int WHITE = 0xFFE9EBF2;
    public static final int DIM = 0xFF8D93A3;
    public static final int PANEL = 0xF0171A21;
    public static final int HEADER = 0xFF1F232C;
    public static final int ENABLED_BG = 0x358F9BFF;
    public static final int HOVER = 0x22FFFFFF;

    /** Скруглённый прямоугольник. */
    public static void rr(GuiGraphics g, int x, int y, int w, int h, int r, int c) {
        if (w <= 0 || h <= 0) return;
        r = Math.min(r, Math.min(w, h) / 2);
        g.fill(x, y + r, x + w, y + h - r, c);
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int dx = r - (int) Math.round(Math.sqrt(Math.max(0, r * r - dy * dy)));
            g.fill(x + dx, y + i, x + w - dx, y + i + 1, c);
            g.fill(x + dx, y + h - 1 - i, x + w - dx, y + h - i, c);
        }
    }

    public static void text(GuiGraphics g, String s, int x, int y, int color) {
        g.drawString(Minecraft.getInstance().font, s, x, y, color, false);
    }

    public static int width(String s) {
        return Minecraft.getInstance().font.width(s);
    }

    public static void centered(GuiGraphics g, String s, int cx, int y, int color) {
        text(g, s, cx - width(s) / 2, y, color);
    }

    /** Подпись с тёмной плашкой, центр по x. */
    public static void label(GuiGraphics g, String s, int cx, int y, int color) {
        int w = width(s);
        rr(g, cx - w / 2 - 3, y - 2, w + 6, 12, 3, 0xB0101319);
        text(g, s, cx - w / 2, y, color);
    }

    private Ui() {
    }
}
