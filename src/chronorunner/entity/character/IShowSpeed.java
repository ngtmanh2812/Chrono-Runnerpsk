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

/** PvP-exclusive hyper-speed striker: Bark Shockwave, Flaming Volley, and Siuuu Overdrive. */
public class IShowSpeed extends Player {

    public IShowSpeed(int playerIndex, InputHandler input, double x, double y) {
        super(playerIndex, input, "IShowSpeed", x, y, keysFor(playerIndex));
        this.maxHealth = 105;
        this.health = maxHealth;
        this.moveSpeed = 415;
        this.jumpSpeed = 815;
        this.dashSpeed = 930;
        this.dashDuration = 0.14;
        this.dashCooldown = 0.42;
        this.maxJumps = 2;
        this.accentColor = new Color(255, 86, 56);
        this.skillEffectColor = new Color(255, 196, 62);
        configureSkill(0, "Bark Shockwave", 1.3, 8, 5, 11);
        configureSkill(1, "Flaming Volley", 3.0, 14, 12, 15);
        configureSkill(2, "Siuuu Overdrive", 8.0, 22, 14, 26);
        this.basicAttack = new Attack(new AttackData("Speed Jab", PLAYER_BASE_ATTACK_DAMAGE, 76, 50, 6, 6, 8, 115, 0));
    }

    @Override
    protected void performSkill(int slot, CombatWorld world) {
        double sx = facing >= 0 ? right() + 24 : x - 24;
        if (slot == 0) {
            // Sonic bark red-gold shock beam
            world.addProjectile(new SaiyanProjectile(
                    sx + facing * 18, centerY() - 8,
                    facing * 860, 0, 20, 106, 52,
                    new DamageInfo(38, 280 * facing, -170, true),
                    accentColor, 1.3, "speed_beam", "speed_burst", facing, 1.0).withOwner(this));
            world.shake(0.22);
        } else if (slot == 1) {
            // Blazing flaming football kick
            world.addProjectile(new SaiyanProjectile(
                    sx + facing * 12, centerY() - 6,
                    facing * 790, 0, 26, 74, 74,
                    new DamageInfo(48, 360 * facing, -240, true),
                    skillEffectColor, 1.7, "speed_orb", "speed_burst", facing, 1.1).withOwner(this));
            world.addParticle(new SkillPulse(centerX(), bottom() - 8, 110, 0.28, accentColor));
            world.shake(0.32);
        } else {
            // Fiery lightning-speed blitz + colossal crimson-gold blast
            startSkillDash(0.24);
            double hx = facing >= 0 ? x : x - 120;
            addSkillHitbox(world, new Hitbox(new Rect(hx, y - 10, width + 120, height + 20),
                    new DamageInfo(55, 360 * facing, -260, true), 0.24, true, this, true));
            world.addProjectile(new SaiyanProjectile(
                    sx + facing * 30, centerY() - 8,
                    facing * 980, 0, 32, 156, 72,
                    new DamageInfo(85, 440 * facing, -350, true, 0.8),
                    accentColor, 1.7, "speed_beam", "speed_burst", facing, 1.45).withOwner(this));
            world.addParticle(SaiyanProjectile.burst(centerX(), bottom() - 8, "speed_burst", 1.15));
            world.addParticle(new SkillPulse(centerX(), centerY(), 210, 0.48, skillEffectColor));
            world.shake(0.55);
        }
    }

    @Override
    public String characterId() {
        return "ishowspeed";
    }
}
