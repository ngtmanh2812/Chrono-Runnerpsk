package chronorunner.core;

/** Mutable data describing the run currently being played (not persisted). */
public class GameSession {

    public enum Mode { SOLO_1P, COOP_2P, PVP_1V1 }

    public Mode mode = Mode.SOLO_1P;
    public int playerCount = 1;
    public int chapter = 1;
    public boolean friezaChallenge;
    /** Winner index (0 = P1, 1 = P2, -1 = none/draw) in 1v1 PvP matches. */
    public int pvpWinnerIndex = -1;
    /** Selected character index per player slot, in roster order. */
    public final int[] characterIndex = {0, 2};

    public boolean isPvp() {
        return mode == Mode.PVP_1V1;
    }

    public boolean isCoop() {
        return mode == Mode.COOP_2P;
    }

    public void setMode(Mode next) {
        this.mode = next == null ? Mode.SOLO_1P : next;
        this.playerCount = this.mode == Mode.SOLO_1P ? 1 : 2;
    }

    public void resetForNewRun() {
        chapter = 1;
        friezaChallenge = false;
        pvpWinnerIndex = -1;
        characterIndex[0] = 0;
        characterIndex[1] = 2;
    }
}
