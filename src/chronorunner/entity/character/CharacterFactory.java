package chronorunner.entity.character;

import java.awt.Color;

import chronorunner.core.InputHandler;
import chronorunner.entity.Player;

/**
 * Builds playable characters.
 * Indices 0..2 are available in all modes.
 * Indices 3..9 (Son Goku, Vegeta, IShowSpeed, Asuna Yuuki, Frieza, Luffy, Naruto)
 * are exclusive to 1v1 PvP.
 */
public final class CharacterFactory {

    public static final int CAMPAIGN_COUNT = 3;
    public static final String[] NAMES = {
            "Phan Sĩ Kiên", "Ronaldo", "Độ Mixi", "Son Goku", "Vegeta",
            "IShowSpeed", "Asuna Yuuki", "Frieza", "Luffy", "Naruto"
    };

    private CharacterFactory() {
    }

    /** Number of selectable fighters for the active mode (10 in 1v1 PvP, 3 in 1P/2P Co-op). */
    public static int rosterCount(boolean pvpMode) {
        return pvpMode ? NAMES.length : CAMPAIGN_COUNT;
    }

    public static Player create(int index, int playerIndex, InputHandler input, double x, double y) {
        switch (index) {
            case 1: return new Ronaldo(playerIndex, input, x, y);
            case 2: return new DoMixi(playerIndex, input, x, y);
            case 3: return new SonGoku(playerIndex, input, x, y);
            case 4: return new Vegeta(playerIndex, input, x, y);
            case 5: return new IShowSpeed(playerIndex, input, x, y);
            case 6: return new AsunaYuuki(playerIndex, input, x, y);
            case 7: return new FriezaFighter(playerIndex, input, x, y);
            case 8: return new Luffy(playerIndex, input, x, y);
            case 9: return new Naruto(playerIndex, input, x, y);
            default: return new PhanSiKien(playerIndex, input, x, y);
        }
    }

    public static String nameOf(int index) {
        return NAMES[Math.max(0, Math.min(NAMES.length - 1, index))];
    }

    public static String roleOf(int index) {
        switch (index) {
            case 1: return "SÁT THỦ TỐC ĐỘ";
            case 2: return "ĐẤU SĨ HẠNG NẶNG";
            case 3: return "CHIẾN BINH SAIYAN";
            case 4: return "HOÀNG TỬ SAIYAN";
            case 5: return "TIA CHỚP RỰC LỬA";
            case 6: return "TIA CHỚP KIẾM SĨ";
            case 7: return "ĐẠI ĐẾ VŨ TRỤ";
            case 8: return "VUA HẢI TẶC";
            case 9: return "HOKAGE TƯƠNG LAI";
            default: return "KIẾM SĨ THỜI GIAN";
        }
    }

    public static String skinOf(int index) {
        switch (index) {
            case 1: return "Cầu thủ bóng đá\nTốc độ, sút mạnh";
            case 2: return "Streamer sóng âm\nChậm, HP cao";
            case 3: return "Chiến binh Saiyan\nKamehameha, Spirit Bomb";
            case 4: return "Hoàng tử Saiyan\nGalick Gun, Final Flash";
            case 5: return "Streamer siêu tốc\nFlaming Volley, Siuuu Overdrive";
            case 6: return "Kiếm sĩ SAO\nShooting Star, Mother's Rosario";
            case 7: return "Đại đế vũ trụ\nDeath Beam, Death Ball";
            case 8: return "Thuyền trưởng Mũ Rơm\nRed Hawk, King Kong Gun";
            case 9: return "Nhẫn giả Làng Lá\nRasengan, Rasenshuriken";
            default: return "Kiếm sĩ thời gian\nCân bằng, đánh xa";
        }
    }

    public static String skillOf(int index) {
        switch (index) {
            case 1: return "Siuu Bicycle Kick";
            case 2: return DoMixi.CALL_SKILL_NAME;
            case 3: return "Spirit Bomb";
            case 4: return "Final Flash";
            case 5: return "Siuuu Overdrive";
            case 6: return "Mother's Rosario";
            case 7: return "Death Ball";
            case 8: return "King Kong Gun";
            case 9: return "Rasenshuriken";
            default: return "Timeline Break";
        }
    }

    public static String[] skillsOf(int index) {
        switch (index) {
            case 1: return new String[]{"U Power Shot", "I Step-over Burst", "O Siuu Bicycle Kick"};
            case 2: return new String[]{"U " + DoMixi.JAR_SKILL_NAME, "I " + DoMixi.SMOKE_SKILL_NAME, "O " + DoMixi.CALL_SKILL_NAME};
            case 3: return new String[]{"U Ki Blast Volley", "I Kamehameha", "O Spirit Bomb"};
            case 4: return new String[]{"U Big Bang Attack", "I Galick Gun", "O Final Flash"};
            case 5: return new String[]{"U Bark Shockwave", "I Flaming Volley", "O Siuuu Overdrive"};
            case 6: return new String[]{"U Shooting Star", "I Linear Blitz", "O Mother's Rosario"};
            case 7: return new String[]{"U Death Beam", "I Tail Slam", "O Death Ball"};
            case 8: return new String[]{"U Jet Pistol", "I Red Hawk", "O King Kong Gun"};
            case 9: return new String[]{"U Shadow Clone", "I Rasengan", "O Rasenshuriken"};
            default: return new String[]{"U Chrono Shot", "I Time Slash", "O Timeline Break"};
        }
    }

    /** Display-only stat bars: {HP, Damage, Speed} each out of 10. */
    public static int[] statsOf(int index) {
        switch (index) {
            case 1: return new int[]{4, 6, 10};
            case 2: return new int[]{10, 6, 3};
            case 3: return new int[]{7, 9, 8};
            case 4: return new int[]{7, 10, 8};
            case 5: return new int[]{6, 8, 10};
            case 6: return new int[]{6, 9, 10};
            case 7: return new int[]{8, 10, 9};
            case 8: return new int[]{8, 9, 8};
            case 9: return new int[]{7, 9, 9};
            default: return new int[]{6, 6, 6};
        }
    }

    /** Sprite id for a selection index; matches {@link Player#characterId()}. */
    public static String idOf(int index) {
        switch (index) {
            case 1: return "ronaldo";
            case 2: return "do_mixi";
            case 3: return "son_goku";
            case 4: return "vegeta";
            case 5: return "ishowspeed";
            case 6: return "asuna_yuuki";
            case 7: return "frieza";
            case 8: return "luffy";
            case 9: return "naruto";
            default: return "phan_si_kien";
        }
    }

    public static Color colorOf(int index) {
        switch (index) {
            case 1: return new Color(255, 68, 86);
            case 2: return new Color(255, 152, 42);
            case 3: return new Color(255, 138, 34);
            case 4: return new Color(178, 92, 255);
            case 5: return new Color(255, 76, 48);
            case 6: return new Color(255, 118, 206);
            case 7: return new Color(212, 92, 255);
            case 8: return new Color(242, 66, 56);
            case 9: return new Color(255, 152, 38);
            default: return new Color(42, 214, 255);
        }
    }
}
