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
import java.awt.event.KeyEvent;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

import chronorunner.core.Game;
import chronorunner.core.GameState;
import chronorunner.core.InputHandler;
import chronorunner.core.Screen;

/** Read-only combat guide styled in the forged-steel combat theme. */
public final class HowToPlayScreen extends Screen {
    private static final String BACKDROP_PATH = "assets/ui/combat_arena_bg.png";
    private static final String DISPLAY_FONT_PATH = "assets/fonts/combat_display.ttf";
    private static final String TITLE_FONT_PATH = "assets/fonts/combat_title.ttf";
    private static final String BOLD_FONT_PATH = "assets/fonts/combat_bold.ttf";
    private static final String UI_FONT_PATH = "assets/fonts/combat_ui.ttf";

    private static final String[] PAGES = {"PHÍM ĐIỀU KHIỂN", "COMBO / KỸ NĂNG", "MỤC TIÊU"};
    private static final Color PANEL = new Color(14, 16, 24, 232);
    private static final Color ACCENT = new Color(255, 138, 42);
    private static final Color CYAN = new Color(42, 214, 255);
    private static final Color BORDER_IDLE = new Color(76, 84, 104);
    private static final Color TEXT_WHITE = new Color(248, 250, 255);
    private static final Color TEXT_BODY = new Color(214, 220, 232);
    private static final Color TEXT_DIM = new Color(152, 160, 178);
    private static final Color TEXT_SHADOW = new Color(8, 9, 14, 235);

    private final BufferedImage backdrop;
    private final Font headerFont;
    private final Font tabFont;
    private final Font colFont;
    private final Font cardTitleFont;
    private final Font bodyFont;
    private int page;

    public HowToPlayScreen(Game game) {
        super(game);
        backdrop = loadBackdrop();
        Font disp = loadFont(DISPLAY_FONT_PATH, Font.SANS_SERIF, Font.BOLD | Font.ITALIC);
        Font title = loadFont(TITLE_FONT_PATH, Font.SANS_SERIF, Font.BOLD);
        Font bold = loadFont(BOLD_FONT_PATH, Font.SANS_SERIF, Font.BOLD);
        Font ui = loadFont(UI_FONT_PATH, Font.SANS_SERIF, Font.PLAIN);

        headerFont = disp.deriveFont(Font.BOLD | Font.ITALIC, 48f);
        tabFont = title.deriveFont(Font.BOLD, 16f);
        colFont = bold.deriveFont(Font.BOLD, 15f);
        cardTitleFont = disp.deriveFont(Font.BOLD | Font.ITALIC, 24f);
        bodyFont = ui.deriveFont(Font.PLAIN, 15.5f);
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
        return new Font(fallbackFamily, fallbackStyle, 15);
    }

    @Override public void onEnter() { page = 0; }

    @Override public void update(double dt) {
        InputHandler input = game.getInput();
        if (input.wasPressed(KeyEvent.VK_ESCAPE) || input.wasPressed(KeyEvent.VK_ENTER)) {
            game.setState(GameState.MAIN_MENU);
            return;
        }
        if (input.wasPressed(KeyEvent.VK_LEFT) || input.wasPressed(KeyEvent.VK_A))
            page = (page + PAGES.length - 1) % PAGES.length;
        else if (input.wasPressed(KeyEvent.VK_RIGHT) || input.wasPressed(KeyEvent.VK_D)
                || input.wasPressed(KeyEvent.VK_TAB)) page = (page + 1) % PAGES.length;
    }

    @Override public void render(Graphics2D target) {
        Graphics2D g = (Graphics2D) target.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (backdrop != null) {
            g.drawImage(backdrop, 0, 0, Game.WIDTH, Game.HEIGHT, null);
        } else {
            UiKit.background(g, new Color(18, 20, 30), new Color(10, 11, 16));
        }

        g.setFont(headerFont);
        String heading = "HƯỚNG DẪN CHIẾN ĐẤU";
        int hx = (Game.WIDTH - g.getFontMetrics().stringWidth(heading)) / 2;
        g.setColor(TEXT_SHADOW);
        g.drawString(heading, hx + 3, 102);
        Paint old = g.getPaint();
        g.setPaint(new GradientPaint(0, 62, Color.WHITE, 0, 104, ACCENT));
        g.drawString(heading, hx, 99);
        g.setPaint(old);

        for (int i = 0; i < PAGES.length; i++) {
            int x = 70 + i * 390;
            boolean active = i == page;
            Path2D tab = skewRect(x, 140, 360, 44, 10);
            g.setColor(active ? new Color(255, 138, 42, 58) : PANEL);
            g.fill(tab);
            g.setColor(active ? ACCENT : BORDER_IDLE);
            g.setStroke(new BasicStroke(active ? 2.2f : 1.2f));
            g.draw(tab);
            g.setStroke(new BasicStroke(1f));

            g.setFont(tabFont);
            FontMetrics fm = g.getFontMetrics();
            int tx = x + (360 - fm.stringWidth(PAGES[i])) / 2;
            int ty = 140 + (44 - fm.getHeight()) / 2 + fm.getAscent();
            g.setColor(active ? TEXT_WHITE : TEXT_DIM);
            g.drawString(PAGES[i], tx, ty);
        }

        if (page == 0) controls(g);
        else if (page == 1) combo(g);
        else objectives(g);

        g.setFont(colFont);
        String foot = "A / D HOẶC TRÁI / PHẢI: ĐỔI TRANG    •    ESC / ENTER: QUAY LẠI";
        int fx = (Game.WIDTH - g.getFontMetrics().stringWidth(foot)) / 2;
        g.setColor(ACCENT);
        g.drawString(foot, fx, 682);
        g.dispose();
    }

    private void drawPanelBox(Graphics2D g, int x, int y, int w, int h, Color border) {
        Path2D box = chamferRect(x, y, w, h, 16);
        g.setColor(PANEL);
        g.fill(box);
        g.setColor(border);
        g.setStroke(new BasicStroke(1.8f));
        g.draw(box);
        g.setStroke(new BasicStroke(1f));
    }

    private void controls(Graphics2D g) {
        drawPanelBox(g, 70, 206, 1140, 404, ACCENT);
        g.setFont(colFont);
        g.setColor(ACCENT); g.drawString("HÀNH ĐỘNG", 104, 246);
        g.setColor(ACCENT); g.drawString("NGƯỜI CHƠI 1", 540, 246);
        g.setColor(CYAN); g.drawString("NGƯỜI CHƠI 2", 865, 246);
        g.setColor(new Color(255, 138, 42, 90));
        g.fillRect(100, 258, 1080, 1);

        String[][] rows = {
                {"Di chuyển", "A / D", "Trái / Phải"},
                {"Nhảy / Nhảy đôi", "W", "Numpad 0"},
                {"Dash / Né đòn", "K", "Numpad 3"},
                {"Chuỗi ba đòn", "J > J > J", "Numpad 1 > 1 > 1"},
                {"Đỡ một đòn", "S", "Mũi tên xuống"},
                {"Nạp năng lượng", "Giữ L", "Giữ Numpad Enter"},
                {"Ba kỹ năng riêng", "U / I / O", "Numpad 4 / 5 / 6"},
                {"Tạm dừng", "Esc", "Esc"}
        };
        g.setFont(bodyFont);
        for (int i = 0; i < rows.length; i++) {
            int y = 294 + i * 38;
            if (i % 2 == 1) {
                g.setColor(new Color(255, 255, 255, 10));
                g.fillRect(96, y - 22, 1088, 32);
            }
            g.setColor(TEXT_BODY); g.drawString(rows[i][0], 104, y);
            g.setColor(TEXT_WHITE); g.drawString(rows[i][1], 540, y);
            g.setColor(TEXT_WHITE); g.drawString(rows[i][2], 865, y);
        }
        g.setColor(TEXT_DIM);
        g.drawString("Mẹo: Ở Menu chính, chọn CHƠI rồi bấm Trái/Phải để chuyển giữa 1P và 2P.", 86, 638);
    }

    private void combo(Graphics2D g) {
        String[] names = {"J: ĐÒN THƯỜNG", "J: HEAVY", "J: LAUNCHER"};
        String[] details = {"30 DAMAGE  •  +5 EN", "40 DAMAGE  •  +7 EN", "35 DAMAGE  •  +10 EN"};
        for (int i = 0; i < names.length; i++) {
            int x = 70 + i * 390;
            drawPanelBox(g, x, 210, 360, 108, ACCENT);
            g.setFont(cardTitleFont);
            int nw = g.getFontMetrics().stringWidth(names[i]);
            g.setColor(TEXT_WHITE);
            g.drawString(names[i], x + (360 - nw) / 2, 256);

            g.setFont(colFont);
            int dw = g.getFontMetrics().stringWidth(details[i]);
            g.setColor(CYAN);
            g.drawString(details[i], x + (360 - dw) / 2, 294);
        }
        drawPanelBox(g, 70, 338, 1140, 294, BORDER_IDLE);
        String[] lines = {
                "•  Nhấn J từng nhịp: Đòn thường > Heavy > Launcher. Chỉ đánh trúng mới nhận năng lượng (EN).",
                "•  Khi đánh trúng: có thể nối sớm ở cuối động tác; hết động tác vẫn còn 0,60 giây để nối chuỗi.",
                "•  Giữ phím J không tự nối combo. Người chơi 2 dùng Numpad 1 theo cơ chế tương tự.",
                "•  Dash, đỡ đòn, tung kỹ năng hoặc bị trúng đòn sẽ đặt lại chuỗi đánh.",
                "•  Chi phí kỹ năng: U (20 EN)  •  I (30 EN)  •  O Tuyệt chiêu (100 EN).",
                "•  Giữ L khi đứng trên đất để nạp năng lượng (P2 giữ Numpad Enter)."
        };
        g.setFont(bodyFont);
        g.setColor(TEXT_BODY);
        for (int i = 0; i < lines.length; i++) {
            g.drawString(lines[i], 102, 386 + i * 40);
        }
    }

    private void objectives(Graphics2D g) {
        drawPanelBox(g, 70, 210, 1140, 422, ACCENT);
        String[] lines = {
                "1.  CHƠI  >  CHỌN NHÂN VẬT  >  CHỌN CHƯƠNG  >  VÀO ĐẤU TRƯỜNG.",
                "2.  P1: A/D chọn, J khóa, K chọn lại.  P2: Trái/Phải chọn, Numpad 1 khóa, Numpad 2 chọn lại.",
                "3.  CHƯƠNG 1 — QUÁ KHỨ: đối đầu The Time Guardian (Vệ Thần Thời Gian).",
                "4.  Chiến thắng Chương 1 để mở khóa CHƯƠNG 2 — TƯƠNG LAI: The Void Core.",
                "5.  Hạ cạn thanh máu Boss để chiến thắng. Tận dụng bệ đá cao và Dash để né đòn diện rộng.",
                "6.  Khi Boss hiện trạng thái KHÁNG CHOÁNG: lập tức lùi lại hoặc bấm S để đỡ phản công.",
                "7.  Đỡ đòn chặn trọn 1 hit trong 0,5 giây (hồi chiêu 2 giây). Hết máu sẽ bị hạ gục.",
                "8.  Trong trận nhấn ESC bất cứ lúc nào để tạm dừng, chơi lại hoặc về Menu chính."
        };
        g.setFont(bodyFont);
        for (int i = 0; i < lines.length; i++) {
            g.setColor(i < 4 ? TEXT_WHITE : TEXT_BODY);
            g.drawString(lines[i], 102, 260 + i * 44);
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
}
