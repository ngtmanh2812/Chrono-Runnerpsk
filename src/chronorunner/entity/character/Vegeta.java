package chronorunner.entity.character;

import java.awt.Color;

import chronorunner.combat.Attack;
import chronorunner.combat.AttackData;
import chronorunner.combat.DamageInfo;
import chronorunner.core.InputHandler;
import chronorunner.entity.Player;
import chronorunner.entity.SaiyanProjectile;
import chronorunner.entity.SkillPulse;
import chronorunner.world.CombatWorld;

/** PvP-exclusive Saiyan Prince: Big Bang Attack, Galick Gun, and Super Saiyan Final Flash. */
public class Vegeta extends Player {

    public Vegeta(int playerIndex, InputHandler input, double x, double y) {
        super(playerIndex, input, "Vegeta", x, y, keysFor(playerIndex));
        this.maxHealth = 110;
        this.health = maxHealth;
        this.moveSpeed = 365;
        this.jumpSpeed = 795;
        this.dashSpeed = 860;
        this.dashDuration = 0.14;
        this.dashCooldown = 0.48;
        this.maxJumps = 2;
        this.accentColor = new Color(186, 98, 255);
        this.skillEffectColor = new Color(255, 214, 68);
        configureSkill(0, "Big Bang Attack", 1.4, 9, 5, 12);
        configureSkill(1, "Galick Gun", 3.1, 14, 12, 16);
        configureSkill(2, "Final Flash", 8.0, 24, 14, 26);
        this.basicAttack = new Attack(new AttackData("Royal Rush", PLAYER_BASE_ATTACK_DAMAGE, 78, 52, 6, 6, 9, 125, 0));
    }

    @Override
    protected void performSkill(int slot, CombatWorld world) {
        double sx = facing >= 0 ? right() + 26 : x - 26;
        if (slot == 0) {
            // Big Bang blue energy orb
            world.addProjectile(new SaiyanProjectile(
                    sx + facing * 12, centerY() - 8,
                    facing * 720, 0, 24, 68, 68,
                    new DamageInfo(42, 290 * facing, -190, true),
                    new Color(62, 206, 255), 1.6, "vegeta_orb", "vegeta_burst", facing, 1.05).withOwner(this));
            world.shake(0.24);
        } else if (slot == 1) {
            // Galick Gun violet-gold beam + purple ground shockwave
            world.addProjectile(new SaiyanProjectile(
                    sx + facing * 24, centerY() - 8,
                    facing * 940, 0, 22, 122, 56,
                    new DamageInfo(50, 370 * facing, -230, true),
                    accentColor, 1.5, "vegeta_galick", "vegeta_burst", facing, 1.15).withOwner(this));
            world.addParticle(SaiyanProjectile.burst(centerX(), bottom() - 8, "vegeta_burst", 0.85));
            world.shake(0.34);
        } else {
            // Super Saiyan Final Flash colossal golden beam
            world.addProjectile(new SaiyanProjectile(
                    sx + facing * 34, centerY() - 10,
                    facing * 1020, 0, 32, 162, 74,
                    new DamageInfo(125, 450 * facing, -350, true, 0.8),
                    skillEffectColor, 1.8, "vegeta_beam", "vegeta_burst", facing, 1.45).withOwner(this));
            world.addParticle(SaiyanProjectile.burst(centerX(), bottom() - 10, "vegeta_burst", 1.15));
            world.addParticle(new SkillPulse(centerX(), centerY(), 220, 0.50, skillEffectColor));
            world.shake(0.55);
        }
    }

    @Override
    public String characterId() {
        return "vegeta";
    }
}
