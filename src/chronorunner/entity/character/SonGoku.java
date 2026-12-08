package chronorunner.entity.character;

import java.awt.Color;

import chronorunner.combat.Attack;
import chronorunner.combat.AttackData;
import chronorunner.combat.DamageInfo;
import chronorunner.core.InputHandler;
import chronorunner.entity.Player;
import chronorunner.entity.Projectile;
import chronorunner.entity.SaiyanProjectile;
import chronorunner.entity.SkillPulse;
import chronorunner.world.CombatWorld;

/** PvP-exclusive Saiyan fighter: Ki Volley, Kamehameha beam, and Super Saiyan Spirit Bomb. */
public class SonGoku extends Player {

    public SonGoku(int playerIndex, InputHandler input, double x, double y) {
        super(playerIndex, input, "Son Goku", x, y, keysFor(playerIndex));
        this.maxHealth = 115;
        this.health = maxHealth;
        this.moveSpeed = 375;
        this.jumpSpeed = 805;
        this.dashSpeed = 870;
        this.dashDuration = 0.14;
        this.dashCooldown = 0.46;
        this.maxJumps = 2;
        this.accentColor = new Color(255, 152, 42);
        this.skillEffectColor = new Color(56, 212, 255);
        configureSkill(0, "Ki Blast Volley", 1.3, 8, 5, 11);
        configureSkill(1, "Kamehameha", 3.2, 15, 12, 16);
        configureSkill(2, "Spirit Bomb", 8.0, 24, 14, 26);
        this.basicAttack = new Attack(new AttackData("Dragon Fist", PLAYER_BASE_ATTACK_DAMAGE, 78, 52, 7, 6, 9, 115, 0));
    }

    @Override
    protected void performSkill(int slot, CombatWorld world) {
        double sx = facing >= 0 ? right() + 26 : x - 26;
        if (slot == 0) {
            // 3 rapid golden Ki fireballs using the new Goku Ki FX
            for (int i = -1; i <= 1; i++) {
                double vy = i * 95.0;
                world.addProjectile(new SaiyanProjectile(
                        sx, centerY() - 8 + i * 8,
                        facing * 800, vy, 12, 46, 28,
                        new DamageInfo(18, 175 * facing, -120, true),
                        new Color(255, 212, 72), 1.35, "goku_ki", "goku_burst", facing, 0.95).withOwner(this));
            }
            world.shake(0.18);
        } else if (slot == 1) {
            // Piercing blue Kamehameha beam
            world.addProjectile(new SaiyanProjectile(
                    sx + facing * 24, centerY() - 8,
                    facing * 920, 0, 22, 118, 56,
                    new DamageInfo(50, 360 * facing, -220, true),
                    skillEffectColor, 1.5, "goku_beam", "goku_burst", facing, 1.15).withOwner(this));
            world.addParticle(new SkillPulse(centerX(), centerY(), 110, 0.30, skillEffectColor));
            world.shake(0.32);
        } else {
            // Super Saiyan Spirit Bomb
            world.addProjectile(new SaiyanProjectile(
                    sx + facing * 18, centerY() - 14,
                    facing * 520, 0, 34, 88, 88,
                    new DamageInfo(125, 420 * facing, -360, true, 0.9),
                    skillEffectColor, 2.2, "goku_orb", "goku_burst", facing, 1.35).withOwner(this));
            world.addParticle(SaiyanProjectile.burst(centerX(), bottom() - 10, "goku_burst", 1.0));
            world.addParticle(new SkillPulse(centerX(), centerY(), 210, 0.50, new Color(255, 224, 92)));
            world.shake(0.52);
        }
    }

    @Override
    public String characterId() {
        return "son_goku";
    }
}
