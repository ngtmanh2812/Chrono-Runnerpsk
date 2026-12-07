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
import java.awt.event.KeyEvent;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.imageio.ImageIO;

import chronorunner.core.Game;
import chronorunner.core.GameState;
import chronorunner.core.InputHandler;
import chronorunner.core.Screen;
import chronorunner.world.LevelFactory;
import chronorunner.world.TileType;

/** Gritty battle-forged chapter selection screen matching the action combat style. */
public class LevelSelectScreen extends Screen {

    private static final String BACKDROP_PATH = "assets/ui/chapter_select.png";
    private static final String CARD_PAST_ACTIVE = "assets/ui/chapter_card_past_active.png";
    private static final String CARD_FUTURE_ACTIVE = "assets/ui/chapter_card_future_active.png";
    private static final String CARD_IDLE = "assets/ui/chapter_card_idle.png";
    private static final String[] PREVIEW_PATHS = {
            "assets/backgrounds/chapter_1.png",
            "assets/backgrounds/chapter_2.png"
    };

    private static final String DISPLAY_FONT_PATH = "assets/fonts/combat_display.ttf";
    private static final String TITLE_FONT_PATH = "assets/fonts/combat_title.ttf";
    private static final String BOLD_FONT_PATH = "assets/fonts/combat_bold.ttf";
    private static final String UI_FONT_PATH = "assets/fonts/combat_ui.ttf";

    private static final int CARD_W = 528;
    private static final int CARD_H = 452;
    private static final int CARD_PAD_OUTER = 14; // PNG is 556x480 with 14px glow pad
    private static final int CARD_Y = 166;
    private static final int CARD_GAP = 56;
    private static final Rectangle SPECIAL_CARD = new Rectangle((Game.WIDTH - 552) / 2, 632, 552, 38);

    // Preview window bounds inside the 528x452 forged frame
    private static final int PREV_OX = 10;
    private static final int PREV_OY = 10;
    private static final int PREV_W = 508;
    private static final int PREV_H = 222;

    private static final Color PAST_ACCENT = new Color(255, 136, 42);
    private static final Color PAST_HI = new Color(255, 224, 134);
    private static final Color FUTURE_ACCENT = new Color(42, 214, 255);
    private static final Color FUTURE_HI = new Color(168, 244, 255);
    private static final Color CRIMSON = new Color(255, 62, 82);
    private static final Color CRIMSON_SOFT = new Color(255, 146, 152);
    private static final Color TEXT_WHITE = new Color(248, 250, 255);
    private static final Color TEXT_BODY = new Color(214, 220, 232);
    private static final Color TEXT_DIM = new Color(148, 156, 174);
    private static final Color TEXT_SHADOW = new Color(8, 9, 14, 240);

    private final BufferedImage backdrop;
    private final BufferedImage cardPastActive;
    private final BufferedImage cardFutureActive;
    private final BufferedImage cardIdle;
    private final BufferedImage specialPreview;
    private final BufferedImage[] previews = new BufferedImage[2];

    private final Font stageFont;
    private final Font kickerFont;
    private final Font titleFont;
    private final Font bossFont;
    private final Font bodyFont;
    private final Font ribbonFont;
    private final Font keyFont;
    private final Font hintFont;

    private int selected;
    private double animTime;

    public LevelSelectScreen(Game game) {
        super(game);
        backdrop = loadImage(BACKDROP_PATH);
        cardPastActive = loadImage(CARD_PAST_ACTIVE);
        cardFutureActive = loadImage(CARD_FUTURE_ACTIVE);
        cardIdle = loadImage(CARD_IDLE);
        specialPreview = loadImage(LevelFactory.SPECIAL_BACKDROP);
        previews[0] = loadImage(PREVIEW_PATHS[0]);
        previews[1] = loadImage(PREVIEW_PATHS[1]);

        Font displayBase = loadFont(DISPLAY_FONT_PATH, Font.SANS_SERIF, Font.BOLD | Font.ITALIC);
        Font titleBase = loadFont(TITLE_FONT_PATH, Font.SANS_SERIF, Font.BOLD);
        Font boldBase = loadFont(BOLD_FONT_PATH, Font.SANS_SERIF, Font.BOLD);
        Font uiBase = loadFont(UI_FONT_PATH, Font.SANS_SERIF, Font.PLAIN);

        stageFont = titleBase.deriveFont(Font.BOLD, 12.5f);
        kickerFont = titleBase.deriveFont(Font.BOLD, 12.5f);
        titleFont = displayBase.deriveFont(Font.BOLD | Font.ITALIC, 36f);
        bossFont = boldBase.deriveFont(Font.BOLD, 12f);
        bodyFont = uiBase.deriveFont(Font.PLAIN, 13.5f);
        ribbonFont = displayBase.deriveFont(Font.BOLD | Font.ITALIC, 16f);
        keyFont = boldBase.deriveFont(Font.BOLD, 12f);
        hintFont = uiBase.deriveFont(Font.PLAIN, 13.5f);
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
                // Fall back to system font below
            }
        }
        return new Font(fallbackFamily, fallbackStyle, 14);
    }

    @Override
    public void onEnter() {
        selected = Math.max(0, Math.min(1, game.getSession().chapter - 1));
        animTime = 0;
    }

    @Override
    public void update(double dt) {
        animTime += dt;
        InputHandler in = game.getInput();
        if (in.wasPressed(KeyEvent.VK_LEFT) || in.wasPressed(KeyEvent.VK_RIGHT)
                || in.wasPressed(KeyEvent.VK_UP) || in.wasPressed(KeyEvent.VK_DOWN)
                || in.wasPressed(KeyEvent.VK_A) || in.wasPressed(KeyEvent.VK_D)
                || in.wasPressed(KeyEvent.VK_W) || in.wasPressed(KeyEvent.VK_S)) {
            selected = 1 - selected;
        }
        if (in.wasPressed(KeyEvent.VK_ESCAPE)) {
            game.setState(GameState.MAIN_MENU);
            return;
        }
        if (in.wasPressed(KeyEvent.VK_F)
                || (in.wasPrimaryClicked() && SPECIAL_CARD.contains(in.clickX(), in.clickY()))) {
            game.getSession().friezaChallenge = true;
            game.setState(GameState.PLAYING);
            return;
        }
        if ((in.wasPressed(KeyEvent.VK_ENTER) || in.wasPressed(KeyEvent.VK_SPACE))
                && game.getProgress().isUnlocked(selected + 1)) {
            game.getSession().friezaChallenge = false;
            game.getSession().chapter = selected + 1;
            game.setState(GameState.PLAYING);
        }
    }

    @Override
    public void render(Graphics2D target) {
        Graphics2D g = (Graphics2D) target.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);

        drawBackdrop(g);

        int totalW = CARD_W * 2 + CARD_GAP;
        int startX = (Game.WIDTH - totalW) / 2;
        drawChapterCard(g, 0, startX, CARD_Y, selected == 0);
        drawChapterCard(g, 1, startX + CARD_W + CARD_GAP, CARD_Y, selected == 1);

        drawSpecialCard(g);
        drawFooter(g);
        g.dispose();
    }

    private void drawBackdrop(Graphics2D g) {
        if (backdrop == null) {
            UiKit.background(g, new Color(18, 20, 30), new Color(10, 11, 16));
            return;
        }
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(backdrop, 0, 0, Game.WIDTH, Game.HEIGHT, null);
    }

    private void drawChapterCard(Graphics2D g, int idx, int x, int y, boolean focused) {
        int chapter = idx + 1;
        TileType info = TileType.of(chapter);
        boolean unlocked = game.getProgress().isUnlocked(chapter);
        boolean completed = chapter == 1 && game.getProgress().isUnlocked(2);

        Color accent = chapter == 1 ? PAST_ACCENT : FUTURE_ACCENT;
        Color hi = chapter == 1 ? PAST_HI : FUTURE_HI;

        int lift = focused ? -7 : 3;
        int cy = y + lift;

        // 1. Deep shadow under card
        g.setColor(new Color(4, 5, 10, focused ? 170 : 110));
        g.fillRoundRect(x + 8, cy + 14, CARD_W, CARD_H, 16, 16);

        // 2. Arena viewport clipped to chamfered top octagon
        drawPreviewWindow(g, previews[idx], info, x + PREV_OX, cy + PREV_OY, PREV_W, PREV_H,
                chapter, accent, focused, unlocked);

        // 3. Battle-forged gunmetal & energy frame overlaid on top
        BufferedImage frameImg = focused ? (chapter == 1 ? cardPastActive : cardFutureActive) : cardIdle;
        if (frameImg != null) {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(frameImg, x - CARD_PAD_OUTER, cy - CARD_PAD_OUTER, null);
        }

        // 4. Animated sharp combat chevrons flanking the focused card
        if (focused) {
            int pulse = (int) Math.round(Math.sin(animTime * 5.0) * 3.5);
            int midY = cy + 232;
            drawBladeChevron(g, x - 18 - pulse, midY, accent, true);
            drawBladeChevron(g, x + CARD_W + 18 + pulse, midY, accent, false);
        }

        // 5. Crisp combat briefing inside lower armor plaque (y = cy+240 .. cy+444)
        int textX = x + 32;
        int contentW = CARD_W - 64;

        // Kicker with slanted accent bar
        g.setColor(focused ? accent : TEXT_DIM);
        g.fillRect(textX, cy + 252, 4, 14);
        String kicker = "CHƯƠNG 0" + chapter + "   //   "
                + (chapter == 1 ? "KỶ NGUYÊN CỔ ĐẠI" : "ĐÔ THỊ TƯƠNG LAI");
        g.setFont(kickerFont);
        drawShadowText(g, kicker, textX + 12, cy + 264, focused ? hi : TEXT_DIM);

        // Bold italic combat title
        String title = info.placeName.toUpperCase(Locale.ROOT);
        g.setFont(titleFont);
        int titleY = cy + 303;
        g.setColor(TEXT_SHADOW);
        g.drawString(title, textX + 3, titleY + 3);
        if (focused) {
            Paint old = g.getPaint();
            g.setPaint(new GradientPaint(0, titleY - 30, Color.WHITE, 0, titleY + 4, hi));
            g.drawString(title, textX, titleY);
            g.setPaint(old);
        } else {
            g.setColor(new Color(188, 196, 212));
            g.drawString(title, textX, titleY);
        }

        // Crimson Boss Target Tag
        String bossText = "BOSS  //  " + info.bossName.toUpperCase(Locale.ROOT);
        g.setFont(bossFont);
        FontMetrics bfm = g.getFontMetrics();
        int bw = bfm.stringWidth(bossText) + 26;
        int by = cy + 314;
        Path2D bossTag = new Path2D.Double();
        bossTag.moveTo(textX + 6, by);
        bossTag.lineTo(textX + bw, by);
        bossTag.lineTo(textX + bw - 6, by + 23);
        bossTag.lineTo(textX, by + 23);
        bossTag.closePath();

        g.setColor(focused ? new Color(64, 14, 22, 230) : new Color(34, 16, 22, 195));
        g.fill(bossTag);
        g.setColor(focused ? CRIMSON : new Color(156, 62, 74, 175));
        g.setStroke(new BasicStroke(1.5f));
        g.draw(bossTag);
        g.setStroke(new BasicStroke(1f));
        drawShadowText(g, bossText, textX + 13, by + 16, focused ? CRIMSON_SOFT : new Color(186, 128, 134));

        // Short gritty briefing
        String summary = chapter == 1
                ? "Đột kích tàn tích đồng hồ cổ đại, hạ gục Vệ Thần Thời Gian."
                : "Đột phá đô thị cơ giới tương lai, nghiền nát Lõi Hư Không.";
        g.setFont(bodyFont);
        List<String> lines = wrapLines(summary, g.getFontMetrics(), contentW);
        Color bodyColor = focused ? TEXT_BODY : TEXT_DIM;
        for (int i = 0; i < lines.size() && i < 2; i++) {
            drawShadowText(g, lines.get(i), textX, cy + 360 + i * 20, bodyColor);
        }

        // Skewed combat action bar at bottom of plaque
        String cta;
        if (!unlocked) {
            cta = "BỊ KHÓA";
        } else if (completed) {
            cta = focused ? "TÁI CHIẾN  •  ĐÃ CHINH PHỤC" : "ĐÃ CHINH PHỤC";
        } else {
            cta = focused ? "CHIẾN ĐẤU NGAY" : "SẴN SÀNG";
        }
        drawCombatButton(g, textX, cy + 394, contentW, 38, cta, accent, focused, unlocked, completed);
    }

    private void drawPreviewWindow(Graphics2D g, BufferedImage img, TileType info,
                                   int x, int y, int w, int h, int chapter, Color accent,
                                   boolean focused, boolean unlocked) {
        Graphics2D pg = (Graphics2D) g.create();
        int c = 18;
        Path2D clip = new Path2D.Double();
        clip.moveTo(x + c, y);
        clip.lineTo(x + w - c, y);
        clip.lineTo(x + w, y + c);
        clip.lineTo(x + w, y + h);
        clip.lineTo(x, y + h);
        clip.lineTo(x, y + c);
        clip.closePath();
        pg.clip(clip);

        if (img != null) {
            pg.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            double scale = Math.max(w / (double) img.getWidth(), h / (double) img.getHeight());
            int dw = (int) Math.round(img.getWidth() * scale);
            int dh = (int) Math.round(img.getHeight() * scale);
            pg.drawImage(img, x + (w - dw) / 2, y + (h - dh) / 2, dw, dh, null);
        } else {
            pg.setPaint(new GradientPaint(x, y, info.bgTop, x, y + h, info.bgBottom));
            pg.fillRect(x, y, w, h);
        }

        // Dramatic battle contrast gradient on top & bottom of viewport
        pg.setPaint(new GradientPaint(x, y, new Color(8, 10, 16, 125),
                x, y + 44, new Color(8, 10, 16, 0)));
        pg.fillRect(x, y, w, 44);
        pg.setPaint(new GradientPaint(x, y + h - 58, new Color(8, 10, 16, 0),
                x, y + h, new Color(8, 10, 16, 195)));
        pg.fillRect(x, y + h - 58, w, 58);

        // Tactical corner reticles when focused & unlocked
        if (focused && unlocked) {
            pg.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 165));
            pg.setStroke(new BasicStroke(2f));
            int rx = x + w - 24;
            int ry = y + 20;
            pg.drawLine(rx - 14, ry, rx, ry);
            pg.drawLine(rx, ry, rx, ry + 14);
            pg.setStroke(new BasicStroke(1f));
        }

        // Stage badge top-left inside preview
        String stage = "STAGE 0" + chapter;
        pg.setFont(stageFont);
        int sw = pg.getFontMetrics().stringWidth(stage) + 22;
        int sx = x + 22;
        int sy = y + 16;
        Path2D badge = new Path2D.Double();
        badge.moveTo(sx + 6, sy);
        badge.lineTo(sx + sw, sy);
        badge.lineTo(sx + sw - 6, sy + 22);
        badge.lineTo(sx, sy + 22);
        badge.closePath();
        pg.setColor(new Color(10, 12, 18, 225));
        pg.fill(badge);
        pg.setColor(focused ? accent : TEXT_DIM);
        pg.setStroke(new BasicStroke(1.5f));
        pg.draw(badge);
        pg.setStroke(new BasicStroke(1f));
        drawShadowText(pg, stage, sx + 11, sy + 16, focused ? TEXT_WHITE : TEXT_DIM);

        if (!focused && unlocked) {
            pg.setColor(new Color(8, 10, 16, 105));
            pg.fillRect(x, y, w, h);
        }

        if (!unlocked) {
            pg.setColor(new Color(10, 8, 14, 185));
            pg.fillRect(x, y, w, h);
            drawLockEmblem(pg, x + w / 2, y + h / 2);
        }

        pg.dispose();
    }

    private void drawLockEmblem(Graphics2D g, int cx, int cy) {
        Path2D hex = new Path2D.Double();
        int r = 34;
        for (int i = 0; i < 6; i++) {
            double a = Math.PI / 6.0 + i * Math.PI / 3.0;
            double px = cx + r * Math.cos(a);
            double py = cy + r * Math.sin(a);
            if (i == 0) hex.moveTo(px, py); else hex.lineTo(px, py);
        }
        hex.closePath();
        g.setColor(new Color(26, 12, 16, 235));
        g.fill(hex);
        g.setColor(CRIMSON);
        g.setStroke(new BasicStroke(2.5f));
        g.draw(hex);

        g.setColor(TEXT_WHITE);
        g.setStroke(new BasicStroke(3f));
        g.drawArc(cx - 9, cy - 18, 18, 18, 0, 180);
        g.fillRoundRect(cx - 13, cy - 7, 26, 20, 4, 4);
        g.setColor(new Color(26, 12, 16));
        g.fillOval(cx - 3, cy - 1, 6, 6);
        g.fillRect(cx - 1, cy + 4, 3, 5);
        g.setStroke(new BasicStroke(1f));
    }

    private void drawCombatButton(Graphics2D g, int x, int y, int w, int h, String text,
                                  Color accent, boolean focused, boolean unlocked, boolean completed) {
        Path2D bar = new Path2D.Double();
        bar.moveTo(x + 10, y);
        bar.lineTo(x + w, y);
        bar.lineTo(x + w - 10, y + h);
        bar.lineTo(x, y + h);
        bar.closePath();

        Paint old = g.getPaint();
        if (focused && unlocked) {
            Color darkEdge = new Color(accent.getRed() / 2, accent.getGreen() / 2, accent.getBlue() / 2, 235);
            g.setPaint(new LinearGradientPaint(x, 0, x + w, 0,
                    new float[]{0f, 0.5f, 1f},
                    new Color[]{darkEdge, accent, darkEdge}));
            g.fill(bar);

            // Speed slash stripes on left and right edges of active button
            g.setColor(new Color(255, 255, 255, 75));
            for (int i = 0; i < 2; i++) {
                int lx = x + 14 + i * 10;
                Path2D s1 = new Path2D.Double();
                s1.moveTo(lx + 5, y + 5); s1.lineTo(lx + 10, y + 5);
                s1.lineTo(lx + 4, y + h - 5); s1.lineTo(lx - 1, y + h - 5);
                s1.closePath();
                g.fill(s1);

                int rx = x + w - 24 - i * 10;
                Path2D s2 = new Path2D.Double();
                s2.moveTo(rx + 5, y + 5); s2.lineTo(rx + 10, y + 5);
                s2.lineTo(rx + 4, y + h - 5); s2.lineTo(rx - 1, y + h - 5);
                s2.closePath();
                g.fill(s2);
            }

            g.setColor(new Color(255, 252, 238, 220));
            g.setStroke(new BasicStroke(1.8f));
            g.draw(bar);
            g.setStroke(new BasicStroke(1f));
        } else {
            g.setColor(new Color(14, 16, 24, 225));
            g.fill(bar);
            Color border = !unlocked ? new Color(172, 54, 68, 195)
                    : (completed ? new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 150)
                            : new Color(96, 104, 122, 165));
            g.setColor(border);
            g.setStroke(new BasicStroke(1.5f));
            g.draw(bar);
            g.setStroke(new BasicStroke(1f));
        }
        g.setPaint(old);

        g.setFont(ribbonFont);
        FontMetrics fm = g.getFontMetrics();
        int tx = x + (w - fm.stringWidth(text)) / 2;
        int ty = y + (h - fm.getHeight()) / 2 + fm.getAscent();
        Color labelColor = (focused && unlocked) ? Color.WHITE
                : (!unlocked ? CRIMSON_SOFT : TEXT_DIM);
        drawShadowText(g, text, tx, ty, labelColor);
    }

    private void drawBladeChevron(Graphics2D g, int cx, int cy, Color accent, boolean pointRight) {
        int d = pointRight ? 1 : -1;
        Path2D p = new Path2D.Double();
        p.moveTo(cx + d * 11, cy);
        p.lineTo(cx - d * 3, cy - 11);
        p.lineTo(cx + d * 1, cy);
        p.lineTo(cx - d * 3, cy + 11);
        p.closePath();
        g.setColor(accent);
        g.fill(p);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(1.2f));
        g.draw(p);
        g.setStroke(new BasicStroke(1f));
    }

    private void drawSpecialCard(Graphics2D g) {
        int x = SPECIAL_CARD.x, y = SPECIAL_CARD.y;
        int width = SPECIAL_CARD.width, height = SPECIAL_CARD.height;
        TileType theme = TileType.SPECIAL;
        InputHandler in = game.getInput();
        boolean hovered = SPECIAL_CARD.contains(in.pointerX(), in.pointerY());
        g.setColor(hovered ? new Color(24, 60, 54) : new Color(13, 32, 32));
        g.fillRect(x, y, width, height);
        if (specialPreview != null) {
            g.drawImage(specialPreview, x + 3, y + 3, 77, height - 6, null);
        }
        g.setColor(theme.accent);
        g.drawRect(x, y, width - 1, height - 1);
        g.setFont(kickerFont);
        g.drawString("SPECIAL CHAPTER", x + 94, y + 24);
        g.setFont(bodyFont);
        g.setColor(TEXT_WHITE);
        g.drawString(theme.placeName, x + 232, y + 24);
        drawKeyPrompt(g, x + width - 119, y + 24, "F", "Đấu Frieza", theme.accent);
    }

    private void drawFooter(Graphics2D g) {
        int cy = 702;
        if (selected == 1 && !game.getProgress().isUnlocked(2)) {
            String msg = "Đánh bại Boss Chương 1 — Quá Khứ để mở khóa Chương 2";
            g.setFont(hintFont);
            int mw = g.getFontMetrics().stringWidth(msg) + 34;
            int mx = (Game.WIDTH - mw) / 2;
            Path2D warn = new Path2D.Double();
            warn.moveTo(mx + 8, cy - 19);
            warn.lineTo(mx + mw, cy - 19);
            warn.lineTo(mx + mw - 8, cy + 11);
            warn.lineTo(mx, cy + 11);
            warn.closePath();
            g.setColor(new Color(52, 14, 20, 225));
            g.fill(warn);
            g.setColor(CRIMSON);
            g.setStroke(new BasicStroke(1.5f));
            g.draw(warn);
            g.setStroke(new BasicStroke(1f));
            drawShadowText(g, msg, mx + 17, cy, CRIMSON_SOFT);
            drawKeyPrompt(g, 1126, cy, "ESC", "Quay lại", TEXT_DIM);
            return;
        }

        Color activeAccent = selected == 0 ? PAST_ACCENT : FUTURE_ACCENT;
        int w1 = measureKeyPrompt(g, "A / D", "Chọn chương");
        int w2 = measureKeyPrompt(g, "ENTER", "Chiến đấu");
        int w3 = measureKeyPrompt(g, "ESC", "Quay lại");
        int gap = 46;
        int x = (Game.WIDTH - (w1 + w2 + w3 + gap * 2)) / 2;

        drawKeyPrompt(g, x, cy, "A / D", "Chọn chương", activeAccent); x += w1 + gap;
        drawKeyPrompt(g, x, cy, "ENTER", "Chiến đấu", activeAccent); x += w2 + gap;
        drawKeyPrompt(g, x, cy, "ESC", "Quay lại", TEXT_DIM);
    }

    private int measureKeyPrompt(Graphics2D g, String key, String label) {
        g.setFont(keyFont);
        int kw = g.getFontMetrics().stringWidth(key) + 18;
        g.setFont(hintFont);
        return kw + 10 + g.getFontMetrics().stringWidth(label);
    }

    private void drawKeyPrompt(Graphics2D g, int x, int baselineY, String key, String label, Color accent) {
        g.setFont(keyFont);
        int kw = g.getFontMetrics().stringWidth(key) + 18;
        int boxY = baselineY - 18;
        Path2D box = new Path2D.Double();
        box.moveTo(x + 5, boxY);
        box.lineTo(x + kw, boxY);
        box.lineTo(x + kw - 5, boxY + 25);
        box.lineTo(x, boxY + 25);
        box.closePath();

        g.setColor(new Color(16, 18, 26, 225));
        g.fill(box);
        g.setColor(accent);
        g.setStroke(new BasicStroke(1.5f));
        g.draw(box);
        g.setStroke(new BasicStroke(1f));

        g.setColor(TEXT_WHITE);
        g.drawString(key, x + 9, baselineY - 1);

        g.setFont(hintFont);
        drawShadowText(g, label, x + kw + 10, baselineY - 1, TEXT_BODY);
    }

    private void drawShadowText(Graphics2D g, String text, int x, int y, Color color) {
        g.setColor(TEXT_SHADOW);
        g.drawString(text, x + 1, y + 2);
        g.setColor(color);
        g.drawString(text, x, y);
    }

    private List<String> wrapLines(String text, FontMetrics fm, int maxWidth) {
        List<String> out = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String word : text.split(" ")) {
            String candidate = current.length() == 0 ? word : current + " " + word;
            if (fm.stringWidth(candidate) > maxWidth && current.length() > 0) {
                out.add(current.toString());
                current = new StringBuilder(word);
            } else {
                current = new StringBuilder(candidate);
            }
        }
        if (current.length() > 0) out.add(current.toString());
        return out;
    }
}
