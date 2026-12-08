import java.awt.event.KeyEvent;
import java.lang.reflect.Field;
import java.util.List;

import chronorunner.combat.DamageInfo;
import chronorunner.core.Game;
import chronorunner.core.GameSession;
import chronorunner.core.GameState;
import chronorunner.entity.Projectile;
import chronorunner.ui.PlayScreen;

/** Two keyboard inputs delivered in the same tick, including during impact freeze. */
public final class PvpInputCheck {
    public static void main(String[] args) throws Exception {
        Game game = MenuFlowCheck.game();
        game.getSession().setMode(GameSession.Mode.PVP_1V1);
        game.getSession().characterIndex[1] = 1;
        game.setState(GameState.PLAYING);
        MenuFlowCheck.press(game, KeyEvent.VK_TAB); // Skip pre-match dialogue.
        PlayScreen screen = (PlayScreen) game.screen(GameState.PLAYING);
        var left = screen.players().get(0);
        var right = screen.players().get(1);

        Field hitstop = PlayScreen.class.getDeclaredField("hitstopTimer");
        hitstop.setAccessible(true);
        hitstop.setDouble(screen, 2.0 / 60);
        MenuFlowCheck.press(game, KeyEvent.VK_W, KeyEvent.VK_NUMPAD0);
        MenuFlowCheck.check(left.grounded && right.grounded, "Both players should stay still during hitstop");
        for (int i = 0; i < 3; i++) MenuFlowCheck.press(game);
        MenuFlowCheck.check(!left.grounded && !right.grounded, "Both quick jump taps should survive hitstop");
        MenuFlowCheck.check(left.vy < 0 && right.vy < 0, "Both jump commands should execute together");

        screen.strikeTarget(left, new DamageInfo(120, 0, 0, true));
        double freeze = hitstop.getDouble(screen);
        MenuFlowCheck.check(freeze > 0 && freeze <= 2.0 / 60, "PvP hitstop should last at most two ticks");

        game.setState(GameState.MAIN_MENU);
        game.getSession().characterIndex[0] = 1;
        game.setState(GameState.PLAYING);
        MenuFlowCheck.press(game, KeyEvent.VK_TAB);
        left = screen.players().get(0);
        right = screen.players().get(1);
        left.addEnergy(100);
        right.addEnergy(100);
        MenuFlowCheck.press(game, KeyEvent.VK_U, KeyEvent.VK_NUMPAD4);
        for (int i = 0; i < 9; i++) MenuFlowCheck.press(game);
        var projectiles = (List<?>) MenuFlowCheck.field(screen, "projectiles");
        MenuFlowCheck.check(projectiles.size() == 2
                && ((Projectile) projectiles.get(0)).owner() == left
                && ((Projectile) projectiles.get(1)).owner() == right,
                "Both simultaneous skills should release their projectiles");
        MenuFlowCheck.render(game);
        System.out.println("PASS: simultaneous PvP input, dual casts and bounded impact freeze");
    }
}
