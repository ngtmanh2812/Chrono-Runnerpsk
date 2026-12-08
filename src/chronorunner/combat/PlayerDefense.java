package chronorunner.combat;

/**
 * Per-player, one-hit guard with Perfect Parry support.
 * Blocking within the first 0.15s triggers a Perfect Parry (slow-motion, +25 EN, attacker stun).
 */
public final class PlayerDefense {
    public static final double BLOCK_DURATION_SECONDS = 0.5;
    public static final double PERFECT_PARRY_WINDOW = 0.15;
    public static final double BLOCK_COOLDOWN_SECONDS = 2.0;
    private static final double IMPACT_SECONDS = 0.18;
    private static final double PERFECT_FLASH_SECONDS = 0.42;
    private static final double EPS = 1e-9;

    private double remaining;
    private double cooldown;
    private double impact;
    private double perfectFlash;
    private boolean lastAbsorbWasPerfect;

    public boolean activate() {
        if (isBlocking() || cooldown > 0) return false;
        remaining = BLOCK_DURATION_SECONDS;
        cooldown = BLOCK_COOLDOWN_SECONDS;
        lastAbsorbWasPerfect = false;
        return true;
    }

    public void update(double dt) {
        remaining = tick(remaining, dt);
        cooldown = tick(cooldown, dt);
        impact = tick(impact, dt);
        perfectFlash = tick(perfectFlash, dt);
    }

    private static double tick(double timer, double dt) {
        return timer - dt < EPS ? 0 : timer - dt;
    }

    /** Called only after the player's dead/invulnerable checks. */
    public boolean absorb(DamageInfo hit) {
        return absorb(hit, false);
    }

    /** Absorbs an incoming hit; in PvP mode, hits originating from another player are also blockable. */
    public boolean absorb(DamageInfo hit, boolean allowPlayerHits) {
        if (!isBlocking() || hit == null || hit.amount <= 0) return false;
        if (hit.fromPlayer && !allowPlayerHits) return false;
        double elapsed = BLOCK_DURATION_SECONDS - remaining;
        lastAbsorbWasPerfect = elapsed <= PERFECT_PARRY_WINDOW + EPS;
        remaining = 0;
        impact = IMPACT_SECONDS;
        if (lastAbsorbWasPerfect) {
            perfectFlash = PERFECT_FLASH_SECONDS;
            cooldown = 0;
        }
        return true;
    }

    /** Returns true once if the most recent block was a Perfect Parry. */
    public boolean consumePerfectParry() {
        boolean result = lastAbsorbWasPerfect;
        lastAbsorbWasPerfect = false;
        return result;
    }

    /** Ends a stance on death or round end without making its cooldown reusable. */
    public void cancel() {
        remaining = 0;
        impact = 0;
        perfectFlash = 0;
        lastAbsorbWasPerfect = false;
    }

    public boolean isBlocking() { return remaining > 0; }
    /** True while inside the 0.15s Perfect Parry opening window. */
    public boolean isInPerfectWindow() {
        return isBlocking() && (BLOCK_DURATION_SECONDS - remaining) <= PERFECT_PARRY_WINDOW + EPS;
    }
    /** Read-only visual progress through the existing guard window. */
    public double blockProgress() { return 1 - remaining / BLOCK_DURATION_SECONDS; }
    public double cooldownRemaining() { return cooldown; }
    public double cooldownRatio() { return 1 - cooldown / BLOCK_COOLDOWN_SECONDS; }
    public boolean isImpactVisible() { return impact > 0; }
    public boolean isPerfectFlashVisible() { return perfectFlash > 0; }
}
