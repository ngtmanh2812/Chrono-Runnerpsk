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
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

import chronorunner.core.Game;
import chronorunner.core.GameState;
import chronorunner.core.InputHandler;
import chronorunner.core.Screen;

/** Shared battle-forged modal overlays (Game Over, Victory, Pause) over a frozen arena snapshot. */
abstract class GameplayOverlayScreen extends Screen {
    protected enum Theme {
        PAUSE("PAUSED",
                "assets/ui/overlay_pause_panel.png",
                0x38D4FF, 0xB8F2FF, 0x112E3C, 0x1680A8, 0xF2FBFF, 0x9FB6C6),
        DEFEAT("GAME OVER",
                "assets/ui/overlay_defeat_panel.png",
                0xF23048, 0xFFB0B8, 0x4A0B15, 0xC81E36, 0xFFF2F4, 0xCFAAB2),
        VICTORY("VICTORY",
                "assets/ui/overlay_victory_panel.png",
                0x48E294, 0xFFE28A, 0x103824, 0x1EA060, 0xF4FFF8, 0xB6D4C2);

        final String title;
        final String panelPath;
        final Color accent, highlight, shadow, fill, text, muted;

        Theme(String title, String panelPath, int accent, int highlight,
              int shadow, int fill, int text, int muted) {
            this.title = title;
            this.panelPath = panelPath;
            this.accent = new Color(accent);
            this.highlight = new Color(highlight);
            this.shadow = new Color(shadow);
            this.fill = new Color(fill);
            this.text = new Color(text);
            this.muted = new Color(muted);
        }
    }

    private static final String DISPLAY_FONT_PATH = "assets/fonts/combat_display.ttf";
    private static final String TITLE_FONT_PATH = "assets/fonts/combat_title.ttf";
    private static final String BOLD_FONT_PATH = "assets/fonts/combat_bold.ttf";
    private static final String UI_FONT_PATH = "assets/fonts/combat_ui.ttf";

    // Preserve exact button metrics & hitboxes for mouse clicks and OverlayScreensCheck
    private static final int BUTTON_WIDTH = 470;
    private static final int BUTTON_HEIGHT = 70;
    private static final int BUTTON_GAP = 15;

    // Centered forged panel (840x630 at x=220..1060, leaving outer margins purely neutrally dimmed)
    private static final int PANEL_W = 840;
    private static final int PANEL_H = 630;
    private static final int PANEL_X = (Game.WIDTH - PANEL_W) / 2;
    private static final int PANEL_Y = (Game.HEIGHT - PANEL_H) / 2;

    private final Theme theme;
    private final BufferedImage panelImage;
    private final Font eyebrowFont;
    private final Font titleFont;
    private final Font descFont;
    private final Font subFont;
    private final Font btnPrimaryFont;
    private final Font btnSecondaryFont;
    private final Font enterTagFont;
    private final Font footFont;
    private final Font keyFont;
    private final Font hintFont;

    protected Menu menu;
    private BufferedImage gameplayFrame;
    private boolean mouseConfirmed;

    protected GameplayOverlayScreen(Game game, Theme theme, String... choices) {
        super(game);
        this.theme = theme;
        this.panelImage = loadImage(theme.panelPath);
        this.menu = new Menu(choices);

        Font displayBase = loadFont(DISPLAY_FONT_PATH, Font.SANS_SERIF, Font.BOLD | Font.ITALIC);
        Font titleBase = loadFont(TITLE_FONT_PATH, Font.SANS_SERIF, Font.BOLD);
        Font boldBase = loadFont(BOLD_FONT_PATH, Font.SANS_SERIF, Font.BOLD);
        Font uiBase = loadFont(UI_FONT_PATH, Font.SANS_SERIF, Font.PLAIN);

        eyebrowFont = titleBase.deriveFont(Font.BOLD, 13f);
        titleFont = displayBase.deriveFont(Font.BOLD | Font.ITALIC,
                theme == Theme.PAUSE ? 68f : 78f);
        descFont = boldBase.deriveFont(Font.BOLD, 20f);
        subFont = uiBase.deriveFont(Font.PLAIN, 15.5f);
        btnPrimaryFont = displayBase.deriveFont(Font.BOLD | Font.ITALIC, 27f);
        btnSecondaryFont = displayBase.deriveFont(Font.BOLD | Font.ITALIC, 23f);
        enterTagFont = boldBase.deriveFont(Font.BOLD, 11.5f);
        footFont = titleBase.deriveFont(Font.BOLD, 13.5f);
        keyFont = boldBase.deriveFont(Font.BOLD, 11.5f);
        hintFont = uiBase.deriveFont(Font.PLAIN, 13f);
    }

    private BufferedImage loadImage(String path) {
        File file = new File(path);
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
    public void onEnter() {
        menu.setIndex(0);
        mouseConfirmed = false;
        Screen play = game.screen(GameState.PLAYING);
        gameplayFrame = play instanceof PlayScreen ? ((PlayScreen) play).captureGameplayFrame() : null;
    }

    @Override
    public void onExit() { gameplayFrame = null; }

    /** Hover only follows actual motion, so a stationary mouse cannot undo a key selection. */
    protected final void updateMenu() {
        InputHandler input = game.getInput();
        if (input.wasPointerMoved()) {
            int row = rowAt(input.pointerX(), input.pointerY());
            if (row >= 0) menu.setIndex(row);
        }
        menu.update(input);
        mouseConfirmed = false;
        if (input.wasPrimaryClicked()) {
            int row = rowAt(input.clickX(), input.clickY());
            if (row >= 0) {
                menu.setIndex(row);
                mouseConfirmed = true;
            }
        }
    }

    protected final boolean menuConfirmed() { return menu.confirmed() || mouseConfirmed; }

    protected abstract String description();
    protected String subtitle() { return ""; }
    protected abstract String footnote();

    private int menuTop() {
        return theme == Theme.PAUSE ? 300 : menu.size() == 1 ? 410 : 376;
    }

    private Rectangle buttonBounds(int row) {
        return new Rectangle((Game.WIDTH - BUTTON_WIDTH) / 2,
                menuTop() + row * (BUTTON_HEIGHT + BUTTON_GAP), BUTTON_WIDTH, BUTTON_HEIGHT);
    }

    private int rowAt(int x, int y) {
        for (int row = 0; row < menu.size(); row++) {
            if (buttonBounds(row).contains(x, y)) return row;
        }
        return -1;
    }

    @Override
    public final void render(Graphics2D target) {
        Graphics2D g = (Graphics2D) target.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        // 1. Frozen gameplay backdrop + exact neutral 60% dim (alpha 153)
        g.setColor(new Color(8, 9, 11));
        g.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);
        if (gameplayFrame != null) g.drawImage(gameplayFrame, 0, 0, null);
        g.setColor(new Color(0, 0, 0, 153));
        g.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);

        // Enable crisp vector & typography rendering for the battle modal
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        // 2. Centered forged-steel combat plaque (x = 220..1060, y = 45..675)
        if (panelImage != null) {
            g.drawImage(panelImage, PANEL_X, PANEL_Y, PANEL_W, PANEL_H, null);
        } else {
            g.setColor(new Color(14, 15, 22, 238));
            g.fillRoundRect(PANEL_X + 18, PANEL_Y + 18, PANEL_W - 36, PANEL_H - 36, 20, 20);
            g.setColor(theme.accent);
            g.setStroke(new BasicStroke(2.5f));
            g.drawRoundRect(PANEL_X + 18, PANEL_Y + 18, PANEL_W - 36, PANEL_H - 36, 20, 20);
            g.setStroke(new BasicStroke(1f));
        }

        int cx = Game.WIDTH / 2;
        boolean pause = theme == Theme.PAUSE;

        // 3. Skewed combat eyebrow badge (cleanly inside the dark panel)
        if (!pause) {
            String eyebrow = theme == Theme.DEFEAT
                    ? "DÒNG THỜI GIAN ĐÃ ĐỨT GÃY" : "DÒNG THỜI GIAN ĐÃ ỔN ĐỊNH";
            drawEyebrowBadge(g, cx, 108, eyebrow);
        } else {
            drawEyebrowBadge(g, cx, 102, "CHIẾN TRƯỜNG TẠM DỪNG");
        }

        // 4. Dramatic slanted metallic title (GAME OVER / VICTORY / PAUSED)
        int titleBaseline = pause ? 186 : 210;
        drawHeroTitle(g, cx, titleBaseline, theme.title);

        // 5. Sharp combat divider blade beneath title
        int ruleY = pause ? 208 : 234;
        drawDivider(g, cx, ruleY);

        // 6. Crisp description & subtitle
        g.setFont(descFont);
        drawCenteredShadow(g, description(), cx, pause ? 256 : 280, theme.text);
        if (!subtitle().isEmpty()) {
            g.setFont(subFont);
            drawCenteredShadow(g, subtitle(), cx, 314, theme.muted);
        }

        // 7. Skewed combat menu buttons
        for (int row = 0; row < menu.size(); row++) {
            drawButton(g, row);
        }

        // 8. Footnote & footer keycaps inside bottom of panel
        int footY = pause ? 574 : (menu.size() == 1 ? 542 : 570);
        g.setFont(footFont);
        drawCenteredShadow(g, footnote(), cx, footY,
                theme == Theme.VICTORY ? theme.highlight : theme.muted);

        drawFooter(g);
        g.dispose();
    }

    private void drawEyebrowBadge(Graphics2D g, int cx, int centerY, String text) {
        g.setFont(eyebrowFont);
        FontMetrics fm = g.getFontMetrics();
        int tw = fm.stringWidth(text);
        int bw = tw + 36;
        int bh = 24;
        int bx = cx - bw / 2;
        int by = centerY - bh / 2;

        Path2D badge = skewRect(bx, by, bw, bh, 8);
        g.setColor(new Color(theme.accent.getRed(), theme.accent.getGreen(), theme.accent.getBlue(), 42));
        g.fill(badge);
        g.setColor(new Color(theme.accent.getRed(), theme.accent.getGreen(), theme.accent.getBlue(), 200));
        g.setStroke(new BasicStroke(1.4f));
        g.draw(badge);
        g.setStroke(new BasicStroke(1f));

        // Flanking tiny slash bars
        g.setColor(theme.accent);
        g.fill(skewRect(bx - 16, by + 5, 8, bh - 10, 4));
        g.fill(skewRect(bx + bw + 8, by + 5, 8, bh - 10, 4));

        int ty = by + (bh - fm.getHeight()) / 2 + fm.getAscent();
        drawCenteredShadow(g, text, cx, ty, theme.highlight);
    }

    private void drawHeroTitle(Graphics2D g, int cx, int baselineY, String title) {
        g.setFont(titleFont);
        FontMetrics fm = g.getFontMetrics();
        int tw = fm.stringWidth(title);
        int x = cx - tw / 2;

        // Hard offset shadow
        g.setColor(new Color(6, 4, 8, 240));
        g.drawString(title, x + 6, baselineY + 7);

        // Deep colored outline stroke
        g.setColor(theme.shadow);
        for (int ox = -3; ox <= 3; ox++) {
            for (int oy = -3; oy <= 3; oy++) {
                if (ox * ox + oy * oy <= 10) {
                    g.drawString(title, x + ox, baselineY + oy);
                }
            }
        }

        // Metallic battle gradient fill
        Paint old = g.getPaint();
        int topY = baselineY - fm.getAscent();
        Color topColor = theme == Theme.DEFEAT ? new Color(255, 240, 242) : Color.WHITE;
        Color midColor = theme == Theme.DEFEAT ? theme.accent : theme.highlight;
        Color botColor = theme == Theme.DEFEAT ? new Color(162, 16, 36) : theme.accent;
        g.setPaint(new LinearGradientPaint(
                0, topY, 0, baselineY + 4,
                new float[]{0f, 0.44f, 0.56f, 1f},
                new Color[]{topColor, midColor, theme.accent, botColor}));
        g.drawString(title, x, baselineY);
        g.setPaint(old);

        // Dramatic crimson blade slash cutting visually across GAME OVER
        if (theme == Theme.DEFEAT) {
            Paint oldP = g.getPaint();
            g.setPaint(new LinearGradientPaint(
                    x - 40, baselineY - 22, x + tw + 40, baselineY - 42,
                    new float[]{0f, 0.5f, 1f},
                    new Color[]{
                            new Color(255, 64, 86, 0),
                            new Color(255, 232, 236, 225),
                            new Color(255, 64, 86, 0)
                    }));
            Path2D slash = new Path2D.Double();
            slash.moveTo(x - 42, baselineY - 16);
            slash.lineTo(x + tw + 44, baselineY - 46);
            slash.lineTo(x + tw + 40, baselineY - 42);
            slash.lineTo(x - 38, baselineY - 13);
            slash.closePath();
            g.fill(slash);
            g.setPaint(oldP);
        }
    }

    private void drawDivider(Graphics2D g, int cx, int y) {
        Paint old = g.getPaint();
        g.setPaint(new LinearGradientPaint(
                cx - 230, 0, cx + 230, 0,
                new float[]{0f, 0.35f, 0.5f, 0.65f, 1f},
                new Color[]{
                        new Color(theme.accent.getRed(), theme.accent.getGreen(), theme.accent.getBlue(), 0),
                        new Color(theme.accent.getRed(), theme.accent.getGreen(), theme.accent.getBlue(), 210),
                        theme.highlight,
                        new Color(theme.accent.getRed(), theme.accent.getGreen(), theme.accent.getBlue(), 210),
                        new Color(theme.accent.getRed(), theme.accent.getGreen(), theme.accent.getBlue(), 0)
                }));
        g.fillRect(cx - 230, y, 460, 2);
        g.setPaint(old);

        // Center forged diamond
        Path2D dia = new Path2D.Double();
        dia.moveTo(cx, y - 6);
        dia.lineTo(cx + 8, y + 1);
        dia.lineTo(cx, y + 8);
        dia.lineTo(cx - 8, y + 1);
        dia.closePath();
        g.setColor(theme.shadow);
        g.fill(dia);
        g.setColor(theme.highlight);
        g.setStroke(new BasicStroke(1.6f));
        g.draw(dia);
        g.setStroke(new BasicStroke(1f));
    }

    private void drawButton(Graphics2D target, int row) {
        Rectangle b = buttonBounds(row);
        boolean selected = row == menu.index();
        boolean primary = row == 0;

        Path2D shape = skewRect(b.x, b.y, b.width, b.height, 14);
        Graphics2D g = (Graphics2D) target.create();

        // Ambient glow behind selected button
        if (selected) {
            g.setColor(new Color(theme.accent.getRed(), theme.accent.getGreen(), theme.accent.getBlue(), 56));
            g.fill(skewRect(b.x - 4, b.y - 3, b.width + 8, b.height + 6, 15));
        }

        // Fill
        Paint old = g.getPaint();
        if (selected) {
            Color edgeDark = new Color(
                    Math.max(12, theme.fill.getRed() / 2),
                    Math.max(12, theme.fill.getGreen() / 2),
                    Math.max(16, theme.fill.getBlue() / 2), 242);
            g.setPaint(new LinearGradientPaint(
                    b.x, 0, b.x + b.width, 0,
                    new float[]{0f, 0.5f, 1f},
                    new Color[]{edgeDark, theme.fill, edgeDark}));
        } else if (primary) {
            g.setPaint(new LinearGradientPaint(
                    b.x, 0, b.x + b.width, 0,
                    new float[]{0f, 0.5f, 1f},
                    new Color[]{
                            new Color(22, 24, 34, 228),
                            new Color(theme.shadow.getRed() + 18, theme.shadow.getGreen() + 14, theme.shadow.getBlue() + 18, 232),
                            new Color(22, 24, 34, 228)
                    }));
        } else {
            g.setColor(new Color(16, 18, 26, 228));
        }
        g.fill(shape);
        g.setPaint(old);

        // Speed slash stripes on selected button
        if (selected) {
            g.setColor(new Color(255, 255, 255, 65));
            for (int i = 0; i < 2; i++) {
                g.fill(skewRect(b.x + 18 + i * 11, b.y + 8, 5, b.height - 16, 9));
            }
        }

        // Crisp bevel border
        g.setColor(selected ? theme.highlight
                : new Color(theme.accent.getRed(), theme.accent.getGreen(), theme.accent.getBlue(), primary ? 135 : 80));
        g.setStroke(new BasicStroke(selected ? 2.4f : 1.5f));
        g.draw(shape);
        g.setStroke(new BasicStroke(1f));

        // Label in unified combat display font
        String label = menu.item(row);
        g.setFont(selected ? btnPrimaryFont : btnSecondaryFont);
        FontMetrics fm = g.getFontMetrics();
        int cy = b.y + b.height / 2;
        int ty = b.y + (b.height - fm.getHeight()) / 2 + fm.getAscent();
        Color ink = selected ? Color.WHITE : (primary ? theme.text : theme.muted);
        drawCenteredShadow(g, label, Game.WIDTH / 2, ty, ink);

        // Sharp blade chevron pointer & [ENTER] tag on active button
        if (selected) {
            drawBladePointer(g, b.x + 54, cy, theme.highlight);

            String tag = "ENTER";
            g.setFont(enterTagFont);
            FontMetrics tfm = g.getFontMetrics();
            int tw = tfm.stringWidth(tag) + 18;
            int tx = b.x + b.width - tw - 26;
            int tagY = cy - 12;
            Path2D tagBox = skewRect(tx, tagY, tw, 24, 5);
            g.setColor(new Color(10, 11, 16, 185));
            g.fill(tagBox);
            g.setColor(theme.highlight);
            g.setStroke(new BasicStroke(1.3f));
            g.draw(tagBox);
            g.setStroke(new BasicStroke(1f));
            g.setColor(Color.WHITE);
            g.drawString(tag, tx + 9, tagY + (24 - tfm.getHeight()) / 2 + tfm.getAscent());
        }

        g.dispose();
    }

    private void drawBladePointer(Graphics2D g, int cx, int cy, Color color) {
        Path2D p = new Path2D.Double();
        p.moveTo(cx + 10, cy);
        p.lineTo(cx - 4, cy - 9);
        p.lineTo(cx, cy);
        p.lineTo(cx - 4, cy + 9);
        p.closePath();
        g.setColor(color);
        g.fill(p);
    }

    private void drawFooter(Graphics2D g) {
        int baselineY = 632;
        String escLabel = theme == Theme.PAUSE ? "Tiếp tục" : "Menu";
        int w1 = measureKeyPrompt(g, "W / S", "Chọn");
        int w2 = measureKeyPrompt(g, "ENTER", "Xác nhận");
        int w3 = measureKeyPrompt(g, "ESC", escLabel);
        int gap = 38;
        int x = (Game.WIDTH - (w1 + w2 + w3 + gap * 2)) / 2;

        drawKeyPrompt(g, x, baselineY, "W / S", "Chọn"); x += w1 + gap;
        drawKeyPrompt(g, x, baselineY, "ENTER", "Xác nhận"); x += w2 + gap;
        drawKeyPrompt(g, x, baselineY, "ESC", escLabel);
    }

    private int measureKeyPrompt(Graphics2D g, String key, String label) {
        g.setFont(keyFont);
        int kw = g.getFontMetrics().stringWidth(key) + 16;
        g.setFont(hintFont);
        return kw + 9 + g.getFontMetrics().stringWidth(label);
    }

    private void drawKeyPrompt(Graphics2D g, int x, int baselineY, String key, String label) {
        g.setFont(keyFont);
        int kw = g.getFontMetrics().stringWidth(key) + 16;
        int boxY = baselineY - 17;
        Path2D box = skewRect(x, boxY, kw, 23, 5);

        g.setColor(new Color(14, 16, 24, 225));
        g.fill(box);
        g.setColor(new Color(theme.accent.getRed(), theme.accent.getGreen(), theme.accent.getBlue(), 210));
        g.setStroke(new BasicStroke(1.4f));
        g.draw(box);
        g.setStroke(new BasicStroke(1f));

        g.setColor(Color.WHITE);
        g.drawString(key, x + 8, baselineY - 1);

        g.setFont(hintFont);
        g.setColor(new Color(8, 9, 14, 225));
        g.drawString(label, x + kw + 10, baselineY + 1);
        g.setColor(theme.muted);
        g.drawString(label, x + kw + 9, baselineY - 1);
    }

    private void drawCenteredShadow(Graphics2D g, String text, int cx, int baselineY, Color color) {
        int tw = g.getFontMetrics().stringWidth(text);
        int x = cx - tw / 2;
        g.setColor(new Color(8, 9, 14, 235));
        g.drawString(text, x + 2, baselineY + 2);
        g.setColor(color);
        g.drawString(text, x, baselineY);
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
