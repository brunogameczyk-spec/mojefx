package mojefx;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import java.util.*;
import java.util.function.DoubleConsumer;

public class FxScreen extends Screen {
    private static final String[] SOUNDS = {"block.amethyst_block.chime", "entity.experience_orb.pickup",
            "entity.firework_rocket.blast", "block.note_block.bell", "entity.player.levelup",
            "entity.lightning_bolt.thunder", "block.beacon.activate", "entity.blaze.shoot"};
    private static final String[] SOUND_NAMES = {"Kryształ", "Exp", "Fajerwerka", "Dzwonek", "Level up", "Piorun", "Beacon", "Blaze"};
    private static final int ACCENT = 0xFFA855F7, BOX = 0xFF24243A, HOVER = 0xFF34345A, GRAY = 0xFF9999BB, WHITE = 0xFFFFFFFF;

    private record Hit(int x, int y, int w, int h, DoubleConsumer action) {
        boolean has(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }

    private final List<Hit> hits = new ArrayList<>();
    private Hit dragging;
    private DrawContext ctx;
    private int mx, my, px, py;

    public FxScreen() { super(Text.literal("Moje FX")); }

    @Override
    protected void init() {
        px = width / 2 - 185;
        py = height / 2 - 116;
        Fx fx = Fx.list.get(Fx.current);
        TextFieldWidget name = new TextFieldWidget(textRenderer, px + 110, py + 10, 160, 12, Text.empty());
        name.setDrawsBackground(false);
        name.setMaxLength(30);
        name.setText(fx.name);
        name.setChangedListener(s -> fx.name = s);
        addDrawableChild(name);
    }

    private void box(int x, int y, int w, int h, int color) {
        ctx.fill(x + 2, y, x + w - 2, y + h, color);
        ctx.fill(x, y + 2, x + 2, y + h - 2, color);
        ctx.fill(x + w - 2, y + 2, x + w, y + h - 2, color);
    }

    private void center(String s, int x, int y, int w) {
        s = textRenderer.trimToWidth(s, w - 4);
        ctx.drawText(textRenderer, s, x + (w - textRenderer.getWidth(s)) / 2, y, WHITE, true);
    }

    private void button(int x, int y, int w, int h, String label, int color, Runnable action) {
        Hit hit = new Hit(x, y, w, h, f -> action.run());
        boolean over = hit.has(mx, my);
        if (over) box(x - 1, y - 1, w + 2, h + 2, ACCENT);
        box(x, y, w, h, over && color == BOX ? HOVER : color);
        center(label, x, y + (h - 8) / 2, w);
        hits.add(hit);
    }

    private void slider(int y, String label, float value, float min, float max, DoubleConsumer set) {
        int x = px + 106, w = 256;
        box(x, y, w, 15, BOX);
        box(x, y, Math.max(5, (int) (w * (value - min) / (max - min))), 15, 0xFF6D35B0);
        center(label, x, y + 4, w);
        hits.add(new Hit(x, y, w, 15, f -> set.accept(min + f * (max - min))));
    }

    private void preview(Fx fx, int x, int y) {
        box(x, y, 82, 82, 0xFF0D0D18);
        double time = (System.currentTimeMillis() % 2000) / 2000.0;
        int dots = Math.min(60, fx.count);
        int color = 0xFF000000 | Fx.COLORS[fx.color];
        double size = 12 + fx.radius * 6;
        for (int i = 0; i < dots; i++) {
            double t = (double) i / dots, a = (t + time) * Math.PI * 2, dx, dy;
            switch (fx.shape) {
                case 0 -> { dx = Math.cos(a) * size; dy = Math.sin(a) * size * 0.4; }
                case 1 -> {
                    double h = 1 - 2 * t, s = Math.sqrt(1 - h * h), g = i * 2.39996 + time * Math.PI * 2;
                    dx = Math.cos(g) * s * size; dy = h * size;
                }
                case 2 -> { dx = Math.cos(a * 3) * size * 0.7; dy = 34 - t * 68; }
                case 3 -> {
                    double g = i * 2.39996;
                    dx = Math.cos(g) * time * 36; dy = Math.sin(g) * time * 36;
                }
                default -> {
                    double p = (time + t) % 1;
                    dx = (i % 9 - 4) * p * 8; dy = 32 - 150 * p + 150 * p * p;
                }
            }
            int sx = x + 41 + (int) dx, sy = y + 41 + (int) dy;
            ctx.fill(sx - 1, sy - 1, sx + 1, sy + 1, color);
        }
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);
        ctx = context;
        mx = mouseX;
        my = mouseY;
        hits.clear();
        Fx fx = Fx.list.get(Fx.current);
        int n = Fx.list.size(), x = px + 106;

        box(px - 1, py - 1, 372, 234, ACCENT);
        box(px, py, 370, 232, 0xF5141422);
        box(px + 4, py + 4, 94, 224, 0xFF0D0D18);
        center("✦ MOJE FX ✦", px + 4, py + 10, 94);

        int first = Math.max(0, Fx.current - 6);
        for (int i = first; i < Math.min(n, first + 7); i++) {
            int index = i;
            button(px + 8, py + 24 + (i - first) * 22, 86, 19, Fx.list.get(i).name, i == Fx.current ? ACCENT : BOX,
                    () -> { Fx.current = index; clearAndInit(); });
        }
        button(px + 8, py + 182, 42, 19, "Niebo", 0xFF2563A8, () -> {
            Fx.save();
            client.setScreen(new ExtraScreen());
        });
        button(px + 52, py + 182, 42, 19, "Walka", 0xFFB0306A, () -> {
            Fx.save();
            client.setScreen(new CombatScreen());
        });
        button(px + 8, py + 205, 86, 19, "+ Nowy", 0xFF1F7A4D, () -> {
            Fx.list.add(new Fx());
            Fx.current = Fx.list.size() - 1;
            clearAndInit();
        });

        box(x, py + 6, 168, 17, BOX);
        preview(fx, px + 280, py + 6);

        int p = Fx.PARTICLES.length;
        button(x, py + 28, 18, 17, "<", BOX, () -> fx.particle = (fx.particle + p - 1) % p);
        center(Fx.PARTICLES[fx.particle], x + 20, py + 33, 128);
        button(x + 150, py + 28, 18, 17, ">", BOX, () -> fx.particle = (fx.particle + 1) % p);

        for (int i = 0; i < Fx.COLORS.length; i++) {
            int index = i, cx = x + i * 29;
            if (fx.color == i) box(cx - 2, py + 49, 26, 20, WHITE);
            button(cx, py + 51, 22, 16, "", 0xFF000000 | Fx.COLORS[i], () -> fx.color = index);
        }

        button(x, py + 72, 168, 16, "Błysk ekranu: " + (fx.flash ? "WŁ" : "WYŁ"),
                fx.flash ? ACCENT : BOX, () -> fx.flash = !fx.flash);

        for (int i = 0; i < Fx.SHAPES.length; i++) {
            int index = i;
            button(x + i * 52, py + 93, 48, 16, Fx.SHAPES[i], fx.shape == i ? ACCENT : BOX, () -> fx.shape = index);
        }

        slider(py + 113, "Ilość: " + fx.count, fx.count, 10, 300, v -> fx.count = (int) v);
        slider(py + 131, "Promień: " + fx.radius, fx.radius, 0.5f, 4f, v -> fx.radius = Math.round(v * 10) / 10f);
        slider(py + 149, "Ton dźwięku: " + fx.pitch, fx.pitch, 0.5f, 2f, v -> fx.pitch = Math.round(v * 20) / 20f);

        String[] triggers = {"Klawisz G", "Atak", "Skok"};
        for (int i = 0; i < 3; i++) {
            int index = i;
            button(x + i * 87, py + 169, 82, 16, triggers[i], fx.trigger == i ? ACCENT : BOX, () -> fx.trigger = index);
        }

        int s = Arrays.asList(SOUNDS).indexOf(fx.sound), len = SOUNDS.length;
        button(x, py + 190, 18, 16, "<", BOX, () -> fx.sound = SOUNDS[(Math.max(s, 0) + len - 1) % len]);
        center("♪ " + (s < 0 ? fx.sound : SOUND_NAMES[s]), x + 20, py + 194, 216);
        button(x + 238, py + 190, 18, 16, ">", BOX, () -> fx.sound = SOUNDS[(s + 1) % len]);

        button(x, py + 210, 70, 17, "Usuń", 0xFF8B2E3C, () -> {
            if (Fx.list.size() > 1) {
                Fx.list.remove(Fx.current);
                Fx.current = Math.max(0, Fx.current - 1);
                clearAndInit();
            }
        });
        button(x + 76, py + 210, 86, 17, "▶ Testuj", 0xFF1F7A4D, () -> {
            if (client.player != null) fx.play(client.player.getX(), client.player.getY(), client.player.getZ());
            close();
        });
        button(x + 168, py + 210, 88, 17, "✔ Zapisz", ACCENT, this::close);
    }

    private void use(Hit hit, double mouseX) {
        hit.action().accept(Math.max(0, Math.min(1, (mouseX - hit.x()) / hit.w())));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (Hit hit : hits) {
                if (hit.has(mouseX, mouseY)) {
                    dragging = hit.h() == 15 ? hit : null;
                    use(hit, mouseX);
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        if (dragging != null) {
            use(dragging, mouseX);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = null;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void close() {
        Fx.save();
        client.setScreen(null);
    }

    @Override
    public boolean shouldPause() { return false; }
}
