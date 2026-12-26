package mojefx;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

public class MojeFx implements ClientModInitializer {
    private boolean wasOnGround = true;

    @Override
    public void onInitializeClient() {
        Fx.load();
        Extras.load();
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.mojefx.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, "category.mojefx"));
        KeyBinding play = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.mojefx.play", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, "category.mojefx"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (Fx.flashTicks > 0) Fx.flashTicks--;
            if (mc.player == null) return;
            SkyEffects.tick(mc);
            while (menu.wasPressed()) mc.setScreen(new FxScreen());
            while (play.wasPressed()) Fx.list.get(Fx.current).play(mc.player.getX(), mc.player.getY(), mc.player.getZ());
            boolean onGround = mc.player.isOnGround();
            if (wasOnGround && !onGround && mc.player.getVelocity().y > 0) {
                for (Fx fx : Fx.list) if (fx.trigger == 2) fx.play(mc.player.getX(), mc.player.getY(), mc.player.getZ());
            }
            wasOnGround = onGround;
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient) {
                boolean any = false;
                for (Fx fx : Fx.list) {
                    if (fx.trigger == 1) {
                        fx.play(entity.getX(), entity.getY(), entity.getZ());
                        any = true;
                    }
                }
                // gdy żaden efekt nie jest ustawiony na atak, leci wybrany
                if (!any) Fx.list.get(Fx.current).play(entity.getX(), entity.getY(), entity.getZ());
            }
            return ActionResult.PASS;
        });

        HudRenderCallback.EVENT.register((ctx, tick) -> {
            if (Fx.flashTicks > 0) {
                int alpha = Fx.flashTicks * 8;
                ctx.fill(0, 0, ctx.getScaledWindowWidth(), ctx.getScaledWindowHeight(), (alpha << 24) | Fx.flashColor);
            }
            MinecraftClient mc = MinecraftClient.getInstance();
            if (!(mc.currentScreen instanceof ExtraScreen)) Extras.drawHud(ctx, false);
        });
    }
}
