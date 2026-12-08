package chronorunner.entity.boss;

import java.awt.Color;
import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import chronorunner.combat.DamageInfo;
import chronorunner.combat.Hitbox;
import chronorunner.core.Physics;
import chronorunner.entity.Player;
import chronorunner.gfx.Art;
import chronorunner.gfx.SpriteSet;
import chronorunner.util.Rect;
import chronorunner.world.CombatWorld;

/** Three successive lives. Only Black Frieza's defeat ends the challenge. */
public final class Frieza extends Boss {
    private static final String[] FORMS = {"Frieza", "Golden Frieza", "Black Frieza"};
    private static final int[] HP = {420, 560, 720};
    private static final double CHANGE_DURATION = 3.75;
    private static final double FORM_SWITCH = 2.30;
    private int form, nextSkill;
    private double changeTime, flightTime, movementTimer = 3.2, introTime = .52;
    private boolean takingOff;

    public Frieza(double x, double y) {
        super(FORMS[0], x, y, 34, 96, HP[0], 0, 175, new Color(182, 65, 255));
        facing = -1;
        anim.restart("intro");
    }

    @Override public String getName() { return FORMS[form]; }
    @Override public int getPhase() { return form + 1; }
    @Override public boolean isDead() { return form == FORMS.length - 1 && super.isDead(); }

    @Override protected SpriteSet sprites(String state) {
        String clip = switch (state) {
            case "run" -> "walk";
            case "fall", "land" -> "jump";
            default -> state;
        };
        return Art.bossAnimation(getName(), clip);
    }

    @Override protected void setupAnimations() {
        for (String clip : new String[]{"idle", "walk", "run", "fly"})
            addAnimation(clip, clip.equals("idle") ? .17 : .095, true);
        for (String clip : new String[]{"jump", "fall", "land", "attack", "tail_slam",
                "death_beam", "death_ball", "hurt", "death", "transform", "intro"})
            addAnimation(clip, .13, false);
    }

    @Override public boolean isInvulnerableTo(DamageInfo hit) {
        return changeTime > 0 || super.isInvulnerableTo(hit);
    }

    @Override public void takeDamage(DamageInfo hit) {
        int before = health;
        super.takeDamage(hit);
        if (before == health) return;
        introTime = 0;
        if (health == 0 && !isDead()) {
            endCombat();
            takingOff = false;
            flightTime = 0;
            changeTime = CHANGE_DURATION;
            vx = vy = 0;
            anim.restart("death");
        }
    }

    @Override protected void updateBehavior(double dt, CombatWorld world) {
        if (changeTime > 0 || introTime > 0) {
            vy = Physics.applyGravity(vy, dt);
            moveBody(dt, world);
            introTime = Math.max(0, introTime - dt);
            if (changeTime > 0) {
                changeTime = Math.max(0, changeTime - dt);
                double elapsed = CHANGE_DURATION - changeTime;
                if (health == 0 && elapsed >= FORM_SWITCH) {
                    form++;
                    maxHealth = health = HP[form];
                    attackTimer = 1.0;
                    specialTimer = 1.6;
                    world.shake(.35);
                }
                if (elapsed >= .72) {
                    anim.play("transform");
                    int pose = elapsed < 1.06 ? 0 : elapsed < 1.56 ? 1 : elapsed < 2.99 ? 2 : 3;
                    anim.current().setProgress(pose / 4.0);
                }
            }
            return;
        }
        super.updateBehavior(dt, world);
    }

    @Override protected void applyVerticalMotion(double dt, CombatWorld world) {
        if (isStaggered()) {
            flightTime = 0;
            takingOff = false;
        }
        if (takingOff && vy >= -75) {
            flightTime = .82;
            takingOff = false;
        }
        if (flightTime > 0) {
            flightTime = Math.max(0, flightTime - dt);
            vy = 0;
        } else super.applyVerticalMotion(dt, world);
    }

    @Override protected void updateAnimationState() {
        if (flightTime > 0 && !isStaggered()) {
            anim.play("fly");
            return;
        }
        super.updateAnimationState();
        if (!grounded && "jump".equals(anim.currentName()))
            anim.current().setProgress(vy < -240 ? .30 : .65);
        if ("fall".equals(anim.currentName())) anim.current().setProgress(.94);
        if ("land".equals(anim.currentName())) anim.current().setProgress(0);
    }

    @Override protected Rect damageBounds() {
        // Flying sprites lie horizontally around the body's centre.
        if (flightTime > 0) return new Rect(centerX()-35, centerY()-20, 70, 40);
        return bounds();
    }

    @Override protected void updateAI(double dt, CombatWorld world) {
        Player target = nearestPlayer(world);
        if (target == null) { vx = 0; return; }
        faceTarget(target);
        movementTimer -= dt;
        if (grounded && specialTimer <= 0) {
            specialAttack(world);
        } else if (grounded && attackTimer <= 0 && canMelee(target, 32, height)) {
            beginAction(world, "attack", .24, .13, .28,
                    () -> melee(world, 32, height, 10 + form * 2, 180));
            attackTimer = 1.15;
        } else if (grounded && movementTimer <= 0 && y > 76) {
            hop(550);
            takingOff = true;
            movementTimer = 4.5;
        } else {
            walkToward(target, (baseSpeed + 20 * form) * (flightTime > 0 ? 1.55 : 1), 38);
        }
    }

    @Override public void specialAttack(CombatWorld world) {
        Player target = nearestPlayer(world);
        if (target == null || !grounded || changeTime > 0 || !canBeginAction(world)) return;
        faceTarget(target);
        String clip = switch (nextSkill) {
            case 0 -> "tail_slam";
            case 1 -> "death_beam";
            default -> "death_ball";
        };
        boolean started = beginAction(world, clip, nextSkill == 2 ? .80 : .52, .16, .38, () -> {
            if (clip.equals("tail_slam")) {
                Rect impact = new Rect(centerX() + (facing > 0 ? 9 : -92), bottom()-39, 83, 39);
                world.addHitbox(new Hitbox(impact, new DamageInfo(17 + 3 * form, facing*320, -230, false),
                        .16, false, this));
                world.addParticle(FriezaEffects.SHATTER.burst(centerX() + facing * 51, bottom(), 1, .52));
                world.shake(.38);
            } else {
                boolean orb = clip.equals("death_ball");
                double sx = centerX() + facing * (orb ? -5 : 37);
                double sy = bottom() - (orb ? 95 : 65);
                double angle = Math.atan2(target.centerY()-sy, target.centerX()-sx);
                world.addProjectile((orb ? FriezaEffects.ORB : FriezaEffects.BEAM).shot(sx, sy, angle,
                        orb ? 335 : 835, Math.hypot(target.centerX()-sx, target.centerY()-sy),
                        new DamageInfo((orb ? 24 : 15) + form*3, facing*230, -160, false)));
            }
        });
        if (started) {
            nextSkill = (nextSkill + 1) % 3;
            specialTimer = 3.2 - .25 * form;
        }
    }

    @Override public void render(Graphics2D g) {
        if (changeTime > 0) drawTransformAura(g, CHANGE_DURATION - changeTime);
        super.render(g);
        if ("death_ball".equals(anim.currentName())) {
            int frame = anim.current().frame();
            if (frame == 1 || frame == 2)
                FriezaEffects.ORB.draw(g, centerX()-5*facing, bottom()-95, frame, 1);
        }
    }

    private void drawTransformAura(Graphics2D g, double elapsed) {
        if (elapsed < .92) return;
        double build = Math.min(1, (elapsed - .92) / (FORM_SWITCH - .92));
        double strength = build * Math.min(1, changeTime / .80);
        boolean golden = (health == 0 ? form + 1 : form) == 1;
        FriezaEffects aura = golden ? FriezaEffects.GOLD_AURA : FriezaEffects.BLACK_AURA;
        Graphics2D glow = (Graphics2D) g.create();
        glow.translate(Math.round(centerX()), Math.round(bottom()));
        glow.setComposite(AlphaComposite.SrcOver.derive((float)strength));
        double pulse = 1.2 + .075 * Math.sin(elapsed * 11);
        glow.scale(pulse, pulse);
        aura.draw(glow, 0, 2, Math.min(3, (int)(build * 4)), 1);
        glow.setColor(golden ? new Color(255, 212, 100) : new Color(187, 124, 255));
        for (int j = 0; j < 20; j++) {
            double p = (elapsed * (.64 + (j % 3) * .09) + j * .173) % 1;
            int x = (int)((17 + 10 * Math.sin(p * Math.PI) + j % 5) * (j % 2 == 0 ? -1 : 1));
            glow.fillRect(x, (int)(-4 - p * 86), 2, 2);
        }
        glow.dispose();
    }
}
