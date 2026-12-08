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

/** PvP-exclusive Konoha Ninja: Shadow Clone, Rasengan, and Wind-Style Rasenshuriken. */
public class Naruto extends Player {

    public Naruto(int playerIndex, InputHandler input, double x, double y) {
        super(playerIndex, input, "Naruto", x, y, keysFor(playerIndex));
        this.maxHealth = 115;
        this.health = maxHealth;
        this.moveSpeed = 395;
        this.jumpSpeed = 815;
        this.dashSpeed = 910;
        this.dashDuration = 0.14;
        this.dashCooldown = 0.43;
        this.maxJumps = 2;
        this.accentColor = new Color(255, 146, 36);
        this.skillEffectColor = new Color(62, 208, 255);
        configureSkill(0, "Shadow Clone", 1.3, 7, 6, 10);
        configureSkill(1, "Rasengan", 3.0, 12, 13, 15);
        configureSkill(2, "Rasenshuriken", 8.0, 22, 14, 25);
        this.basicAttack = new Attack(new AttackData("Uzumaki Combo", PLAYER_BASE_ATTACK_DAMAGE, 78, 52, 6, 6, 8, 115, 0));
    }

    @Override
    protected void performSkill(int slot, CombatWorld world) {
        double sx = facing >= 0 ? right() + 24 : x - 24;
        if (slot == 0) {
            // Shadow Clone poof + wind crescent slash strike
            world.addParticle(SaiyanProjectile.burst(centerX() - facing * 18, centerY(), "naruto_smoke", 0.95));
            startSkillDash(0.18);
            double hx = facing >= 0 ? x : x - 96;
            addSkillHitbox(world, new Hitbox(new Rect(hx, y - 6, width + 96, height + 12),
                    new DamageInfo(22, 240 * facing, -160, true), 0.18, true, this, true));
            world.addProjectile(new SaiyanProjectile(
                    sx + facing * 14, centerY() - 6,
                    facing * 860, 0, 20, 68, 72,
                    new DamageInfo(26, 260 * facing, -170, true),
                    skillEffectColor, 1.15, "naruto_slash", "naruto_smoke", facing, 1.0).withOwner(this));
            world.shake(0.22);
        } else if (slot == 1) {
            // Swirling blue Rasengan dash + sphere projectile
            startSkillDash(0.20);
            double hx = facing >= 0 ? x : x - 108;
            addSkillHitbox(world, new Hitbox(new Rect(hx, y - 8, width + 108, height + 16),
                    new DamageInfo(24, 300 * facing, -210, true), 0.20, true, this, true));
            world.addProjectile(new SaiyanProjectile(
                    sx + facing * 14, centerY() - 8,
                    facing * 780, 0, 26, 76, 76,
                    new DamageInfo(38, 360 * facing, -240, true),
                    skillEffectColor, 1.55, "naruto_rasengan", "naruto_burst", facing, 1.10).withOwner(this));
            world.addParticle(new SkillPulse(centerX(), centerY(), 115, 0.28, skillEffectColor));
            world.shake(0.34);
        } else {
            // Wind-Style: Rasenshuriken massive spinning cyclone blade
            world.addProjectile(new SaiyanProjectile(
                    sx + facing * 22, centerY() - 10,
                    facing * 720, 0, 34, 108, 96,
                    new DamageInfo(125, 440 * facing, -360, true, 0.95),
                    skillEffectColor, 2.0, "naruto_shuriken", "naruto_burst", facing, 1.38).withOwner(this));
            world.addParticle(SaiyanProjectile.burst(centerX(), bottom() - 8, "naruto_burst", 1.15));
            world.addParticle(new SkillPulse(centerX(), centerY(), 220, 0.50, skillEffectColor));
            world.shake(0.55);
        }
    }

    @Override
    public String characterId() {
        return "naruto";
    }
}
