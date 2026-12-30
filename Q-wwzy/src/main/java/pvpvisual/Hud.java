package pvpvisual;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;

public class Hud {
    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        Config c = Config.get;
        int accent = 0xFF000000 | Math.max(0, Config.color(c.accent));
        if (c.info) {
            String s = mc.getCurrentFps() + " FPS  " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ();
            ctx.drawTextWithShadow(mc.textRenderer, s, 5, 5, accent);
        }
        if (!c.targetHud || !(mc.targetedEntity instanceof LivingEntity t) || t.isInvisible()) return;
        int x = c.hudX, y = c.hudY;
        ctx.fill(x, y, x + 150, y + 56, c.alpha << 24 | Math.max(0, Config.color(c.background)));
        ctx.fill(x, y, x + 2, y + 56, accent);
        ctx.drawTextWithShadow(mc.textRenderer, t.getName(), x + 8, y + 5, 0xFFFFFFFF);
        ctx.drawTextWithShadow(mc.textRenderer, String.format("%.1f HP  %.1f м", t.getHealth(), mc.player.distanceTo(t)), x + 8, y + 17, 0xFFCCCCCC);
        ctx.fill(x + 8, y + 29, x + 142, y + 33, 0xFF333333);
        ctx.fill(x + 8, y + 29, x + 8 + (int) (134 * Math.clamp(t.getHealth() / t.getMaxHealth(), 0f, 1f)), y + 33, accent);
        EquipmentSlot[] slots = {EquipmentSlot.MAINHAND, EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.OFFHAND};
        for (int i = 0; i < slots.length; i++) ctx.drawItem(t.getEquippedStack(slots[i]), x + 8 + i * 20, y + 37);
    }
}
