package pvpvisual;

import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;
import java.util.*;

public class Config {
    public static Config get = new Config();

    public Map<String, Integer> skins = new HashMap<>();
    public String sky = "", fog = "", foliage = "";
    public String accent = "#B45CFF", background = "#14121C";
    public int alpha = 230;
    public float handX = 0, handY = 0, handZ = 0, handScale = 1;
    public boolean targetHud = true, info = true;
    public int hudX = 20, hudY = 40;

    public static Path dir() {
        return FabricLoader.getInstance().getConfigDir().resolve("pvpvisual");
    }

    /** "#RRGGBB" -> int, или -1 если пусто/ошибка */
    public static int color(String s) {
        if (s == null || !s.matches("#?[0-9a-fA-F]{6}")) return -1;
        return Integer.parseInt(s.replace("#", ""), 16);
    }

    public static void load() {
        try {
            Path f = dir().resolve("config.json");
            if (Files.exists(f)) get = new GsonBuilder().create().fromJson(Files.readString(f), Config.class);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(dir());
            Files.writeString(dir().resolve("config.json"), new GsonBuilder().setPrettyPrinting().create().toJson(get));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
