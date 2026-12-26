package mojefx;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.particle.*;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import java.nio.file.*;
import java.util.*;

public class Fx {
    public static final String[] PARTICLES = {"Kolorowy pył", "Ogień", "Niebieski ogień", "Gwiazdki", "Serca", "Śnieg", "Iskry", "Nutki", "Wiśnia"};
    public static final String[] SHAPES = {"Koło", "Kula", "Spirala", "Wybuch", "Fontanna"};
    public static final String[] TRIGGERS = {"Tylko klawisz G", "Atak", "Skok"};
    public static final String[] COLOR_NAMES = {"Czerwony", "Zielony", "Niebieski", "Żółty", "Fioletowy", "Biały"};
    public static final int[] COLORS = {0xFF3333, 0x33FF66, 0x3388FF, 0xFFDD33, 0xBB44FF, 0xFFFFFF};

    public String name = "Nowy efekt";
    public int particle, shape, color, trigger;
    public int count = 60;
    public float radius = 1.5f, pitch = 1f;
    public boolean flash = true;
    public String sound = "block.amethyst_block.chime";

    public static List<Fx> list = new ArrayList<>();
    public static int current;
    public static int flashColor, flashTicks;

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("mojefx.json"); }

    public static void load() {
        try {
            list = new Gson().fromJson(Files.readString(file()), new TypeToken<ArrayList<Fx>>() {}.getType());
        } catch (Exception e) {
            list = new ArrayList<>();
        }
        if (list == null || list.isEmpty()) list = new ArrayList<>(List.of(new Fx()));
    }

    public static void save() {
        try {
            Files.writeString(file(), new Gson().toJson(list));
        } catch (Exception e) {
            System.err.println("MojeFX: nie udało się zapisać: " + e);
        }
    }

    private ParticleEffect effect() {
        return switch (particle) {
            case 1 -> ParticleTypes.FLAME;
            case 2 -> ParticleTypes.SOUL_FIRE_FLAME;
            case 3 -> ParticleTypes.END_ROD;
            case 4 -> ParticleTypes.HEART;
            case 5 -> ParticleTypes.SNOWFLAKE;
            case 6 -> ParticleTypes.ELECTRIC_SPARK;
            case 7 -> ParticleTypes.NOTE;
            case 8 -> ParticleTypes.CHERRY_LEAVES;
            default -> new DustParticleEffect(COLORS[color], 1.2f);
        };
    }

    public void play(double x, double y, double z) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null) return;
        Random r = new Random();
        for (int i = 0; i < count; i++) {
            double t = (double) i / count, a = t * Math.PI * 2;
            double dx = 0, dy = 1, dz = 0, vx = 0, vy = 0, vz = 0;
            switch (shape) {
                case 0 -> { dx = Math.cos(a) * radius; dz = Math.sin(a) * radius; dy = 0.2; }
                case 1 -> {
                    double h = 1 - 2 * t, s = Math.sqrt(1 - h * h), g = i * 2.39996;
                    dx = Math.cos(g) * s * radius; dz = Math.sin(g) * s * radius; dy = 1 + h * radius;
                }
                case 2 -> { dx = Math.cos(a * 3) * radius; dz = Math.sin(a * 3) * radius; dy = t * 3; }
                case 3 -> { vx = r.nextGaussian() * 0.15; vy = r.nextGaussian() * 0.15; vz = r.nextGaussian() * 0.15; }
                default -> { vx = r.nextGaussian() * 0.05; vy = 0.2 + r.nextDouble() * 0.3; vz = r.nextGaussian() * 0.05; dy = 0.2; }
            }
            mc.particleManager.addParticle(effect(), x + dx, y + (shape == 0 ? 1 : dy), z + dz, vx, vy, vz);
        }
        Identifier id = Identifier.tryParse(sound);
        if (id != null) mc.getSoundManager().play(PositionedSoundInstance.master(SoundEvent.of(id), pitch, 1f));
        if (flash) { flashColor = COLORS[color]; flashTicks = 10; }
    }
}
