package chronorunner.ui;

<<<<<<< HEAD
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;

import javax.imageio.ImageIO;

=======
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.List;

>>>>>>> 3ac620c9abf4ba3134a3c68f8d5c7699b373200f
import chronorunner.core.Game;
import chronorunner.core.GameSession;
import chronorunner.core.GameState;
import chronorunner.core.InputHandler;
import chronorunner.core.Screen;
import chronorunner.entity.character.CharacterFactory;
import chronorunner.gfx.Art;
import chronorunner.gfx.PixelArt;
<<<<<<< HEAD
import chronorunner.util.Progress;

/**
 * Per-player character picker styled in the golden-hour JRPG theme.
 * P1 uses A/D + J (K undo); P2 uses Left/Right + Numpad 1 (Numpad 2 undo).
 */
public class CharacterSelectScreen extends Screen {

    private static final String BACKDROP_PATH = "assets/ui/chapter_select.png";
    private static final int CARD_W = 336;
    private static final int CARD_H = 368;
    private static final int CARD_Y = 204;
    private static final int GAP = 36;

=======
import chronorunner.gfx.PixelSprite;
import chronorunner.util.Progress;

/**
 * Per-player character picker. P1 uses A/D + J, P2 uses arrow keys + Numpad 1.
 * K / Numpad 2 un-confirms a choice; gameplay bindings are independent.
 */
public class CharacterSelectScreen extends Screen {

    private static final int CARD_W = 320;
    private static final int CARD_H = 352;
    private static final int CARD_Y = 222;
    private static final int GAP = 40;

    /** Inner gutter of a card, and the player sprite drawn at twice its size. */
>>>>>>> 3ac620c9abf4ba3134a3c68f8d5c7699b373200f
    private static final int CARD_PAD = 18;
    private static final int FIGURE_SCALE = 2;
    private static final int FIGURE_W = 48 * FIGURE_SCALE;
    private static final int FIGURE_H = 48 * FIGURE_SCALE;

<<<<<<< HEAD
    private static final Color CARD_FILL = new Color(28, 18, 13, 228);
    private static final Color CARD_FILL_SEL = new Color(46, 28, 17, 238);
    private static final Color BORDER_IDLE = new Color(138, 102, 64);
    private static final Color GOLD_RING = new Color(255, 212, 114);
    private static final Color P2_RING = new Color(84, 214, 206);
    private static final Color TEXT_MAIN = new Color(255, 248, 232);
    private static final Color TEXT_SOFT = new Color(216, 198, 174);
    private static final Color TEXT_SHADOW = new Color(20, 12, 8, 220);

    private final BufferedImage backdrop;
=======
>>>>>>> 3ac620c9abf4ba3134a3c68f8d5c7699b373200f
    private final int[] cursor = {0, 0};
    private final boolean[] locked = {false, false};

    public CharacterSelectScreen(Game game) {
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
    public void onEnter() {
        GameSession session = game.getSession();
        cursor[0] = session.characterIndex[0];
        cursor[1] = session.characterIndex[1];
        locked[0] = false;
        locked[1] = false;
    }

    private void cycle(int player, int delta) {
        cursor[player] = (cursor[player] + delta + CharacterFactory.NAMES.length)
                % CharacterFactory.NAMES.length;
    }

    @Override
    public void update(double dt) {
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
<<<<<<< HEAD
    public void render(Graphics2D target) {
        Graphics2D g = (Graphics2D) target.create();
        drawBackdrop(g);

=======
    public void render(Graphics2D g) {
        UiKit.arcadeBackground(g);
>>>>>>> 3ac620c9abf4ba3134a3c68f8d5c7699b373200f
        UiKit.arcadeHeader(g, "CHAPTER ĐÃ MỞ KHOÁ",
                game.getProgress().getUnlockedChapters() + " / " + Progress.TOTAL_CHAPTERS);
        UiKit.arcadeRoster(g, ROSTER);

<<<<<<< HEAD
        int cx = Game.WIDTH / 2;
        UiKit.pixelCentered(g, "CHỌN NHÂN VẬT", 6, TEXT_SHADOW, cx + 3, 155, 6);
        UiKit.pixelGold(g, "CHỌN NHÂN VẬT", 6, cx, 152, 6);
        g.setColor(GOLD_RING);
        g.fillRect(cx - 170, 172, 150, 2);
        g.fillRect(cx + 20, 172, 150, 2);
        g.setColor(P2_RING);
        g.fillRect(cx - 4, 169, 8, 8);
=======
        UiKit.arcadeGold(g, "CHỌN NHÂN VẬT", UiKit.ARC_H1_SCALE,
                Game.WIDTH / 2, 194, UiKit.TITLE_TRACKING);
>>>>>>> 3ac620c9abf4ba3134a3c68f8d5c7699b373200f

        GameSession session = game.getSession();
        for (int i = 0; i < CharacterFactory.NAMES.length; i++) {
            boolean selected = cursor[0] == i
                    || (session.playerCount == 2 && cursor[1] == i);
            drawCard(g, i, selected);
        }

        for (int p = 0; p < session.playerCount; p++) {
            int x = cardX(cursor[p]);
<<<<<<< HEAD
            int inset = p == 0 ? 0 : 7;
            Color ring = p == 0 ? GOLD_RING : P2_RING;
            g.setColor(ring);
            g.setStroke(new BasicStroke(3.5f));
            g.drawRoundRect(x - inset, CARD_Y - inset,
                    CARD_W + inset * 2, CARD_H + inset * 2, 16, 16);
            g.setStroke(new BasicStroke(1f));

            int badgeY = p == 0 ? CARD_Y + 34 : CARD_Y + 58;
            UiKit.arcadeRight(g, "P" + (p + 1) + (locked[p] ? " OK" : ""),
                    UiKit.ARC_SMALL_SCALE, ring, x + CARD_W - 18, badgeY, 2);
=======
            int inset = p == 0 ? 0 : 8;
            Color ring = p == 0 ? UiKit.GOLD_TOP : UiKit.CREAM;
            UiKit.arcadeRing(g, x - inset, CARD_Y - inset,
                    CARD_W + inset * 2, CARD_H + inset * 2, ring);
            UiKit.arcadeRight(g, "P" + (p + 1) + (locked[p] ? " OK" : ""),
                    UiKit.ARC_SMALL_SCALE, ring, x + CARD_W - 18, CARD_Y + 34, 2);
>>>>>>> 3ac620c9abf4ba3134a3c68f8d5c7699b373200f
        }

        boolean ready = locked[0] && (session.playerCount == 1 || locked[1]);
        if (ready) {
<<<<<<< HEAD
            UiKit.pixelCentered(g, "NHẤN ENTER ĐỂ CHỌN CHƯƠNG", 4, TEXT_SHADOW, cx + 2, 622, 3);
            UiKit.pixelGold(g, "NHẤN ENTER ĐỂ CHỌN CHƯƠNG", 4, cx, 620, 3);
        } else {
            UiKit.pixelCentered(g, "Mỗi người chơi chọn một nhân vật rồi xác nhận.",
                    3, TEXT_MAIN, cx, 618, 1);
        }

        UiKit.pixelCentered(g, "P1: A / D chọn  •  J xác nhận  •  K chọn lại",
                2, TEXT_SOFT, cx, 654, 1);
        if (session.playerCount == 2) {
            UiKit.pixelCentered(g, "P2: Trái / Phải chọn  •  Numpad 1 xác nhận  •  Numpad 2 chọn lại",
                    2, P2_RING, cx, 680, 1);
        }
        UiKit.pixelCentered(g, "ESC quay lại", 2, TEXT_SOFT,
                cx, session.playerCount == 2 ? 706 : 684, 1);
        g.dispose();
    }

    private void drawBackdrop(Graphics2D g) {
        if (backdrop == null) {
            UiKit.arcadeBackground(g);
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
        g.setPaint(new GradientPaint(0, 0, new Color(24, 14, 14, 175),
                0, Game.HEIGHT, new Color(20, 12, 10, 200)));
        g.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);
        g.setPaint(old);
=======
            UiKit.arcadeGold(g, "NHẤN ENTER ĐỂ CHỌN CHƯƠNG", UiKit.ARC_H2_SCALE,
                    Game.WIDTH / 2, 620, 4);
        } else {
            UiKit.arcade(g, "Mỗi người chơi chọn một nhân vật rồi xác nhận.",
                    UiKit.ARC_BODY_SCALE, UiKit.ARC_DIM, Game.WIDTH / 2, 620, 2);
        }

        UiKit.arcade(g, "P1: A / D chọn  •  J xác nhận  •  K chọn lại",
                UiKit.ARC_SMALL_SCALE, UiKit.ARC_DIM, Game.WIDTH / 2, 656, 2);
        if (session.playerCount == 2) {
            UiKit.arcade(g, "P2: ← / → chọn  •  Numpad 1 xác nhận  •  Numpad 2 chọn lại",
                    UiKit.ARC_SMALL_SCALE, UiKit.ARC_DIM, Game.WIDTH / 2, 682, 2);
        }
        UiKit.arcade(g, "ESC quay lại", UiKit.ARC_SMALL_SCALE, UiKit.ARC_DIM,
                Game.WIDTH / 2, session.playerCount == 2 ? 708 : 682, 2);
>>>>>>> 3ac620c9abf4ba3134a3c68f8d5c7699b373200f
    }

    private void drawCard(Graphics2D g, int index, boolean selected) {
        int x = cardX(index);
        Color body = CharacterFactory.colorOf(index);
<<<<<<< HEAD

        if (selected) {
            g.setColor(new Color(235, 164, 58, 55));
            g.fillRoundRect(x - 5, CARD_Y - 5, CARD_W + 10, CARD_H + 10, 20, 20);
        }

        g.setColor(selected ? CARD_FILL_SEL : CARD_FILL);
        g.fillRoundRect(x, CARD_Y, CARD_W, CARD_H, 16, 16);
        g.setColor(BORDER_IDLE);
        g.setStroke(new BasicStroke(2f));
        g.drawRoundRect(x, CARD_Y, CARD_W, CARD_H, 16, 16);
        g.setStroke(new BasicStroke(1f));
=======
        UiKit.arcadeCard(g, x, CARD_Y, CARD_W, CARD_H, selected, null);
>>>>>>> 3ac620c9abf4ba3134a3c68f8d5c7699b373200f

        int textLeft = x + CARD_PAD;
        int textW = CARD_W - CARD_PAD * 2;

        UiKit.arcadeLeft(g, CharacterFactory.nameOf(index), UiKit.ARC_BODY_SCALE,
<<<<<<< HEAD
                TEXT_MAIN, textLeft, CARD_Y + 34, 2);

        List<String> skin = UiKit.wrap(g, CharacterFactory.skinOf(index), textW, UiKit.SMALL);
        for (int i = 0; i < skin.size() && i < 2; i++) {
            UiKit.arcadeLeft(g, skin.get(i), UiKit.ARC_SMALL_SCALE,
                    TEXT_SOFT, textLeft, CARD_Y + 60 + i * 20, 1);
=======
                UiKit.CREAM, textLeft, CARD_Y + 34, 2);

        // Authored short lines fit the bitmap font's two-pixel tracking.
        List<String> skin = UiKit.wrap(g, CharacterFactory.skinOf(index), textW, UiKit.SMALL);
        for (int i = 0; i < skin.size() && i < 2; i++) {
            UiKit.arcadeLeft(g, skin.get(i), UiKit.ARC_SMALL_SCALE,
                    UiKit.ARC_DIM, textLeft, CARD_Y + 58 + i * 20, 2);
>>>>>>> 3ac620c9abf4ba3134a3c68f8d5c7699b373200f
        }

        int fx = x + (CARD_W - FIGURE_W) / 2;
        int figureCx = fx + FIGURE_W / 2;
<<<<<<< HEAD
        int figureFeet = CARD_Y + 218;
        PixelArt.shadow(g, figureCx, figureFeet, FIGURE_W - 10, new Color(0, 0, 0, 130));
=======
        int figureFeet = CARD_Y + 214;
        PixelArt.shadow(g, figureCx, figureFeet, FIGURE_W - 12, new Color(0, 0, 0, 110));
>>>>>>> 3ac620c9abf4ba3134a3c68f8d5c7699b373200f
        PixelArt.rect(g, fx + 6, figureFeet + 2, FIGURE_W - 12, 7, body.darker());
        PixelArt.rect(g, fx + 6, figureFeet + 2, FIGURE_W - 12, 2, body);
        Art.player(CharacterFactory.idOf(index)).frame(0)
                .drawPreview(g, figureCx, figureFeet, FIGURE_W, FIGURE_H);

        int[] stats = CharacterFactory.statsOf(index);
<<<<<<< HEAD
        statRow(g, textLeft, CARD_Y + 246, "HP", stats[0]);
        statRow(g, textLeft, CARD_Y + 266, "Damage", stats[1]);
        statRow(g, textLeft, CARD_Y + 286, "Tốc độ", stats[2]);
=======
        statRow(g, textLeft, CARD_Y + 238, "HP", stats[0]);
        statRow(g, textLeft, CARD_Y + 258, "Damage", stats[1]);
        statRow(g, textLeft, CARD_Y + 278, "Tốc độ", stats[2]);
>>>>>>> 3ac620c9abf4ba3134a3c68f8d5c7699b373200f

        String[] skill = CharacterFactory.skillsOf(index);
        for (int i = 0; i < skill.length; i++) {
            UiKit.arcadeLeft(g, skill[i], UiKit.ARC_SMALL_SCALE,
<<<<<<< HEAD
                    GOLD_RING, textLeft, CARD_Y + 314 + i * 20, 1);
=======
                    UiKit.GOLD_PALE, textLeft, CARD_Y + 306 + i * 20, 2);
>>>>>>> 3ac620c9abf4ba3134a3c68f8d5c7699b373200f
        }
    }

    private void statRow(Graphics2D g, int x, int y, String label, int value) {
<<<<<<< HEAD
        UiKit.arcadeLeft(g, label, UiKit.ARC_SMALL_SCALE, TEXT_MAIN, x, y, 1);
        UiKit.bar(g, x + 92, y - 11, 206, 12, value / 10.0,
                GOLD_RING, new Color(12, 8, 6, 180));
    }

=======
        UiKit.arcadeLeft(g, label, UiKit.ARC_SMALL_SCALE, UiKit.CREAM, x, y, 2);
        UiKit.bar(g, x + 92, y - 11, 180, 12, value / 10.0,
                UiKit.GOLD_TOP, new Color(0, 0, 0, 150));
    }

    /** Sprite ids of the playable roster, shown in the top-right strip. */
>>>>>>> 3ac620c9abf4ba3134a3c68f8d5c7699b373200f
    private static final String[] ROSTER = {
            CharacterFactory.idOf(0), CharacterFactory.idOf(1), CharacterFactory.idOf(2),
    };
}
