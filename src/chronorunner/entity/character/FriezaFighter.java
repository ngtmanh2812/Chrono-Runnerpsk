package chronorunner.entity.character;

import java.awt.Color;

import chronorunner.combat.Attack;
import chronorunner.combat.AttackData;
import chronorunner.combat.DamageInfo;
import chronorunner.combat.Hitbox;
import chronorunner.core.InputHandler;
import chronorunner.entity.Player;
import chronorunner.entity.SaiyanProjectile;
import chronorunner.entity.SkillPulse;
import chronorunner.util.Rect;
import chronorunner.world.CombatWorld;

/** Playable Frieza: Death Beam, Tail Slam, and Death Ball. */
public class FriezaFighter extends Player {
    private static final int DEATH_BALL_SIZE = 92;

    public FriezaFighter(int playerIndex, InputHandler input, double x, double y) {
        super(playerIndex, input, "Frieza", x, y, keysFor(playerIndex));
        this.maxHealth = 120;
        this.health = maxHealth;
        this.moveSpeed = 385;
        this.jumpSpeed = 815;
        this.dashSpeed = 900;
        this.dashDuration = 0.14;
        this.dashCooldown = 0.44;
        this.maxJumps = 2;
        this.accentColor = new Color(212, 92, 255);
        this.skillEffectColor = new Color(255, 118, 244);
        configureSkill(0, "Death Beam", 1.2, 7, 5, 10);
        configureSkill(1, "Tail Slam", 2.9, 12, 12, 15);
        configureSkill(2, "Death Ball", 8.0, 22, 14, 25);
        this.basicAttack = new Attack(new AttackData("Emperor Strike", PLAYER_BASE_ATTACK_DAMAGE, 80, 52, 6, 6, 9, 120, 0));
    }

    @Override
    protected void performSkill(int slot, CombatWorld world) {
        double sx = facing >= 0 ? right() + 24 : x - 24;
        if (slot == 0) {
            // Fast piercing violet Death Beam
            world.addProjectile(new SaiyanProjectile(
                    sx + facing * 22, centerY() - 10,
                    facing * 1020, 0, 16, 116, 38,
                    new DamageInfo(38, 260 * facing, -150, true),
                    skillEffectColor, 1.35, "frieza_beam", "frieza_burst", facing, 1.15).withOwner(this));
            world.shake(0.22);
        } else if (slot == 1) {
            // High-speed blitz + heavy tail slam shockwave
            startSkillDash(0.22);
            double hx = facing >= 0 ? x : x - 122;
            addSkillHitbox(world, new Hitbox(new Rect(hx, y - 10, width + 122, height + 20),
                    new DamageInfo(50, 380 * facing, -260, true), 0.22, true, this, true));
            world.addParticle(SaiyanProjectile.burst(centerX() + facing * 34, bottom() - 8, "frieza_burst", 0.95));
            world.addParticle(new SkillPulse(centerX(), centerY(), 115, 0.28, accentColor));
            world.shake(0.35);
        } else {
            // Colossal black-purple Death Ball
            double ballY = bottom() - DEATH_BALL_SIZE / 2.0 - 4;
            world.addProjectile(new SaiyanProjectile(
                    sx + facing * 18, ballY,
                    facing * 540, 0, 34, DEATH_BALL_SIZE, DEATH_BALL_SIZE,
                    new DamageInfo(125, 440 * facing, -360, true, 0.95),
                    accentColor, 2.2, "frieza_orb", "frieza_burst", facing, 1.40).withOwner(this));
            world.addParticle(SaiyanProjectile.burst(centerX(), bottom() - 10, "frieza_burst", 1.15));
            world.addParticle(new SkillPulse(centerX(), centerY(), 220, 0.50, accentColor));
            world.shake(0.55);
        }
    }

    @Override
    public String characterId() {
        return "frieza";
    }
}
