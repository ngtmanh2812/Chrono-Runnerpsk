package chronorunner.entity;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

import chronorunner.combat.DamageInfo;
import chronorunner.world.CombatWorld;

/** Animated Dragon Ball energy beam or ki orb using the extracted Goku & Vegeta FX sprites. */
public final class SaiyanProjectile extends Projectile {

    private static final File EFFECT_DIRECTORY = new File("assets/effects/saiyan");
    private static final Map<String, BufferedImage[]> CACHE = new HashMap<>();
    private static boolean effectsPreloaded;

    /** Warm the effects before a PvP round so simultaneous casts never start with PNG decoding. */
    public static void preloadEffects() {
        if (effectsPreloaded) return;
        String suffix = "_1.png";
        String[] firstFrames = EFFECT_DIRECTORY.list((directory, name) -> name.endsWith(suffix));
        if (firstFrames == null) return;
        for (String name : firstFrames) {
            loadFrames(name.substring(0, name.length() - suffix.length()));
        }
        effectsPreloaded = true;
    }

    private final String fxPrefix;
    private final String burstPrefix;
    private final int direction;
    private final double drawScale;
    private double elapsed;

    public SaiyanProjectile(double cx, double cy, double vx, double vy, double hitRadius,
                            double hitW, double hitH, DamageInfo damage, Color fallbackColor,
                            double life, String fxPrefix, String burstPrefix, int direction, double drawScale) {
        super(cx, cy, vx, vy, hitRadius, damage, true, fallbackColor, life);
        this.width = hitW;
        this.height = hitH;
        this.x = cx - hitW / 2.0;
        this.y = cy - hitH / 2.0;
        this.fxPrefix = fxPrefix;
        this.burstPrefix = burstPrefix;
        this.direction = direction >= 0 ? 1 : -1;
        this.drawScale = drawScale;
    }

    @Override
    public void update(double dt, CombatWorld world) {
        elapsed += dt;
        super.update(dt, world);
    }

    @Override
    public void onImpact(CombatWorld world) {
        if (burstPrefix != null && !burstPrefix.isEmpty()) {
            world.addParticle(new BurstParticle(centerX(), centerY(), burstPrefix, drawScale * 0.95));
        }
    }

    @Override
    public void render(Graphics2D g) {
        BufferedImage[] frames = loadFrames(fxPrefix);
        if (frames.length == 0) {
            super.render(g);
            return;
        }
        int idx = (int) (elapsed * 14.0) % frames.length;
        BufferedImage img = frames[idx];
        int dw = Math.max(8, (int) Math.round(img.getWidth() * drawScale));
        int dh = Math.max(8, (int) Math.round(img.getHeight() * drawScale));
        int cx = (int) Math.round(centerX());
        int cy = (int) Math.round(centerY());

        Graphics2D dg = (Graphics2D) g.create();
        dg.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        if (direction < 0) {
            dg.drawImage(img, cx + dw / 2, cy - dh / 2, -dw, dh, null);
        } else {
            dg.drawImage(img, cx - dw / 2, cy - dh / 2, dw, dh, null);
        }
        dg.dispose();
    }

    public static Particle burst(double cx, double cy, String prefix, double scale) {
        return new BurstParticle(cx, cy, prefix, scale);
    }

    private static BufferedImage[] loadFrames(String prefix) {
        return CACHE.computeIfAbsent(prefix, key -> {
            BufferedImage[] out = new BufferedImage[4];
            int count = 0;
            for (int i = 0; i < 4; i++) {
                File f = new File(EFFECT_DIRECTORY, key + "_" + (i + 1) + ".png");
                if (f.isFile()) {
                    try {
                        out[count] = ImageIO.read(f);
                        if (out[count] != null) count++;
                    } catch (IOException ignored) {
                        // Ignore unreadable frame
                    }
                }
            }
            if (count == 4) return out;
            BufferedImage[] trimmed = new BufferedImage[count];
            System.arraycopy(out, 0, trimmed, 0, count);
            return trimmed;
        });
    }

    private static final class BurstParticle extends Particle {
        private final String prefix;
        private final double scale;
        private double age;
        private static final double DURATION = 0.34;

        BurstParticle(double cx, double cy, String prefix, double scale) {
            super(cx, cy, 0, 0, 1, Color.WHITE, DURATION, 0);
            this.prefix = prefix;
            this.scale = scale;
        }

        @Override
        public void update(double dt, CombatWorld world) {
            age += dt;
            if (age >= DURATION) alive = false;
        }

        @Override
        public void render(Graphics2D g) {
            BufferedImage[] frames = loadFrames(prefix);
            if (frames.length == 0) return;
            int idx = Math.min(frames.length - 1, (int) (age / DURATION * frames.length));
            BufferedImage img = frames[idx];
            int dw = (int) Math.round(img.getWidth() * scale);
            int dh = (int) Math.round(img.getHeight() * scale);
            Graphics2D dg = (Graphics2D) g.create();
            dg.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            dg.drawImage(img, (int) Math.round(x - dw / 2.0), (int) Math.round(y - dh / 2.0), dw, dh, null);
            dg.dispose();
        }
    }
}
