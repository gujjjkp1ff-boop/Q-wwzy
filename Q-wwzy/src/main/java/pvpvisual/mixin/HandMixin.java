package pvpvisual.mixin;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pvpvisual.Config;

@Mixin(HeldItemRenderer.class)
public class HandMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void pv$before(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swing,
                           ItemStack item, float equip, MatrixStack m, VertexConsumerProvider v, int light, CallbackInfo ci) {
        Config c = Config.get;
        float side = hand == Hand.MAIN_HAND ? 1 : -1;
        m.push();
        m.translate(c.handX * side, c.handY, c.handZ);
        m.scale(c.handScale, c.handScale, c.handScale);
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void pv$after(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swing,
                          ItemStack item, float equip, MatrixStack m, VertexConsumerProvider v, int light, CallbackInfo ci) {
        m.pop();
    }
}
