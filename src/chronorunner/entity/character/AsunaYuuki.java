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

/** PvP-exclusive Lightning Flash rapier fencer: Shooting Star, Linear Blitz, and Mother's Rosario. */
public class AsunaYuuki extends Player {

    public AsunaYuuki(int playerIndex, InputHandler input, double x, double y) {
        super(playerIndex, input, "Asuna Yuuki", x, y, keysFor(playerIndex));
        this.maxHealth = 105;
        this.health = maxHealth;
        this.moveSpeed = 405;
        this.jumpSpeed = 810;
        this.dashSpeed = 910;
        this.dashDuration = 0.14;
        this.dashCooldown = 0.42;
        this.maxJumps = 2;
        this.accentColor = new Color(255, 118, 206);
        this.skillEffectColor = new Color(128, 232, 255);
        configureSkill(0, "Shooting Star", 1.2, 7, 5, 10);
        configureSkill(1, "Linear Blitz", 2.9, 12, 13, 15);
        configureSkill(2, "Mother's Rosario", 8.0, 22, 14, 24);
        this.basicAttack = new Attack(new AttackData("Flash Thrust", PLAYER_BASE_ATTACK_DAMAGE, 82, 48, 5, 6, 8, 110, 0));
    }

    @Override
    protected void performSkill(int slot, CombatWorld world) {
        double sx = facing >= 0 ? right() + 26 : x - 26;
        if (slot == 0) {
            // Piercing pink-cyan rapier laser thrust
            world.addProjectile(new SaiyanProjectile(
                    sx + facing * 18, centerY() - 8,
                    facing * 940, 0, 18, 114, 48,
                    new DamageInfo(40, 260 * facing, -160, true),
                    accentColor, 1.35, "asuna_beam", "asuna_burst", facing, 1.05).withOwner(this));
            world.shake(0.20);
        } else if (slot == 1) {
            // Lightning dash rapier cleave + starry slash vortex
            startSkillDash(0.22);
            double hx = facing >= 0 ? x : x - 118;
            addSkillHitbox(world, new Hitbox(new Rect(hx, y - 6, width + 118, height + 12),
                    new DamageInfo(46, 340 * facing, -220, true), 0.22, true, this, true));
            world.addProjectile(new SaiyanProjectile(
                    sx + facing * 14, centerY() - 6,
                    facing * 690, 0, 24, 72, 72,
                    new DamageInfo(24, 220 * facing, -180, true),
                    skillEffectColor, 1.2, "asuna_orb", "asuna_burst", facing, 0.95).withOwner(this));
            world.addParticle(new SkillPulse(centerX(), centerY(), 115, 0.28, accentColor));
            world.shake(0.30);
        } else {
            // Mother's Rosario: massive starry rose-violet vortex + crystal shatter burst
            world.addProjectile(new SaiyanProjectile(
                    sx + facing * 22, centerY() - 10,
                    facing * 640, 0, 34, 96, 96,
                    new DamageInfo(125, 420 * facing, -350, true, 0.9),
                    accentColor, 2.0, "asuna_orb", "asuna_burst", facing, 1.38).withOwner(this));
            world.addParticle(SaiyanProjectile.burst(centerX(), bottom() - 8, "asuna_burst", 1.15));
            world.addParticle(new SkillPulse(centerX(), centerY(), 220, 0.50, accentColor));
            world.shake(0.52);
        }
    }

    @Override
    public String characterId() {
        return "asuna_yuuki";
    }
}
