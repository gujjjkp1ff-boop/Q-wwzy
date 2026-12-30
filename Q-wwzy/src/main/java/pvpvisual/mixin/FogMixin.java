package pvpvisual.mixin;

import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.world.ClientWorld;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pvpvisual.Config;

@Mixin(BackgroundRenderer.class)
public class FogMixin {
    @Inject(method = "getFogColor", at = @At("RETURN"), cancellable = true)
    private static void pv$fog(Camera camera, float tickDelta, ClientWorld world, int distance, float darkness,
                               CallbackInfoReturnable<Vector4f> cir) {
        int c = Config.color(Config.get.fog);
        if (c >= 0) cir.setReturnValue(new Vector4f((c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f, 1f));
    }
}
