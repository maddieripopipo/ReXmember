package dev.rexmember;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public final class Config {
    public static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("rexmember");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public boolean persist = true;           // false = session-only memory
    public int highlightSeconds = 10;
    public int fadeSeconds = 3;
    public int maxHighlights = 3;
    public String color = "55FFFF";          // RRGGBB
    public boolean pauseTimerInScreens = true;

    public static Config load() {
        Path file = DIR.resolve("config.json");
        try {
            if (Files.exists(file)) {
                Config c = GSON.fromJson(Files.readString(file), Config.class);
                if (c != null) return c;
            } else {
                Files.createDirectories(DIR);
                Files.writeString(file, GSON.toJson(new Config()));
            }
        } catch (Exception e) {
            ReXmemberClient.LOG.warn("Bad config, using defaults", e);
        }
        return new Config();
    }

    public int rgb() {
        try {
            return Integer.parseInt(color.replace("#", ""), 16);
        } catch (Exception e) {
            return 0x55FFFF;
        }
    }
}
