package mojefx;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class CombatScreen extends Screen {
    public CombatScreen() { super(Text.literal("Walka")); }

    private void button(int row, String label, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> { action.run(); clearAndInit(); })
                .dimensions(width / 2 - 100, height / 2 - 80 + row * 22, 200, 20).build());
    }

    @Override
    protected void init() {
        Extras c = Extras.cfg;
        for (int i = 0; i < Combat.WEAPONS.length; i++) {
            int w = i;
            button(i, Combat.WEAPONS[i] + ": " + Combat.SOUNDS[c.hitSound[i]], () -> {
                c.hitSound[w] = (c.hitSound[w] + 1) % Combat.SOUNDS.length;
                Combat.sound(c.hitSound[w], 1f);
            });
        }
        button(5, "Trafienie: " + Combat.HITS[c.hitStyle], () -> c.hitStyle = (c.hitStyle + 1) % Combat.HITS.length);
        button(6, "Kill: " + Combat.KILLS[c.killStyle], () -> c.killStyle = (c.killStyle + 1) % Combat.KILLS.length);
        button(7, "Wróć", () -> client.setScreen(new FxScreen()));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, "⚔ Dźwięki broni i efekty", width / 2, height / 2 - 96, 0xFF00D8FF);
    }

    @Override
    public void removed() { Extras.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
