package chronorunner.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

import chronorunner.core.Game;
import chronorunner.core.GameState;
import chronorunner.core.Screen;

/** Settings screen styled in the forged-steel combat theme. */
public class SettingsScreen extends Screen {

    private static final String BACKDROP_PATH = "assets/ui/combat_arena_bg.png";
    private static final String DISPLAY_FONT_PATH = "assets/fonts/combat_display.ttf";
    private static final String BOLD_FONT_PATH = "assets/fonts/combat_bold.ttf";
    private static final String UI_FONT_PATH = "assets/fonts/combat_ui.ttf";

    private static final Color ACCENT = new Color(255, 138, 42);
    private static final Color CYAN = new Color(42, 214, 255);
    private static final Color CRIMSON = new Color(255, 68, 88);
    private static final Color TEXT_WHITE = new Color(248, 250, 255);
    private static final Color TEXT_DIM = new Color(156, 164, 182);
    private static final Color TEXT_SHADOW = new Color(8, 9, 14, 235);

    private final BufferedImage backdrop;
    private final Menu menu = new Menu("RUNG MÀN HÌNH", "QUAY LẠI");
    private final Font headerFont;
    private final Font rowFont;
    private final Font statusFont;
    private final Font bodyFont;

    public SettingsScreen(Game game) {
        super(game);
        backdrop = loadBackdrop();
        Font disp = loadFont(DISPLAY_FONT_PATH, Font.SANS_SERIF, Font.BOLD | Font.ITALIC);
        Font bold = loadFont(BOLD_FONT_PATH, Font.SANS_SERIF, Font.BOLD);
        Font ui = loadFont(UI_FONT_PATH, Font.SANS_SERIF, Font.PLAIN);
        headerFont = disp.deriveFont(Font.BOLD | Font.ITALIC, 54f);
        rowFont = disp.deriveFont(Font.BOLD | Font.ITALIC, 26f);
        statusFont = bold.deriveFont(Font.BOLD, 16f);
        bodyFont = ui.deriveFont(Font.PLAIN, 14f);
    }

    private BufferedImage loadBackdrop() {
        File file = new File(BACKDROP_PATH);
        if (!file.isFile()) return null;
        try {
            return ImageIO.read(file);
        } catch (IOException e) {
            return null;
        }
    }

    private Font loadFont(String path, String fallbackFamily, int fallbackStyle) {
        File file = new File(path);
        if (file.isFile()) {
            try {
                return Font.createFont(Font.TRUETYPE_FONT, file);
            } catch (FontFormatException | IOException ignored) {
                // Fall back below
            }
        }
        return new Font(fallbackFamily, fallbackStyle, 16);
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
    public void render(Graphics2D target) {
        Graphics2D g = (Graphics2D) target.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (backdrop != null) {
            g.drawImage(backdrop, 0, 0, Game.WIDTH, Game.HEIGHT, null);
        } else {
            UiKit.background(g, new Color(18, 20, 30), new Color(10, 11, 16));
        }

        int cx = Game.WIDTH / 2;
        g.setFont(headerFont);
        FontMetrics hfm = g.getFontMetrics();
        String title = "CÀI ĐẶT";
        int tx = cx - hfm.stringWidth(title) / 2;
        g.setColor(TEXT_SHADOW);
        g.drawString(title, tx + 4, 134);
        Paint old = g.getPaint();
        g.setPaint(new GradientPaint(0, 88, Color.WHITE, 0, 136, ACCENT));
        g.drawString(title, tx, 130);
        g.setPaint(old);

        int bx = cx - 350;
        int by = 210;
        int bw = 700;
        int bh = 280;
        Path2D box = chamferRect(bx, by, bw, bh, 20);
        g.setColor(new Color(14, 16, 24, 232));
        g.fill(box);
        g.setColor(ACCENT);
        g.setStroke(new BasicStroke(2.2f));
        g.draw(box);
        g.setStroke(new BasicStroke(1f));

        boolean on = game.getProgress().isScreenShake();
        drawOptionRow(g, bx + 44, by + 48, bw - 88, 62, "RUNG MÀN HÌNH",
                on ? "BẬT" : "TẮT", on ? CYAN : CRIMSON, menu.index() == 0);
        drawOptionRow(g, bx + 44, by + 130, bw - 88, 62, "QUAY LẠI MENU",
                null, null, menu.index() == 1);

        g.setFont(bodyFont);
        String note = "Rung màn hình giúp phản hồi đòn đánh mạnh và rõ lực hơn trong chiến đấu.";
        int nw = g.getFontMetrics().stringWidth(note);
        g.setColor(TEXT_DIM);
        g.drawString(note, cx - nw / 2, by + 242);

        String foot = "W / S: CHỌN   •   ENTER: ĐỔI / XÁC NHẬN   •   ESC: QUAY LẠI";
        int fw = g.getFontMetrics().stringWidth(foot);
        g.drawString(foot, cx - fw / 2, 676);
        g.dispose();
    }

    private void drawOptionRow(Graphics2D g, int x, int y, int w, int h,
                               String label, String pill, Color pillColor, boolean selected) {
        Path2D row = new Path2D.Double();
        row.moveTo(x + 10, y);
        row.lineTo(x + w, y);
        row.lineTo(x + w - 10, y + h);
        row.lineTo(x, y + h);
        row.closePath();

        g.setColor(selected ? new Color(255, 138, 42, 48) : new Color(24, 27, 38, 180));
        g.fill(row);
        g.setColor(selected ? ACCENT : new Color(76, 84, 104, 140));
        g.setStroke(new BasicStroke(selected ? 2f : 1.2f));
        g.draw(row);
        g.setStroke(new BasicStroke(1f));

        g.setFont(rowFont);
        FontMetrics fm = g.getFontMetrics();
        int ty = y + (h - fm.getHeight()) / 2 + fm.getAscent();
        g.setColor(TEXT_SHADOW);
        g.drawString(label, x + 28, ty + 2);
        g.setColor(selected ? TEXT_WHITE : TEXT_DIM);
        g.drawString(label, x + 26, ty);

        if (pill != null && pillColor != null) {
            g.setFont(statusFont);
            int pw = g.getFontMetrics().stringWidth(pill) + 34;
            int px = x + w - pw - 22;
            int py = y + 14;
            Path2D pbox = new Path2D.Double();
            pbox.moveTo(px + 6, py);
            pbox.lineTo(px + pw, py);
            pbox.lineTo(px + pw - 6, py + 34);
            pbox.lineTo(px, py + 34);
            pbox.closePath();
            g.setColor(new Color(pillColor.getRed(), pillColor.getGreen(), pillColor.getBlue(), 45));
            g.fill(pbox);
            g.setColor(pillColor);
            g.setStroke(new BasicStroke(1.8f));
            g.draw(pbox);
            g.setStroke(new BasicStroke(1f));
            int ptx = px + (pw - g.getFontMetrics().stringWidth(pill)) / 2;
            int pty = py + (34 - g.getFontMetrics().getHeight()) / 2 + g.getFontMetrics().getAscent();
            g.drawString(pill, ptx, pty);
        }
    }

    private Path2D chamferRect(int x, int y, int w, int h, int c) {
        Path2D p = new Path2D.Double();
        p.moveTo(x + c, y);
        p.lineTo(x + w - c, y);
        p.lineTo(x + w, y + c);
        p.lineTo(x + w, y + h - c);
        p.lineTo(x + w - c, y + h);
        p.lineTo(x + c, y + h);
        p.lineTo(x, y + h - c);
        p.lineTo(x, y + c);
        p.closePath();
        return p;
    }
}
