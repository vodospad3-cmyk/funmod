package com.funmod.features;

import com.funmod.module.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * Основной инвентарь (3 ряда) на экране. Фон берётся из текстуры инвентаря
 * (textures/gui/container/inventory.png), поэтому если в ресурспаке она заменена -
 * здесь будет та же обложка.
 */
public final class InventoryHud {
    public static int bx, by, bw, bh; // границы на экране (для перетаскивания и колёсика)

    private static final ResourceLocation TEX =
            ResourceLocation.withDefaultNamespace("textures/gui/container/inventory.png");

    // Размеры кусков текстуры (в пикселях текстуры 256x256)
    private static final int W = 176;
    private static final int TOP_H = 6;    // верхняя рамка: v = 0
    private static final int MID_V = 79;   // середина с тремя рядами слотов: v = 79
    private static final int MID_H = 59;
    private static final int BOT_V = 159;  // нижняя рамка: v = 159
    private static final int BOT_H = 7;
    public static final int H = TOP_H + MID_H + BOT_H;

    // Положение первого слота (предмета) внутри нашей картинки
    private static final int SLOT_X = 8;
    private static final int SLOT_Y = TOP_H + (84 - MID_V);

    private static void part(GuiGraphics g, int y, int v, int h) {
        g.blit(RenderPipelines.GUI_TEXTURED, TEX, 0, y, 0f, (float) v, W, h, 256, 256);
    }

    public static void draw(GuiGraphics g, boolean preview) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        float s = Config.invScale;
        int x = Config.invX, y = Config.invY;
        bx = x;
        by = y;
        bw = Math.round(W * s);
        bh = Math.round(H * s);

        g.pose().pushMatrix();
        g.pose().translate((float) x, (float) y);
        g.pose().scale(s, s);

        part(g, 0, 0, TOP_H);
        part(g, TOP_H, MID_V, MID_H);
        part(g, TOP_H + MID_H, BOT_V, BOT_H);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                ItemStack st = mc.player.getInventory().getItem(9 + row * 9 + col);
                if (st.isEmpty()) continue;
                int ix = SLOT_X + col * 18;
                int iy = SLOT_Y + row * 18;
                g.renderItem(st, ix, iy);
                g.renderItemDecorations(mc.font, st, ix, iy);
            }
        }
        g.pose().popMatrix();

        if (preview) {
            int c = 0x90FFFFFF;
            g.fill(x - 1, y - 1, x + bw + 1, y, c);
            g.fill(x - 1, y + bh, x + bw + 1, y + bh + 1, c);
            g.fill(x - 1, y, x, y + bh, c);
            g.fill(x + bw, y, x + bw + 1, y + bh, c);
        }
    }

    private InventoryHud() {
    }
}
