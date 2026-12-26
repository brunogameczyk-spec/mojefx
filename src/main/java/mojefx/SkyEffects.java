package mojefx;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.Particle;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;

public class SkyEffects {
    private static final Random R = Random.create();
    private static final Vec3d[] pos = new Vec3d[8], speed = new Vec3d[8];
    private static final int[] life = new int[8];

    private static double spread(double size) { return (R.nextDouble() - 0.5) * size; }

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

        for (int i = 0; i < 6; i++) { // migoczące gwiazdy: niebieski mieszany z fioletem
            Vec3d at = p.add(spread(90), 20 + R.nextDouble() * 18, spread(90));
            float mix = R.nextFloat();
            Combat.particle(ParticleTypes.END_ROD, at, Vec3d.ZERO,
                    (int) (0x30 + 0x80 * mix) << 16 | (int) (0x90 - 0x40 * mix) << 8 | 0xFF,
                    2f + R.nextFloat() * 3f, 50 + R.nextInt(40));
        }

        int max = effect == 1 ? 4 : 8;
        for (int i = 0; i < max; i++) {
            if (life[i] <= 0) {
                if (R.nextInt(effect == 1 ? 4 : 2) != 0) continue;
                pos[i] = p.add(spread(40), 12 + R.nextDouble() * 10, spread(40));
                speed[i] = new Vec3d((R.nextBoolean() ? 1 : -1) * (0.8 + R.nextDouble() * 0.5), -0.35, spread(1));
                life[i] = 25;
            }
            for (int j = 0; j < 6; j++) {
                Vec3d at = pos[i].add(speed[i].multiply(j / 6.0));
                Particle star = mc.particleManager.addParticle(ParticleTypes.END_ROD, at.x, at.y, at.z, 0, 0, 0);
                if (star != null) {
                    int c = Extras.starColor(i);
                    star.setColor((c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f);
                    star.scale(4f);
                    star.setMaxAge(16);
                }
            }
            pos[i] = pos[i].add(speed[i]);
            life[i]--;
        }
    }
}
