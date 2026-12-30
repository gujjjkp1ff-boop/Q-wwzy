package pvpvisual;

import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;
import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Skins {
    public record Entry(String id, String name, List<String> textures) {}

    public static final List<Entry> ITEMS = new ArrayList<>();
    private static final Map<String, BufferedImage> CACHE = new HashMap<>();

    private static void add(String id, String name, String... textures) {
        ITEMS.add(new Entry(id, name, List.of(textures)));
    }

    private static void tool(String id, String name) {
        add(id, name, "item/" + id);
    }

    private static void armor(String mat, String name) {
        add(mat + "_armor", name,
            "item/" + mat + "_chestplate", "item/" + mat + "_helmet",
            "item/" + mat + "_leggings", "item/" + mat + "_boots",
            "entity/equipment/humanoid/" + mat, "entity/equipment/humanoid_leggings/" + mat);
    }

    static {
        tool("diamond_sword", "Алмазный меч");
        tool("netherite_sword", "Незеритовый меч");
        tool("diamond_axe", "Алмазный топор");
        tool("netherite_axe", "Незеритовый топор");
        add("crossbow", "Арбалет", "item/crossbow_standby", "item/crossbow_pulling_0", "item/crossbow_pulling_1",
            "item/crossbow_pulling_2", "item/crossbow_arrow", "item/crossbow_firework");
        add("bow", "Лук", "item/bow", "item/bow_pulling_0", "item/bow_pulling_1", "item/bow_pulling_2");
        add("trident", "Трезубец", "item/trident", "entity/trident");
        add("shield", "Щит", "entity/shield_base_nopattern", "entity/shield_base");
        tool("mace", "Булава");
        armor("diamond", "Алмазная броня");
        armor("netherite", "Незеритовая броня");
        add("elytra", "Элитры", "item/elytra", "entity/equipment/wings/elytra");
        add("enchanted_golden_apple", "Зачарованное яблоко", "item/enchanted_golden_apple");
        tool("golden_apple", "Золотое яблоко");
        tool("totem_of_undying", "Тотем");
        tool("ender_pearl", "Эндер-жемчуг");
        add("end_crystal", "Кристалл Края", "item/end_crystal", "entity/end_crystal/end_crystal");
        tool("arrow", "Стрела");
        tool("experience_bottle", "Пузырёк опыта");
        tool("golden_carrot", "Золотая морковь");
        tool("diamond_pickaxe", "Алмазная кирка");
        tool("netherite_pickaxe", "Незеритовая кирка");
        tool("fishing_rod", "Удочка");
    }

    /** Оригинальная текстура из самой игры (не из наших паков) */
    static BufferedImage original(String path) {
        return CACHE.computeIfAbsent(path, p -> {
            // у зачарованного яблока своей текстуры нет, берём обычное
            String src = p.equals("item/enchanted_golden_apple") ? "item/golden_apple" : p;
            try {
                var in = MinecraftClient.getInstance().getDefaultResourcePack()
                        .open(ResourceType.CLIENT_RESOURCES, Identifier.ofVanilla("textures/" + src + ".png"));
                if (in == null) return null;
                try (InputStream s = in.get()) { return ImageIO.read(s); }
            } catch (IOException e) {
                return null;
            }
        });
    }

    public static List<Path> custom(Entry e) {
        Path d = Config.dir().resolve("skins").resolve(e.id());
        try {
            Files.createDirectories(d);
            try (var s = Files.list(d)) {
                return s.filter(p -> Files.isDirectory(p) || p.toString().endsWith(".png")).sorted().toList();
            }
        } catch (IOException ex) {
            return List.of();
        }
    }

    /** 20 палитр × 5 стилей = 100 скинов */
    static BufferedImage recolor(BufferedImage src, int skin) {
        int n = skin - 1, palette = n % 20, style = n / 20;
        int w = src.getWidth(), h = src.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            int argb = src.getRGB(x, y), a = argb >>> 24;
            if (a == 0) continue;
            float[] hsb = Color.RGBtoHSB(argb >> 16 & 255, argb >> 8 & 255, argb & 255, null);
            float hue = palette / 16f, sat = 0.8f, val = hsb[2];
            if (palette == 16) { sat = 0; val = 0.45f + val * 0.55f; }        // белый
            if (palette == 17) { sat = 0; val = val * 0.35f; }                // чёрный
            if (palette == 18) { hue = 0.12f; sat = 0.95f; val = Math.min(1, val * 1.2f); } // золото
            if (palette == 19) { hue = (x + y) / (float) (w + h); }           // радуга
            if (style == 1) hue += 0.2f * y / h;                              // градиент
            if (style == 2) val = val > 0.55f ? 1 : val * 0.4f;               // неон
            if (style == 3 && (x + y) % 6 < 3) { hue += 0.5f; sat = 0.8f; }   // полосы
            if (style == 4 && (x * 7 + y * 13) % 11 == 0) { sat = 0.1f; val = 1; } // искры
            int rgb = Color.HSBtoRGB(hue, sat, val);
            out.setRGB(x, y, a << 24 | rgb & 0xFFFFFF);
        }
        return out;
    }

    /** Картинка для скина: 0 оригинал, 1..100 готовые, 101+ свои */
    public static BufferedImage image(Entry e, String tex, int skin) {
        BufferedImage base = original(tex);
        if (skin <= 0) return base;
        if (skin <= 100) return base == null ? null : recolor(base, skin);
        List<Path> own = custom(e);
        if (skin - 101 >= own.size()) return null;
        Path p = own.get(skin - 101);
        if (Files.isDirectory(p)) p = p.resolve(tex + ".png");
        else if (!tex.equals(e.textures().get(0))) return null;
        try {
            return Files.exists(p) ? ImageIO.read(p.toFile()) : null;
        } catch (IOException ex) {
            return null;
        }
    }

    /** Пересобирает наш ресурспак и перезагружает ресурсы */
    public static void apply() {
        MinecraftClient mc = MinecraftClient.getInstance();
        Path pack = mc.runDirectory.toPath().resolve("resourcepacks/PvPVisual");
        Path mcRoot = pack.resolve("assets/minecraft");
        try {
            Files.createDirectories(mcRoot);
            Files.writeString(pack.resolve("pack.mcmeta"),
                    "{\"pack\":{\"pack_format\":46,\"description\":\"PvP Visual\"}}");
            for (Entry e : ITEMS) {
                int skin = Config.get.skins.getOrDefault(e.id(), 0);
                for (String tex : e.textures()) {
                    Path file = mcRoot.resolve("textures/" + tex + ".png");
                    Files.deleteIfExists(file);
                    BufferedImage img = skin == 0 ? null : image(e, tex, skin);
                    if (img == null) continue;
                    Files.createDirectories(file.getParent());
                    ImageIO.write(img, "png", file.toFile());
                }
            }
            // отдельная модель, чтобы зачарованное яблоко отличалось от обычного
            Path model = mcRoot.resolve("models/item/enchanted_golden_apple.json");
            Files.deleteIfExists(model);
            if (Config.get.skins.getOrDefault("enchanted_golden_apple", 0) != 0) {
                Files.createDirectories(model.getParent());
                Files.writeString(model, "{\"parent\":\"minecraft:item/generated\","
                        + "\"textures\":{\"layer0\":\"minecraft:item/enchanted_golden_apple\"}}");
            }
            mc.getResourcePackManager().scanProfiles();
            mc.getResourcePackManager().enable("file/PvPVisual");
            if (!mc.options.resourcePacks.contains("file/PvPVisual")) mc.options.resourcePacks.add("file/PvPVisual");
            mc.options.write();
            mc.reloadResources();
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
