package mojefx;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Box;
import net.minecraft.particle.DustParticleEffect;
import java.util.Random;

public class Combat {
    public static final String[] WEAPONS = {"Miecz", "Topór", "Buzdygan", "Trójząb", "Inne"};
    public static final String[] SOUNDS = {"Zwykły", "Kryształ", "Ciężki cios", "Kowadło", "Piorun", "Laser", "Dzwon", "Szkło", "Ding"};
    private static final String[][] IDS = {{}, {"block.amethyst_block.hit", "block.amethyst_block.chime"},
            {"entity.player.attack.crit", "entity.player.attack.strong"}, {"block.anvil.land"},
            {"entity.lightning_bolt.impact"}, {"block.beacon.power_select"}, {"block.bell.use"},
            {"block.glass.break"}, {"entity.arrow.hit_player"}};
    public static final String[] HITS = {"Neonowe odłamki", "Złote gwiazdy", "Serca", "Pioruny", "Ogień", "Brak"};
    public static final String[] KILLS = {"Kryształ", "Piorun i wybuch", "Brak", "Młot z nieba", "Wir dusz", "Supernova"};

    private static final Random R = new Random();
    private static LivingEntity target;
    private static int since, crystalAge = -1, style;
    static LivingEntity shown;
    static int shownTicks;
    private static Vec3d crystal;

    static void particle(ParticleEffect type, Vec3d at, Vec3d v, int color, float scale, int age) {
        Particle p = MinecraftClient.getInstance().particleManager.addParticle(type, at.x, at.y, at.z, v.x, v.y, v.z);
        if (p == null) return;
        if (color >= 0) p.setColor((color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f);
        p.scale(scale);
        p.setMaxAge(age);
    }

    public static void sound(int index, float pitch) {
        for (String id : IDS[index]) {
            MinecraftClient.getInstance().getSoundManager().play(
                    PositionedSoundInstance.master(SoundEvent.of(Identifier.ofVanilla(id)), pitch, 0.8f));
        }
    }

    private static void burst(Vec3d at, ParticleEffect type, int count, double power, int c1, int c2) {
        for (int i = 0; i < count; i++) {
            Vec3d v = new Vec3d(R.nextGaussian(), R.nextGaussian(), R.nextGaussian()).multiply(power);
            particle(type, at, v, i % 2 == 0 ? c1 : c2, 1.3f, 12 + R.nextInt(10));
        }
    }

    public static void hit(PlayerEntity player, Entity entity) {
        String item = Registries.ITEM.getId(player.getMainHandStack().getItem()).getPath();
        int weapon = item.endsWith("_sword") ? 0 : item.endsWith("_axe") ? 1 : item.equals("mace") ? 2 : item.equals("trident") ? 3 : 4;
        sound(Extras.cfg.hitSound[weapon], 0.9f + R.nextFloat() * 0.3f);
        Vec3d at = new Vec3d(entity.getX(), entity.getY() + 1.1, entity.getZ());
        switch (Extras.cfg.hitStyle) {
            case 0 -> burst(at, ParticleTypes.END_ROD, 40, 0.18, 0x00D8FF, 0xA855F7);
            case 1 -> burst(at, ParticleTypes.END_ROD, 35, 0.15, 0xFFD233, 0xFFFFFF);
            case 2 -> burst(at, ParticleTypes.HEART, 12, 0.3, -1, -1);
            case 3 -> burst(at, ParticleTypes.ELECTRIC_SPARK, 50, 0.6, -1, -1);
            case 4 -> burst(at, ParticleTypes.FLAME, 35, 0.12, -1, -1);
            default -> { }
        }
        if (entity instanceof LivingEntity living) {
            target = living;
            shown = living;
            shownTicks = 160;
            since = 0;
        }
    }

    public static void tick(MinecraftClient mc) {
        if (mc.world == null) return;
        if (shownTicks > 0) shownTicks--;
        if (target != null) {
            if (++since > 40 || target.getWorld() != mc.world) target = null;
            else if (target.isDead() || target.isRemoved()) {
                outline(target.getBoundingBox());
                kill(new Vec3d(target.getX(), target.getY(), target.getZ()));
                target = null;
            }
        }
        if (crystalAge < 0) return;
        if (style > 2) {
            animate();
            if (++crystalAge > 50) crystalAge = -1;
            return;
        }
        double height = Math.max(0, 8 - crystalAge * 0.5);
        Vec3d mid = crystal.add(0, 1.2 + height, 0);
        double spin = crystalAge * 0.2;
        for (int k = 0; k < 4; k++) {
            double a = spin + k * Math.PI / 2;
            Vec3d side = mid.add(Math.cos(a) * 0.6, 0, Math.sin(a) * 0.6);
            for (int i = 0; i <= 5; i++) {
                Vec3d up = side.lerp(mid.add(0, 1.1, 0), i / 5.0), down = side.lerp(mid.add(0, -1.1, 0), i / 5.0);
                particle(ParticleTypes.END_ROD, up, Vec3d.ZERO, 0x66E0FF, 0.8f, 3);
                particle(ParticleTypes.END_ROD, down, Vec3d.ZERO, 0xA855F7, 0.8f, 3);
            }
        }
        if (crystalAge == 16) {
            burst(crystal.add(0, 0.5, 0), ParticleTypes.END_ROD, 90, 0.3, 0x00D8FF, 0xC070FF);
            sound(7, 0.8f);
            sound(1, 0.7f);
        }
        if (++crystalAge > 50) crystalAge = -1;
    }

    private static void outline(Box b) {
        DustParticleEffect red = new DustParticleEffect(0xFF2233, 0.8f);
        for (int i = 0; i <= 10; i++) {
            double t = i / 10.0, x = b.minX + (b.maxX - b.minX) * t, y = b.minY + (b.maxY - b.minY) * t, z = b.minZ + (b.maxZ - b.minZ) * t;
            for (double u : new double[]{0, 1}) {
                for (double v : new double[]{0, 1}) {
                    double ex = u == 0 ? b.minX : b.maxX, ey = v == 0 ? b.minY : b.maxY, ez = v == 0 ? b.minZ : b.maxZ;
                    particle(red, new Vec3d(x, ey, u == 0 ? b.minZ : b.maxZ), Vec3d.ZERO, -1, 0.8f, 30);
                    particle(red, new Vec3d(ex, y, ez), Vec3d.ZERO, -1, 0.8f, 30);
                    particle(red, new Vec3d(ex, v == 0 ? b.minY : b.maxY, z), Vec3d.ZERO, -1, 0.8f, 30);
                }
            }
        }
    }

    private static void dot(double x, double y, double z, int color, float scale, int age) {
        particle(ParticleTypes.END_ROD, crystal.add(x, y, z), Vec3d.ZERO, color, scale, age);
    }

    private static void animate() {
        int t = crystalAge;
        if (style == 3) { // młot spada i dobija
            double h = Math.max(0, 9 - t * 0.7);
            if (t <= 18) {
                for (double x = -1; x <= 1; x += 0.25)
                    for (double y = 0; y <= 0.8; y += 0.4) dot(x, h + 1.8 + y, 0, 0x00D8FF, 1.2f, 2);
                for (double y = 0; y < 2.5; y += 0.25) dot(0, h + 2.6 + y, 0, 0xFFC933, 1f, 2);
            }
            if (t == 13) {
                burst(crystal.add(0, 0.3, 0), ParticleTypes.END_ROD, 100, 0.35, 0x00D8FF, 0xFFFFFF);
                sound(3, 0.7f);
                sound(4, 1.2f);
            }
        } else if (style == 4) { // wir dusz
            for (int k = 0; k < 3 && t < 40; k++) {
                double a = t * 0.45 + k * 2.094, r = 1.4 - t * 0.02;
                dot(Math.cos(a) * r, t * 0.12, Math.sin(a) * r, k == 1 ? 0xA855F7 : 0x55FFDD, 1.6f, 14);
            }
            if (t == 1) sound(6, 0.6f);
            if (t == 40) sound(1, 1.6f);
        } else { // supernova
            if (t < 20) {
                double r = 3 * (1 - t / 20.0);
                for (int i = 0; i < 24; i++) {
                    double y = 1 - i / 11.5, s = Math.sqrt(Math.max(0, 1 - y * y)), a = i * 2.4 + t * 0.3;
                    dot(Math.cos(a) * s * r, 1.2 + y * r, Math.sin(a) * s * r, 0xFF6EC7, 1f, 3);
                }
                if (t == 1) sound(5, 0.6f);
            } else if (t == 20) {
                burst(crystal.add(0, 1.2, 0), ParticleTypes.END_ROD, 220, 0.45, 0xFFD233, 0xFF6EC7);
                sound(4, 0.8f);
                sound(7, 0.6f);
            }
        }
    }

    public static void kill(Vec3d at) {
        style = Extras.cfg.killStyle;
        if (style == 0 || style > 2) {
            crystal = at;
            crystalAge = 0;
            if (style == 0) sound(5, 1.2f);
        } else if (style == 1) {
            for (int i = 0; i < 80; i++) {
                particle(ParticleTypes.END_ROD, at.add(R.nextGaussian() * 0.15, i * 0.15, R.nextGaussian() * 0.15),
                        Vec3d.ZERO, 0xBDEBFF, 2f, 14);
            }
            burst(at.add(0, 0.5, 0), ParticleTypes.FLAME, 70, 0.2, -1, -1);
            sound(4, 1f);
        }
    }
}
