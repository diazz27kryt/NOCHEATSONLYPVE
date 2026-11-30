package com.example.combatassist;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public static Config C = new Config();

    public boolean autoAttack = true;
    public boolean critMode = false;
    public boolean autoAxe = true;
    public boolean shieldBreak = true;
    public boolean autoSpear = true;
    public boolean maceSmash = true;
    public boolean autoTool = true;
    public boolean playersOnly = false;

    public int activeCount() {
        int n = 0;
        if (autoAttack) n++;
        if (critMode) n++;
        if (autoAxe) n++;
        if (shieldBreak) n++;
        if (autoSpear) n++;
        if (maceSmash) n++;
        if (autoTool) n++;
        return n;
    }

    private static final Path FILE = FabricLoader.getInstance()
            .getConfigDir().resolve("combatassist.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                Config c = GSON.fromJson(Files.readString(FILE), Config.class);
                if (c != null) C = c;
            }
        } catch (Exception ignored) {}
    }

    public static void save() {
        try { Files.writeString(FILE, GSON.toJson(C)); } catch (Exception ignored) {}
    }
}
