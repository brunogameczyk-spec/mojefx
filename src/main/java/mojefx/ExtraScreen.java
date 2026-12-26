package mojefx;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class ExtraScreen extends Screen {
    private int[] area = new int[4];
    private boolean dragging;
    private double offX, offY;

    public ExtraScreen() { super(Text.literal("Niebo i potki")); }

    private void button(int x, int y, String label, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> { action.run(); clearAndInit(); })
                .dimensions(x, y, 130, 20).build());
    }

    @Override
    protected void init() {
        Extras c = Extras.cfg;
        int l = width / 2 - 132, r = width / 2 + 2, y = height / 2 - 40;
        for (int i = 0; i < Extras.SKIES.length; i++) {
            int index = i;
            button(i % 2 == 0 ? l : r, y + i / 2 * 22, (c.sky == i ? "✔ " : "") + Extras.SKIES[i], () -> c.sky = index);
        }
        button(l, y + 76, "Potki na ekranie: " + (c.hud ? "TAK" : "NIE"), () -> c.hud = !c.hud);
        button(r, y + 76, "Rozmiar: " + c.scale, () -> c.scale = c.scale >= 2f ? 0.75f : c.scale + 0.25f);
        button(l, y + 98, "Ramka: " + Extras.FRAMES[c.frame], () -> c.frame = (c.frame + 1) % Extras.FRAMES.length);
        button(r, y + 98, "✦ " + Extras.EFFECTS[c.effect], () -> c.effect = (c.effect + 1) % Extras.EFFECTS.length);
        button(l, y + 122, "Gwiazdy: " + Extras.STARS[c.stars], () -> c.stars = (c.stars + 1) % Extras.STARS.length);
        button(r, y + 122, "Wróć", () -> client.setScreen(new FxScreen()));
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.renderBackground(ctx, mouseX, mouseY, delta);
        int x = width / 2 - 142, y = height / 2 - 62;
        ctx.fill(x - 2, y - 2, x + 286, y + 172, 0xFF3B9EFF);
        ctx.fill(x, y, x + 284, y + 170, 0xF0141422);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, "Wybierz niebo", width / 2, height / 2 - 54, 0xFFFFFFFF);
        ctx.drawCenteredTextWithShadow(textRenderer, "Listę potek przeciągnij myszką, gdzie chcesz", width / 2, 8, 0xFFFFDD55);
        area = Extras.drawHud(ctx, true);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (super.mouseClicked(mx, my, button)) return true;
        if (mx >= area[0] && mx <= area[0] + area[2] && my >= area[1] && my <= area[1] + area[3]) {
            dragging = true;
            offX = mx - area[0];
            offY = my - area[1];
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (!dragging) return super.mouseDragged(mx, my, button, dx, dy);
        Extras.cfg.x = (float) Math.max(0, Math.min(0.95, (mx - offX) / width));
        Extras.cfg.y = (float) Math.max(0, Math.min(0.95, (my - offY) / height));
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = false;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public void close() {
        Extras.save();
        client.setScreen(null);
    }

    @Override
    public void removed() { Extras.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
