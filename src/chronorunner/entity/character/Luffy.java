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

/** PvP-exclusive Straw Hat Captain: Jet Pistol, Red Hawk, and King Kong Gun. */
public class Luffy extends Player {

    public Luffy(int playerIndex, InputHandler input, double x, double y) {
        super(playerIndex, input, "Luffy", x, y, keysFor(playerIndex));
        this.maxHealth = 120;
        this.health = maxHealth;
        this.moveSpeed = 385;
        this.jumpSpeed = 815;
        this.dashSpeed = 900;
        this.dashDuration = 0.14;
        this.dashCooldown = 0.44;
        this.maxJumps = 2;
        this.accentColor = new Color(242, 66, 56);
        this.skillEffectColor = new Color(255, 166, 52);
        configureSkill(0, "Jet Pistol", 1.2, 7, 5, 10);
        configureSkill(1, "Red Hawk", 3.0, 13, 12, 15);
        configureSkill(2, "King Kong Gun", 8.0, 22, 14, 25);
        this.basicAttack = new Attack(new AttackData("Gomu Pistol", PLAYER_BASE_ATTACK_DAMAGE, 84, 52, 6, 6, 9, 120, 0));
    }

    @Override
    protected void performSkill(int slot, CombatWorld world) {
        double sx = facing >= 0 ? right() + 26 : x - 26;
        if (slot == 0) {
            // High-speed Gear 2 Haki shock punch
            world.addProjectile(new SaiyanProjectile(
                    sx + facing * 18, centerY() - 8,
                    facing * 980, 0, 18, 96, 48,
                    new DamageInfo(40, 290 * facing, -170, true),
                    accentColor, 1.2, "luffy_jet", "luffy_burst", facing, 1.05).withOwner(this));
            world.shake(0.24);
        } else if (slot == 1) {
            // Blazing Haki Red Hawk lunge + fiery fist projectile
            startSkillDash(0.20);
            double hx = facing >= 0 ? x : x - 110;
            addSkillHitbox(world, new Hitbox(new Rect(hx, y - 8, width + 110, height + 16),
                    new DamageInfo(26, 320 * facing, -200, true), 0.20, true, this, true));
            world.addProjectile(new SaiyanProjectile(
                    sx + facing * 24, centerY() - 8,
                    facing * 900, 0, 24, 120, 56,
                    new DamageInfo(36, 370 * facing, -240, true),
                    skillEffectColor, 1.45, "luffy_hawk", "luffy_burst", facing, 1.15).withOwner(this));
            world.addParticle(new SkillPulse(centerX(), centerY(), 115, 0.28, skillEffectColor));
            world.shake(0.36);
        } else {
            // Colossal Conqueror's Haki King Kong Gun shock sphere
            world.addProjectile(new SaiyanProjectile(
                    sx + facing * 20, centerY() - 12,
                    facing * 560, 0, 34, 94, 94,
                    new DamageInfo(125, 460 * facing, -370, true, 0.9),
                    accentColor, 2.1, "luffy_haki", "luffy_burst", facing, 1.40).withOwner(this));
            world.addParticle(SaiyanProjectile.burst(centerX(), bottom() - 10, "luffy_burst", 1.2));
            world.addParticle(new SkillPulse(centerX(), centerY(), 220, 0.50, accentColor));
            world.shake(0.56);
        }
    }

    @Override
    public String characterId() {
        return "luffy";
    }
}
