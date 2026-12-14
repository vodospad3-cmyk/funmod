package com.funmod.gui;

import com.funmod.FunModClient;
import com.funmod.features.InventoryHud;
import com.funmod.features.PotionHud;
import com.funmod.module.Config;
import com.funmod.module.Feature;
import com.funmod.module.Feature.Category;
import com.funmod.module.Features;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * Меню (открывается правым Shift). Панели таскаются за заголовок.
 * ЛКМ по функции - включить/выключить, ПКМ - открыть настройки.
 */
public class ClickGui extends Screen {
    private static final int PW = 146, HEAD = 22, ROW = 18, SROW = 27;

    private interface Action {
        void run(double mx, double my, int button);
    }

    private record Hit(int x, int y, int w, int h, Action action) {
        boolean in(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    private final List<Hit> hits = new ArrayList<>();
    private Category dragPanel;
    private int dragDX, dragDY;
    private Feature.Slider slider;
    private int sliderX, sliderW;
    private Feature bindTarget;
    private int dragHud; // 0 нет, 1 эффекты, 2 инвентарь
    private int hudDX, hudDY;
    private String tip;

    public ClickGui() {
        super(Component.literal("FunMod"));
    }

    @Override
    protected void init() {
        Category[] cats = Category.values();
        int total = cats.length * PW + (cats.length - 1) * 12;
        int x0 = (width - total) / 2;
        for (int i = 0; i < cats.length; i++) {
            if (!Config.panels.containsKey(cats[i].name())) {
                Config.panels.put(cats[i].name(), new int[]{x0 + i * (PW + 12), 36});
            }
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // ------------------------------------------------------------ отрисовка

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        hits.clear();
        tip = null;
        g.fill(0, 0, width, height, 0x50000000);

        for (Category c : Category.values()) panel(g, c, mx, my);

        // перетаскиваемые панели HUD
        if (Features.POTIONS.isEnabled()) {
            PotionHud.draw(g, true);
            hits.add(new Hit(PotionHud.bx, PotionHud.by, PotionHud.bw, PotionHud.bh, (ax, ay, b) -> {
                if (b != 0) return;
                dragHud = 1;
                hudDX = (int) ax - Config.hudX;
                hudDY = (int) ay - Config.hudY;
            }));
        }
        if (Features.INVENTORY.isEnabled()) {
            InventoryHud.draw(g, true);
            hits.add(new Hit(InventoryHud.bx, InventoryHud.by, InventoryHud.bw, InventoryHud.bh, (ax, ay, b) -> {
                if (b != 0) return;
                dragHud = 2;
                hudDX = (int) ax - Config.invX;
                hudDY = (int) ay - Config.invY;
            }));
        }

        if (bindTarget != null) {
            Ui.label(g, "Нажми клавишу для «" + bindTarget.name + "» (Esc - убрать)", width / 2, height - 40, 0xFFFFFFFF);
        } else if (tip != null) {
            Ui.label(g, tip, width / 2, height - 30, 0xFFFFFFFF);
        }
        Ui.centered(g, "Правый Shift - закрыть  |  ЛКМ - вкл/выкл  |  ПКМ - настройки  |  колёсико над инвентарём - размер", width / 2, 10, Ui.DIM);
    }

    private void panel(GuiGraphics g, Category c, int mx, int my) {
        int[] pos = Config.panels.get(c.name());
        int x = pos[0], y = pos[1];
        List<Feature> list = Features.of(c);

        int h = HEAD + 3;
        for (Feature f : list) {
            h += ROW;
            if (f.expanded) h += settingsHeight(f);
        }
        h += 3;

        Ui.rr(g, x, y, PW, h, 6, Ui.PANEL);
        Ui.rr(g, x, y, PW, HEAD, 6, Ui.HEADER);
        g.fill(x, y + HEAD - 6, x + PW, y + HEAD, Ui.HEADER);
        Ui.centered(g, c.title, x + PW / 2, y + 7, Ui.ACCENT);

        final Category fc = c;
        hits.add(new Hit(x, y, PW, HEAD, (ax, ay, b) -> {
            if (b != 0) return;
            dragPanel = fc;
            dragDX = (int) ax - Config.panels.get(fc.name())[0];
            dragDY = (int) ay - Config.panels.get(fc.name())[1];
        }));

        int cy = y + HEAD + 3;
        for (Feature f : list) {
            boolean hover = mx >= x + 3 && mx < x + PW - 3 && my >= cy && my < cy + ROW;
            if (f.isEnabled()) Ui.rr(g, x + 3, cy, PW - 6, ROW - 1, 4, Ui.ENABLED_BG);
            else if (hover) Ui.rr(g, x + 3, cy, PW - 6, ROW - 1, 4, Ui.HOVER);
            Ui.text(g, f.name, x + 10, cy + 5, f.isEnabled() ? Ui.WHITE : Ui.DIM);
            Ui.text(g, f.expanded ? "-" : "+", x + PW - 15, cy + 5, Ui.DIM);
            if (hover) tip = f.description;

            final Feature ff = f;
            hits.add(new Hit(x + 3, cy, PW - 6, ROW, (ax, ay, b) -> {
                if (b == 0) ff.toggle();
                else if (b == 1) ff.expanded = !ff.expanded;
            }));
            cy += ROW;
            if (f.expanded) cy = settings(g, f, x, cy, mx, my);
        }
    }

    private int settingsHeight(Feature f) {
        int h = ROW; // строка бинда
        for (Feature.Setting s : f.settings) h += (s instanceof Feature.Slider) ? SROW : ROW - 2;
        return h + 2;
    }

    private int settings(GuiGraphics g, Feature f, int x, int cy, int mx, int my) {
        int ix = x + 8, iw = PW - 16;
        for (Feature.Setting s : f.settings) {
            if (s instanceof Feature.Toggle t) {
                Ui.text(g, t.name, ix + 4, cy + 4, Ui.DIM);
                int sx = x + PW - 8 - 18, sy = cy + 3;
                Ui.rr(g, sx, sy, 18, 9, 4, t.value ? Ui.ACCENT : 0xFF2C303B);
                int kx = t.value ? sx + 10 : sx + 1;
                Ui.rr(g, kx, sy + 1, 7, 7, 3, 0xFFFFFFFF);
                hits.add(new Hit(ix, cy, iw, ROW - 2, (ax, ay, b) -> t.value = !t.value));
                cy += ROW - 2;
            } else if (s instanceof Feature.Mode m) {
                Ui.text(g, m.name, ix + 4, cy + 4, Ui.DIM);
                String v = m.label();
                Ui.text(g, v, x + PW - 10 - Ui.width(v), cy + 4, Ui.ACCENT);
                hits.add(new Hit(ix, cy, iw, ROW - 2, (ax, ay, b) -> {
                    if (b == 1) m.prev();
                    else m.next();
                }));
                cy += ROW - 2;
            } else if (s instanceof Feature.Slider sl) {
                Ui.text(g, sl.name, ix + 4, cy + 3, Ui.DIM);
                String v = sl.text();
                Ui.text(g, v, x + PW - 10 - Ui.width(v), cy + 3, Ui.WHITE);
                int bx = ix + 4, bw = iw - 8, by = cy + SROW - 10;
                Ui.rr(g, bx, by, bw, 4, 2, 0xFF2C303B);
                double t = (sl.value - sl.min) / (sl.max - sl.min);
                Ui.rr(g, bx, by, Math.max(4, (int) (bw * t)), 4, 2, Ui.ACCENT);
                int kx = bx + (int) (bw * t) - 3;
                Ui.rr(g, Math.max(bx, kx), by - 2, 6, 8, 3, 0xFFFFFFFF);
                final int fbx = bx, fbw = bw;
                hits.add(new Hit(ix, cy, iw, SROW, (ax, ay, b) -> {
                    slider = sl;
                    sliderX = fbx;
                    sliderW = fbw;
                    setSlider(ax);
                }));
                cy += SROW;
            }
        }
        // строка бинда
        Ui.text(g, "Клавиша", ix + 4, cy + 4, Ui.DIM);
        String k = bindTarget == f ? "..." : keyName(f.key);
        Ui.text(g, k, x + PW - 10 - Ui.width(k), cy + 4, bindTarget == f ? 0xFFFFD27A : Ui.ACCENT);
        hits.add(new Hit(ix, cy, iw, ROW, (ax, ay, b) -> {
            if (b == 0) bindTarget = f;
            else f.key = -1;
        }));
        return cy + ROW + 2;
    }

    private static String keyName(int key) {
        if (key <= 0) return "нет";
        try {
            return InputConstants.getKey(key, 0).getDisplayName().getString();
        } catch (Exception e) {
            return "#" + key;
        }
    }

    private void setSlider(double mx) {
        if (slider == null) return;
        double t = Math.max(0, Math.min(1, (mx - sliderX) / sliderW));
        slider.set(slider.min + t * (slider.max - slider.min));
    }

    // ------------------------------------------------------------ ввод

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (h.in(mx, my)) {
                h.action().run(mx, my, button);
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (slider != null) {
            setSlider(mx);
            return true;
        }
        if (dragPanel != null) {
            int[] p = Config.panels.get(dragPanel.name());
            p[0] = Math.max(0, Math.min(width - PW, (int) mx - dragDX));
            p[1] = Math.max(0, Math.min(height - HEAD, (int) my - dragDY));
            return true;
        }
        if (dragHud == 1) {
            Config.hudX = Math.max(0, Math.min(width - 20, (int) mx - hudDX));
            Config.hudY = Math.max(0, Math.min(height - 20, (int) my - hudDY));
            return true;
        }
        if (dragHud == 2) {
            Config.invX = Math.max(0, Math.min(width - 20, (int) mx - hudDX));
            Config.invY = Math.max(0, Math.min(height - 20, (int) my - hudDY));
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
        if (Features.INVENTORY.isEnabled()
                && mx >= InventoryHud.bx && mx < InventoryHud.bx + InventoryHud.bw
                && my >= InventoryHud.by && my < InventoryHud.by + InventoryHud.bh) {
            Config.invScale = Math.max(0.5f, Math.min(2.5f, Config.invScale + (float) scrollY * 0.05f));
            Config.save();
            return true;
        }
        return super.mouseScrolled(mx, my, scrollX, scrollY);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        boolean was = slider != null || dragPanel != null || dragHud != 0;
        slider = null;
        dragPanel = null;
        dragHud = 0;
        if (was) Config.save();
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (bindTarget != null) {
            boolean clear = keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_BACKSPACE
                    || keyCode == GLFW.GLFW_KEY_DELETE;
            bindTarget.key = clear ? -1 : keyCode;
            bindTarget = null;
            Config.save();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void onClose() {
        Config.save();
        FunModClient.latchGuiKey();
        super.onClose();
    }
}
