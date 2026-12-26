package mojefx.mixin;

import mojefx.Extras;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientWorld.class)
public class SkyMixin {
    @Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true, require = 0)
    private void mojefx$sky(Vec3d pos, float delta, CallbackInfoReturnable<Integer> cir) {
        int color = Extras.skyColor(0);
        if (color >= 0 && ((ClientWorld) (Object) this).getRegistryKey() == World.OVERWORLD) {
            cir.setReturnValue(0xFF000000 | color);
        }
    }
}
