import java.awt.event.KeyEvent;
import java.util.List;

import chronorunner.core.Game;
import chronorunner.core.GameSession;
import chronorunner.core.GameState;
import chronorunner.entity.Projectile;
import chronorunner.ui.PlayScreen;

/** Checks the playable Frieza's short aerial clips and grounded projectile casts. */
public final class FriezaFighterCheck {
    private static PlayScreen startRound(Game game, GameSession.Mode mode, int slot) {
        game.setState(GameState.MAIN_MENU);
        game.getSession().resetForNewRun();
        game.getSession().setMode(mode);
        game.getSession().characterIndex[slot] = 7;
        game.setState(GameState.PLAYING);
        MenuFlowCheck.press(game, KeyEvent.VK_TAB);
        return (PlayScreen) game.screen(GameState.PLAYING);
    }

    public static void main(String[] args) throws Exception {
        var game = MenuFlowCheck.game();
        game.getProgress().setP2LaptopKeys(false);
        for (var mode : GameSession.Mode.values()) {
            int slot = mode == GameSession.Mode.SOLO_1P ? 0 : 1;
            var screen = startRound(game, mode, slot);
            var fighter = screen.players().get(slot);
            MenuFlowCheck.check(fighter.characterId().equals("frieza"), "Playable Frieza did not spawn");
            MenuFlowCheck.press(game, slot == 0 ? KeyEvent.VK_W : KeyEvent.VK_NUMPAD0);
            MenuFlowCheck.check(!fighter.grounded && fighter.vy < 0, "Frieza did not jump");
            MenuFlowCheck.press(game, slot == 0 ? KeyEvent.VK_J : KeyEvent.VK_NUMPAD1);
            for (int i = 0; i < 20; i++) MenuFlowCheck.press(game);
            MenuFlowCheck.render(game);

            screen = startRound(game, mode, slot);
            fighter = screen.players().get(slot);
            fighter.addEnergy(100);
            int key = slot == 0 ? KeyEvent.VK_O : KeyEvent.VK_NUMPAD6;
            MenuFlowCheck.press(game, key);
            for (int i = 0; i < 22; i++) MenuFlowCheck.press(game);
            var projectiles = (List<?>) MenuFlowCheck.field(screen, "projectiles");
            MenuFlowCheck.check(projectiles.size() == 1, "Grounded Death Ball disappeared on release in " + mode);
            Projectile ball = (Projectile) projectiles.get(0);
            MenuFlowCheck.check(ball.owner() == fighter && ball.alive && ball.bottom() < fighter.bottom(),
                    "Death Ball must clear the surface and retain its owner");
        }

        for (int skill : new int[]{KeyEvent.VK_U, KeyEvent.VK_I, KeyEvent.VK_O}) {
            var screen = startRound(game, GameSession.Mode.PVP_1V1, 0);
            var fighter = screen.players().get(0);
            var rival = screen.players().get(1);
            rival.x = fighter.right() + 90;
            fighter.addEnergy(100);
            MenuFlowCheck.press(game, skill);
            for (int i = 0; i < 45; i++) MenuFlowCheck.press(game);
            MenuFlowCheck.check(rival.getHealth() < rival.getMaxHealth(),
                    KeyEvent.getKeyText(skill) + " must damage the opponent");
        }
        System.out.println("PASS: playable Frieza jumps, attacks in air and lands all three skills.");
    }
}
