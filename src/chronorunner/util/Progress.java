package chronorunner.util;

/** Persistent player progress and options. */
public class Progress {

    public static final int TOTAL_CHAPTERS = 2;

    private int unlockedChapters = 1;
    private boolean screenShake = true;
    /** True = Laptop split-keyboard for 2P (P1 left half, P2 Arrows + I/J/K/L/U/O); False = Classic + Numpad/Alt. */
    private boolean p2LaptopKeys = false;
    private boolean trueEndingUnlocked = false;

    public int getUnlockedChapters() {
        return unlockedChapters;
    }

    public void unlockThrough(int chapter) {
        unlockedChapters = Math.max(unlockedChapters, Collision.clampInt(chapter, 1, TOTAL_CHAPTERS));
    }

    public boolean isUnlocked(int chapter) {
        return chapter <= unlockedChapters;
    }

    public boolean isScreenShake() {
        return screenShake;
    }

    public void setScreenShake(boolean value) {
        this.screenShake = value;
    }

    public boolean isP2LaptopKeys() {
        return p2LaptopKeys;
    }

    public void setP2LaptopKeys(boolean value) {
        this.p2LaptopKeys = value;
    }

    public boolean isTrueEndingUnlocked() {
        return trueEndingUnlocked;
    }

    public void setTrueEndingUnlocked(boolean value) {
        this.trueEndingUnlocked = value;
    }
}
