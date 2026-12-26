package mojefx.mixin;

import mojefx.Extras;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.world.World;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BackgroundRenderer.class)
public class FogMixin {
    @Inject(method = "getFogColor", at = @At("RETURN"), cancellable = true, require = 0)
    private static void mojefx$fog(Camera camera, float delta, ClientWorld world, int distance, float darkness,
                                   CallbackInfoReturnable<Vector4f> cir) {
        int c = Extras.skyColor(1);
        if (c >= 0 && world.getRegistryKey() == World.OVERWORLD && camera.getSubmersionType() == CameraSubmersionType.NONE) {
            cir.setReturnValue(new Vector4f((c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f, 1f));
        }
    }
}
