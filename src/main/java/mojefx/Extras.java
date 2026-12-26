package mojefx;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class Extras {
    public static final String[] SKIES = {"Zwykłe", "Fioletowe", "Realistyczne", "Różowy zachód", "Galaktyka", "Krwiste"};
    private static final int[][] COLORS = {null, {0x6A2CC9, 0xC08CFF}, null, {0xD9679F, 0xFFC29A}, {0x0B0626, 0x35206B}, {0x5A0A12, 0xC0392B}};

    public static final String[] FRAMES = {"Niebieska", "Fioletowa", "Czerwona", "Zielona", "Złota", "Różowa", "Tęczowa", "Brak"};
    private static final int[] FRAME_COLORS = {0x3B9EFF, 0xA855F7, 0xFF4455, 0x33DD77, 0xFFC933, 0xFF6EC7};
    public static final String[] EFFECTS = {"Nic", "Spadające gwiazdy", "Deszcz meteorów", "Śnieg", "Płatki wiśni"};

    public int sky, frame, effect = 1;
    public boolean hud = true;
    public float x = 0.02f, y = 0.3f, scale = 1f;

    public static Extras cfg = new Extras();

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("mojefx-extra.json"); }

    public static void load() {
        try {
            Extras e = new Gson().fromJson(Files.readString(file()), Extras.class);
            if (e != null) cfg = e;
        } catch (Exception ignored) {
        }
    }

    public static void save() {
        try {
            Files.writeString(file(), new Gson().toJson(cfg));
        } catch (Exception e) {
            System.err.println("MojeFX: nie udało się zapisać: " + e);
        }
    }

    private static int mix(int a, int b, float t) {
        int r = (int) ((a >> 16 & 255) * (1 - t) + (b >> 16 & 255) * t);
        int g = (int) ((a >> 8 & 255) * (1 - t) + (b >> 8 & 255) * t);
        int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return r << 16 | g << 8 | bl;
    }

    /** part: 0 = góra nieba, 1 = horyzont. Zwraca -1, gdy zostaje zwykłe niebo. */
    public static int skyColor(int part) {
        if (cfg.sky == 0) return -1;
        if (cfg.sky != 2) return COLORS[cfg.sky][part];
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null) return -1;
        double angle = (mc.world.getTimeOfDay() % 24000) / 24000.0 * Math.PI * 2;
        float sun = (float) Math.sin(angle);
        int night = part == 0 ? 0x02040F : 0x0D1630;
        int dusk = part == 0 ? 0x35497E : 0xF09A62;
        int day = part == 0 ? 0x3F7FD6 : 0xB8D8F2;
        return sun < 0 ? mix(dusk, night, Math.min(1, -sun * 4)) : mix(dusk, day, Math.min(1, sun * 3));
    }

    /** Rysuje listę efektów potek i zwraca jej prostokąt: x, y, szerokość, wysokość. */
    public static int[] drawHud(DrawContext ctx, boolean sample) {
        MinecraftClient mc = MinecraftClient.getInstance();
        List<String> lines = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        if (mc.player != null) {
            for (StatusEffectInstance s : mc.player.getStatusEffects()) {
                int sec = s.getDuration() / 20;
                String time = s.isInfinite() ? "∞" : String.format("%d:%02d", sec / 60, sec % 60);
                lines.add(s.getEffectType().value().getName().getString() + " " + (s.getAmplifier() + 1) + "  " + time);
                colors.add(s.getEffectType().value().getColor());
            }
        }
        if (sample && lines.isEmpty()) {
            lines.addAll(List.of("Szybkość 2  1:30", "Siła 1  0:45"));
            colors.addAll(List.of(0x33CCFF, 0xFF5533));
        }
        int px = (int) (cfg.x * ctx.getScaledWindowWidth()), py = (int) (cfg.y * ctx.getScaledWindowHeight());
        int w = 0;
        for (String line : lines) w = Math.max(w, mc.textRenderer.getWidth(line) + 18);
        int h = lines.size() * 14;
        if (cfg.hud || sample) {
            ctx.getMatrices().push();
            ctx.getMatrices().translate(px, py, 0);
            ctx.getMatrices().scale(cfg.scale, cfg.scale, 1);
            if (cfg.frame < 7 && !lines.isEmpty()) {
                int c = 0xFF000000 | (cfg.frame == 6
                        ? java.awt.Color.HSBtoRGB(System.currentTimeMillis() % 3000 / 3000f, 0.7f, 1f)
                        : FRAME_COLORS[cfg.frame]);
                int bottom = h + 2;
                ctx.fill(-4, -4, w + 4, bottom + 2, 0x90101020);
                ctx.fill(-3, -5, w + 3, -3, c);
                ctx.fill(-3, bottom + 1, w + 3, bottom + 3, c);
                ctx.fill(-5, -3, -3, bottom + 1, c);
                ctx.fill(w + 3, -3, w + 5, bottom + 1, c);
            }
            for (int i = 0; i < lines.size(); i++) {
                ctx.fill(0, i * 14, w, i * 14 + 13, 0xB0101020);
                ctx.fill(3, i * 14 + 3, 10, i * 14 + 10, 0xFF000000 | colors.get(i));
                ctx.drawText(mc.textRenderer, lines.get(i), 14, i * 14 + 3, 0xFFFFFFFF, true);
            }
            ctx.getMatrices().pop();
        }
        return new int[]{px, py, (int) (w * cfg.scale), (int) (h * cfg.scale)};
    }
}
