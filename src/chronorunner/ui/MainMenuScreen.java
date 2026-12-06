package chronorunner.ui;

import java.awt.BasicStroke;
import java.awt.Color;
<<<<<<< HEAD
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.Paint;
=======
import java.awt.Graphics2D;
>>>>>>> 3ac620c9abf4ba3134a3c68f8d5c7699b373200f
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

import chronorunner.core.Game;
import chronorunner.core.GameState;
import chronorunner.core.Screen;
<<<<<<< HEAD

/** Main menu styled in the golden-hour JRPG aesthetic matching main_menu.png. */
=======
import chronorunner.util.Progress;

/** Main menu styled from the supplied Chrono Runner title-screen reference. */
>>>>>>> 3ac620c9abf4ba3134a3c68f8d5c7699b373200f
public class MainMenuScreen extends Screen {

    private static final String REFERENCE_PATH = "assets/ui/main_menu.png";
    private static final String[] OPTIONS = {
            "CHƠI", "TIẾP TỤC", "CÀI ĐẶT", "HƯỚNG DẪN CHƠI", "THOÁT"
    };

<<<<<<< HEAD
    // Layout in native 1280x720 space
    private static final int PANEL_X = 0;
    private static final int PANEL_Y = 310;
    private static final int PANEL_W = 580;
    private static final int PANEL_H = 318;

    private static final int ROW_X = 76;
    private static final int ROW_Y = 334;
    private static final int ROW_W = 452;
    private static final int ROW_H = 50;
    private static final int ROW_PITCH = 56;

    private static final Color TEXT_ACTIVE = new Color(255, 250, 235);
    private static final Color TEXT_IDLE = new Color(242, 232, 212);
    private static final Color TEXT_SHADOW = new Color(24, 14, 8, 220);
    private static final Color GOLD_BRIGHT = new Color(255, 224, 140);
    private static final Color GOLD_AMBER = new Color(214, 142, 48);
    private static final Color TURQUOISE = new Color(84, 214, 206);
    private static final Color DIVIDER = new Color(214, 156, 78, 70);
=======
    // Menu layout in the reference image's 1585x992 coordinate space.
    private static final int REF_W = 1585;
    private static final int REF_H = 992;
    private static final int BUTTON_X = 138;
    private static final int BUTTON_Y = 394;
    private static final int BUTTON_W = 452;
    private static final int BUTTON_H = 75;
    private static final int BUTTON_PITCH = 94;

    private static final Color NEON = new Color(56, 218, 255);
    private static final Color NEON_DIM = new Color(28, 139, 196);
    private static final Color BUTTON_FILL = new Color(2, 17, 39);
>>>>>>> 3ac620c9abf4ba3134a3c68f8d5c7699b373200f

    private final BufferedImage background;
    private int index;
    private int playerCount = 1;

    public MainMenuScreen(Game game) {
        super(game);
        background = loadBackground();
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

    @Override
    public void onEnter() {
        playerCount = game.getSession().playerCount == 2 ? 2 : 1;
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
        if (index == 0 && (game.getInput().wasPressed(KeyEvent.VK_LEFT)
<<<<<<< HEAD
                || game.getInput().wasPressed(KeyEvent.VK_RIGHT)
                || game.getInput().wasPressed(KeyEvent.VK_A)
                || game.getInput().wasPressed(KeyEvent.VK_D))) {
=======
                || game.getInput().wasPressed(KeyEvent.VK_RIGHT))) {
>>>>>>> 3ac620c9abf4ba3134a3c68f8d5c7699b373200f
            playerCount = playerCount == 1 ? 2 : 1;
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
                game.getSession().playerCount = playerCount;
                game.getSession().chapter = game.getProgress().getUnlockedChapters();
                game.setState(GameState.LEVEL_SELECT);
                break;
            case 2:
                game.setState(GameState.SETTINGS);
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
        game.getSession().playerCount = playerCount;
    }

    @Override
<<<<<<< HEAD
    public void render(Graphics2D target) {
        Graphics2D g = (Graphics2D) target.create();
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
                        new Color(22, 13, 9, 200),
                        new Color(26, 16, 10, 185),
                        new Color(26, 16, 10, 95),
                        new Color(26, 16, 10, 0)
                });
        g.setPaint(veil);
        g.fillRect(PANEL_X, PANEL_Y, PANEL_W, PANEL_H);

        g.setPaint(new GradientPaint(0, PANEL_Y - 26, new Color(22, 13, 9, 0),
                0, PANEL_Y, new Color(22, 13, 9, 170)));
        g.fillRect(PANEL_X, PANEL_Y - 26, PANEL_W - 90, 26);

        g.setPaint(new GradientPaint(0, PANEL_Y + PANEL_H, new Color(22, 13, 9, 170),
                0, PANEL_Y + PANEL_H + 26, new Color(22, 13, 9, 0)));
        g.fillRect(PANEL_X, PANEL_Y + PANEL_H, PANEL_W - 90, 26);
        g.setPaint(oldPaint);
    }

    private void drawMenuRow(Graphics2D g, int option, boolean selected) {
        int y = ROW_Y + option * ROW_PITCH;
        int cy = y + ROW_H / 2;

        if (selected) {
            drawActiveHighlight(g, ROW_X, y, ROW_W, ROW_H);
            drawOrnatePointer(g, ROW_X + 16, cy, true);
            drawOrnatePointer(g, ROW_X + ROW_W - 16, cy, false);
        } else if (option > 0) {
            g.setColor(DIVIDER);
            g.fillRect(ROW_X + 38, y - 3, ROW_W - 76, 1);
        }

        int labelX = ROW_X + 44 + (selected ? 6 : 0);
        int baselineY = y + 37;
        Color ink = selected ? TEXT_ACTIVE : TEXT_IDLE;

        UiKit.pixelLeft(g, OPTIONS[option], 3, TEXT_SHADOW, labelX + 2, baselineY + 2, 1);
        UiKit.pixelLeft(g, OPTIONS[option], 3, ink, labelX, baselineY, 1);

        if (option == 0) {
            String mode = "< " + playerCount + "P >";
            int rightX = ROW_X + ROW_W - 42;
            UiKit.pixelRight(g, mode, 3, TEXT_SHADOW, rightX + 2, baselineY + 2, 1);
            UiKit.pixelRight(g, mode, 3, selected ? GOLD_BRIGHT : TEXT_IDLE, rightX, baselineY, 1);
        } else {
            drawIcon(g, option, ROW_X + ROW_W - 58, cy, selected ? GOLD_BRIGHT : TEXT_IDLE);
        }
    }

    private void drawActiveHighlight(Graphics2D g, int x, int y, int w, int h) {
        Paint oldPaint = g.getPaint();
        LinearGradientPaint bar = new LinearGradientPaint(
                x, 0, x + w, 0,
                new float[]{0f, 0.14f, 0.50f, 0.86f, 1f},
                new Color[]{
                        new Color(62, 34, 14, 150),
                        new Color(148, 88, 28, 210),
                        new Color(224, 154, 58, 225),
                        new Color(148, 88, 28, 210),
                        new Color(62, 34, 14, 150)
                });
        g.setPaint(bar);
        g.fillRect(x + 18, y + 2, w - 36, h - 4);

        LinearGradientPaint edge = new LinearGradientPaint(
                x, 0, x + w, 0,
                new float[]{0f, 0.2f, 0.5f, 0.8f, 1f},
                new Color[]{
                        new Color(255, 220, 130, 0),
                        new Color(255, 210, 118, 210),
                        new Color(255, 246, 200, 255),
                        new Color(255, 210, 118, 210),
                        new Color(255, 220, 130, 0)
                });
        g.setPaint(edge);
        g.fillRect(x + 12, y + 1, w - 24, 2);
        g.fillRect(x + 12, y + h - 3, w - 24, 2);
        g.setPaint(oldPaint);
    }

    private void drawOrnatePointer(Graphics2D g, int cx, int cy, boolean pointLeft) {
        int dir = pointLeft ? -1 : 1;
        Path2D outer = new Path2D.Double();
        outer.moveTo(cx + dir * 13, cy);
        outer.lineTo(cx, cy - 8);
        outer.lineTo(cx - dir * 7, cy);
        outer.lineTo(cx, cy + 8);
        outer.closePath();

        g.setColor(GOLD_AMBER);
        g.fill(outer);
        g.setColor(GOLD_BRIGHT);
        g.setStroke(new BasicStroke(2f));
        g.draw(outer);
        g.setStroke(new BasicStroke(1f));

        g.setColor(TURQUOISE);
        g.fillRect(cx - 2, cy - 2, 4, 4);
    }

    private void drawIcon(Graphics2D g, int option, int cx, int cy, Color color) {
        g.setColor(TEXT_SHADOW);
        paintIconGlyph(g, option, cx + 2, cy + 2);
        g.setColor(color);
        paintIconGlyph(g, option, cx, cy);
    }

    private void paintIconGlyph(Graphics2D g, int option, int cx, int cy) {
        g.setStroke(new BasicStroke(2.5f));
        switch (option) {
            case 1:
                g.drawRect(cx - 11, cy - 11, 22, 22);
                g.fillRect(cx - 6, cy - 11, 12, 8);
                g.drawRect(cx - 6, cy + 2, 12, 9);
                break;
            case 2:
                g.drawOval(cx - 8, cy - 8, 16, 16);
                g.fillOval(cx - 3, cy - 3, 6, 6);
                for (int a = 0; a < 8; a++) {
                    double angle = Math.PI * a / 4.0;
                    int x1 = cx + (int) Math.round(9 * Math.cos(angle));
                    int y1 = cy + (int) Math.round(9 * Math.sin(angle));
                    int x2 = cx + (int) Math.round(13 * Math.cos(angle));
                    int y2 = cy + (int) Math.round(13 * Math.sin(angle));
=======
    public void render(Graphics2D g) {
        int imageWidth = background == null ? REF_W : background.getWidth();
        int imageHeight = background == null ? REF_H : background.getHeight();
        double scale = Math.min(Game.WIDTH / (double) imageWidth,
                Game.HEIGHT / (double) imageHeight);
        int drawWidth = (int) Math.round(imageWidth * scale);
        int drawHeight = (int) Math.round(imageHeight * scale);
        int offsetX = (Game.WIDTH - drawWidth) / 2;
        int offsetY = (Game.HEIGHT - drawHeight) / 2;

        if (background == null) {
            UiKit.arcadeBackground(g);
        } else {
            Object oldInterpolation = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.drawImage(background, offsetX, offsetY, drawWidth, drawHeight, null);
            if (oldInterpolation != null) {
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldInterpolation);
            }
        }

        Graphics2D menu = (Graphics2D) g.create();
        menu.translate(offsetX, offsetY);
        menu.scale(scale, scale);
        // Hide all six labels baked into the reference before drawing five live rows.
        menu.setColor(BUTTON_FILL);
        menu.fillRect(BUTTON_X - 8, BUTTON_Y - 8, BUTTON_W + 16, 478);
        for (int i = 0; i < OPTIONS.length; i++) {
            drawButton(menu, i, i == index);
        }
        menu.dispose();
    }

    /** Covers the mockup's baked-in labels and paints live, keyboard-selectable rows. */
    private void drawButton(Graphics2D g, int option, boolean selected) {
        int x = BUTTON_X;
        int y = BUTTON_Y + option * BUTTON_PITCH;
        int w = BUTTON_W;
        int h = BUTTON_H;

        Path2D shape = new Path2D.Double();
        shape.moveTo(x + 18, y);
        shape.lineTo(x + w - 20, y);
        shape.lineTo(x + w, y + 18);
        shape.lineTo(x + w, y + h - 18);
        shape.lineTo(x + w - 20, y + h);
        shape.lineTo(x + 18, y + h);
        shape.lineTo(x, y + h - 18);
        shape.lineTo(x, y + 18);
        shape.closePath();

        g.setColor(selected ? new Color(2, 35, 66) : BUTTON_FILL);
        g.fill(shape);
        g.setColor(selected ? NEON : NEON_DIM);
        g.setStroke(new BasicStroke(selected ? 4f : 2f));
        g.draw(shape);
        g.setStroke(new BasicStroke(1f));

        drawIcon(g, option, x + 58, y + h / 2, selected ? NEON : NEON_DIM);
        int labelScale = option == 3 ? 2 : 3;
        UiKit.arcadeLeft(g, OPTIONS[option], labelScale, selected ? UiKit.CREAM : NEON_DIM,
                x + 116, y + 48, 2);
        if (option == 0) {
            UiKit.arcadeRight(g, "< " + playerCount + "P >", 2, NEON,
                    x + w - 76, y + 48, 2);
        }
        g.setColor(selected ? NEON : NEON_DIM);
        g.setStroke(new BasicStroke(selected ? 4f : 2f));
        g.drawLine(x + w - 48, y + h / 2 - 9, x + w - 38, y + h / 2);
        g.drawLine(x + w - 38, y + h / 2, x + w - 48, y + h / 2 + 9);
        g.setStroke(new BasicStroke(1f));
    }

    private void drawIcon(Graphics2D g, int option, int cx, int cy, Color color) {
        g.setColor(color);
        g.setStroke(new BasicStroke(4f));
        switch (option) {
            case 0: {
                Path2D triangle = new Path2D.Double();
                triangle.moveTo(cx - 10, cy - 16);
                triangle.lineTo(cx + 15, cy);
                triangle.lineTo(cx - 10, cy + 16);
                triangle.closePath();
                g.fill(triangle);
                break;
            }
            case 1:
                g.drawOval(cx - 15, cy - 15, 30, 30);
                g.drawLine(cx, cy, cx, cy - 9);
                g.drawLine(cx, cy, cx + 8, cy + 5);
                break;
            case 2:
                g.drawOval(cx - 11, cy - 11, 22, 22);
                g.fillOval(cx - 4, cy - 4, 8, 8);
                for (int a = 0; a < 8; a++) {
                    double angle = Math.PI * a / 4.0;
                    int x1 = cx + (int) (13 * Math.cos(angle));
                    int y1 = cy + (int) (13 * Math.sin(angle));
                    int x2 = cx + (int) (19 * Math.cos(angle));
                    int y2 = cy + (int) (19 * Math.sin(angle));
>>>>>>> 3ac620c9abf4ba3134a3c68f8d5c7699b373200f
                    g.drawLine(x1, y1, x2, y2);
                }
                break;
            case 3:
<<<<<<< HEAD
                g.drawRect(cx - 13, cy - 9, 13, 18);
                g.drawRect(cx, cy - 9, 13, 18);
                g.drawLine(cx - 9, cy - 3, cx - 4, cy - 3);
                g.drawLine(cx - 9, cy + 2, cx - 4, cy + 2);
                g.drawLine(cx + 4, cy - 3, cx + 9, cy - 3);
                g.drawLine(cx + 4, cy + 2, cx + 9, cy + 2);
                break;
            default:
                g.drawRect(cx - 10, cy - 11, 13, 22);
                g.drawLine(cx - 1, cy, cx + 12, cy);
                g.drawLine(cx + 7, cy - 5, cx + 12, cy);
                g.drawLine(cx + 7, cy + 5, cx + 12, cy);
=======
                g.drawRect(cx - 19, cy - 16, 38, 32);
                g.drawLine(cx, cy - 16, cx, cy + 16);
                g.drawLine(cx - 13, cy - 7, cx - 5, cy - 7);
                g.drawLine(cx + 5, cy - 7, cx + 13, cy - 7);
                g.drawLine(cx - 13, cy + 3, cx - 5, cy + 3);
                g.drawLine(cx + 5, cy + 3, cx + 13, cy + 3);
                break;
            default:
                g.drawRect(cx - 14, cy - 20, 20, 40);
                g.drawLine(cx - 25, cy, cx + 8, cy);
                g.drawLine(cx, cy - 8, cx + 8, cy);
                g.drawLine(cx, cy + 8, cx + 8, cy);
>>>>>>> 3ac620c9abf4ba3134a3c68f8d5c7699b373200f
                break;
        }
        g.setStroke(new BasicStroke(1f));
    }
<<<<<<< HEAD

    private void drawTaglineAndHints(Graphics2D g) {
        String tagline = "TIME IS YOUR WEAPON";
        int tagCenterX = ROW_X + ROW_W / 2;
        UiKit.pixelCentered(g, tagline, 2, TEXT_SHADOW, tagCenterX + 2, 678, 2);
        UiKit.pixelCentered(g, tagline, 2, GOLD_BRIGHT, tagCenterX, 676, 2);

        int hintY = 690;
        drawKeyPrompt(g, 970, hintY, "ENTER", "Chọn");
        drawKeyPrompt(g, 1134, hintY, "ESC", "Thoát");
    }

    private void drawKeyPrompt(Graphics2D g, int x, int baselineY, String key, String label) {
        int keyW = UiKit.pixelWidth(key, 2, 1) + 14;
        int boxY = baselineY - 20;
        g.setColor(new Color(18, 12, 8, 200));
        g.fillRoundRect(x, boxY, keyW, 28, 6, 6);
        g.setColor(GOLD_BRIGHT);
        g.setStroke(new BasicStroke(2f));
        g.drawRoundRect(x, boxY, keyW, 28, 6, 6);
        g.setStroke(new BasicStroke(1f));

        UiKit.pixelLeft(g, key, 2, TEXT_ACTIVE, x + 7, baselineY, 1);
        UiKit.pixelLeft(g, label, 2, TEXT_SHADOW, x + keyW + 12, baselineY + 2, 1);
        UiKit.pixelLeft(g, label, 2, TEXT_ACTIVE, x + keyW + 10, baselineY, 1);
    }
=======
>>>>>>> 3ac620c9abf4ba3134a3c68f8d5c7699b373200f
}
