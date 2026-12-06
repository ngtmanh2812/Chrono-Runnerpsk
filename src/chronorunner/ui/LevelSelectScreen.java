package chronorunner.ui;

import java.awt.BasicStroke;
import java.awt.Color;
<<<<<<< HEAD
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.Paint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.KeyEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;
=======
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
>>>>>>> 3ac620c9abf4ba3134a3c68f8d5c7699b373200f

import javax.imageio.ImageIO;

import chronorunner.core.Game;
import chronorunner.core.GameState;
import chronorunner.core.InputHandler;
import chronorunner.core.Screen;
<<<<<<< HEAD
import chronorunner.world.TileType;

/** Golden-hour JRPG chapter selection screen using live arena previews. */
public class LevelSelectScreen extends Screen {

    private static final String BACKDROP_PATH = "assets/ui/chapter_select.png";
    private static final String[] PREVIEW_PATHS = {
            "assets/backgrounds/chapter_1.png",
            "assets/backgrounds/chapter_2.png"
    };

    private static final int CARD_W = 510;
    private static final int CARD_H = 446;
    private static final int CARD_Y = 166;
    private static final int CARD_GAP = 56;

    private static final Color PANEL_FILL = new Color(28, 18, 13, 228);
    private static final Color PANEL_FILL_ACTIVE = new Color(42, 26, 16, 238);
    private static final Color BORDER_IDLE = new Color(138, 102, 64);
    private static final Color BORDER_GOLD = new Color(255, 212, 114);
    private static final Color AMBER_GLOW = new Color(218, 146, 52);
    private static final Color TURQUOISE = new Color(84, 214, 206);
    private static final Color TEXT_MAIN = new Color(255, 248, 232);
    private static final Color TEXT_SOFT = new Color(216, 198, 174);
    private static final Color TEXT_SHADOW = new Color(20, 12, 8, 220);

    private final BufferedImage backdrop;
    private final BufferedImage[] previews = new BufferedImage[2];
=======

/** Two-chapter selection screen matching the supplied chapter-select artwork. */
public class LevelSelectScreen extends Screen {

    private static final String ART_PATH = "assets/ui/chapter_select.png";
    private static final int ART_W = 1585;
    private static final int ART_H = 992;
    private static final int[][] CARD_BOUNDS = {{179, 294, 545, 500}, {760, 294, 562, 500}};
    private static final Color CYAN = new Color(21, 222, 255);
    private static final Color DIM_CYAN = new Color(30, 126, 172);

    private final BufferedImage artwork;
>>>>>>> 3ac620c9abf4ba3134a3c68f8d5c7699b373200f
    private int selected;

    public LevelSelectScreen(Game game) {
        super(game);
<<<<<<< HEAD
        backdrop = loadImage(BACKDROP_PATH);
        previews[0] = loadImage(PREVIEW_PATHS[0]);
        previews[1] = loadImage(PREVIEW_PATHS[1]);
    }

    private BufferedImage loadImage(String path) {
        File file = new File(path);
=======
        artwork = loadArtwork();
    }

    private BufferedImage loadArtwork() {
        File file = new File(ART_PATH);
>>>>>>> 3ac620c9abf4ba3134a3c68f8d5c7699b373200f
        if (!file.isFile()) return null;
        try {
            return ImageIO.read(file);
        } catch (IOException e) {
<<<<<<< HEAD
            return null;
=======
            throw new IllegalStateException("Cannot read chapter selection artwork: " + file, e);
>>>>>>> 3ac620c9abf4ba3134a3c68f8d5c7699b373200f
        }
    }

    @Override
    public void onEnter() {
        selected = Math.max(0, Math.min(1, game.getSession().chapter - 1));
    }

    @Override
    public void update(double dt) {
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
        if ((in.wasPressed(KeyEvent.VK_ENTER) || in.wasPressed(KeyEvent.VK_SPACE))
                && game.getProgress().isUnlocked(selected + 1)) {
            game.getSession().chapter = selected + 1;
            game.setState(GameState.PLAYING);
        }
    }

    @Override
<<<<<<< HEAD
    public void render(Graphics2D target) {
        Graphics2D g = (Graphics2D) target.create();
        drawBackdrop(g);
        drawHeader(g);

        int totalW = CARD_W * 2 + CARD_GAP;
        int startX = (Game.WIDTH - totalW) / 2;
        drawChapterCard(g, 0, startX, CARD_Y, selected == 0);
        drawChapterCard(g, 1, startX + CARD_W + CARD_GAP, CARD_Y, selected == 1);

        drawFooter(g);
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

        Paint oldPaint = g.getPaint();
        g.setPaint(new GradientPaint(0, 0, new Color(24, 14, 14, 175),
                0, Game.HEIGHT, new Color(20, 12, 10, 195)));
        g.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);
        g.setPaint(oldPaint);
    }

    private void drawHeader(Graphics2D g) {
        int cx = Game.WIDTH / 2;
        UiKit.pixelCentered(g, "HÀNH TRÌNH DÒNG THỜI GIAN", 2, TURQUOISE, cx, 52, 3);
        UiKit.pixelCentered(g, "CHỌN CHƯƠNG", 6, TEXT_SHADOW, cx + 3, 117, 6);
        UiKit.pixelGold(g, "CHỌN CHƯƠNG", 6, cx, 114, 6);

        g.setColor(AMBER_GLOW);
        g.fillRect(cx - 180, 134, 160, 2);
        g.fillRect(cx + 20, 134, 160, 2);
        g.setColor(TURQUOISE);
        g.fillRect(cx - 4, 131, 8, 8);
    }

    private void drawChapterCard(Graphics2D g, int idx, int x, int y, boolean focused) {
        int chapter = idx + 1;
        TileType info = TileType.of(chapter);
        boolean unlocked = game.getProgress().isUnlocked(chapter);
        boolean completed = chapter == 1 && game.getProgress().isUnlocked(2);
        int lift = focused ? -6 : 0;
        int cy = y + lift;

        if (focused) {
            g.setColor(new Color(235, 164, 58, 70));
            g.fillRoundRect(x - 6, cy - 6, CARD_W + 12, CARD_H + 12, 22, 22);
        }

        g.setColor(focused ? PANEL_FILL_ACTIVE : PANEL_FILL);
        g.fillRoundRect(x, cy, CARD_W, CARD_H, 16, 16);

        int pad = 16;
        int prevW = CARD_W - pad * 2;
        int prevH = 204;
        int prevX = x + pad;
        int prevY = cy + pad;
        drawPreviewBanner(g, previews[idx], info, prevX, prevY, prevW, prevH, unlocked);

        int textX = x + 22;
        String badge = "CHƯƠNG " + chapter + "  •  " + (chapter == 1 ? "KỶ NGUYÊN CỔ ĐẠI" : "THÀNH PHỐ TƯƠNG LAI");
        UiKit.pixelLeft(g, badge, 2, focused ? BORDER_GOLD : TEXT_SOFT, textX, prevY + prevH + 34, 1);

        String title = info.placeName.toUpperCase(java.util.Locale.ROOT);
        UiKit.pixelLeft(g, title, 4, TEXT_SHADOW, textX + 2, prevY + prevH + 78, 3);
        UiKit.pixelLeft(g, title, 4, focused ? TEXT_MAIN : TEXT_SOFT, textX, prevY + prevH + 76, 3);

        UiKit.pixelLeft(g, "BOSS: " + info.bossName.toUpperCase(java.util.Locale.ROOT),
                2, TURQUOISE, textX, prevY + prevH + 108, 1);

        String summary = chapter == 1
                ? "Xuyên qua tàn tích đồng hồ cổ đại, đối đầu Vệ Thần Thời Gian."
                : "Tiến vào đô thị tương lai bị máy móc kiểm soát, phá hủy Lõi Hư Không.";
        List<String> wrapped = UiKit.wrap(g, summary, CARD_W - 44, UiKit.SMALL);
        for (int i = 0; i < wrapped.size() && i < 2; i++) {
            UiKit.pixelLeft(g, wrapped.get(i), 2, TEXT_SOFT, textX, prevY + prevH + 140 + i * 24, 0);
        }

        String status = !unlocked ? "ĐANG KHÓA" : (completed ? "ĐÃ HOÀN THÀNH" : "SẴN SÀNG");
        Color pillColor = !unlocked ? new Color(186, 98, 92) : (completed ? TURQUOISE : BORDER_GOLD);
        drawStatusPill(g, x + 22, cy + CARD_H - 54, CARD_W - 44, 38, status, pillColor, focused && unlocked);

        g.setColor(focused ? BORDER_GOLD : BORDER_IDLE);
        g.setStroke(new BasicStroke(focused ? 3.5f : 2f));
        g.drawRoundRect(x, cy, CARD_W, CARD_H, 16, 16);
        g.setStroke(new BasicStroke(1f));
    }

    private void drawPreviewBanner(Graphics2D g, BufferedImage img, TileType info,
                                   int x, int y, int w, int h, boolean unlocked) {
        Shape oldClip = g.getClip();
        g.setClip(new RoundRectangle2D.Double(x, y, w, h, 10, 10));
        if (img != null) {
            Object oldHint = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            double scale = Math.max(w / (double) img.getWidth(), h / (double) img.getHeight());
            int dw = (int) Math.round(img.getWidth() * scale);
            int dh = (int) Math.round(img.getHeight() * scale);
            g.drawImage(img, x + (w - dw) / 2, y + (h - dh) / 2, dw, dh, null);
            if (oldHint != null) g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldHint);
        } else {
            Paint oldPaint = g.getPaint();
            g.setPaint(new GradientPaint(x, y, info.bgTop, x, y + h, info.bgBottom));
            g.fillRect(x, y, w, h);
            g.setPaint(oldPaint);
        }

        Paint oldPaint = g.getPaint();
        g.setPaint(new GradientPaint(x, y + h - 70, new Color(24, 15, 10, 0),
                x, y + h, new Color(24, 15, 10, 170)));
        g.fillRect(x, y + h - 70, w, 70);
        g.setPaint(oldPaint);

        if (!unlocked) {
            g.setColor(new Color(14, 10, 10, 175));
            g.fillRect(x, y, w, h);
            drawPadlock(g, x + w / 2, y + h / 2 - 4);
        }

        g.setClip(oldClip);
        g.setColor(new Color(214, 166, 94, 140));
        g.drawRoundRect(x, y, w, h, 10, 10);
    }

    private void drawPadlock(Graphics2D g, int cx, int cy) {
        g.setColor(BORDER_GOLD);
        g.setStroke(new BasicStroke(3.5f));
        g.drawArc(cx - 12, cy - 24, 24, 24, 0, 180);
        g.fillRoundRect(cx - 17, cy - 10, 34, 26, 6, 6);
        g.setColor(PANEL_FILL);
        g.fillOval(cx - 4, cy - 2, 8, 8);
        g.fillRect(cx - 2, cy + 4, 4, 8);
        g.setStroke(new BasicStroke(1f));
    }

    private void drawStatusPill(Graphics2D g, int x, int y, int w, int h,
                                String text, Color accent, boolean highlight) {
        if (highlight) {
            Paint old = g.getPaint();
            g.setPaint(new LinearGradientPaint(
                    x, 0, x + w, 0,
                    new float[]{0f, 0.5f, 1f},
                    new Color[]{
                            new Color(118, 72, 24, 210),
                            new Color(212, 144, 52, 235),
                            new Color(118, 72, 24, 210)
                    }));
            g.fillRoundRect(x, y, w, h, 10, 10);
            g.setPaint(old);
        } else {
            g.setColor(new Color(18, 12, 10, 210));
            g.fillRoundRect(x, y, w, h, 10, 10);
        }
        g.setColor(accent);
        g.setStroke(new BasicStroke(highlight ? 2.5f : 1.5f));
        g.drawRoundRect(x, y, w, h, 10, 10);
        g.setStroke(new BasicStroke(1f));

        UiKit.pixelCentered(g, text, 2, highlight ? TEXT_MAIN : accent, x + w / 2, y + 26, 2);
    }

    private void drawFooter(Graphics2D g) {
        int cx = Game.WIDTH / 2;
        if (selected == 1 && !game.getProgress().isUnlocked(2)) {
            UiKit.pixelCentered(g, "HOÀN THÀNH CHƯƠNG 1 - QUÁ KHỨ ĐỂ MỞ KHÓA CHƯƠNG TƯƠNG LAI",
                    2, BORDER_GOLD, cx, 650, 1);
        } else {
            UiKit.pixelCentered(g, "NHẤN ENTER ĐỂ BƯỚC VÀO CỔNG THỜI GIAN",
                    2, BORDER_GOLD, cx, 650, 2);
        }
        UiKit.pixelCentered(g, "A / D HOẶC TRÁI / PHẢI: CHỌN CHƯƠNG    •    ENTER: VÀO MÀN    •    ESC: QUAY LẠI",
                2, TEXT_SOFT, cx, 688, 1);
=======
    public void render(Graphics2D g) {
        int imageW = artwork == null ? ART_W : artwork.getWidth();
        int imageH = artwork == null ? ART_H : artwork.getHeight();
        double scale = Math.min(Game.WIDTH / (double) imageW, Game.HEIGHT / (double) imageH);
        int drawW = (int) Math.round(imageW * scale);
        int drawH = (int) Math.round(imageH * scale);
        int offsetX = (Game.WIDTH - drawW) / 2;
        int offsetY = (Game.HEIGHT - drawH) / 2;

        if (artwork == null) {
            UiKit.arcadeBackground(g);
        } else {
            Object old = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.drawImage(artwork, offsetX, offsetY, drawW, drawH, null);
            if (old != null) g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, old);
        }

        Graphics2D overlay = (Graphics2D) g.create();
        overlay.translate(offsetX, offsetY);
        overlay.scale(scale, scale);
        drawCardFocus(overlay, 0, selected == 0);
        drawCardFocus(overlay, 1, selected == 1);
        drawLiveStatus(overlay);
        overlay.dispose();

        if (selected == 1 && !game.getProgress().isUnlocked(2)) {
            UiKit.arcade(g, "CHƯƠNG TƯƠNG LAI SẼ MỞ SAU KHI HOÀN THÀNH QUÁ KHỨ",
                    UiKit.ARC_SMALL_SCALE, UiKit.ARC_DIM, Game.WIDTH / 2, Game.HEIGHT - 18, 2);
        }
    }

    private void drawCardFocus(Graphics2D g, int card, boolean focused) {
        int[] b = CARD_BOUNDS[card];
        int x = b[0], y = b[1], w = b[2], h = b[3];
        Path2D frame = new Path2D.Double();
        frame.moveTo(x + 28, y);
        frame.lineTo(x + w - 22, y);
        frame.lineTo(x + w, y + 28);
        frame.lineTo(x + w, y + h - 26);
        frame.lineTo(x + w - 26, y + h);
        frame.lineTo(x + 25, y + h);
        frame.lineTo(x, y + h - 25);
        frame.lineTo(x, y + 25);
        frame.closePath();

        // The reference artwork has the Past card pre-highlighted; repaint that
        // edge when focus moves so only the active card carries the bright glow.
        if (!focused && card == 0) {
            g.setColor(new Color(1, 14, 38, 235));
            g.setStroke(new BasicStroke(13f));
            g.draw(frame);
        }
        g.setColor(focused ? CYAN : DIM_CYAN);
        g.setStroke(new BasicStroke(focused ? 7f : 3f));
        g.draw(frame);
        g.setStroke(new BasicStroke(1f));
    }

    private void drawLiveStatus(Graphics2D g) {
        // Replace the baked-in progress/lock labels with values from this save.
        drawStatusPill(g, 575, 700, 120, 56,
                game.getProgress().isUnlocked(2) ? "ĐÃ XONG" : "SẴN SÀNG");
        if (game.getProgress().isUnlocked(2)) {
            drawStatusPill(g, 1107, 700, 184, 56, "MỞ KHÓA");
        }
    }

    private void drawStatusPill(Graphics2D g, int x, int y, int w, int h, String text) {
        g.setColor(new Color(1, 15, 39, 245));
        g.fillRoundRect(x, y, w, h, 15, 15);
        g.setColor(DIM_CYAN);
        g.setStroke(new BasicStroke(2f));
        g.drawRoundRect(x, y, w, h, 15, 15);
        UiKit.arcade(g, text, UiKit.ARC_SMALL_SCALE, CYAN, x + w / 2, y + h / 2 + 5, 2);
        g.setStroke(new BasicStroke(1f));
>>>>>>> 3ac620c9abf4ba3134a3c68f8d5c7699b373200f
    }
}
