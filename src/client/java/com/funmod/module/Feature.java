package com.funmod.module;

import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/** Одна функция мода (то, что включается/выключается в меню). */
public class Feature {

    public enum Category {
        VISUAL("Visual"), BLOCKS("Blocks"), PLAYERS("Players");

        public final String title;

        Category(String title) {
            this.title = title;
        }
    }

    public abstract static class Setting {
        public final String name;

        protected Setting(String name) {
            this.name = name;
        }

        public abstract void write(JsonObject o);

        public abstract void read(JsonObject o);
    }

    public static class Toggle extends Setting {
        public boolean value;

        public Toggle(String name, boolean def) {
            super(name);
            this.value = def;
        }

        public boolean get() {
            return value;
        }

        @Override
        public void write(JsonObject o) {
            o.addProperty(name, value);
        }

        @Override
        public void read(JsonObject o) {
            if (!o.has(name)) return;
            try {
                value = o.get(name).getAsBoolean();
            } catch (Exception ignored) {
            }
        }
    }

    public static class Mode extends Setting {
        public final String[] options;
        public int index;

        public Mode(String name, String... options) {
            super(name);
            this.options = options;
        }

        public Mode def(int i) {
            this.index = i;
            return this;
        }

        public int get() {
            return index;
        }

        public String label() {
            return options[index];
        }

        public void next() {
            index = (index + 1) % options.length;
        }

        public void prev() {
            index = (index + options.length - 1) % options.length;
        }

        @Override
        public void write(JsonObject o) {
            o.addProperty(name, index);
        }

        @Override
        public void read(JsonObject o) {
            if (!o.has(name)) return;
            try {
                int i = o.get(name).getAsInt();
                if (i >= 0 && i < options.length) index = i;
            } catch (Exception ignored) {
            }
        }
    }

    public static class Slider extends Setting {
        public final double min, max, step;
        public final String suffix;
        public double value;

        public Slider(String name, double min, double max, double step, double def, String suffix) {
            super(name);
            this.min = min;
            this.max = max;
            this.step = step;
            this.suffix = suffix;
            this.value = def;
        }

        public double get() {
            return value;
        }

        public float getF() {
            return (float) value;
        }

        public void set(double v) {
            v = Math.round((v - min) / step) * step + min;
            value = Math.max(min, Math.min(max, v));
        }

        public String text() {
            String num = step >= 1 ? String.valueOf((int) Math.round(value))
                    : String.format(Locale.ROOT, "%.2f", value);
            return num + suffix;
        }

        @Override
        public void write(JsonObject o) {
            o.addProperty(name, value);
        }

        @Override
        public void read(JsonObject o) {
            if (!o.has(name)) return;
            try {
                set(o.get(name).getAsDouble());
            } catch (Exception ignored) {
            }
        }
    }

    public final String id;
    public final String name;
    public final String description;
    public final Category category;
    public final List<Setting> settings = new ArrayList<>();

    public int key = -1;
    public boolean expanded;
    public boolean persistEnabled = true;

    private boolean enabled;
    private Consumer<Boolean> listener;

    public Feature(String id, String name, String description, Category category) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
    }

    public <T extends Setting> T add(T s) {
        settings.add(s);
        return s;
    }

    public void setListener(Consumer<Boolean> l) {
        this.listener = l;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean v) {
        if (enabled == v) return;
        enabled = v;
        if (listener != null) listener.accept(v);
    }

    public void setEnabledQuiet(boolean v) {
        enabled = v;
    }

    public void toggle() {
        setEnabled(!enabled);
    }
}
