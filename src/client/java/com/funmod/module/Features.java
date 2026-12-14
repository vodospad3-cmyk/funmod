package com.funmod.module;

import com.funmod.module.Feature.Category;
import com.funmod.module.Feature.Mode;
import com.funmod.module.Feature.Slider;
import com.funmod.module.Feature.Toggle;

import java.util.ArrayList;
import java.util.List;

/** Список всех функций и их настроек. Хочешь добавить новую функцию - начни отсюда. */
public final class Features {
    public static final List<Feature> ALL = new ArrayList<>();

    private static Feature reg(Feature f) {
        ALL.add(f);
        return f;
    }

    public static List<Feature> of(Category c) {
        List<Feature> out = new ArrayList<>();
        for (Feature f : ALL) if (f.category == c) out.add(f);
        return out;
    }

    // ===================== VISUAL =====================
    public static final Feature FOG = reg(new Feature("fog", "Туман",
            "Туман на заданной дальности", Category.VISUAL));
    public static final Mode FOG_MODE = FOG.add(new Mode("Режим", "Готовый", "Свой"));
    public static final Slider FOG_START = FOG.add(new Slider("Начало", 0, 250, 1, 10, " м"));
    public static final Slider FOG_END = FOG.add(new Slider("Конец", 16, 300, 1, 85, " м"));
    public static final Mode FOG_COLOR = FOG.add(new Mode("Цвет", "Авто", "Светло-серый", "Белый").def(1));

    public static final Feature GLINT = reg(new Feature("glint", "Блеск предметов",
            "Переливание (как у зачарованных) на любых предметах", Category.VISUAL));

    // ===================== BLOCKS =====================
    public static final Feature ITEM_ESP = reg(new Feature("itemesp", "Подсветка предметов",
            "Рамка и название у предметов на земле", Category.BLOCKS));
    public static final Slider ITEM_RANGE = ITEM_ESP.add(new Slider("Дальность", 8, 128, 1, 48, " м"));
    public static final Toggle ITEM_LABELS = ITEM_ESP.add(new Toggle("Подписи", true));
    public static final Toggle ITEM_WALLS = ITEM_ESP.add(new Toggle("Сквозь стены", true));

    public static final Feature OUTLINE = reg(new Feature("outline", "Обводка блока",
            "Мягкая белая обводка блока под прицелом", Category.BLOCKS));
    public static final Slider OUTLINE_ALPHA = OUTLINE.add(new Slider("Яркость", 10, 100, 1, 55, " %"));
    public static final Toggle OUTLINE_FILL = OUTLINE.add(new Toggle("Заливка", true));

    public static final Feature STORAGE = reg(new Feature("storage", "Сундуки (ESP)",
            "Подсветка сундуков, шалкеров и спавнеров сквозь блоки", Category.BLOCKS));
    public static final Slider STORAGE_RANGE = STORAGE.add(new Slider("Дальность", 32, 512, 8, 256, " м"));
    public static final Slider STORAGE_FILL = STORAGE.add(new Slider("Заливка", 5, 80, 1, 30, " %"));
    public static final Toggle ST_CHEST = STORAGE.add(new Toggle("Сундуки", true));
    public static final Toggle ST_BARREL = STORAGE.add(new Toggle("Бочки", true));
    public static final Toggle ST_SHULKER = STORAGE.add(new Toggle("Шалкеры", true));
    public static final Toggle ST_SPAWNER = STORAGE.add(new Toggle("Спавнеры", true));
    public static final Toggle ST_ENDER = STORAGE.add(new Toggle("Эндер-сундуки", false));

    public static final Feature BASE = reg(new Feature("base", "Метка базы",
            "Метка на ближайшем сундуке с расстоянием в метрах", Category.BLOCKS));
    public static final Mode BASE_TARGET = BASE.add(new Mode("Цель", "Сундуки", "Любой контейнер"));
    public static final Slider BASE_RANGE = BASE.add(new Slider("Дальность", 32, 1024, 16, 512, " м"));
    public static final Toggle BASE_BEAM = BASE.add(new Toggle("Луч вверх", true));

    // ===================== PLAYERS =====================
    public static final Feature HANDS = reg(new Feature("hands", "Положение рук",
            "Смещение, наклон и размер рук/предмета", Category.PLAYERS));
    public static final Mode HANDS_MODE = HANDS.add(new Mode("Правая рука", "Обычный", "Сбоку", "Низко",
            "Близко", "Далеко", "Лёжа", "Диагональ"));
    public static final Slider HR_X = HANDS.add(new Slider("Правая X", -1, 1, 0.02, 0, ""));
    public static final Slider HR_Y = HANDS.add(new Slider("Правая Y", -1, 1, 0.02, 0, ""));
    public static final Slider HR_Z = HANDS.add(new Slider("Правая Z", -1, 1, 0.02, 0, ""));
    public static final Slider HL_X = HANDS.add(new Slider("Левая X", -1, 1, 0.02, 0, ""));
    public static final Slider HL_Y = HANDS.add(new Slider("Левая Y", -1, 1, 0.02, 0, ""));
    public static final Slider HL_Z = HANDS.add(new Slider("Левая Z", -1, 1, 0.02, 0, ""));
    public static final Slider HANDS_SIZE = HANDS.add(new Slider("Размер", 0.5, 1.5, 0.05, 1.0, ""));

    public static final Feature POTIONS = reg(new Feature("potions", "Эффекты зелий",
            "Список эффектов и времени. Таскай мышью в меню", Category.PLAYERS));
    public static final Toggle POTION_LEVEL = POTIONS.add(new Toggle("Показывать уровень", true));

    public static final Feature INVENTORY = reg(new Feature("inventory", "Инвентарь",
            "Твой инвентарь на экране с текстурой из ресурспака. Таскай мышью, колёсико - размер", Category.PLAYERS));

    public static final Feature FREECAM = reg(new Feature("freecam", "Фрикам",
            "Камера летает отдельно от тебя (WASD, Пробел, Shift, Ctrl - быстрее)", Category.PLAYERS));
    public static final Slider FREECAM_SPEED = FREECAM.add(new Slider("Скорость", 2, 60, 1, 14, " б/с"));

    static {
        FREECAM.persistEnabled = false;
    }

    private Features() {
    }
}
