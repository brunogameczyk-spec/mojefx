package mojefx;

import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;

public class SkyEffects {
    private static final Random R = Random.create();
    private static final Vec3d[] pos = new Vec3d[8], speed = new Vec3d[8];
    private static final int[] life = new int[8];
    private static final int[] STAR = {0xFFFFFF, 0xFFFFFF, 0xCFE0FF, 0x9DBBFF, 0xFFE9C4};

    private static double spread(double size) { return (R.nextDouble() - 0.5) * size; }

    /** punkt na kopule nieba, daleko od gracza */
    private static Vec3d dome(Vec3d p, double angle, double up, double dist) {
        return p.add(Math.cos(angle) * Math.cos(up) * dist, Math.sin(up) * dist, Math.sin(angle) * Math.cos(up) * dist);
    }

    public static void tick(MinecraftClient mc) {
        int effect = Extras.cfg.effect;
        if (effect == 0 || mc.world == null || mc.isPaused()) return;
        Vec3d p = new Vec3d(mc.player.getX(), mc.player.getY(), mc.player.getZ());

        if (effect >= 3) {
            for (int i = 0; i < 4; i++) {
                mc.particleManager.addParticle(effect == 3 ? ParticleTypes.SNOWFLAKE : ParticleTypes.CHERRY_LEAVES,
                        p.x + spread(24), p.y + 4 + R.nextDouble() * 8, p.z + spread(24), 0, -0.05, 0);
            }
            return;
        }

        boolean galaxy = Extras.cfg.sky == 4;
        long time = mc.world.getTimeOfDay() % 24000;
        double far = Math.min(100, mc.options.getClampedViewDistance() * 11);
        if (galaxy || (time > 12800 && time < 23200)) {
            for (int i = 0; i < 6; i++) { // drobne gwiazdy, kilka jaśniejszych
                Vec3d at = dome(p, R.nextDouble() * 6.283, 0.25 + R.nextDouble() * 1.25, far);
                float size = R.nextInt(25) == 0 ? 7f : 1.5f + R.nextFloat() * 2f;
                Combat.particle(ParticleTypes.END_ROD, at, Vec3d.ZERO, STAR[R.nextInt(STAR.length)], size, 60 + R.nextInt(40));
            }
        }
        if (galaxy) {
            for (int i = 0; i < 14; i++) { // pas Drogi Mlecznej
                double a = R.nextDouble() * Math.PI, wide = R.nextGaussian() * 0.12;
                Vec3d dir = new Vec3d(Math.cos(a), Math.sin(a) * 0.85 + wide * 0.3, Math.sin(a) * 0.5 + wide).normalize();
                int color = R.nextInt(3) == 0 ? 0xD58CFF : R.nextBoolean() ? 0x6E8CFF : 0xE8E4FF;
                Combat.particle(ParticleTypes.END_ROD, p.add(dir.multiply(far)), Vec3d.ZERO, color, 1f + R.nextFloat() * 2f, 60);
            }
        }

        int max = effect == 1 ? 3 : 8;
        for (int i = 0; i < max; i++) {
            if (life[i] <= 0) {
                if (R.nextInt(effect == 1 ? 8 : 3) != 0) continue;
                pos[i] = dome(p, R.nextDouble() * 6.283, 0.4 + R.nextDouble() * 0.6, far * 0.7);
                speed[i] = new Vec3d(spread(3), -0.7, spread(3));
                life[i] = 22;
            }
            for (int j = 0; j < 8; j++) {
                Combat.particle(ParticleTypes.END_ROD, pos[i].add(speed[i].multiply(j / 8.0)), Vec3d.ZERO,
                        Extras.starColor(i), 4f, 10);
            }
            pos[i] = pos[i].add(speed[i]);
            life[i]--;
        }
    }
}
