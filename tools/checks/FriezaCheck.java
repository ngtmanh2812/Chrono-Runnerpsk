import java.awt.event.KeyEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.imageio.ImageIO;
import chronorunner.animation.AnimationController;
import chronorunner.combat.DamageInfo;
import chronorunner.core.Camera;
import chronorunner.core.Game;
import chronorunner.core.GameState;
import chronorunner.entity.Player;
import chronorunner.entity.boss.Frieza;
import chronorunner.gfx.Art;
import chronorunner.ui.PlayScreen;
import chronorunner.world.Level;
import chronorunner.world.TileType;

/** Exercise the optional encounter through the real chapter picker and combat loop. */
public final class FriezaCheck {
    private static final double DT = 1.0 / 60;

    private static void arena(Level level) throws Exception {
        var world = new ChapterOneMapCheck.World(level);
        MenuFlowCheck.check(level.tile() == TileType.SPECIAL && world.platforms.size() == 9,
                "Wrong Special Chapter arena");
        MenuFlowCheck.check(level.playerSpawn(0) < level.playerSpawn(1)
                && level.playerSpawn(1) < level.boss().x, "Wrong Special Chapter spawn ordering");
        MenuFlowCheck.check(level.boss().grounded && ChapterOneMapCheck.near(level.boss().bottom(), level.groundY()),
                "Frieza did not spawn on floor");
        System.setProperty("chronorunner.debugCollision", "true");
        try {
            ChapterOneMapCheck.surfaces(world, 1600, 672);
        } finally {
            System.clearProperty("chronorunner.debugCollision");
        }
        for (int character = 0; character < 3; character++) {
            ChapterOneMapCheck.reachable(world, character);
        }
    }

    public static void main(String[] args) throws Exception {
        var game = MenuFlowCheck.game();
        Files.createDirectories(Path.of("out/art"));
        game.getSession().chapter = 2;
        game.setState(GameState.LEVEL_SELECT);
        ImageIO.write(MenuFlowCheck.render(game), "png", Path.of("out/art/special-chapter-picker.png").toFile());
        MenuFlowCheck.press(game, KeyEvent.VK_F);
        MenuFlowCheck.click(game, 20, 83);
        MenuFlowCheck.check(game.getState() == GameState.PLAYING, "Special Chapter card did not launch");
        game.setState(GameState.LEVEL_SELECT);
        MenuFlowCheck.press(game, KeyEvent.VK_F);
        MenuFlowCheck.press(game, KeyEvent.VK_ENTER);
        MenuFlowCheck.check(game.getState() == GameState.PLAYING, "Challenge did not launch");
        MenuFlowCheck.press(game, KeyEvent.VK_TAB);
        var screen = (PlayScreen)game.screen(GameState.PLAYING);
        var level = (Level)MenuFlowCheck.field(screen, "level");
        var boss = (Frieza)level.boss();
        var anim = (AnimationController)IdentitySkillsCheck.get(boss, "anim");
        Player player = screen.players().get(0);
        arena(level);
        MenuFlowCheck.check(player.grounded && ChapterOneMapCheck.near(player.bottom(), level.groundY()),
                "Player did not spawn on floor");
        ImageIO.write(MenuFlowCheck.render(game), "png", Path.of("out/art/special-chapter-spawn.png").toFile());
        Camera camera = (Camera) MenuFlowCheck.field(screen, "camera");
        MenuFlowCheck.check(ChapterOneMapCheck.near(camera.offsetX(), 0), "Wrong initial arena view");
        camera.snapTo(level.width(), Game.HEIGHT / 2.0, level.width(), level.height());
        MenuFlowCheck.check(ChapterOneMapCheck.near(camera.offsetX(), level.width() - Game.WIDTH)
                && ChapterOneMapCheck.near(camera.offsetY(), 0), "Wrong camera limit for the right arena edge");
        ImageIO.write(MenuFlowCheck.render(game), "png", Path.of("out/art/special-chapter-right.png").toFile());
        camera.snapTo(player.centerX(), Game.HEIGHT / 2.0, level.width(), level.height());
        boss.x = player.right() + 40;
        Set<String> seen = new HashSet<>();
        Set<Integer> flightFrames = new HashSet<>();
        for (int tick = 0; tick < 1200; tick++) {
            IdentitySkillsCheck.set(player, "invuln", 2);
            game.update(DT);
            seen.add(anim.currentName());
            if (anim.currentName().equals("fly")) flightFrames.add(anim.current().frame());
            if (tick == 36) {
                Files.createDirectories(Path.of("out/art"));
                ImageIO.write(MenuFlowCheck.render(game), "png", Path.of("out/art/frieza-in-game.png").toFile());
            }
        }
        MenuFlowCheck.check(flightFrames.size() == 4, "Flight skipped frames: " + flightFrames);
        MenuFlowCheck.check(seen.containsAll(List.of("attack", "jump", "tail_slam", "death_beam", "death_ball")),
                "Missing combat or movement clips: " + seen);
        for (String form : List.of("Frieza", "Golden Frieza", "Black Frieza")) {
            var idle = Art.bossAnimation(form, "idle");
            MenuFlowCheck.check(idle.layout().scale == 1 && idle.layout().width == 240
                    && idle.layout().height == 180 && idle.count() == 4, "Boss art scale or bank");
            MenuFlowCheck.check(boss.height == 96, "Boss collision did not follow demo scale");
            MenuFlowCheck.check(boss.getName().equals(form) && boss.getHealth() == boss.getMaxHealth(), "Wrong life");
            boss.takeDamage(new DamageInfo(10000, 0, 0, true));
            if (form.equals("Black Frieza")) break;
            MenuFlowCheck.check(!boss.isDead() && boss.getHealth() == 0, "Intermediate KO ended fight");
            for (int tick = 0; tick < 227; tick++) {
                if (tick == 114) {
                    MenuFlowCheck.check(boss.getHealth() == 0 && boss.getName().equals(form)
                            && anim.currentName().equals("transform") && anim.current().frame() == 2,
                            "Outgoing form must strain before the palette switches");
                }
                if (tick == 150) {
                    int hp = boss.getHealth();
                    boss.takeDamage(new DamageInfo(10000, 0, 0, true));
                    MenuFlowCheck.check(hp > 0 && boss.getHealth() == hp, "Transformation can be skipped");
                    ImageIO.write(MenuFlowCheck.render(game), "png",
                            Path.of("out/art", boss.getName().replace(' ', '-') + "-transform.png").toFile());
                }
                game.update(DT);
            }
            MenuFlowCheck.check(game.getState() == GameState.PLAYING, "Premature victory");
        }
        for (int tick = 0; tick < 120; tick++) game.update(DT);
        MenuFlowCheck.check(boss.isDead() && game.getState() == GameState.VICTORY, "Final KO did not win");
        MenuFlowCheck.check(game.saves == 0, "Challenge modified campaign progress");
        MenuFlowCheck.press(game, KeyEvent.VK_ENTER);
        MenuFlowCheck.check(game.getState() == GameState.MAIN_MENU, "Frieza victory must return to the menu");
        game.getSession().chapter = 1;
        game.setState(GameState.LEVEL_SELECT);
        MenuFlowCheck.press(game, KeyEvent.VK_RIGHT);
        MenuFlowCheck.press(game, KeyEvent.VK_ENTER);
        level = (Level)MenuFlowCheck.field(screen, "level");
        MenuFlowCheck.check(!(level.boss() instanceof Frieza), "Campaign boss was replaced");
        System.out.println("PASS: three lives, size, flight cycle, normal and special moves, challenge entry/exit.");
    }
}
