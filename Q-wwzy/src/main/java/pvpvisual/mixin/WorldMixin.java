package pvpvisual.mixin;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.biome.ColorResolver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pvpvisual.Config;

@Mixin(ClientWorld.class)
public class WorldMixin {
    @Inject(method = "getSkyColor", at = @At("HEAD"), cancellable = true)
    private void pv$sky(Vec3d pos, float tickDelta, CallbackInfoReturnable<Integer> cir) {
        int c = Config.color(Config.get.sky);
        if (c >= 0) cir.setReturnValue(0xFF000000 | c);
    }

    @Inject(method = "getColor", at = @At("HEAD"), cancellable = true)
    private void pv$foliage(BlockPos pos, ColorResolver resolver, CallbackInfoReturnable<Integer> cir) {
        int c = Config.color(Config.get.foliage);
        if (c >= 0) cir.setReturnValue(c);
    }
}
