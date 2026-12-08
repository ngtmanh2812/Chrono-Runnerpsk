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
 * Clean avatar-tile character select screen (MOBA / fighting-game roster style).
 * 1P Solo & 2P Co-op show the 3 core heroes in a centered 1x3 row.
 * 1v1 PvP unlocks a balanced 2x5 avatar grid (10 fighters: 3 core anime avatars +
 * Son Goku, Vegeta, IShowSpeed, Asuna Yuuki, Frieza, Luffy, and Naruto).
 */
public class CharacterSelectScreen extends Screen {

    private static final String BACKDROP_PATH = "assets/ui/char_select_bg.png";
    private static final String DISPLAY_FONT_PATH = "assets/fonts/combat_display.ttf";
    private static final String TITLE_FONT_PATH = "assets/fonts/combat_title.ttf";
    private static final String BOLD_FONT_PATH = "assets/fonts/combat_bold.ttf";
    private static final String UI_FONT_PATH = "assets/fonts/combat_ui.ttf";

    private static final Color P1_COLOR = new Color(255, 184, 54);
    private static final Color P2_COLOR = new Color(56, 226, 255);
    private static final Color PVP_RED = new Color(255, 86, 102);
    private static final Color EMERALD = new Color(111, 227, 187);
    private static final Color TEXT_WHITE = new Color(248, 250, 255);
    private static final Color TEXT_DIM = new Color(162, 170, 188);
    private static final Color TEXT_SHADOW = new Color(8, 9, 14, 235);

    private final BufferedImage backdrop;
    private final BufferedImage[] standardAvatars = new BufferedImage[CharacterFactory.NAMES.length];
    private final BufferedImage[] pvpAvatars = new BufferedImage[CharacterFactory.NAMES.length];

    private final Font modeFont;
    private final Font tileNameFont;
    private final Font tileNameCompactFont;
    private final Font badgeFont;
    private final Font pickNameFont;
    private final Font pickSubFont;
    private final Font vsFont;
    private final Font ctaFont;
    private final Font keyFont;
    private final Font hintFont;

    private final int[] cursor = {0, 1};
    private final boolean[] locked = {false, false};
    private double animTime;

    public CharacterSelectScreen(Game game) {
        super(game);
        backdrop = loadImage(BACKDROP_PATH);
        for (int i = 0; i < CharacterFactory.NAMES.length; i++) {
            String id = CharacterFactory.idOf(i);
            standardAvatars[i] = loadImage("assets/ui/avatars/" + id + ".png");
            BufferedImage hdPvp = loadImage("assets/ui/avatars/pvp_" + id + ".png");
            pvpAvatars[i] = hdPvp != null ? hdPvp : standardAvatars[i];
        }

        Font displayBase = loadFont(DISPLAY_FONT_PATH, Font.SANS_SERIF, Font.BOLD | Font.ITALIC);
        Font titleBase = loadFont(TITLE_FONT_PATH, Font.SANS_SERIF, Font.BOLD);
        Font boldBase = loadFont(BOLD_FONT_PATH, Font.SANS_SERIF, Font.BOLD);
        Font uiBase = loadFont(UI_FONT_PATH, Font.SANS_SERIF, Font.PLAIN);

        modeFont = titleBase.deriveFont(Font.BOLD, 12.5f);
        tileNameFont = boldBase.deriveFont(Font.BOLD, 14.5f);
        tileNameCompactFont = boldBase.deriveFont(Font.BOLD, 12.5f);
        badgeFont = titleBase.deriveFont(Font.BOLD, 11.5f);
        pickNameFont = displayBase.deriveFont(Font.BOLD | Font.ITALIC, 24f);
        pickSubFont = uiBase.deriveFont(Font.PLAIN, 13f);
        vsFont = displayBase.deriveFont(Font.BOLD | Font.ITALIC, 30f);
        ctaFont = displayBase.deriveFont(Font.BOLD | Font.ITALIC, 20f);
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

    private int rosterSize(GameSession session) {
        return CharacterFactory.rosterCount(session.isPvp());
    }

    private int gridCols(int count) {
        return count > 8 ? 5 : count;
    }

    @Override
    public void onEnter() {
        GameSession session = game.getSession();
        int count = rosterSize(session);
        cursor[0] = Math.max(0, Math.min(count - 1, session.characterIndex[0]));
        cursor[1] = Math.max(0, Math.min(count - 1, session.characterIndex[1]));
        if (session.isPvp()) {
            if (cursor[0] == 0 && cursor[1] == 2) {
                cursor[0] = 8; // Luffy
                cursor[1] = 9; // Naruto
            }
        } else if (session.playerCount == 2 && cursor[0] == cursor[1]) {
            cursor[1] = (cursor[0] + 1) % count;
        }
        locked[0] = false;
        locked[1] = false;
        animTime = 0;
    }

    private void cycle(int player, int delta, int count) {
        cursor[player] = (cursor[player] + delta + count) % count;
    }

    private Rectangle tileBounds(int index, int count) {
        if (count > 8) {
            // Balanced 2x5 MOBA avatar grid (10 fighters): 5*164 + 4*18 = 892px centered!
            int cols = 5;
            int tileW = 164;
            int tileH = 148;
            int gapX = 18;
            int gapY = 14;
            int totalW = cols * tileW + (cols - 1) * gapX;
            int startX = (Game.WIDTH - totalW) / 2;
            int startY = 156;
            int row = index / cols;
            int col = index % cols;
            return new Rectangle(startX + col * (tileW + gapX), startY + row * (tileH + gapY), tileW, tileH);
        }
        int tileW = 210;
        int tileH = 250;
        int gap = 46;
        int y = 196;
        int totalW = count * tileW + (count - 1) * gap;
        int startX = (Game.WIDTH - totalW) / 2;
        return new Rectangle(startX + index * (tileW + gap), y, tileW, tileH);
    }

    @Override
    public void update(double dt) {
        animTime += dt;
        InputHandler in = game.getInput();
        GameSession session = game.getSession();
        int count = rosterSize(session);
        int cols = gridCols(count);
        boolean twoPlayer = session.playerCount == 2;
        boolean laptop = !session.isPvp() && game.getProgress().isP2LaptopKeys();

        if (in.wasPressed(KeyEvent.VK_ESCAPE)) {
            game.setState(GameState.MAIN_MENU);
            return;
        }

        if (twoPlayer && !session.isPvp() && in.wasPressed(KeyEvent.VK_TAB)) {
            game.getProgress().setP2LaptopKeys(!laptop);
            game.saveProgress();
            laptop = !laptop;
        }

        if (in.wasPrimaryClicked()) {
            int mx = in.clickX(), my = in.clickY();
            for (int i = 0; i < count; i++) {
                if (tileBounds(i, count).contains(mx, my)) {
                    if (!locked[0]) {
                        cursor[0] = i;
                        locked[0] = true;
                    } else if (twoPlayer && !locked[1]) {
                        cursor[1] = i;
                        locked[1] = true;
                    }
                    break;
                }
            }
        }

        if (!locked[0]) {
            if (in.wasPressed(KeyEvent.VK_A)) cycle(0, -1, count);
            if (in.wasPressed(KeyEvent.VK_D)) cycle(0, 1, count);
            if (count > cols) {
                if (in.wasPressed(KeyEvent.VK_W)) cycle(0, -cols, count);
                if (in.wasPressed(KeyEvent.VK_S)) cycle(0, cols, count);
            }
            boolean p1Confirm;
            if (!twoPlayer) {
                p1Confirm = in.wasPressed(KeyEvent.VK_J) || in.wasPressed(KeyEvent.VK_F);
            } else if (laptop) {
                p1Confirm = in.wasPressed(KeyEvent.VK_F);
            } else {
                p1Confirm = in.wasPressed(KeyEvent.VK_J);
            }
            if (p1Confirm) locked[0] = true;
        } else {
            boolean p1Undo;
            if (!twoPlayer) {
                p1Undo = in.wasPressed(KeyEvent.VK_K) || in.wasPressed(KeyEvent.VK_G);
            } else if (laptop) {
                p1Undo = in.wasPressed(KeyEvent.VK_G);
            } else {
                p1Undo = in.wasPressed(KeyEvent.VK_K);
            }
            if (p1Undo) locked[0] = false;
        }

        if (twoPlayer) {
            if (!locked[1]) {
                if (in.wasPressed(KeyEvent.VK_LEFT)) cycle(1, -1, count);
                if (in.wasPressed(KeyEvent.VK_RIGHT)) cycle(1, 1, count);
                if (count > cols) {
                    if (in.wasPressed(KeyEvent.VK_UP)) cycle(1, -cols, count);
                    if (in.wasPressed(KeyEvent.VK_DOWN)) cycle(1, cols, count);
                }
                boolean p2Confirm = laptop
                        ? (in.wasPressed(KeyEvent.VK_J) || in.wasPressed(KeyEvent.VK_NUMPAD1))
                        : (in.wasPressed(KeyEvent.VK_F) || in.wasPressed(KeyEvent.VK_NUMPAD1) || in.wasPressed(KeyEvent.VK_COMMA));
                if (p2Confirm) locked[1] = true;
            } else {
                boolean p2Undo = laptop
                        ? (in.wasPressed(KeyEvent.VK_K) || in.wasPressed(KeyEvent.VK_NUMPAD2))
                        : (in.wasPressed(KeyEvent.VK_G) || in.wasPressed(KeyEvent.VK_NUMPAD2) || in.wasPressed(KeyEvent.VK_PERIOD));
                if (p2Undo) locked[1] = false;
            }
        } else {
            locked[1] = false;
        }

        boolean ready = locked[0] && (!twoPlayer || locked[1]);
        if (ready && (in.wasPressed(KeyEvent.VK_ENTER) || in.wasPressed(KeyEvent.VK_SPACE))) {
            session.characterIndex[0] = cursor[0];
            session.characterIndex[1] = cursor[1];
            game.setState(GameState.LEVEL_SELECT);
        }
    }

    @Override
    public void render(Graphics2D target) {
        Graphics2D g = (Graphics2D) target.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);

        drawBackdrop(g);

        GameSession session = game.getSession();
        int count = rosterSize(session);
        boolean isPvp = session.isPvp();
        boolean multiRow = count > 8;

        drawModeBanner(g, session);

        // Compute outer dark tray around all tiles
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;
        for (int i = 0; i < count; i++) {
            Rectangle r = tileBounds(i, count);
            minX = Math.min(minX, r.x);
            minY = Math.min(minY, r.y);
            maxX = Math.max(maxX, r.x + r.width);
            maxY = Math.max(maxY, r.y + r.height);
        }
        int padX = multiRow ? 22 : 28;
        int padY = multiRow ? 14 : 22;
        Path2D tray = chamferRect(minX - padX, minY - padY, (maxX - minX) + padX * 2, (maxY - minY) + padY * 2, 16);
        g.setColor(new Color(10, 12, 20, 202));
        g.fill(tray);
        g.setColor(new Color(255, 255, 255, 38));
        g.setStroke(new BasicStroke(1.4f));
        g.draw(tray);
        g.setStroke(new BasicStroke(1f));

        for (int i = 0; i < count; i++) {
            boolean p1Here = cursor[0] == i;
            boolean p2Here = session.playerCount == 2 && cursor[1] == i;
            drawAvatarTile(g, i, tileBounds(i, count), p1Here, p2Here, isPvp, multiRow);
        }

        drawSelectionStrip(g, session);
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

    private void drawModeBanner(Graphics2D g, GameSession session) {
        String text;
        Color accent;
        if (session.isPvp()) {
            text = "1v1 PvP ĐỐI KHÁNG  •  10 CHIẾN BINH (GOKU, VEGETA, SPEED, ASUNA, FRIEZA, LUFFY & NARUTO)";
            accent = PVP_RED;
        } else if (session.isCoop()) {
            text = "2P CO-OP ĐỒNG ĐỘI  •  CHỌN 2 CHIẾN BINH  •  TAB ĐỔI PHÍM P2";
            accent = P2_COLOR;
        } else {
            text = "1P SOLO  •  CHỌN CHIẾN BINH CỦA BẠN";
            accent = P1_COLOR;
        }
        g.setFont(modeFont);
        FontMetrics fm = g.getFontMetrics();
        int bw = fm.stringWidth(text) + 34;
        int bh = 24;
        int bx = (Game.WIDTH - bw) / 2;
        int by = 110;
        Path2D pill = skewRect(bx, by, bw, bh, 8);
        g.setColor(new Color(14, 16, 26, 225));
        g.fill(pill);
        g.setColor(accent);
        g.setStroke(new BasicStroke(1.5f));
        g.draw(pill);
        g.setStroke(new BasicStroke(1f));
        drawShadowText(g, text, (Game.WIDTH - fm.stringWidth(text)) / 2, by + 17, accent);
    }

    private void drawAvatarTile(Graphics2D g, int index, Rectangle r, boolean p1Here, boolean p2Here,
                                boolean isPvp, boolean compact) {
        boolean selected = p1Here || p2Here;
        boolean hovered = r.contains(game.getInput().pointerX(), game.getInput().pointerY());
        int lift = selected ? -4 : (hovered ? -2 : 0);
        int x = r.x;
        int y = r.y + lift;
        int w = r.width;
        int h = r.height;
        int nameBarH = compact ? 28 : 38;
        int avatarH = h - nameBarH;

        Color heroCol = CharacterFactory.colorOf(index);
        Color frameCol;
        if (p1Here && p2Here) {
            frameCol = Color.WHITE;
        } else if (p1Here) {
            frameCol = P1_COLOR;
        } else if (p2Here) {
            frameCol = P2_COLOR;
        } else if (hovered) {
            frameCol = new Color(210, 218, 232);
        } else {
            frameCol = new Color(72, 80, 98, 185);
        }

        g.setColor(new Color(4, 6, 12, selected ? 185 : 115));
        g.fillRoundRect(x + 4, y + 6, w, h, 10, 10);

        if (selected) {
            g.setColor(new Color(frameCol.getRed(), frameCol.getGreen(), frameCol.getBlue(), 58));
            g.fillRoundRect(x - 3, y - 3, w + 6, h + 6, 12, 12);
        }

        g.setColor(new Color(16, 19, 28, 245));
        g.fillRoundRect(x, y, w, h, 10, 10);

        // Use anime PvP avatars ONLY in 1v1 PvP; keep standard avatars in 1P/2P Co-op
        BufferedImage av = isPvp ? pvpAvatars[index] : standardAvatars[index];
        Graphics2D ag = (Graphics2D) g.create();
        ag.clipRect(x + 3, y + 3, w - 6, avatarH - 3);
        if (av != null) {
            ag.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            ag.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            int vw = w - 6;
            int vh = avatarH - 3;
            double scale = Math.max(vw / (double) av.getWidth(), vh / (double) av.getHeight());
            int dw = (int) Math.round(av.getWidth() * scale);
            int dh = (int) Math.round(av.getHeight() * scale);
            // Bias slightly toward top so faces/heads stay perfectly centered in horizontal tiles
            int dy = y + 3 + (int) Math.round((vh - dh) * 0.22);
            ag.drawImage(av, x + 3 + (vw - dw) / 2, dy, dw, dh, null);
        } else {
            Art.player(CharacterFactory.idOf(index)).frame(0)
                    .drawPreview(ag, x + w / 2, y + avatarH - 8, w - 20, avatarH - 16);
        }
        if (!selected && !hovered) {
            ag.setColor(new Color(8, 10, 16, 72));
            ag.fillRect(x + 3, y + 3, w - 6, avatarH - 3);
        }
        ag.dispose();

        // Name plate
        g.setColor(selected ? new Color(20, 24, 36, 250) : new Color(13, 15, 23, 245));
        g.fillRect(x + 3, y + avatarH, w - 6, nameBarH - 3);
        g.setColor(selected ? frameCol : new Color(heroCol.getRed(), heroCol.getGreen(), heroCol.getBlue(), 115));
        g.fillRect(x + 3, y + avatarH, w - 6, 2);

        String name = CharacterFactory.nameOf(index).toUpperCase(Locale.ROOT);
        g.setFont(compact ? tileNameCompactFont : tileNameFont);
        FontMetrics fm = g.getFontMetrics();
        int nx = x + (w - fm.stringWidth(name)) / 2;
        int ny = y + avatarH + (nameBarH - fm.getHeight()) / 2 + fm.getAscent();
        drawShadowText(g, name, nx, ny, selected ? TEXT_WHITE : TEXT_DIM);

        // Border (split color when P1 and P2 highlight the same tile)
        if (p1Here && p2Here) {
            g.setStroke(new BasicStroke(3f));
            g.setColor(P1_COLOR);
            g.drawLine(x, y, x + w / 2, y);
            g.drawLine(x, y, x, y + h);
            g.drawLine(x, y + h, x + w / 2, y + h);
            g.setColor(P2_COLOR);
            g.drawLine(x + w / 2, y, x + w, y);
            g.drawLine(x + w, y, x + w, y + h);
            g.drawLine(x + w / 2, y + h, x + w, y + h);
            g.setStroke(new BasicStroke(1f));
        } else {
            g.setColor(frameCol);
            g.setStroke(new BasicStroke(selected ? 2.8f : 1.4f));
            g.drawRoundRect(x, y, w, h, 10, 10);
            g.setStroke(new BasicStroke(1f));
        }

        if (isPvp && index >= 3 && !p1Here && !p2Here) {
            drawCornerTag(g, x + w - 6, y + 6, "PvP", PVP_RED, false, false);
        }
        if (p1Here) {
            drawCornerTag(g, x + 6, y + 6, locked[0] ? "P1 OK" : "P1", P1_COLOR, locked[0], true);
        }
        if (p2Here) {
            drawCornerTag(g, x + w - 6, y + 6, locked[1] ? "P2 OK" : "P2", P2_COLOR, locked[1], false);
        }
    }

    private void drawCornerTag(Graphics2D g, int anchorX, int y, String text,
                               Color color, boolean filled, boolean alignLeft) {
        g.setFont(badgeFont);
        FontMetrics fm = g.getFontMetrics();
        int w = fm.stringWidth(text) + 12;
        int h = 19;
        int x = alignLeft ? anchorX : (anchorX - w);
        Path2D tag = skewRect(x, y, w, h, 4);
        g.setColor(filled ? color : new Color(12, 14, 22, 232));
        g.fill(tag);
        g.setColor(color);
        g.setStroke(new BasicStroke(1.4f));
        g.draw(tag);
        g.setStroke(new BasicStroke(1f));
        int tx = x + (w - fm.stringWidth(text)) / 2;
        int ty = y + (h - fm.getHeight()) / 2 + fm.getAscent();
        if (filled) {
            g.setColor(new Color(10, 12, 18));
            g.drawString(text, tx, ty);
        } else {
            drawShadowText(g, text, tx, ty, color);
        }
    }

    private void drawSelectionStrip(Graphics2D g, GameSession session) {
        int stripY = 492;
        int stripH = 108;
        boolean twoPlayer = session.playerCount == 2;

        if (!twoPlayer) {
            int w = 540;
            int x = (Game.WIDTH - w) / 2;
            drawSelectedSlotBox(g, x, stripY, w, stripH, 0, cursor[0], locked[0], P1_COLOR, true);
            return;
        }

        int boxW = 456;
        int gap = 104;
        int startX = (Game.WIDTH - (boxW * 2 + gap)) / 2;
        drawSelectedSlotBox(g, startX, stripY, boxW, stripH, 0, cursor[0], locked[0], P1_COLOR, true);
        drawSelectedSlotBox(g, startX + boxW + gap, stripY, boxW, stripH, 1, cursor[1], locked[1], P2_COLOR, false);

        String mid = session.isPvp() ? "VS" : "CO-OP";
        g.setFont(session.isPvp() ? vsFont : ctaFont);
        FontMetrics fm = g.getFontMetrics();
        int mx = (Game.WIDTH - fm.stringWidth(mid)) / 2;
        int my = stripY + (stripH - fm.getHeight()) / 2 + fm.getAscent();
        g.setColor(TEXT_SHADOW);
        g.drawString(mid, mx + 3, my + 3);
        Paint old = g.getPaint();
        g.setPaint(new GradientPaint(0, my - 26, Color.WHITE, 0, my + 4, session.isPvp() ? PVP_RED : EMERALD));
        g.drawString(mid, mx, my);
        g.setPaint(old);
    }

    private void drawSelectedSlotBox(Graphics2D g, int x, int y, int w, int h, int playerIdx,
                                     int heroIdx, boolean isLocked, Color accent, boolean spriteOnLeft) {
        Path2D box = chamferRect(x, y, w, h, 14);
        g.setColor(new Color(14, 17, 26, 228));
        g.fill(box);
        g.setColor(isLocked ? accent : new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 145));
        g.setStroke(new BasicStroke(isLocked ? 2.2f : 1.4f));
        g.draw(box);
        g.setStroke(new BasicStroke(1f));

        int sprCx = spriteOnLeft ? (x + 60) : (x + w - 60);
        int frame = (int) (animTime * 8.0);
        Graphics2D sg = (Graphics2D) g.create();
        sg.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        Art.player(CharacterFactory.idOf(heroIdx)).frame(frame)
                .drawPreview(sg, sprCx, y + h - 12, 86, 86);
        sg.dispose();

        int textX = spriteOnLeft ? (x + 122) : (x + 24);
        String tag = "P" + (playerIdx + 1) + (isLocked ? "  •  SẴN SÀNG" : "  •  ĐANG CHỌN");
        g.setFont(badgeFont);
        drawShadowText(g, tag, textX, y + 25, accent);

        g.setFont(pickNameFont);
        drawShadowText(g, CharacterFactory.nameOf(heroIdx).toUpperCase(Locale.ROOT), textX, y + 56, TEXT_WHITE);

        g.setFont(pickSubFont);
        String info = CharacterFactory.roleOf(heroIdx) + "   •   Ulti: " + CharacterFactory.skillOf(heroIdx);
        drawShadowText(g, info, textX, y + 83, TEXT_DIM);
    }

    private void drawFooter(Graphics2D g, GameSession session) {
        boolean twoPlayer = session.playerCount == 2;
        boolean ready = locked[0] && (!twoPlayer || locked[1]);
        if (ready) {
            int bw = 480;
            int bh = 46;
            int bx = (Game.WIDTH - bw) / 2;
            int by = 634;
            Path2D cta = skewRect(bx, by, bw, bh, 14);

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

            String label = session.isPvp()
                    ? "NHẤN ENTER  •  CHỌN ĐẤU TRƯỜNG 1v1"
                    : "NHẤN ENTER  •  VÀO CHỌN CHƯƠNG";
            g.setFont(ctaFont);
            FontMetrics fm = g.getFontMetrics();
            int tx = (Game.WIDTH - fm.stringWidth(label)) / 2;
            int ty = by + (bh - fm.getHeight()) / 2 + fm.getAscent();
            drawShadowText(g, label, tx, ty, Color.WHITE);

            drawKeyPrompt(g, 1126, 666, "ESC", "Quay lại", TEXT_DIM);
            return;
        }

        int cy = 674;
        if (!twoPlayer) {
            int w1 = measureKeyPrompt(g, "A / D", "Chọn");
            int w2 = measureKeyPrompt(g, "J / F", "Xác nhận");
            int w3 = measureKeyPrompt(g, "K / G", "Chọn lại");
            int w4 = measureKeyPrompt(g, "ESC", "Quay lại");
            int gap = 36;
            int x = (Game.WIDTH - (w1 + w2 + w3 + w4 + gap * 3)) / 2;
            drawKeyPrompt(g, x, cy, "A / D", "Chọn", P1_COLOR); x += w1 + gap;
            drawKeyPrompt(g, x, cy, "J / F", "Xác nhận", P1_COLOR); x += w2 + gap;
            drawKeyPrompt(g, x, cy, "K / G", "Chọn lại", TEXT_DIM); x += w3 + gap;
            drawKeyPrompt(g, x, cy, "ESC", "Quay lại", TEXT_DIM);
        } else {
            boolean laptop = !session.isPvp() && game.getProgress().isP2LaptopKeys();
            String p1Move = session.isPvp() ? "WASD" : "A/D";
            String p2Move = session.isPvp() ? "Mũi tên" : "Trái/Phải";
            String p1Key = laptop ? "P1: " + p1Move + " • F khóa • G hủy" : "P1: " + p1Move + " • J khóa • K hủy";
            String p2Key = laptop ? "P2: " + p2Move + " • J khóa • K hủy" : "P2: " + p2Move + " • F khóa • G hủy";
            if (session.isPvp()) {
                int w1 = measureKeyPrompt(g, p1Key, "");
                int w2 = measureKeyPrompt(g, p2Key, "");
                int w3 = measureKeyPrompt(g, "ESC", "Quay lại");
                int gap = 26;
                int x = (Game.WIDTH - (w1 + w2 + w3 + gap * 2)) / 2;
                drawKeyPrompt(g, x, cy, p1Key, "", P1_COLOR); x += w1 + gap;
                drawKeyPrompt(g, x, cy, p2Key, "", P2_COLOR); x += w2 + gap;
                drawKeyPrompt(g, x, cy, "ESC", "Quay lại", TEXT_DIM);
            } else {
                String tabKey = laptop ? "TAB: Phím Laptop" : "TAB: Phím Classic";
                int w1 = measureKeyPrompt(g, p1Key, "");
                int w2 = measureKeyPrompt(g, p2Key, "");
                int w3 = measureKeyPrompt(g, tabKey, "");
                int w4 = measureKeyPrompt(g, "ESC", "Quay lại");
                int gap = 20;
                int x = (Game.WIDTH - (w1 + w2 + w3 + w4 + gap * 3)) / 2;
                drawKeyPrompt(g, x, cy, p1Key, "", P1_COLOR); x += w1 + gap;
                drawKeyPrompt(g, x, cy, p2Key, "", P2_COLOR); x += w2 + gap;
                drawKeyPrompt(g, x, cy, tabKey, "", EMERALD); x += w3 + gap;
                drawKeyPrompt(g, x, cy, "ESC", "Quay lại", TEXT_DIM);
            }
        }
    }

    private int measureKeyPrompt(Graphics2D g, String key, String label) {
        g.setFont(keyFont);
        int kw = g.getFontMetrics().stringWidth(key) + 18;
        if (label == null || label.isEmpty()) return kw;
        g.setFont(hintFont);
        return kw + 10 + g.getFontMetrics().stringWidth(label);
    }

    private void drawKeyPrompt(Graphics2D g, int x, int baselineY, String key, String label, Color accent) {
        g.setFont(keyFont);
        int kw = g.getFontMetrics().stringWidth(key) + 18;
        int boxY = baselineY - 18;
        Path2D box = skewRect(x, boxY, kw, 25, 5);

        g.setColor(new Color(16, 18, 26, 225));
        g.fill(box);
        g.setColor(accent);
        g.setStroke(new BasicStroke(1.5f));
        g.draw(box);
        g.setStroke(new BasicStroke(1f));

        g.setColor(TEXT_WHITE);
        g.drawString(key, x + 9, baselineY - 1);

        if (label != null && !label.isEmpty()) {
            g.setFont(hintFont);
            drawShadowText(g, label, x + kw + 10, baselineY - 1, TEXT_DIM);
        }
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
}
