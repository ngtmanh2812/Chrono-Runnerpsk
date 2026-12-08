package chronorunner.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.Paint;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

import chronorunner.core.Game;
import chronorunner.core.GameSession;
import chronorunner.core.GameState;
import chronorunner.core.Screen;

/** Main menu styled with the unified combat typography over the golden-hour artwork. */
public class MainMenuScreen extends Screen {

    private static final String REFERENCE_PATH = "assets/ui/main_menu.png";
    private static final String DISPLAY_FONT_PATH = "assets/fonts/combat_display.ttf";
    private static final String TITLE_FONT_PATH = "assets/fonts/combat_title.ttf";
    private static final String BOLD_FONT_PATH = "assets/fonts/combat_bold.ttf";
    private static final String UI_FONT_PATH = "assets/fonts/combat_ui.ttf";

    private static final String[] OPTIONS = {
            "CHƠI", "TIẾP TỤC", "CỐT TRUYỆN", "HƯỚNG DẪN CHƠI", "THOÁT"
    };

    // Layout in native 1280x720 space
    private static final int PANEL_X = 0;
    private static final int PANEL_Y = 308;
    private static final int PANEL_W = 588;
    private static final int PANEL_H = 322;

    private static final int ROW_X = 72;
    private static final int ROW_Y = 332;
    private static final int ROW_W = 462;
    private static final int ROW_H = 50;
    private static final int ROW_PITCH = 56;

    private static final Color TEXT_ACTIVE = new Color(255, 252, 240);
    private static final Color TEXT_IDLE = new Color(238, 228, 210);
    private static final Color TEXT_SHADOW = new Color(16, 10, 6, 235);
    private static final Color GOLD_BRIGHT = new Color(255, 224, 138);
    private static final Color GOLD_AMBER = new Color(224, 142, 44);
    private static final Color TURQUOISE = new Color(84, 218, 210);
    private static final Color DIVIDER = new Color(220, 162, 78, 72);

    private final BufferedImage background;
    private final Font activeRowFont;
    private final Font idleRowFont;
    private final Font modeFont;
    private final Font taglineFont;
    private final Font keyFont;
    private final Font hintFont;

    private int index;
    private GameSession.Mode selectedMode = GameSession.Mode.SOLO_1P;

    public MainMenuScreen(Game game) {
        super(game);
        background = loadBackground();

        Font displayBase = loadFont(DISPLAY_FONT_PATH, Font.SANS_SERIF, Font.BOLD | Font.ITALIC);
        Font titleBase = loadFont(TITLE_FONT_PATH, Font.SANS_SERIF, Font.BOLD);
        Font boldBase = loadFont(BOLD_FONT_PATH, Font.SANS_SERIF, Font.BOLD);
        Font uiBase = loadFont(UI_FONT_PATH, Font.SANS_SERIF, Font.PLAIN);

        activeRowFont = displayBase.deriveFont(Font.BOLD | Font.ITALIC, 27f);
        idleRowFont = displayBase.deriveFont(Font.BOLD | Font.ITALIC, 24f);
        modeFont = titleBase.deriveFont(Font.BOLD, 17f);
        taglineFont = titleBase.deriveFont(Font.BOLD, 14f);
        keyFont = boldBase.deriveFont(Font.BOLD, 12.5f);
        hintFont = uiBase.deriveFont(Font.PLAIN, 14f);
    }

    private BufferedImage loadBackground() {
        File file = new File(REFERENCE_PATH);
        if (!file.isFile()) return null;
        try {
            return ImageIO.read(file);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read main menu artwork: " + file, e);
        }
    }

    private Font loadFont(String path, String fallbackFamily, int fallbackStyle) {
        File file = new File(path);
        if (file.isFile()) {
            try {
                return Font.createFont(Font.TRUETYPE_FONT, file);
            } catch (FontFormatException | IOException ignored) {
                // Fall back to system font below
            }
        }
        return new Font(fallbackFamily, fallbackStyle, 16);
    }

    @Override
    public void onEnter() {
        selectedMode = game.getSession().mode == null ? GameSession.Mode.SOLO_1P : game.getSession().mode;
    }

    @Override
    public void update(double dt) {
        if (game.getInput().wasPressed(KeyEvent.VK_UP)
                || game.getInput().wasPressed(KeyEvent.VK_W)) {
            index = (index - 1 + OPTIONS.length) % OPTIONS.length;
        }
        if (game.getInput().wasPressed(KeyEvent.VK_DOWN)
                || game.getInput().wasPressed(KeyEvent.VK_S)) {
            index = (index + 1) % OPTIONS.length;
        }
        if (index == 0) {
            GameSession.Mode[] modes = GameSession.Mode.values();
            if (game.getInput().wasPressed(KeyEvent.VK_RIGHT) || game.getInput().wasPressed(KeyEvent.VK_D)) {
                selectedMode = modes[(selectedMode.ordinal() + 1) % modes.length];
            } else if (game.getInput().wasPressed(KeyEvent.VK_LEFT) || game.getInput().wasPressed(KeyEvent.VK_A)) {
                selectedMode = modes[(selectedMode.ordinal() + modes.length - 1) % modes.length];
            }
        }
        if (!game.getInput().wasPressed(KeyEvent.VK_ENTER)
                && !game.getInput().wasPressed(KeyEvent.VK_SPACE)) {
            if (game.getInput().wasPressed(KeyEvent.VK_ESCAPE)) game.quit();
            return;
        }

        switch (index) {
            case 0:
                startFreshRun();
                game.setState(GameState.CHARACTER_SELECT);
                break;
            case 1:
                GameSession.Mode continueMode = selectedMode == GameSession.Mode.PVP_1V1
                        ? GameSession.Mode.SOLO_1P : selectedMode;
                game.getSession().setMode(continueMode);
                game.getSession().friezaChallenge = false;
                game.getSession().chapter = game.getProgress().getUnlockedChapters();
                game.setState(GameState.LEVEL_SELECT);
                break;
            case 2:
                game.setState(GameState.STORY);
                break;
            case 3:
                game.setState(GameState.HOW_TO_PLAY);
                break;
            default:
                game.quit();
                break;
        }
    }

    private void startFreshRun() {
        game.getSession().resetForNewRun();
        game.getSession().setMode(selectedMode);
    }

    @Override
    public void render(Graphics2D target) {
        Graphics2D g = (Graphics2D) target.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);

        drawBackdrop(g);
        drawMenuVeil(g);

        for (int i = 0; i < OPTIONS.length; i++) {
            drawMenuRow(g, i, i == index);
        }

        drawTaglineAndHints(g);
        g.dispose();
    }

    private void drawBackdrop(Graphics2D g) {
        if (background == null) {
            UiKit.arcadeBackground(g);
            return;
        }
        Object oldHint = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        double scale = Math.max(Game.WIDTH / (double) background.getWidth(),
                Game.HEIGHT / (double) background.getHeight());
        int drawW = (int) Math.round(background.getWidth() * scale);
        int drawH = (int) Math.round(background.getHeight() * scale);
        int ox = (Game.WIDTH - drawW) / 2;
        int oy = (Game.HEIGHT - drawH) / 2;
        g.drawImage(background, ox, oy, drawW, drawH, null);
        if (oldHint != null) {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldHint);
        }
    }

    private void drawMenuVeil(Graphics2D g) {
        Paint oldPaint = g.getPaint();
        LinearGradientPaint veil = new LinearGradientPaint(
                PANEL_X, 0, PANEL_X + PANEL_W, 0,
                new float[]{0f, 0.72f, 0.90f, 1f},
                new Color[]{
                        new Color(20, 12, 9, 205),
                        new Color(24, 15, 10, 190),
                        new Color(24, 15, 10, 95),
                        new Color(24, 15, 10, 0)
                });
        g.setPaint(veil);
        g.fillRect(PANEL_X, PANEL_Y, PANEL_W, PANEL_H);

        g.setPaint(new GradientPaint(0, PANEL_Y - 26, new Color(20, 12, 9, 0),
                0, PANEL_Y, new Color(20, 12, 9, 175)));
        g.fillRect(PANEL_X, PANEL_Y - 26, PANEL_W - 95, 26);

        g.setPaint(new GradientPaint(0, PANEL_Y + PANEL_H, new Color(20, 12, 9, 175),
                0, PANEL_Y + PANEL_H + 26, new Color(20, 12, 9, 0)));
        g.fillRect(PANEL_X, PANEL_Y + PANEL_H, PANEL_W - 95, 26);
        g.setPaint(oldPaint);
    }

    private void drawMenuRow(Graphics2D g, int option, boolean selected) {
        int y = ROW_Y + option * ROW_PITCH;
        int cy = y + ROW_H / 2;

        if (selected) {
            drawActiveHighlight(g, ROW_X, y, ROW_W, ROW_H);
            drawOrnatePointer(g, ROW_X + 14, cy, true);
            drawOrnatePointer(g, ROW_X + ROW_W - 14, cy, false);
        } else if (option > 0) {
            g.setColor(DIVIDER);
            g.fillRect(ROW_X + 38, y - 3, ROW_W - 76, 1);
        }

        int labelX = ROW_X + 46 + (selected ? 8 : 0);
        g.setFont(selected ? activeRowFont : idleRowFont);
        FontMetrics fm = g.getFontMetrics();
        int baselineY = y + (ROW_H - fm.getHeight()) / 2 + fm.getAscent();

        g.setColor(TEXT_SHADOW);
        g.drawString(OPTIONS[option], labelX + 2, baselineY + 2);
        if (selected) {
            Paint old = g.getPaint();
            g.setPaint(new GradientPaint(0, baselineY - 22, Color.WHITE, 0, baselineY + 3, GOLD_BRIGHT));
            g.drawString(OPTIONS[option], labelX, baselineY);
            g.setPaint(old);
        } else {
            g.setColor(TEXT_IDLE);
            g.drawString(OPTIONS[option], labelX, baselineY);
        }

        if (option == 0) {
            drawPlayerModePill(g, ROW_X + ROW_W - 44, cy, selected);
        } else {
            drawIcon(g, option, ROW_X + ROW_W - 60, cy, selected ? GOLD_BRIGHT : TEXT_IDLE);
        }
    }

    private void drawPlayerModePill(Graphics2D g, int rightX, int cy, boolean selected) {
        String mode = switch (selectedMode) {
            case COOP_2P -> "< 2P CO-OP >";
            case PVP_1V1 -> "< 1v1 PvP >";
            default -> "< 1P >";
        };
        g.setFont(modeFont);
        FontMetrics fm = g.getFontMetrics();
        int w = fm.stringWidth(mode) + 22;
        int h = 28;
        int x = rightX - w;
        int y = cy - h / 2;

        Path2D pill = skewRect(x, y, w, h, 6);
        g.setColor(selected ? new Color(22, 14, 10, 210) : new Color(18, 12, 9, 150));
        g.fill(pill);
        g.setColor(selected ? GOLD_BRIGHT : new Color(214, 162, 86, 140));
        g.setStroke(new BasicStroke(selected ? 1.8f : 1.2f));
        g.draw(pill);
        g.setStroke(new BasicStroke(1f));

        int tx = x + (w - fm.stringWidth(mode)) / 2;
        int ty = y + (h - fm.getHeight()) / 2 + fm.getAscent();
        g.setColor(TEXT_SHADOW);
        g.drawString(mode, tx + 1, ty + 1);
        g.setColor(selected ? GOLD_BRIGHT : TEXT_IDLE);
        g.drawString(mode, tx, ty);
    }

    private void drawActiveHighlight(Graphics2D g, int x, int y, int w, int h) {
        Path2D bar = skewRect(x + 20, y + 2, w - 40, h - 4, 10);
        Paint oldPaint = g.getPaint();
        LinearGradientPaint fill = new LinearGradientPaint(
                x, 0, x + w, 0,
                new float[]{0f, 0.16f, 0.50f, 0.84f, 1f},
                new Color[]{
                        new Color(74, 38, 14, 185),
                        new Color(168, 96, 28, 225),
                        new Color(232, 152, 48, 238),
                        new Color(168, 96, 28, 225),
                        new Color(74, 38, 14, 185)
                });
        g.setPaint(fill);
        g.fill(bar);

        // Subtle combat slash highlight accents inside the bar
        g.setColor(new Color(255, 250, 220, 48));
        for (int i = 0; i < 2; i++) {
            int sx = x + 30 + i * 10;
            Path2D slash = skewRect(sx, y + 6, 4, h - 12, 5);
            g.fill(slash);
        }

        // Crisp luminous gold border
        LinearGradientPaint edge = new LinearGradientPaint(
                x, 0, x + w, 0,
                new float[]{0f, 0.2f, 0.5f, 0.8f, 1f},
                new Color[]{
                        new Color(255, 220, 130, 80),
                        new Color(255, 214, 120, 235),
                        new Color(255, 248, 210, 255),
                        new Color(255, 214, 120, 235),
                        new Color(255, 220, 130, 80)
                });
        g.setPaint(edge);
        g.setStroke(new BasicStroke(1.8f));
        g.draw(bar);
        g.setStroke(new BasicStroke(1f));
        g.setPaint(oldPaint);
    }

    private void drawOrnatePointer(Graphics2D g, int cx, int cy, boolean pointRight) {
        int dir = pointRight ? 1 : -1;
        Path2D outer = new Path2D.Double();
        outer.moveTo(cx + dir * 12, cy);
        outer.lineTo(cx, cy - 8);
        outer.lineTo(cx - dir * 6, cy);
        outer.lineTo(cx, cy + 8);
        outer.closePath();

        g.setColor(GOLD_AMBER);
        g.fill(outer);
        g.setColor(GOLD_BRIGHT);
        g.setStroke(new BasicStroke(1.8f));
        g.draw(outer);
        g.setStroke(new BasicStroke(1f));

        g.setColor(TURQUOISE);
        g.fillOval(cx - 2, cy - 2, 4, 4);
    }

    private void drawIcon(Graphics2D g, int option, int cx, int cy, Color color) {
        g.setColor(TEXT_SHADOW);
        paintIconGlyph(g, option, cx + 2, cy + 2);
        g.setColor(color);
        paintIconGlyph(g, option, cx, cy);
    }

    private void paintIconGlyph(Graphics2D g, int option, int cx, int cy) {
        g.setStroke(new BasicStroke(2.2f));
        switch (option) {
            case 1:
                g.drawRoundRect(cx - 10, cy - 10, 20, 20, 3, 3);
                g.fillRect(cx - 5, cy - 10, 10, 7);
                g.drawRect(cx - 5, cy + 2, 10, 8);
                break;
            case 2:
                g.drawRoundRect(cx - 9, cy - 11, 18, 22, 3, 3);
                g.drawLine(cx - 5, cy - 10, cx - 5, cy + 10);
                g.drawLine(cx - 1, cy - 4, cx + 5, cy - 4);
                g.drawLine(cx - 1, cy + 1, cx + 5, cy + 1);
                break;
            case 3:
                g.drawRect(cx - 12, cy - 8, 12, 16);
                g.drawRect(cx, cy - 8, 12, 16);
                g.drawLine(cx - 9, cy - 3, cx - 3, cy - 3);
                g.drawLine(cx - 9, cy + 2, cx - 3, cy + 2);
                g.drawLine(cx + 3, cy - 3, cx + 9, cy - 3);
                g.drawLine(cx + 3, cy + 2, cx + 9, cy + 2);
                break;
            default:
                g.drawRect(cx - 9, cy - 10, 12, 20);
                g.drawLine(cx - 1, cy, cx + 11, cy);
                g.drawLine(cx + 6, cy - 5, cx + 11, cy);
                g.drawLine(cx + 6, cy + 5, cx + 11, cy);
                break;
        }
        g.setStroke(new BasicStroke(1f));
    }

    private void drawTaglineAndHints(Graphics2D g) {
        String tagline = "TIME IS YOUR WEAPON";
        int tagCenterX = ROW_X + ROW_W / 2;
        g.setFont(taglineFont);
        FontMetrics tfm = g.getFontMetrics();
        int tw = tfm.stringWidth(tagline);
        int tx = tagCenterX - tw / 2;
        int ty = 674;

        g.setColor(new Color(255, 212, 118, 130));
        g.fillRect(tx - 48, ty - 6, 36, 2);
        g.fillRect(tx + tw + 12, ty - 6, 36, 2);

        g.setColor(TEXT_SHADOW);
        g.drawString(tagline, tx + 2, ty + 2);
        g.setColor(GOLD_BRIGHT);
        g.drawString(tagline, tx, ty);

        // Bottom-right angled combat keycaps matching CharacterSelect & LevelSelect
        int hintY = 684;
        drawKeyPrompt(g, 998, hintY, "ENTER", "Chọn");
        drawKeyPrompt(g, 1138, hintY, "ESC", "Thoát");
    }

    private void drawKeyPrompt(Graphics2D g, int x, int baselineY, String key, String label) {
        g.setFont(keyFont);
        int keyW = g.getFontMetrics().stringWidth(key) + 18;
        int boxY = baselineY - 18;
        Path2D box = skewRect(x, boxY, keyW, 25, 5);

        g.setColor(new Color(18, 13, 10, 220));
        g.fill(box);
        g.setColor(GOLD_BRIGHT);
        g.setStroke(new BasicStroke(1.6f));
        g.draw(box);
        g.setStroke(new BasicStroke(1f));

        g.setColor(TEXT_ACTIVE);
        g.drawString(key, x + 9, baselineY - 1);

        g.setFont(hintFont);
        g.setColor(TEXT_SHADOW);
        g.drawString(label, x + keyW + 11, baselineY + 1);
        g.setColor(TEXT_ACTIVE);
        g.drawString(label, x + keyW + 10, baselineY - 1);
    }

    private Path2D skewRect(int x, int y, int w, int h, int skew) {
        Path2D p = new Path2D.Double();
        p.moveTo(x + skew, y);
        p.lineTo(x + w, y);
        p.lineTo(x + w - skew, y + h);
        p.lineTo(x, y + h);
        p.closePath();
        return p;
    }
}
