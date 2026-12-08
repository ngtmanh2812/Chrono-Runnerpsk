package chronorunner.ui;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.Paint;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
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

/**
 * Full-screen horizontal sliding carousel for chapter selection.
 * Each chapter displays its arena backdrop; A / D slides smoothly between chapters
 * and ENTER launches the active chapter.
 */
public class LevelSelectScreen extends Screen {

    private static final int CHAPTER_COUNT = 3;

    private static final String[] BACKDROP_PATHS = {
            "assets/backgrounds/chapter_1.png",
            "assets/backgrounds/chapter_2.png",
            LevelFactory.SPECIAL_BACKDROP
    };

    private static final TileType[] THEMES = {
            TileType.PAST,
            TileType.FUTURE,
            TileType.SPECIAL
    };

    private static final String[] KICKERS = {
            "CHƯƠNG 01   //   KỶ NGUYÊN CỔ ĐẠI",
            "CHƯƠNG 02   //   ĐÔ THỊ TƯƠNG LAI",
            "CHƯƠNG ĐẶC BIỆT   //   ĐẠI CHIẾN NAMEK"
    };

    private static final String[] BRIEFINGS = {
            "Đột kích tàn tích đồng hồ cổ đại, khám phá vết nứt thời gian và hạ gục Vệ Thần Thời Gian.",
            "Đột phá đô thị cơ giới tương lai bị máy móc kiểm soát, nghiền nát Lõi Hư Không.",
            "Thử thách đặc biệt tại Tàn Tích Đảo Nổi — lần lượt đánh bại Frieza, Golden Frieza và Black Frieza."
    };

    private static final String[] SHORT_LABELS = {
            "01  QUÁ KHỨ",
            "02  TƯƠNG LAI",
            "03  ĐẶC BIỆT"
    };

    private static final Color[] ACCENTS = {
            new Color(255, 136, 42),
            new Color(42, 214, 255),
            new Color(111, 227, 187)
    };

    private static final Color[] HIGHLIGHTS = {
            new Color(255, 224, 134),
            new Color(168, 244, 255),
            new Color(196, 255, 232)
    };

    private static final String DISPLAY_FONT_PATH = "assets/fonts/combat_display.ttf";
    private static final String TITLE_FONT_PATH = "assets/fonts/combat_title.ttf";
    private static final String BOLD_FONT_PATH = "assets/fonts/combat_bold.ttf";
    private static final String UI_FONT_PATH = "assets/fonts/combat_ui.ttf";

    private static final Color CRIMSON = new Color(255, 62, 82);
    private static final Color CRIMSON_SOFT = new Color(255, 152, 160);
    private static final Color TEXT_WHITE = new Color(248, 250, 255);
    private static final Color TEXT_BODY = new Color(224, 230, 240);
    private static final Color TEXT_DIM = new Color(162, 170, 188);
    private static final Color TEXT_SHADOW = new Color(6, 8, 14, 235);

    private static final Rectangle LEFT_ARROW_HIT = new Rectangle(24, Game.HEIGHT / 2 - 64, 72, 128);
    private static final Rectangle RIGHT_ARROW_HIT = new Rectangle(Game.WIDTH - 96, Game.HEIGHT / 2 - 64, 72, 128);
    private static final Rectangle CTA_HIT = new Rectangle(92, 570, 360, 50);

    private final BufferedImage[] backdrops = new BufferedImage[CHAPTER_COUNT];
    private final Rectangle[] tabHits = new Rectangle[CHAPTER_COUNT];

    private final Font headerFont;
    private final Font tabFont;
    private final Font kickerFont;
    private final Font titleFont;
    private final Font bossFont;
    private final Font bodyFont;
    private final Font ctaFont;
    private final Font keyFont;
    private final Font hintFont;

    private int targetSlot;
    private double scrollPos;
    private double animTime;
    private double lockShakeTimer;

    public LevelSelectScreen(Game game) {
        super(game);
        for (int i = 0; i < CHAPTER_COUNT; i++) {
            backdrops[i] = loadImage(BACKDROP_PATHS[i]);
        }

        int tabW = 172;
        int tabH = 30;
        int tabGap = 14;
        int totalTabW = CHAPTER_COUNT * tabW + (CHAPTER_COUNT - 1) * tabGap;
        int tabStartX = (Game.WIDTH - totalTabW) / 2;
        for (int i = 0; i < CHAPTER_COUNT; i++) {
            tabHits[i] = new Rectangle(tabStartX + i * (tabW + tabGap), 36, tabW, tabH);
        }

        Font displayBase = loadFont(DISPLAY_FONT_PATH, Font.SANS_SERIF, Font.BOLD | Font.ITALIC);
        Font titleBase = loadFont(TITLE_FONT_PATH, Font.SANS_SERIF, Font.BOLD);
        Font boldBase = loadFont(BOLD_FONT_PATH, Font.SANS_SERIF, Font.BOLD);
        Font uiBase = loadFont(UI_FONT_PATH, Font.SANS_SERIF, Font.PLAIN);

        headerFont = titleBase.deriveFont(Font.BOLD, 14f);
        tabFont = boldBase.deriveFont(Font.BOLD, 12.5f);
        kickerFont = titleBase.deriveFont(Font.BOLD, 14.5f);
        titleFont = displayBase.deriveFont(Font.BOLD | Font.ITALIC, 62f);
        bossFont = boldBase.deriveFont(Font.BOLD, 14f);
        bodyFont = uiBase.deriveFont(Font.PLAIN, 16f);
        ctaFont = displayBase.deriveFont(Font.BOLD | Font.ITALIC, 18.5f);
        keyFont = boldBase.deriveFont(Font.BOLD, 12.5f);
        hintFont = uiBase.deriveFont(Font.PLAIN, 14f);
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
        int startIdx = game.getSession().friezaChallenge
                ? 2
                : Math.max(0, Math.min(1, game.getSession().chapter - 1));
        targetSlot = startIdx;
        scrollPos = startIdx;
        animTime = 0;
        lockShakeTimer = 0;
    }

    @Override
    public void update(double dt) {
        animTime += dt;
        if (lockShakeTimer > 0) {
            lockShakeTimer = Math.max(0, lockShakeTimer - dt);
        }

        double diff = targetSlot - scrollPos;
        if (Math.abs(diff) < 0.0012) {
            scrollPos = targetSlot;
        } else {
            double factor = 1.0 - Math.exp(-11.5 * Math.min(dt, 0.05));
            scrollPos += diff * factor;
        }

        InputHandler in = game.getInput();

        if (in.wasPressed(KeyEvent.VK_ESCAPE)) {
            game.setState(GameState.MAIN_MENU);
            return;
        }

        if (in.wasPressed(KeyEvent.VK_A) || in.wasPressed(KeyEvent.VK_LEFT)) {
            targetSlot--;
            lockShakeTimer = 0;
        } else if (in.wasPressed(KeyEvent.VK_D) || in.wasPressed(KeyEvent.VK_RIGHT)) {
            targetSlot++;
            lockShakeTimer = 0;
        }

        if (in.wasPressed(KeyEvent.VK_F)) {
            jumpToChapterIndex(2);
        }

        if (in.wasPrimaryClicked()) {
            int cx = in.clickX();
            int cy = in.clickY();
            if (LEFT_ARROW_HIT.contains(cx, cy)) {
                targetSlot--;
                lockShakeTimer = 0;
                return;
            }
            if (RIGHT_ARROW_HIT.contains(cx, cy)) {
                targetSlot++;
                lockShakeTimer = 0;
                return;
            }
            for (int i = 0; i < CHAPTER_COUNT; i++) {
                if (tabHits[i].contains(cx, cy)) {
                    jumpToChapterIndex(i);
                    return;
                }
            }
            if (CTA_HIT.contains(cx, cy)) {
                launchSelectedChapter();
                return;
            }
        }

        if (in.wasPressed(KeyEvent.VK_ENTER) || in.wasPressed(KeyEvent.VK_SPACE)) {
            launchSelectedChapter();
        }
    }

    private void jumpToChapterIndex(int desiredIdx) {
        int currentIdx = activeChapterIndex();
        if (currentIdx == desiredIdx) return;
        int delta = desiredIdx - currentIdx;
        if (delta > 1) delta -= CHAPTER_COUNT;
        if (delta < -1) delta += CHAPTER_COUNT;
        targetSlot += delta;
        lockShakeTimer = 0;
    }

    private int activeChapterIndex() {
        return Math.floorMod(targetSlot, CHAPTER_COUNT);
    }

    private boolean isChapterUnlocked(int idx) {
        if (game.getSession().isPvp() || idx == 2) return true;
        return game.getProgress().isUnlocked(idx + 1);
    }

    private boolean isChapterCompleted(int idx) {
        return idx == 0 && game.getProgress().isUnlocked(2);
    }

    private void launchSelectedChapter() {
        int idx = activeChapterIndex();
        if (!isChapterUnlocked(idx)) {
            lockShakeTimer = 0.42;
            return;
        }
        if (idx == 2) {
            game.getSession().friezaChallenge = true;
            game.getSession().chapter = 3;
        } else {
            game.getSession().friezaChallenge = false;
            game.getSession().chapter = idx + 1;
        }
        game.setState(GameState.PLAYING);
    }

    @Override
    public void render(Graphics2D target) {
        Graphics2D g = (Graphics2D) target.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);

        int baseSlot = (int) Math.floor(scrollPos);
        double frac = scrollPos - baseSlot;
        int splitX = (int) Math.round((1.0 - frac) * Game.WIDTH);

        int leftIdx = Math.floorMod(baseSlot, CHAPTER_COUNT);
        int rightIdx = Math.floorMod(baseSlot + 1, CHAPTER_COUNT);

        if (splitX > 0) {
            drawChapterSlide(g, leftIdx, splitX - Game.WIDTH, 0, splitX, -frac);
        }
        if (splitX < Game.WIDTH) {
            drawChapterSlide(g, rightIdx, splitX, splitX, Game.WIDTH - splitX, 1.0 - frac);
        }

        if (splitX > 2 && splitX < Game.WIDTH - 2) {
            Color seamColor = ACCENTS[activeChapterIndex()];
            g.setColor(new Color(seamColor.getRed(), seamColor.getGreen(), seamColor.getBlue(), 140));
            g.fillRect(splitX - 3, 0, 6, Game.HEIGHT);
            g.setColor(new Color(255, 255, 255, 220));
            g.fillRect(splitX - 1, 0, 2, Game.HEIGHT);
        }

        drawTopBar(g);
        drawSideArrows(g);
        drawFooter(g);

        g.dispose();
    }

    private void drawChapterSlide(Graphics2D g, int idx, int slideX, int clipX, int clipW, double distFromCenter) {
        Graphics2D sg = (Graphics2D) g.create();
        sg.clipRect(clipX, 0, clipW, Game.HEIGHT);

        TileType theme = THEMES[idx];
        Color accent = ACCENTS[idx];
        Color hi = HIGHLIGHTS[idx];
        boolean unlocked = isChapterUnlocked(idx);
        boolean completed = isChapterCompleted(idx);

        BufferedImage bg = backdrops[idx];
        if (bg != null) {
            sg.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            double breath = 1.02 + Math.sin(animTime * 0.7 + idx * 1.7) * 0.012;
            double scale = Math.max(Game.WIDTH / (double) bg.getWidth(), Game.HEIGHT / (double) bg.getHeight()) * breath;
            int dw = (int) Math.round(bg.getWidth() * scale);
            int dh = (int) Math.round(bg.getHeight() * scale);
            int parallaxBg = (int) Math.round(distFromCenter * -90.0);
            int dx = slideX + (Game.WIDTH - dw) / 2 + parallaxBg;
            int dy = (Game.HEIGHT - dh) / 2;
            sg.drawImage(bg, dx, dy, dw, dh, null);
        } else {
            sg.setPaint(new GradientPaint(slideX, 0, theme.bgTop, slideX, Game.HEIGHT, theme.bgBottom));
            sg.fillRect(slideX, 0, Game.WIDTH, Game.HEIGHT);
        }

        sg.setPaint(new GradientPaint(slideX, 0, new Color(6, 8, 14, 175),
                slideX, 130, new Color(6, 8, 14, 0)));
        sg.fillRect(slideX, 0, Game.WIDTH, 130);

        sg.setPaint(new GradientPaint(slideX, Game.HEIGHT - 320, new Color(6, 8, 14, 0),
                slideX, Game.HEIGHT, new Color(6, 8, 14, 238)));
        sg.fillRect(slideX, Game.HEIGHT - 320, Game.WIDTH, 320);

        sg.setPaint(new GradientPaint(slideX, 0, new Color(6, 8, 14, 185),
                slideX + 660, 0, new Color(6, 8, 14, 0)));
        sg.fillRect(slideX, 0, 660, Game.HEIGHT);

        if (!unlocked) {
            sg.setColor(new Color(8, 6, 12, 135));
            sg.fillRect(slideX, 0, Game.WIDTH, Game.HEIGHT);
            drawLockEmblem(sg, slideX + Game.WIDTH / 2, Game.HEIGHT / 2 - 42);
        }

        float contentAlpha = (float) Math.max(0.0, Math.min(1.0, 1.0 - Math.abs(distFromCenter) * 1.15));
        if (contentAlpha > 0.02f) {
            Composite oldComp = sg.getComposite();
            sg.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, contentAlpha));

            int shakeX = (!unlocked && lockShakeTimer > 0 && idx == activeChapterIndex())
                    ? (int) Math.round(Math.sin(lockShakeTimer * 48.0) * 9.0 * (lockShakeTimer / 0.42))
                    : 0;
            int textX = slideX + 92 + (int) Math.round(distFromCenter * 120.0) + shakeX;

            sg.setColor(unlocked ? accent : CRIMSON);
            sg.fillRect(textX, 344, 5, 18);
            sg.setFont(kickerFont);
            drawShadowText(sg, KICKERS[idx], textX + 16, 359, unlocked ? hi : CRIMSON_SOFT);

            String title = theme.placeName.toUpperCase(Locale.ROOT);
            sg.setFont(titleFont);
            int titleY = 428;
            sg.setColor(TEXT_SHADOW);
            sg.drawString(title, textX + 4, titleY + 4);
            Paint oldPaint = sg.getPaint();
            sg.setPaint(new GradientPaint(0, titleY - 52, Color.WHITE, 0, titleY + 8,
                    unlocked ? hi : new Color(195, 200, 214)));
            sg.drawString(title, textX, titleY);
            sg.setPaint(oldPaint);

            String bossText = "BOSS  //  " + theme.bossName.toUpperCase(Locale.ROOT);
            sg.setFont(bossFont);
            FontMetrics bfm = sg.getFontMetrics();
            int bw = bfm.stringWidth(bossText) + 32;
            int by = 446;
            Path2D bossTag = slantedBox(textX, by, bw, 28, 8);
            sg.setColor(new Color(62, 12, 22, 225));
            sg.fill(bossTag);
            sg.setColor(CRIMSON);
            sg.setStroke(new BasicStroke(1.6f));
            sg.draw(bossTag);
            sg.setStroke(new BasicStroke(1f));
            drawShadowText(sg, bossText, textX + 16, by + 19, CRIMSON_SOFT);

            String statusText = !unlocked ? "CHƯA MỞ KHÓA"
                    : (completed ? "ĐÃ CHINH PHỤC" : (idx == 2 ? "3 GIAI ĐOẠN BOSS" : "SẴN SÀNG"));
            int sx = textX + bw + 14;
            int sw = bfm.stringWidth(statusText) + 28;
            Path2D statusTag = slantedBox(sx, by, sw, 28, 8);
            sg.setColor(new Color(14, 18, 28, 215));
            sg.fill(statusTag);
            sg.setColor(unlocked ? accent : CRIMSON);
            sg.setStroke(new BasicStroke(1.4f));
            sg.draw(statusTag);
            sg.setStroke(new BasicStroke(1f));
            drawShadowText(sg, statusText, sx + 14, by + 19, unlocked ? hi : CRIMSON_SOFT);

            sg.setFont(bodyFont);
            List<String> lines = wrapLines(BRIEFINGS[idx], sg.getFontMetrics(), 580);
            for (int i = 0; i < lines.size() && i < 2; i++) {
                drawShadowText(sg, lines.get(i), textX, 508 + i * 24, unlocked ? TEXT_BODY : TEXT_DIM);
            }

            String ctaLabel = game.getSession().isPvp()
                    ? "VÀO ĐẤU 1v1  •  NHẤN ENTER"
                    : (!unlocked
                            ? "BỊ KHÓA  •  HẠ BOSS CHƯƠNG 1"
                            : (completed ? "TÁI CHIẾN  •  NHẤN ENTER" : "CHỌN CHƯƠNG  •  NHẤN ENTER"));
            boolean ctaHovered = CTA_HIT.contains(game.getInput().pointerX(), game.getInput().pointerY());
            drawCombatButton(sg, textX, 570, CTA_HIT.width, CTA_HIT.height, ctaLabel, accent, unlocked, ctaHovered);

            sg.setComposite(oldComp);
        }

        sg.dispose();
    }

    private void drawTopBar(Graphics2D g) {
        int activeIdx = activeChapterIndex();
        Color accent = ACCENTS[activeIdx];
        InputHandler in = game.getInput();

        g.setFont(headerFont);
        drawShadowText(g, game.getSession().isPvp() ? "CHỌN ĐẤU TRƯỜNG 1v1" : "CHỌN CHƯƠNG", 42, 56, TEXT_WHITE);
        g.setColor(accent);
        g.fillRect(42, 64, 128, 3);

        String counter = String.format("0%d  /  0%d", activeIdx + 1, CHAPTER_COUNT);
        g.setFont(headerFont);
        int cw = g.getFontMetrics().stringWidth(counter);
        drawShadowText(g, counter, Game.WIDTH - 42 - cw, 56, HIGHLIGHTS[activeIdx]);

        for (int i = 0; i < CHAPTER_COUNT; i++) {
            Rectangle r = tabHits[i];
            boolean isCurrent = (i == activeIdx);
            boolean hovered = r.contains(in.pointerX(), in.pointerY());
            Color tabAccent = ACCENTS[i];

            Path2D pill = slantedBox(r.x, r.y, r.width, r.height, 8);
            if (isCurrent) {
                g.setColor(new Color(tabAccent.getRed(), tabAccent.getGreen(), tabAccent.getBlue(), 58));
            } else if (hovered) {
                g.setColor(new Color(255, 255, 255, 32));
            } else {
                g.setColor(new Color(12, 15, 24, 185));
            }
            g.fill(pill);

            g.setColor(isCurrent ? tabAccent : (hovered ? TEXT_WHITE : new Color(112, 122, 142, 150)));
            g.setStroke(new BasicStroke(isCurrent ? 2.0f : 1.2f));
            g.draw(pill);
            g.setStroke(new BasicStroke(1f));

            g.setFont(tabFont);
            FontMetrics fm = g.getFontMetrics();
            String label = SHORT_LABELS[i];
            int tx = r.x + (r.width - fm.stringWidth(label)) / 2;
            int ty = r.y + (r.height - fm.getHeight()) / 2 + fm.getAscent();
            drawShadowText(g, label, tx, ty, isCurrent ? TEXT_WHITE : TEXT_DIM);
        }
    }

    private void drawSideArrows(Graphics2D g) {
        int activeIdx = activeChapterIndex();
        Color accent = ACCENTS[activeIdx];
        InputHandler in = game.getInput();
        int pulse = (int) Math.round(Math.sin(animTime * 4.5) * 4.0);

        drawArrowControl(g, LEFT_ARROW_HIT, "A", true,
                LEFT_ARROW_HIT.contains(in.pointerX(), in.pointerY()), accent, -pulse);
        drawArrowControl(g, RIGHT_ARROW_HIT, "D", false,
                RIGHT_ARROW_HIT.contains(in.pointerX(), in.pointerY()), accent, pulse);
    }

    private void drawArrowControl(Graphics2D g, Rectangle hit, String key, boolean left,
                                  boolean hovered, Color accent, int offsetX) {
        int cx = hit.x + hit.width / 2 + offsetX;
        int cy = hit.y + hit.height / 2 - 12;

        g.setColor(hovered
                ? new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 70)
                : new Color(8, 10, 18, 165));
        g.fillOval(cx - 26, cy - 26, 52, 52);
        g.setColor(hovered ? Color.WHITE : accent);
        g.setStroke(new BasicStroke(hovered ? 2.2f : 1.6f));
        g.drawOval(cx - 26, cy - 26, 52, 52);

        int dir = left ? -1 : 1;
        Path2D chevron = new Path2D.Double();
        chevron.moveTo(cx - dir * 5, cy - 12);
        chevron.lineTo(cx + dir * 8, cy);
        chevron.lineTo(cx - dir * 5, cy + 12);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(chevron);
        g.setStroke(new BasicStroke(1f));

        g.setFont(keyFont);
        FontMetrics fm = g.getFontMetrics();
        int kw = 30;
        int kx = hit.x + (hit.width - kw) / 2;
        int ky = cy + 36;
        Shape box = slantedBox(kx, ky, kw, 22, 5);
        g.setColor(new Color(12, 15, 24, 220));
        g.fill(box);
        g.setColor(hovered ? Color.WHITE : accent);
        g.draw(box);
        drawShadowText(g, key, kx + (kw - fm.stringWidth(key)) / 2, ky + 15, TEXT_WHITE);
    }

    private void drawFooter(Graphics2D g) {
        int activeIdx = activeChapterIndex();
        Color accent = ACCENTS[activeIdx];
        int baselineY = Game.HEIGHT - 24;

        if (!isChapterUnlocked(activeIdx)) {
            String msg = "Đánh bại Boss Chương 1 — Quá Khứ để mở khóa Chương 2";
            g.setFont(hintFont);
            int mw = g.getFontMetrics().stringWidth(msg) + 34;
            int mx = (Game.WIDTH - mw) / 2;
            Path2D warn = slantedBox(mx, baselineY - 20, mw, 28, 8);
            g.setColor(new Color(54, 12, 20, 230));
            g.fill(warn);
            g.setColor(CRIMSON);
            g.setStroke(new BasicStroke(1.5f));
            g.draw(warn);
            g.setStroke(new BasicStroke(1f));
            drawShadowText(g, msg, mx + 17, baselineY - 1, CRIMSON_SOFT);
            drawKeyPrompt(g, Game.WIDTH - 160, baselineY, "ESC", "Quay lại", TEXT_DIM);
            return;
        }

        int w1 = measureKeyPrompt(g, "A / D", "Kéo chuyển chương");
        int w2 = measureKeyPrompt(g, "ENTER", "Chọn chương");
        int w3 = measureKeyPrompt(g, "ESC", "Quay lại");
        int gap = 42;
        int x = (Game.WIDTH - (w1 + w2 + w3 + gap * 2)) / 2;

        drawKeyPrompt(g, x, baselineY, "A / D", "Kéo chuyển chương", accent);
        x += w1 + gap;
        drawKeyPrompt(g, x, baselineY, "ENTER", "Chọn chương", accent);
        x += w2 + gap;
        drawKeyPrompt(g, x, baselineY, "ESC", "Quay lại", TEXT_DIM);
    }

    private void drawCombatButton(Graphics2D g, int x, int y, int w, int h, String text,
                                  Color accent, boolean unlocked, boolean hovered) {
        Path2D bar = slantedBox(x, y, w, h, 12);
        Paint old = g.getPaint();

        if (unlocked) {
            Color darkEdge = new Color(accent.getRed() / 2, accent.getGreen() / 2, accent.getBlue() / 2, 235);
            Color mid = hovered ? accent.brighter() : accent;
            g.setPaint(new LinearGradientPaint(x, 0, x + w, 0,
                    new float[]{0f, 0.5f, 1f},
                    new Color[]{darkEdge, mid, darkEdge}));
            g.fill(bar);

            g.setColor(new Color(255, 255, 255, 75));
            for (int i = 0; i < 2; i++) {
                int lx = x + 16 + i * 11;
                Path2D s1 = slantedBox(lx, y + 6, 7, h - 12, 4);
                g.fill(s1);
                int rx = x + w - 28 - i * 11;
                Path2D s2 = slantedBox(rx, y + 6, 7, h - 12, 4);
                g.fill(s2);
            }

            g.setColor(new Color(255, 252, 240, hovered ? 255 : 220));
            g.setStroke(new BasicStroke(hovered ? 2.4f : 1.8f));
            g.draw(bar);
            g.setStroke(new BasicStroke(1f));
        } else {
            g.setColor(new Color(24, 14, 18, 225));
            g.fill(bar);
            g.setColor(CRIMSON);
            g.setStroke(new BasicStroke(1.8f));
            g.draw(bar);
            g.setStroke(new BasicStroke(1f));
        }

        g.setPaint(old);
        g.setFont(ctaFont);
        FontMetrics fm = g.getFontMetrics();
        int tx = x + (w - fm.stringWidth(text)) / 2;
        int ty = y + (h - fm.getHeight()) / 2 + fm.getAscent();
        drawShadowText(g, text, tx, ty, unlocked ? Color.WHITE : CRIMSON_SOFT);
    }

    private void drawLockEmblem(Graphics2D g, int cx, int cy) {
        Path2D hex = new Path2D.Double();
        int r = 46;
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
        g.setStroke(new BasicStroke(2.8f));
        g.draw(hex);

        g.setColor(TEXT_WHITE);
        g.setStroke(new BasicStroke(3.4f));
        g.drawArc(cx - 12, cy - 24, 24, 24, 0, 180);
        g.fillRoundRect(cx - 17, cy - 9, 34, 26, 5, 5);
        g.setColor(new Color(26, 12, 16));
        g.fillOval(cx - 4, cy - 2, 8, 8);
        g.fillRect(cx - 2, cy + 5, 4, 7);
        g.setStroke(new BasicStroke(1f));
    }

    private Path2D slantedBox(int x, int y, int w, int h, int slant) {
        Path2D box = new Path2D.Double();
        box.moveTo(x + slant, y);
        box.lineTo(x + w, y);
        box.lineTo(x + w - slant, y + h);
        box.lineTo(x, y + h);
        box.closePath();
        return box;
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
        Path2D box = slantedBox(x, boxY, kw, 25, 5);

        g.setColor(new Color(14, 16, 24, 225));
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
