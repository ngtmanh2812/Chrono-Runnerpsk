package chronorunner.entity.boss;

import java.awt.Color;
import java.awt.Graphics2D;
import chronorunner.combat.DamageInfo;
import chronorunner.entity.Particle;
import chronorunner.entity.Projectile;
import chronorunner.gfx.Art;
import chronorunner.gfx.PixelSprite;
import chronorunner.gfx.SpriteSet;
import chronorunner.world.CombatWorld;

/** The rock and aura clips are foot-anchored. Projectiles rotate around their core. */
enum FriezaEffects {
    SHATTER("shatter", 145), BEAM("beam", 90), ORB("orb", 90),
    GOLD_AURA("aura", 142), BLACK_AURA("black_aura", 142);

    private final SpriteSet frames;
    private final int pivotY;

    FriezaEffects(String clip, int pivotY) {
        this.frames = Art.bossAnimation("Frieza", "effects/" + clip);
        this.pivotY = pivotY;
    }

    void draw(Graphics2D g, double x, double y, int frame, int scale) {
        frames.frame(frame).draw(g, (int)Math.round(x) - 120 * scale,
                (int)Math.round(y) - pivotY * scale, scale, false, PixelSprite.Mode.NORMAL, 1f);
    }

    Particle burst(double x, double y, int scale, double duration) {
        return new Particle(x, y, 0, 0, 1, Color.WHITE, duration, 0) {
            double elapsed;
            @Override public void update(double dt, CombatWorld world) {
                super.update(dt, world);
                elapsed += dt;
            }
            @Override public void render(Graphics2D g) {
                draw(g, x, y, Math.min(frames.count()-1, (int)(elapsed * frames.count()/duration)), scale);
            }
        };
    }

    Projectile shot(double x, double y, double angle, double speed, double distance, DamageInfo damage) {
        boolean orb = this == ORB;
        double travelTime = distance / speed;
        double gravity = orb ? Math.min(480, 480 / Math.max(.01, travelTime * travelTime)) : 0;
        return new Projectile(x, y, Math.cos(angle)*speed, Math.sin(angle)*speed - .5*gravity*travelTime,
                orb ? 22 : 5, damage, false, Color.MAGENTA, 3) {
            double elapsed;
            @Override public void update(double dt, CombatWorld world) {
                vy += gravity * dt * .5;
                super.update(dt, world);
                vy += gravity * dt * .5;
                elapsed += dt;
            }
            @Override public void render(Graphics2D g) {
                Graphics2D shot = (Graphics2D)g.create();
                shot.translate(centerX(), centerY());
                int frame = (int)(elapsed / .09) % frames.count();
                if (orb) {
                    draw(shot, 0, 0, frame, 1);
                } else {
                    shot.rotate(angle);
                    int trail = (int)Math.min(260, elapsed * speed);
                    shot.setColor(new Color(86, 24, 138));
                    shot.fillRect(-trail, -4, trail, 8);
                    shot.setColor(new Color(224, 146, 255));
                    shot.fillRect(-trail, -2, trail, 4);
                    shot.setColor(Color.WHITE);
                    shot.fillRect(-trail, -1, trail, 2);
                    draw(shot, -14, 0, 0, 1);
                }
                shot.dispose();
            }
        };
    }
}
