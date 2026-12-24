package mojefx;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class FxScreen extends Screen {
    public FxScreen() { super(Text.literal("Moje FX - edytor efektów")); }

    private void button(int x, int y, int w, String label, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> { action.run(); clearAndInit(); })
                .dimensions(x, y, w, 20).build());
    }

    private TextFieldWidget field(int y, String value) {
        TextFieldWidget f = new TextFieldWidget(textRenderer, width / 2 - 150, y, 300, 20, Text.empty());
        f.setMaxLength(100);
        f.setText(value);
        return addDrawableChild(f);
    }

    @Override
    protected void init() {
        Fx fx = Fx.list.get(Fx.current);
        int l = width / 2 - 150, r = width / 2 + 2, n = Fx.list.size();

        button(l, 24, 40, "<", () -> Fx.current = (Fx.current + n - 1) % n);
        button(l + 44, 24, 80, "Nowy", () -> { Fx.list.add(new Fx()); Fx.current = n; });
        button(l + 128, 24, 80, "Usuń", () -> {
            if (n > 1) { Fx.list.remove(Fx.current); Fx.current = 0; }
        });
        button(l + 260, 24, 40, ">", () -> Fx.current = (Fx.current + 1) % n);

        field(46, fx.name).setChangedListener(s -> fx.name = s);

        button(l, 68, 148, "Cząsteczka: " + Fx.PARTICLES[fx.particle], () -> fx.particle = (fx.particle + 1) % Fx.PARTICLES.length);
        button(r, 68, 148, "Kształt: " + Fx.SHAPES[fx.shape], () -> fx.shape = (fx.shape + 1) % Fx.SHAPES.length);
        button(l, 90, 148, "Kolor: " + Fx.COLOR_NAMES[fx.color], () -> fx.color = (fx.color + 1) % Fx.COLORS.length);
        button(r, 90, 148, "Błysk: " + (fx.flash ? "TAK" : "NIE"), () -> fx.flash = !fx.flash);
        button(l, 112, 148, "Ilość: " + fx.count, () -> fx.count = fx.count >= 300 ? 20 : fx.count + 20);
        button(r, 112, 148, "Promień: " + fx.radius, () -> fx.radius = fx.radius >= 4f ? 0.5f : fx.radius + 0.5f);
        button(l, 134, 148, "Ton: " + fx.pitch, () -> fx.pitch = fx.pitch >= 2f ? 0.5f : fx.pitch + 0.25f);
        button(r, 134, 148, "Kiedy: " + Fx.TRIGGERS[fx.trigger], () -> fx.trigger = (fx.trigger + 1) % Fx.TRIGGERS.length);

        field(156, fx.sound).setChangedListener(s -> fx.sound = s);

        button(l, 180, 148, "Testuj", () -> {
            if (client.player != null) fx.play(client.player.getX(), client.player.getY(), client.player.getZ());
            close();
        });
        button(r, 180, 148, "Zapisz i zamknij", this::close);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        String title = "Moje FX: efekt " + (Fx.current + 1) + " z " + Fx.list.size();
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 10, 0xFFFFFF);
    }

    @Override
    public void close() {
        Fx.save();
        client.setScreen(null);
    }

    @Override
    public boolean shouldPause() { return false; }
}
