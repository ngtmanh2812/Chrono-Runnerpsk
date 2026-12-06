package chronorunner.ui;

<<<<<<< HEAD
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;
=======
import java.awt.Color;
import java.awt.Graphics2D;
>>>>>>> 3ac620c9abf4ba3134a3c68f8d5c7699b373200f

import chronorunner.core.Game;
import chronorunner.core.GameState;
import chronorunner.core.Screen;

<<<<<<< HEAD
/** Settings screen styled in the golden-hour JRPG aesthetic. */
public class SettingsScreen extends Screen {

    private static final String BACKDROP_PATH = "assets/ui/chapter_select.png";
    private static final Color PANEL_FILL = new Color(28, 18, 13, 228);
    private static final Color GOLD = new Color(255, 212, 114);
    private static final Color TURQUOISE = new Color(84, 214, 206);
    private static final Color TEXT_SOFT = new Color(216, 198, 174);

    private final BufferedImage backdrop;
=======
/** Minimal options screen. */
public class SettingsScreen extends Screen {

>>>>>>> 3ac620c9abf4ba3134a3c68f8d5c7699b373200f
    private final Menu menu = new Menu("RUNG MÀN HÌNH", "QUAY LẠI");

    public SettingsScreen(Game game) {
        super(game);
<<<<<<< HEAD
        backdrop = loadBackdrop();
    }

    private BufferedImage loadBackdrop() {
        File file = new File(BACKDROP_PATH);
        if (!file.isFile()) return null;
        try {
            return ImageIO.read(file);
        } catch (IOException e) {
            return null;
        }
=======
>>>>>>> 3ac620c9abf4ba3134a3c68f8d5c7699b373200f
    }

    @Override
    public void update(double dt) {
        menu.update(game.getInput());
        if (menu.cancelled()) {
            game.setState(GameState.MAIN_MENU);
            return;
        }
        if (!menu.confirmed()) return;
        if (menu.index() == 0) {
            game.getProgress().setScreenShake(!game.getProgress().isScreenShake());
            game.saveProgress();
        } else {
            game.setState(GameState.MAIN_MENU);
        }
    }

    @Override
<<<<<<< HEAD
    public void render(Graphics2D target) {
        Graphics2D g = (Graphics2D) target.create();
        drawBackdrop(g);

        int cx = Game.WIDTH / 2;
        UiKit.pixelCentered(g, "CHRONO RUNNER", 2, TURQUOISE, cx, 78, 3);
        UiKit.pixelGold(g, "CÀI ĐẶT", 6, cx, 148, 6);

        int boxW = 780;
        int boxH = 310;
        int boxX = cx - boxW / 2;
        int boxY = 216;
        g.setColor(PANEL_FILL);
        g.fillRoundRect(boxX, boxY, boxW, boxH, 18, 18);
        g.setColor(GOLD);
        g.setStroke(new BasicStroke(2.5f));
        g.drawRoundRect(boxX, boxY, boxW, boxH, 18, 18);
        g.setStroke(new BasicStroke(1f));

        menu.render(g, cx - 75, 326, 78);

        boolean on = game.getProgress().isScreenShake();
        UiKit.pixelLeft(g, on ? "BẬT" : "TẮT", 4,
                on ? TURQUOISE : UiKit.WARN, cx + 210, 324, 2);

        UiKit.pixelCentered(g, "Rung màn hình giúp combat có phản hồi rõ hơn khi trúng đòn.",
                2, TEXT_SOFT, cx, 478, 1);
        UiKit.pixelCentered(g, "W / S: CHỌN    •    ENTER: ĐỔI / XÁC NHẬN    •    ESC: QUAY LẠI",
                2, TEXT_SOFT, cx, 676, 1);
        g.dispose();
    }

    private void drawBackdrop(Graphics2D g) {
        if (backdrop == null) {
            UiKit.background(g, new Color(56, 32, 42), new Color(24, 15, 22));
            return;
        }
        Object oldHint = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        double scale = Math.max(Game.WIDTH / (double) backdrop.getWidth(),
                Game.HEIGHT / (double) backdrop.getHeight());
        int drawW = (int) Math.round(backdrop.getWidth() * scale);
        int drawH = (int) Math.round(backdrop.getHeight() * scale);
        g.drawImage(backdrop, (Game.WIDTH - drawW) / 2, (Game.HEIGHT - drawH) / 2, drawW, drawH, null);
        if (oldHint != null) g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldHint);

        Paint old = g.getPaint();
        g.setPaint(new GradientPaint(0, 0, new Color(24, 14, 14, 180),
                0, Game.HEIGHT, new Color(20, 12, 10, 205)));
        g.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);
        g.setPaint(old);
=======
    public void render(Graphics2D g) {
        UiKit.background(g, UiKit.BG_TOP, UiKit.BG_BOTTOM);
        UiKit.centered(g, "CÀI ĐẶT", UiKit.H1, UiKit.ACCENT, Game.WIDTH / 2, 180);
        menu.render(g, Game.WIDTH / 2, 320, 64);

        boolean on = game.getProgress().isScreenShake();
        g.setFont(UiKit.H2);
        g.setColor(on ? UiKit.OK : UiKit.WARN);
        String value = on ? "BẬT" : "TẮT";
        g.drawString(value, Game.WIDTH / 2 + 150, 320);

        UiKit.centered(g, "Rung màn hình giúp combat có phản hồi rõ hơn khi trúng đòn.",
                UiKit.SMALL, UiKit.MUTED, Game.WIDTH / 2, 470);
>>>>>>> 3ac620c9abf4ba3134a3c68f8d5c7699b373200f
    }
}
