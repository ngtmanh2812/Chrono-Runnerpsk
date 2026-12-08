package chronorunner.ui;

import chronorunner.core.Game;
import chronorunner.core.GameSession;
import chronorunner.core.GameState;
import chronorunner.entity.character.CharacterFactory;
import chronorunner.util.Progress;
import chronorunner.world.TileType;

/** Shown after a boss is defeated or a 1v1 PvP duel concludes. */
public class VictoryScreen extends GameplayOverlayScreen {

    private int chapter = 1;
    private boolean pvp;
    private int pvpWinner = -1;

    public VictoryScreen(Game game) {
        super(game, Theme.VICTORY, "VỀ MENU CHÍNH");
    }

    @Override
    public void onEnter() {
        GameSession session = game.getSession();
        chapter = session.chapter;
        pvp = session.isPvp();
        pvpWinner = session.pvpWinnerIndex;

        if (pvp) {
            menu = new Menu("ĐẤU LẠI", "ĐỔI NHÂN VẬT", "VỀ MENU CHÍNH");
        } else if (session.friezaChallenge) {
            menu = new Menu("VỀ MENU CHÍNH");
        } else if (chapter >= Progress.TOTAL_CHAPTERS) {
            menu = new Menu("XEM KẾT THÚC THẬT", "VỀ MENU CHÍNH");
        } else {
            menu = new Menu("CHƯƠNG TIẾP THEO", "VỀ MENU CHÍNH");
        }
        super.onEnter();
    }

    @Override
    public void update(double dt) {
        updateMenu();
        if (menu.cancelled()) {
            game.setState(GameState.MAIN_MENU);
            return;
        }
        if (!menuConfirmed()) return;

        GameSession session = game.getSession();
        if (pvp) {
            if (menu.index() == 0) {
                game.setState(GameState.PLAYING);
            } else if (menu.index() == 1) {
                game.setState(GameState.CHARACTER_SELECT);
            } else {
                game.setState(GameState.MAIN_MENU);
            }
            return;
        }

        if (session.friezaChallenge) {
            game.setState(GameState.MAIN_MENU);
        } else if (chapter >= Progress.TOTAL_CHAPTERS) {
            if (menu.index() == 0) {
                game.setState(GameState.TRUE_ENDING);
            } else {
                game.setState(GameState.MAIN_MENU);
            }
        } else if (menu.index() == 0) {
            session.chapter = chapter + 1;
            game.setState(GameState.LEVEL_SELECT);
        } else {
            game.setState(GameState.MAIN_MENU);
        }
    }

    @Override
    protected String description() {
        if (pvp) {
            if (pvpWinner == 0) {
                return "P1 — " + CharacterFactory.nameOf(game.getSession().characterIndex[0]) + " CHIẾN THẮNG!";
            }
            if (pvpWinner == 1) {
                return "P2 — " + CharacterFactory.nameOf(game.getSession().characterIndex[1]) + " CHIẾN THẮNG!";
            }
            return "TRẬN ĐẤU HÒA K.O.!";
        }
        String boss = game.getSession().friezaChallenge ? "Black Frieza" : TileType.of(chapter).bossName;
        return boss + " đã bị đánh bại.";
    }

    @Override
    protected String subtitle() {
        if (pvp) {
            return "Một màn so tài đỉnh cao giữa các chiến binh dòng thời gian.";
        }
        if (game.getSession().friezaChallenge) return "Bạn đã vượt qua cả ba dạng Frieza.";
        return chapter >= Progress.TOTAL_CHAPTERS
                ? "Dòng thời gian đã được khôi phục." : "Một kỷ nguyên mới đang chờ bạn.";
    }

    @Override
    protected String footnote() {
        if (pvp) return "CHẾ ĐỘ ĐỐI KHÁNG 1v1 PvP";
        if (game.getSession().friezaChallenge) return "HOÀN THÀNH THỬ THÁCH FRIEZA";
        if (chapter >= Progress.TOTAL_CHAPTERS) return "ĐÃ MỞ KHÓA TRUE ENDING!";
        return "ĐÃ MỞ KHÓA: CHƯƠNG " + (chapter + 1) + " / "
                + TileType.of(chapter + 1).placeName.toUpperCase(java.util.Locale.ROOT);
    }
}
