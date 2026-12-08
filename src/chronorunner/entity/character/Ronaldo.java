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

/** Footballer: fast footwork, flaming golden power shots and an explosive Siuu Bicycle Kick. */
public class Ronaldo extends Player {

    public Ronaldo(int playerIndex, InputHandler input, double x, double y) {
        super(playerIndex, input, "Ronaldo", x, y, keysFor(playerIndex));
        this.maxHealth = 85;
        this.health = maxHealth;
        this.moveSpeed = 420;
        this.jumpSpeed = 800;
        this.dashSpeed = 950;
        this.dashDuration = 0.13;
        this.dashCooldown = 0.38;
        this.maxJumps = 2;
        this.accentColor = new Color(255, 212, 72);
        this.skillEffectColor = new Color(255, 184, 54);
        configureSkill(0, "Power Shot", 1.1, 8, 4, 12);
        configureSkill(1, "Step-over Burst", 3.0, 12, 15, 18);
        configureSkill(2, "Siuu Bicycle Kick", 8.0, 24, 12, 30);
        // Fastest: 5f wind-up, 6f active (frames 5-10), 7f recovery.
        this.basicAttack = new Attack(new AttackData("Quick Kick", PLAYER_BASE_ATTACK_DAMAGE, 72, 46, 5, 6, 7, 100, 0));
    }

    @Override
    protected void performSkill(int slot, CombatWorld world) {
        double sx = facing >= 0 ? right() + 20 : x - 20;
        if (slot == 0) {
            // Blazing golden football Power Shot
            world.addProjectile(new SaiyanProjectile(
                    sx + facing * 14, centerY() - 6,
                    facing * 880, 0, 18, 72, 54,
                    new DamageInfo(40, 360 * facing, -220, true),
                    accentColor, 1.75, "ronaldo_ball", "ronaldo_burst", facing, 1.05).withOwner(this));
            world.shake(0.22);
        } else if (slot == 1) {
            // High-speed Step-over Burst dash + golden crescent kick slash
            startSkillDash(0.25);
            double hx = facing >= 0 ? x : x - 108;
            addSkillHitbox(world, new Hitbox(new Rect(hx, y - 6, width + 108, height + 12),
                    new DamageInfo(45, 430 * facing, -220, true), 0.25, true, this, true));
            world.addProjectile(new SaiyanProjectile(
                    sx + facing * 16, centerY() - 6,
                    facing * 820, 0, 20, 68, 68,
                    new DamageInfo(20, 260 * facing, -180, true),
                    skillEffectColor, 0.9, "ronaldo_slash", "ronaldo_burst", facing, 0.95).withOwner(this));
            world.addParticle(new SkillPulse(centerX(), bottom() - 6, 95, 0.28, skillEffectColor));
            world.shake(0.28);
        } else {
            // Siuu Bicycle Kick: colossal golden laser beam + fiery football burst
            world.addProjectile(new SaiyanProjectile(
                    sx + facing * 30, centerY() - 10,
                    facing * 1020, 0, 30, 152, 70,
                    new DamageInfo(120, 440 * facing, -320, true),
                    accentColor, 1.85, "ronaldo_beam", "ronaldo_burst", facing, 1.38).withOwner(this));
            world.addParticle(SaiyanProjectile.burst(centerX(), bottom() - 10, "ronaldo_burst", 1.15));
            world.addParticle(new SkillPulse(centerX(), bottom() - 8, 190, 0.50, accentColor));
            world.shake(0.48);
        }
    }

    @Override
    public String characterId() {
        return "ronaldo";
    }
}
