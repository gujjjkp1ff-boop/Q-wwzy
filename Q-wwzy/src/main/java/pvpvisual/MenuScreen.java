package pvpvisual;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import org.lwjgl.glfw.GLFW;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.function.Consumer;

public class MenuScreen extends Screen {
    private static final String[] TABS = {"Скины", "Мир", "Руки", "HUD", "Меню"};
    private static int tab = 0, item = 0, page = 0;
    private final Map<Integer, BufferedImage> previews = new HashMap<>();
    private final List<String[]> labels = new ArrayList<>();
    private int left, top;

    public MenuScreen() { super(Text.literal("PvP Visual")); }

    private void button(String text, int x, int y, int w, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(text), b -> action.run())
                .dimensions(left + x, top + y, w, 18).build());
    }

    private void label(String text, int x, int y) {
        labels.add(new String[]{text, String.valueOf(left + x), String.valueOf(top + y)});
    }

    private void field(String name, int y, String value, Consumer<String> setter) {
        label(name, 20, y + 5);
        TextFieldWidget f = new TextFieldWidget(textRenderer, left + 170, top + y, 90, 18, Text.literal(name));
        f.setMaxLength(7);
        f.setText(value);
        f.setChangedListener(setter);
        addDrawableChild(f);
    }

    private void stepper(String name, int y, float value, float step, Consumer<Float> setter) {
        label(name + ": " + String.format("%.1f", value), 20, y + 5);
        button("-", 170, y, 30, () -> { setter.accept(value - step); clearAndInit(); });
        button("+", 204, y, 30, () -> { setter.accept(value + step); clearAndInit(); });
    }

    @Override
    protected void init() {
        left = width / 2 - 200;
        top = height / 2 - 115;
        labels.clear();
        previews.clear();
        Config c = Config.get;
        for (int i = 0; i < TABS.length; i++) {
            int t = i;
            button(TABS[i], 10 + i * 77, 22, 73, () -> { tab = t; clearAndInit(); });
        }
        if (tab == 0) skinsTab(c);
        if (tab == 1) {
            field("Цвет неба (#RRGGBB)", 55, c.sky, s -> c.sky = s);
            field("Цвет тумана/горизонта", 80, c.fog, s -> c.fog = s);
            field("Трава, листва, вода", 105, c.foliage, s -> c.foliage = s);
            label("Пустое поле = обычный цвет", 20, 135);
            button("Обновить мир", 20, 150, 120, () -> { Config.save(); client.worldRenderer.reload(); });
        }
        if (tab == 2) {
            stepper("Влево/вправо", 55, c.handX, 0.1f, v -> c.handX = v);
            stepper("Вверх/вниз", 80, c.handY, 0.1f, v -> c.handY = v);
            stepper("Ближе/дальше", 105, c.handZ, 0.1f, v -> c.handZ = v);
            stepper("Размер", 130, c.handScale, 0.1f, v -> c.handScale = Math.max(0.2f, v));
        }
        if (tab == 3) {
            button("HUD цели: " + (c.targetHud ? "вкл" : "выкл"), 20, 55, 150, () -> { c.targetHud = !c.targetHud; clearAndInit(); });
            button("FPS и координаты: " + (c.info ? "вкл" : "выкл"), 20, 80, 150, () -> { c.info = !c.info; clearAndInit(); });
            stepper("HUD по X", 105, c.hudX, 10, v -> c.hudX = Math.max(0, v.intValue()));
            stepper("HUD по Y", 130, c.hudY, 10, v -> c.hudY = Math.max(0, v.intValue()));
        }
        if (tab == 4) {
            field("Цвет акцента", 55, c.accent, s -> c.accent = s);
            field("Цвет фона", 80, c.background, s -> c.background = s);
            stepper("Непрозрачность", 105, c.alpha, 25, v -> c.alpha = Math.clamp(v.intValue(), 55, 255));
        }
    }

    private void skinsTab(Config c) {
        Skins.Entry e = Skins.ITEMS.get(item);
        int count = 101 + Skins.custom(e).size();
        int pages = (count + 19) / 20;
        page = Math.min(page, pages - 1);
        int n = Skins.ITEMS.size();
        button("<", 10, 46, 20, () -> { item = (item + n - 1) % n; page = 0; clearAndInit(); });
        button(">", 370, 46, 20, () -> { item = (item + 1) % n; page = 0; clearAndInit(); });
        for (int i = 0; i < 20 && page * 20 + i < count; i++) {
            int skin = page * 20 + i;
            int x = 15 + (i % 10) * 37, y = 68 + (i / 10) * 52;
            button(String.valueOf(skin), x, y + 34, 34, () -> { c.skins.put(e.id(), skin); clearAndInit(); });
            BufferedImage img = Skins.image(e, e.textures().get(0), skin);
            if (img != null) previews.put(i, img);
        }
        button("<<", 10, 178, 30, () -> { page = (page + pages - 1) % pages; clearAndInit(); });
        button(">>", 44, 178, 30, () -> { page = (page + 1) % pages; clearAndInit(); });
        label("Стр. " + (page + 1) + "/" + pages, 82, 183);
        button("Свои скины (папка)", 145, 178, 120, () ->
                Util.getOperatingSystem().open(Config.dir().resolve("skins").resolve(e.id()).toFile()));
        button("Применить", 290, 178, 100, () -> { Config.save(); Skins.apply(); });
        label("Выбран скин №" + c.skins.getOrDefault(e.id(), 0) + " (0 = обычный)", 10, 204);
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        Config c = Config.get;
        int accent = 0xFF000000 | Math.max(0, Config.color(c.accent));
        int bg = c.alpha << 24 | Math.max(0, Config.color(c.background));
        ctx.fill(0, 0, width, height, 0x66000000);
        ctx.fill(left, top, left + 400, top + 220, bg);
        ctx.fill(left, top, left + 400, top + 3, accent);
        ctx.fill(left + 10 + tab * 77, top + 41, left + 83 + tab * 77, top + 43, accent);
        ctx.drawTextWithShadow(textRenderer, "PvP Visual", left + 10, top + 9, accent);
        for (String[] l : labels)
            ctx.drawTextWithShadow(textRenderer, l[0], Integer.parseInt(l[1]), Integer.parseInt(l[2]), 0xFFFFFFFF);
        if (tab != 0) return;
        ctx.drawCenteredTextWithShadow(textRenderer, Skins.ITEMS.get(item).name(), left + 200, top + 51, 0xFFFFFFFF);
        previews.forEach((i, img) -> {
            int x = left + 16 + (i % 10) * 37, y = top + 68 + (i / 10) * 52;
            // превью 32x32
            for (int py = 0; py < 32; py++) for (int px = 0; px < 32; px++) {
                int argb = img.getRGB(px * img.getWidth() / 32, py * img.getHeight() / 32);
                if (argb >>> 24 != 0) ctx.fill(x + px, y + py, x + px + 1, y + py + 1, argb);
            }
        });
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_RIGHT_SHIFT) { close(); return true; }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public void close() {
        Config.save();
        super.close();
    }

    @Override
    public boolean shouldPause() { return false; }
}
