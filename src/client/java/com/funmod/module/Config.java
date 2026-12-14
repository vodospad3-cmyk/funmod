package com.funmod.module;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** Сохранение настроек в config/funmod.json */
public final class Config {
    public static final Map<String, int[]> panels = new HashMap<>();
    public static int hudX = 8;
    public static int hudY = 70;
    public static int invX = 8;
    public static int invY = 140;
    public static float invScale = 1.0f;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("funmod.json");
    }

    public static void load() {
        try {
            Path p = file();
            if (!Files.exists(p)) return;
            JsonObject root = JsonParser.parseString(Files.readString(p, StandardCharsets.UTF_8)).getAsJsonObject();

            JsonObject mods = root.has("modules") ? root.getAsJsonObject("modules") : new JsonObject();
            for (Feature f : Features.ALL) {
                if (!mods.has(f.id)) continue;
                JsonObject mo = mods.getAsJsonObject(f.id);
                if (mo.has("enabled") && f.persistEnabled) f.setEnabledQuiet(mo.get("enabled").getAsBoolean());
                if (mo.has("key")) f.key = mo.get("key").getAsInt();
                if (mo.has("settings")) {
                    JsonObject so = mo.getAsJsonObject("settings");
                    for (Feature.Setting s : f.settings) s.read(so);
                }
            }

            if (root.has("gui")) {
                JsonObject gui = root.getAsJsonObject("gui");
                for (String k : gui.keySet()) {
                    JsonArray a = gui.getAsJsonArray(k);
                    panels.put(k, new int[]{a.get(0).getAsInt(), a.get(1).getAsInt()});
                }
            }
            if (root.has("hud")) {
                JsonArray a = root.getAsJsonArray("hud");
                hudX = a.get(0).getAsInt();
                hudY = a.get(1).getAsInt();
            }
            if (root.has("inv")) {
                JsonArray a = root.getAsJsonArray("inv");
                invX = a.get(0).getAsInt();
                invY = a.get(1).getAsInt();
                if (a.size() > 2) invScale = a.get(2).getAsFloat();
            }
        } catch (Exception e) {
            System.err.println("[FunMod] Не удалось прочитать конфиг: " + e);
        }
    }

    public static void save() {
        try {
            JsonObject root = new JsonObject();
            JsonObject mods = new JsonObject();
            for (Feature f : Features.ALL) {
                JsonObject mo = new JsonObject();
                mo.addProperty("enabled", f.isEnabled());
                mo.addProperty("key", f.key);
                JsonObject so = new JsonObject();
                for (Feature.Setting s : f.settings) s.write(so);
                mo.add("settings", so);
                mods.add(f.id, mo);
            }
            root.add("modules", mods);

            JsonObject gui = new JsonObject();
            for (Map.Entry<String, int[]> e : panels.entrySet()) {
                JsonArray a = new JsonArray();
                a.add(e.getValue()[0]);
                a.add(e.getValue()[1]);
                gui.add(e.getKey(), a);
            }
            root.add("gui", gui);

            JsonArray hud = new JsonArray();
            hud.add(hudX);
            hud.add(hudY);
            root.add("hud", hud);

            JsonArray inv = new JsonArray();
            inv.add(invX);
            inv.add(invY);
            inv.add(invScale);
            root.add("inv", inv);

            Files.writeString(file(), GSON.toJson(root), StandardCharsets.UTF_8);
        } catch (Exception e) {
            System.err.println("[FunMod] Не удалось сохранить конфиг: " + e);
        }
    }

    private Config() {
    }
}
