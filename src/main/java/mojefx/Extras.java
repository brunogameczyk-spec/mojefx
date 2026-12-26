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
    private static final int[][] COLORS = {null, {0x6A2CC9, 0xC08CFF}, null, {0xD9679F, 0xFFC29A}, {0x02010A, 0x1A1038}, {0x5A0A12, 0xC0392B}};

    public static final String[] FRAMES = {"Cyber błękit", "Fioletowa", "Czerwona", "Zielona", "Złota", "Różowa", "Tęczowa", "Brak"};
    private static final int[] FRAME_COLORS = {0x00D8FF, 0xA855F7, 0xFF4455, 0x33DD77, 0xFFC933, 0xFF6EC7};
    public static final String[] EFFECTS = {"Nic", "Spadające gwiazdy", "Deszcz meteorów", "Śnieg", "Płatki wiśni"};

    public static final String[] STARS = {"jak ramka", "niebieskie", "fioletowe", "czerwone", "zielone", "złote", "różowe", "tęczowe", "białe"};
    public int sky, frame, effect = 1, stars;
    public int[] hitSound = {1, 2, 3, 4, 2};
    public int hitStyle, killStyle;

    private static int rainbow(float offset) {
        return java.awt.Color.HSBtoRGB(System.currentTimeMillis() % 3000 / 3000f + offset, 0.7f, 1f) & 0xFFFFFF;
    }

    public static int starColor(int index) {
        int i = cfg.stars == 0 ? cfg.frame : cfg.stars - 1;
        if (i == 6) return rainbow(index / 8f);
        return i < 6 ? FRAME_COLORS[i] : 0xFFFFFF;
    }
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
        float health = -1;
        if (Combat.shownTicks > 0 && Combat.shown != null) {
            float hp = Combat.shown.getHealth();
            health = Math.min(1, hp / Combat.shown.getMaxHealth());
            lines.add(0, Combat.shown.getName().getString() + "  ❤ " + String.format("%.1f", hp / 2));
            colors.add(0, 0xFF3355);
        }
        if (sample && lines.isEmpty()) {
            lines.addAll(List.of("Szybkość 2  1:30", "Siła 1  0:45"));
            colors.addAll(List.of(0x33CCFF, 0xFF5533));
        }
        int px = (int) (cfg.x * ctx.getScaledWindowWidth()), py = (int) (cfg.y * ctx.getScaledWindowHeight());
        int w = 0;
        for (String line : lines) w = Math.max(w, Math.max(70, mc.textRenderer.getWidth(line) + 18));
        int h = lines.size() * 14;
        if (cfg.hud || sample) {
            ctx.getMatrices().push();
            ctx.getMatrices().translate(px, py, 0);
            ctx.getMatrices().scale(cfg.scale, cfg.scale, 1);
            if (cfg.frame < 7 && !lines.isEmpty()) {
                int rgb = cfg.frame == 6 ? rainbow(0) : FRAME_COLORS[cfg.frame];
                int c = 0xFF000000 | rgb;
                int l = -6, t = -16, rt = w + 6, bt = h + 4;
                for (int g = 3; g > 0; g--) { // poświata
                    ctx.fill(l - g, t - g, rt + g, bt + g, 0x18000000 | rgb);
                }
                ctx.fill(l, t, rt, bt, 0xE0060B18);
                ctx.fillGradient(l, t, rt, -2, 0x80000000 | rgb, rgb);
                ctx.drawBorder(l, t, rt - l, bt - t, 0x70000000 | rgb);
                for (int k = 0; k < 4; k++) { // grube narożniki
                    int cx = k % 2 == 0 ? l - 1 : rt + 1, cy = k < 2 ? t - 1 : bt + 1;
                    int sx = k % 2 == 0 ? 1 : -1, sy = k < 2 ? 1 : -1;
                    ctx.fill(Math.min(cx, cx + 9 * sx), Math.min(cy, cy + 2 * sy), Math.max(cx, cx + 9 * sx), Math.max(cy, cy + 2 * sy), c);
                    ctx.fill(Math.min(cx, cx + 2 * sx), Math.min(cy, cy + 9 * sy), Math.max(cx, cx + 2 * sx), Math.max(cy, cy + 9 * sy), c);
                }
                int run = l + (int) (System.currentTimeMillis() / 20 % Math.max(1, rt - l - 14));
                ctx.fill(run, -3, run + 14, -2, c); // biegnące światło
                ctx.drawText(mc.textRenderer, "◆ MOJE FX", 0, -12, c, false);
            }
            for (int i = 0; i < lines.size(); i++) {
                ctx.fillGradient(0, i * 14, w, i * 14 + 13, 0xC01B2A48, 0xC00B1020);
                if (i == 0 && health >= 0) ctx.fill(0, i * 14 + 11, (int) (w * health), i * 14 + 13, 0xFFFF3355);
                ctx.fill(3, i * 14 + 3, 10, i * 14 + 10, 0xFF000000 | colors.get(i));
                ctx.drawText(mc.textRenderer, lines.get(i), 14, i * 14 + 3, 0xFFFFFFFF, true);
            }
            ctx.getMatrices().pop();
        }
        return new int[]{px, py, (int) (w * cfg.scale), (int) (h * cfg.scale)};
    }
}
