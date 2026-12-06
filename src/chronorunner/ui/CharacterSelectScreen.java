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
import java.util.Locale;

import javax.imageio.ImageIO;

import chronorunner.core.Game;
import chronorunner.core.GameSession;
import chronorunner.core.GameState;
import chronorunner.core.InputHandler;
import chronorunner.core.Screen;
import chronorunner.entity.character.CharacterFactory;
import chronorunner.gfx.Art;

/**
 * Gritty fighting-game character select screen.
 * P1 uses A/D + J (K undo); P2 uses Left/Right + Numpad 1 (Numpad 2 undo).
 */
public class CharacterSelectScreen extends Screen {

    private static final String BACKDROP_PATH = "assets/ui/char_select_bg.png";
    private static final String[] ACTIVE_CARD_PATHS = {
            "assets/ui/hero_card_0_active.png",
            "assets/ui/hero_card_1_active.png",
            "assets/ui/hero_card_2_active.png"
    };
    private static final String IDLE_CARD_PATH = "assets/ui/hero_card_idle.png";

    private static final String DISPLAY_FONT_PATH = "assets/fonts/combat_display.ttf";
    private static final String TITLE_FONT_PATH = "assets/fonts/combat_title.ttf";
    private static final String BOLD_FONT_PATH = "assets/fonts/combat_bold.ttf";
    private static final String UI_FONT_PATH = "assets/fonts/combat_ui.ttf";

    private static final int CARD_W = 356;
    private static final int CARD_H = 468;
    private static final int CARD_PAD = 14; // PNG is 384x496 with 14px glow margin
    private static final int CARD_Y = 152;
    private static final int GAP = 34;

    private static final String[] ROLES = {
            "KIẾM SĨ THỜI GIAN",
            "SÁT THỦ TỐC ĐỘ",
            "ĐẤU SĨ HẠNG NẶNG"
    };

    private static final Color[] HERO_ACCENTS = {
            new Color(38, 216, 255),  // Phan Si Kien: Electric Chrono Cyan
            new Color(255, 62, 82),   // Ronaldo: Crimson Blaze
            new Color(255, 148, 38)   // Do Mixi: Molten Amber
    };

    private static final Color[] HERO_HIGHLIGHTS = {
            new Color(162, 246, 255),
            new Color(255, 174, 150),
            new Color(255, 224, 134)
    };

    private static final Color P1_COLOR = new Color(255, 184, 54);
    private static final Color P2_COLOR = new Color(56, 226, 255);
    private static final Color TEXT_WHITE = new Color(248, 250, 255);
    private static final Color TEXT_DIM = new Color(156, 164, 182);
    private static final Color TEXT_SHADOW = new Color(8, 9, 14, 235);

    private final BufferedImage backdrop;
    private final BufferedImage[] activeCards = new BufferedImage[3];
    private final BufferedImage idleCard;

    private final Font nameFont;
    private final Font roleFont;
    private final Font statFont;
    private final Font ultKeyFont;
    private final Font ultNameFont;
    private final Font badgeFont;
    private final Font ctaFont;
    private final Font keyFont;
    private final Font hintFont;

    private final int[] cursor = {0, 0};
    private final boolean[] locked = {false, false};
    private double animTime;

    public CharacterSelectScreen(Game game) {
        super(game);
        backdrop = loadImage(BACKDROP_PATH);
        for (int i = 0; i < ACTIVE_CARD_PATHS.length; i++) {
            activeCards[i] = loadImage(ACTIVE_CARD_PATHS[i]);
        }
        idleCard = loadImage(IDLE_CARD_PATH);

        Font displayBase = loadFont(DISPLAY_FONT_PATH, Font.SANS_SERIF, Font.BOLD | Font.ITALIC);
        Font titleBase = loadFont(TITLE_FONT_PATH, Font.SANS_SERIF, Font.BOLD);
        Font boldBase = loadFont(BOLD_FONT_PATH, Font.SANS_SERIF, Font.BOLD);
        Font uiBase = loadFont(UI_FONT_PATH, Font.SANS_SERIF, Font.PLAIN);

        nameFont = displayBase.deriveFont(Font.BOLD | Font.ITALIC, 30f);
        roleFont = titleBase.deriveFont(Font.BOLD, 12.5f);
        statFont = boldBase.deriveFont(Font.BOLD, 11.5f);
        ultKeyFont = titleBase.deriveFont(Font.BOLD, 13f);
        ultNameFont = boldBase.deriveFont(Font.BOLD, 13f);
        badgeFont = titleBase.deriveFont(Font.BOLD, 13f);
        ctaFont = displayBase.deriveFont(Font.BOLD | Font.ITALIC, 22f);
        keyFont = boldBase.deriveFont(Font.BOLD, 12f);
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
                // Fall back to system font below
            }
        }
        return new Font(fallbackFamily, fallbackStyle, 14);
    }

    @Override
    public void onEnter() {
        GameSession session = game.getSession();
        cursor[0] = session.characterIndex[0];
        cursor[1] = session.characterIndex[1];
        locked[0] = false;
        locked[1] = false;
        animTime = 0;
    }

    private void cycle(int player, int delta) {
        cursor[player] = (cursor[player] + delta + CharacterFactory.NAMES.length)
                % CharacterFactory.NAMES.length;
    }

    @Override
    public void update(double dt) {
        animTime += dt;
        InputHandler in = game.getInput();
        GameSession session = game.getSession();

        if (in.wasPressed(KeyEvent.VK_ESCAPE)) {
            game.setState(GameState.MAIN_MENU);
            return;
        }

        if (!locked[0]) {
            if (in.wasPressed(KeyEvent.VK_A)) cycle(0, -1);
            if (in.wasPressed(KeyEvent.VK_D)) cycle(0, 1);
            if (in.wasPressed(KeyEvent.VK_J)) locked[0] = true;
        } else if (in.wasPressed(KeyEvent.VK_K)) {
            locked[0] = false;
        }

        if (session.playerCount == 2) {
            if (!locked[1]) {
                if (in.wasPressed(KeyEvent.VK_LEFT)) cycle(1, -1);
                if (in.wasPressed(KeyEvent.VK_RIGHT)) cycle(1, 1);
                if (in.wasPressed(KeyEvent.VK_NUMPAD1)) locked[1] = true;
            } else if (in.wasPressed(KeyEvent.VK_NUMPAD2)) {
                locked[1] = false;
            }
        } else {
            locked[1] = false;
        }

        boolean ready = locked[0] && (session.playerCount == 1 || locked[1]);
        if (ready && in.wasPressed(KeyEvent.VK_ENTER)) {
            session.characterIndex[0] = cursor[0];
            session.characterIndex[1] = cursor[1];
            game.setState(GameState.LEVEL_SELECT);
        }
    }

    private int cardX(int index) {
        int total = CharacterFactory.NAMES.length * CARD_W + (CharacterFactory.NAMES.length - 1) * GAP;
        int start = (Game.WIDTH - total) / 2;
        return start + index * (CARD_W + GAP);
    }

    @Override
    public void render(Graphics2D target) {
        Graphics2D g = (Graphics2D) target.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);

        drawBackdrop(g);

        GameSession session = game.getSession();
        for (int i = 0; i < CharacterFactory.NAMES.length; i++) {
            boolean p1Here = cursor[0] == i;
            boolean p2Here = session.playerCount == 2 && cursor[1] == i;
            drawHeroCard(g, i, p1Here, p2Here);
        }

        drawFooter(g, session);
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

    private void drawHeroCard(Graphics2D g, int index, boolean p1Here, boolean p2Here) {
        boolean selected = p1Here || p2Here;
        boolean anyLocked = (p1Here && locked[0]) || (p2Here && locked[1]);
        int x = cardX(index);
        int lift = selected ? -8 : 4;
        int cy = CARD_Y + lift;

        Color accent = HERO_ACCENTS[index % HERO_ACCENTS.length];
        Color hi = HERO_HIGHLIGHTS[index % HERO_HIGHLIGHTS.length];

        // 1. Grounded drop shadow
        g.setColor(new Color(4, 5, 10, selected ? 165 : 105));
        g.fillRoundRect(x + 8, cy + 14, CARD_W, CARD_H, 16, 16);

        // 2. Forged steel + signature spotlight card frame
        BufferedImage frame = selected ? activeCards[index % activeCards.length] : idleCard;
        if (frame != null) {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(frame, x - CARD_PAD, cy - CARD_PAD, null);
        } else {
            g.setColor(new Color(18, 20, 28, 236));
            g.fillRoundRect(x, cy, CARD_W, CARD_H, 14, 14);
        }

        // 3. Animated pixel-art hero sprite standing heroically on the glowing pedestal
        int spriteSize = selected ? 148 : 126;
        int frameIndex = selected ? (int) (animTime * 8.0) : 0;
        int figureCx = x + CARD_W / 2;
        int figureFeet = cy + 216;
        Art.player(CharacterFactory.idOf(index)).frame(frameIndex)
                .drawPreview(g, figureCx, figureFeet, spriteSize, spriteSize);

        // Slight dark atmospheric veil on unselected hero stage so selected hero POPS
        if (!selected) {
            g.setColor(new Color(8, 10, 16, 62));
            g.fillRect(x + 12, cy + 12, CARD_W - 24, 236);
        }

        // 4. Angled P1 / P2 combat selection tags at the top of the card
        if (p1Here) {
            String tag = locked[0] ? "P1  SẴN SÀNG" : "P1";
            drawPlayerBadge(g, x + 22, cy + 20, tag, P1_COLOR, locked[0], true);
        }
        if (p2Here) {
            String tag = locked[1] ? "P2  SẴN SÀNG" : "P2";
            drawPlayerBadge(g, x + CARD_W - 22, cy + 20, tag, P2_COLOR, locked[1], false);
        }

        // 5. Crisp fighting-game info block inside the lower obsidian plate
        int padX = 24;
        int left = x + padX;
        int contentW = CARD_W - padX * 2;

        // Role line with vertical accent bar
        g.setColor(selected ? accent : new Color(110, 118, 136));
        g.fillRect(left, cy + 266, 4, 14);
        g.setFont(roleFont);
        drawShadowText(g, ROLES[index % ROLES.length], left + 11, cy + 278,
                selected ? hi : TEXT_DIM);

        // Hero name in bold slanted display type
        String heroName = CharacterFactory.nameOf(index).toUpperCase(Locale.ROOT);
        g.setFont(nameFont);
        int nameY = cy + 314;
        g.setColor(TEXT_SHADOW);
        g.drawString(heroName, left + 2, nameY + 3);
        if (selected) {
            Paint old = g.getPaint();
            g.setPaint(new GradientPaint(0, nameY - 26, Color.WHITE, 0, nameY + 4, hi));
            g.drawString(heroName, left, nameY);
            g.setPaint(old);
        } else {
            g.setColor(new Color(196, 202, 214));
            g.drawString(heroName, left, nameY);
        }

        // 3 Segmented fighting-game stat bars (MÁU / CÔNG / TỐC)
        int[] stats = CharacterFactory.statsOf(index);
        drawSegmentedStat(g, left, cy + 332, contentW, "MÁU", stats[0], accent, selected);
        drawSegmentedStat(g, left, cy + 356, contentW, "CÔNG", stats[1], accent, selected);
        drawSegmentedStat(g, left, cy + 380, contentW, "TỐC", stats[2], accent, selected);

        // Signature Ultimate [O] combat banner at bottom of card
        drawUltimateBanner(g, left, cy + 408, contentW, 38,
                CharacterFactory.skillOf(index).toUpperCase(Locale.ROOT), accent, hi, selected, anyLocked);

        // Extra locked-in crisp border glint
        if (anyLocked) {
            Color lockCol = (p1Here && locked[0]) ? P1_COLOR : P2_COLOR;
            g.setColor(new Color(lockCol.getRed(), lockCol.getGreen(), lockCol.getBlue(), 180));
            g.setStroke(new BasicStroke(2f));
            g.draw(chamferRect(x + 2, cy + 2, CARD_W - 4, CARD_H - 4, 21));
            g.setStroke(new BasicStroke(1f));
        }
    }

    private void drawPlayerBadge(Graphics2D g, int anchorX, int y, String text,
                                 Color color, boolean isLocked, boolean alignLeft) {
        g.setFont(badgeFont);
        FontMetrics fm = g.getFontMetrics();
        int w = fm.stringWidth(text) + 26;
        int h = 26;
        int x = alignLeft ? anchorX : (anchorX - w);

        Path2D tag = new Path2D.Double();
        tag.moveTo(x + 7, y);
        tag.lineTo(x + w, y);
        tag.lineTo(x + w - 7, y + h);
        tag.lineTo(x, y + h);
        tag.closePath();

        g.setColor(isLocked ? color : new Color(14, 16, 24, 230));
        g.fill(tag);
        g.setColor(color);
        g.setStroke(new BasicStroke(2f));
        g.draw(tag);
        g.setStroke(new BasicStroke(1f));

        int tx = x + (w - fm.stringWidth(text)) / 2;
        int ty = y + (h - fm.getHeight()) / 2 + fm.getAscent();
        if (isLocked) {
            g.setColor(new Color(12, 14, 20));
            g.drawString(text, tx, ty);
        } else {
            drawShadowText(g, text, tx, ty, color);
        }
    }

    private void drawSegmentedStat(Graphics2D g, int x, int y, int totalW, String label,
                                   int value, Color accent, boolean selected) {
        g.setFont(statFont);
        drawShadowText(g, label, x, y + 11, selected ? TEXT_WHITE : TEXT_DIM);

        int barX = x + 56;
        int barW = totalW - 56;
        int segments = 10;
        int gap = 4;
        int segW = (barW - gap * (segments - 1)) / segments;
        int segH = 11;
        int skew = 4;

        for (int s = 0; s < segments; s++) {
            int sx = barX + s * (segW + gap);
            Path2D seg = new Path2D.Double();
            seg.moveTo(sx + skew, y + 1);
            seg.lineTo(sx + segW + skew, y + 1);
            seg.lineTo(sx + segW, y + 1 + segH);
            seg.lineTo(sx, y + 1 + segH);
            seg.closePath();

            if (s < value) {
                if (selected) {
                    Color c = (s >= value - 2) ? blend(accent, Color.WHITE, 0.35f) : accent;
                    g.setColor(c);
                } else {
                    g.setColor(new Color(122, 130, 148, 175));
                }
            } else {
                g.setColor(new Color(255, 255, 255, 22));
            }
            g.fill(seg);
        }
    }

    private void drawUltimateBanner(Graphics2D g, int x, int y, int w, int h, String skillName,
                                    Color accent, Color hi, boolean selected, boolean isLocked) {
        Path2D bar = new Path2D.Double();
        bar.moveTo(x + 8, y);
        bar.lineTo(x + w, y);
        bar.lineTo(x + w - 8, y + h);
        bar.lineTo(x, y + h);
        bar.closePath();

        Paint old = g.getPaint();
        if (selected) {
            g.setPaint(new LinearGradientPaint(
                    x, 0, x + w, 0,
                    new float[]{0f, 0.6f, 1f},
                    new Color[]{
                            new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), isLocked ? 95 : 58),
                            new Color(22, 26, 38, 225),
                            new Color(14, 16, 24, 235)
                    }));
        } else {
            g.setColor(new Color(14, 16, 24, 215));
        }
        g.fill(bar);
        g.setPaint(old);

        g.setColor(selected ? new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 200)
                : new Color(84, 92, 110, 135));
        g.setStroke(new BasicStroke(selected ? 1.8f : 1.2f));
        g.draw(bar);
        g.setStroke(new BasicStroke(1f));

        // Keycap [O]
        Path2D keyBox = new Path2D.Double();
        keyBox.moveTo(x + 12, y + 6);
        keyBox.lineTo(x + 40, y + 6);
        keyBox.lineTo(x + 35, y + h - 6);
        keyBox.lineTo(x + 7, y + h - 6);
        keyBox.closePath();
        g.setColor(selected ? accent : new Color(68, 76, 94));
        g.fill(keyBox);

        g.setFont(ultKeyFont);
        FontMetrics kfm = g.getFontMetrics();
        int kx = x + 23 - kfm.stringWidth("O") / 2;
        int ky = y + (h - kfm.getHeight()) / 2 + kfm.getAscent();
        g.setColor(selected ? new Color(10, 12, 18) : TEXT_WHITE);
        g.drawString("O", kx, ky);

        g.setFont(ultNameFont);
        FontMetrics ufm = g.getFontMetrics();
        int uy = y + (h - ufm.getHeight()) / 2 + ufm.getAscent();
        drawShadowText(g, skillName, x + 50, uy, selected ? hi : TEXT_DIM);
    }

    private void drawFooter(Graphics2D g, GameSession session) {
        boolean ready = locked[0] && (session.playerCount == 1 || locked[1]);
        if (ready) {
            int bw = 460;
            int bh = 44;
            int bx = (Game.WIDTH - bw) / 2;
            int by = 652;
            Path2D cta = new Path2D.Double();
            cta.moveTo(bx + 14, by);
            cta.lineTo(bx + bw, by);
            cta.lineTo(bx + bw - 14, by + bh);
            cta.lineTo(bx, by + bh);
            cta.closePath();

            Paint old = g.getPaint();
            g.setPaint(new LinearGradientPaint(bx, 0, bx + bw, 0,
                    new float[]{0f, 0.5f, 1f},
                    new Color[]{
                            new Color(214, 72, 26, 240),
                            new Color(255, 162, 42, 250),
                            new Color(214, 72, 26, 240)
                    }));
            g.fill(cta);
            g.setPaint(old);

            g.setColor(new Color(255, 242, 198));
            g.setStroke(new BasicStroke(2f));
            g.draw(cta);
            g.setStroke(new BasicStroke(1f));

            String label = "NHẤN ENTER  •  VÀO CHỌN CHƯƠNG";
            g.setFont(ctaFont);
            FontMetrics fm = g.getFontMetrics();
            int tx = (Game.WIDTH - fm.stringWidth(label)) / 2;
            int ty = by + (bh - fm.getHeight()) / 2 + fm.getAscent();
            drawShadowText(g, label, tx, ty, Color.WHITE);

            drawKeyPrompt(g, 1126, 680, "ESC", "Quay lại", TEXT_DIM);
            return;
        }

        int cy = 682;
        if (session.playerCount == 1) {
            int w1 = measureKeyPrompt(g, "A / D", "Chọn");
            int w2 = measureKeyPrompt(g, "J", "Xác nhận");
            int w3 = measureKeyPrompt(g, "K", "Chọn lại");
            int w4 = measureKeyPrompt(g, "ESC", "Quay lại");
            int gap = 38;
            int x = (Game.WIDTH - (w1 + w2 + w3 + w4 + gap * 3)) / 2;
            drawKeyPrompt(g, x, cy, "A / D", "Chọn", P1_COLOR); x += w1 + gap;
            drawKeyPrompt(g, x, cy, "J", "Xác nhận", P1_COLOR); x += w2 + gap;
            drawKeyPrompt(g, x, cy, "K", "Chọn lại", TEXT_DIM); x += w3 + gap;
            drawKeyPrompt(g, x, cy, "ESC", "Quay lại", TEXT_DIM);
        } else {
            int w1 = measureKeyPrompt(g, "P1: A / D • J / K", "Chọn & Khóa");
            int w2 = measureKeyPrompt(g, "P2: ← / → • N1 / N2", "Chọn & Khóa");
            int w3 = measureKeyPrompt(g, "ESC", "Quay lại");
            int gap = 36;
            int x = (Game.WIDTH - (w1 + w2 + w3 + gap * 2)) / 2;
            drawKeyPrompt(g, x, cy, "P1: A / D • J / K", "Chọn & Khóa", P1_COLOR); x += w1 + gap;
            drawKeyPrompt(g, x, cy, "P2: ← / → • N1 / N2", "Chọn & Khóa", P2_COLOR); x += w2 + gap;
            drawKeyPrompt(g, x, cy, "ESC", "Quay lại", TEXT_DIM);
        }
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
        drawShadowText(g, label, x + kw + 10, baselineY - 1, TEXT_DIM);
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

    private void drawShadowText(Graphics2D g, String text, int x, int y, Color color) {
        g.setColor(TEXT_SHADOW);
        g.drawString(text, x + 1, y + 2);
        g.setColor(color);
        g.drawString(text, x, y);
    }

    private Color blend(Color a, Color b, float t) {
        return new Color(
                (int) (a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }
}
