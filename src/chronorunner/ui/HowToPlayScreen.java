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

/** Combat & control guide with live P2 Laptop/Classic toggle, Perfect Parry and PvP rules. */
public final class HowToPlayScreen extends Screen {
    private static final String BACKDROP_PATH = "assets/ui/combat_arena_bg.png";
    private static final String DISPLAY_FONT_PATH = "assets/fonts/combat_display.ttf";
    private static final String TITLE_FONT_PATH = "assets/fonts/combat_title.ttf";
    private static final String BOLD_FONT_PATH = "assets/fonts/combat_bold.ttf";
    private static final String UI_FONT_PATH = "assets/fonts/combat_ui.ttf";

    private static final String[] PAGES = {"PHÍM ĐIỀU KHIỂN", "COMBO & PARRY", "CHẾ ĐỘ & CỐT TRUYỆN"};
    private static final Color PANEL = new Color(14, 16, 24, 232);
    private static final Color ACCENT = new Color(255, 138, 42);
    private static final Color CYAN = new Color(42, 214, 255);
    private static final Color EMERALD = new Color(111, 227, 187);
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
        colFont = bold.deriveFont(Font.BOLD, 14.5f);
        cardTitleFont = disp.deriveFont(Font.BOLD | Font.ITALIC, 22f);
        bodyFont = ui.deriveFont(Font.PLAIN, 15f);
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
        if (input.wasPressed(KeyEvent.VK_F)) {
            game.getProgress().setP2LaptopKeys(!game.getProgress().isP2LaptopKeys());
            game.saveProgress();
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
        String foot = "A / D HOẶC Trái / Phải: ĐỔI TRANG   •   F: ĐỔI BỘ PHÍM 2P   •   ESC / ENTER: QUAY LẠI";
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
        boolean laptop = game.getProgress().isP2LaptopKeys();
        drawPanelBox(g, 70, 206, 1140, 404, ACCENT);
        g.setFont(colFont);
        g.setColor(TEXT_DIM); g.drawString("HÀNH ĐỘNG", 98, 244);
        g.setColor(TEXT_WHITE); g.drawString("1P SOLO", 345, 244);
        g.setColor(ACCENT); g.drawString(laptop ? "2P LAPTOP — P1" : "1v1 / 2P — P1", 560, 244);
        g.setColor(CYAN); g.drawString(laptop ? "2P LAPTOP — P2" : "1v1 / 2P — P2", 830, 244);
        g.setColor(new Color(255, 138, 42, 90));
        g.fillRect(96, 256, 1088, 1);

        String[][] rows = laptop
                ? new String[][]{
                        {"Di chuyển", "A / D", "A / D", "Trái / Phải"},
                        {"Nhảy / Nhảy đôi", "W", "W", "Lên  (hoặc Num 0)"},
                        {"Đỡ / Perfect Parry", "S", "S", "Xuống"},
                        {"Chuỗi ba đòn", "J > J > J", "F > F > F", "J  (hoặc Num 1)"},
                        {"Dash / Né đòn", "K", "G", "K  (hoặc Num 3)"},
                        {"Nạp năng lượng", "Giữ L", "Giữ V", "Giữ L  (hoặc NumEnter)"},
                        {"Ba kỹ năng riêng", "U / I / O", "Q / E / R", "U / I / O  (hoặc N4/5/6)"},
                        {"Tạm dừng / Qua thoại", "Esc / Enter", "Esc / Enter", "Esc / Enter"}
                }
                : new String[][]{
                        {"Di chuyển", "A / D", "A / D", "Trái / Phải"},
                        {"Nhảy / Nhảy đôi", "W", "W", "Num 0  (hoặc Lên)"},
                        {"Đỡ / Perfect Parry", "S", "S", "Xuống"},
                        {"Chuỗi ba đòn", "J > J > J", "J > J > J", "Num 1  (hoặc phím ,)"},
                        {"Dash / Né đòn", "K", "K", "Num 3  (hoặc phím .)"},
                        {"Nạp năng lượng", "Giữ L", "Giữ L", "NumEnter  (hoặc phím /)"},
                        {"Ba kỹ năng riêng", "U / I / O", "U / I / O", "N4 / N5 / N6  (hoặc [ ] \\)"},
                        {"Tạm dừng / Qua thoại", "Esc / Enter", "Esc / Enter", "Esc / Enter"}
                };
        g.setFont(bodyFont);
        for (int i = 0; i < rows.length; i++) {
            int y = 292 + i * 38;
            if (i % 2 == 1) {
                g.setColor(new Color(255, 255, 255, 10));
                g.fillRect(92, y - 22, 1096, 32);
            }
            g.setColor(TEXT_BODY); g.drawString(rows[i][0], 98, y);
            g.setColor(TEXT_DIM); g.drawString(rows[i][1], 345, y);
            g.setColor(new Color(255, 224, 140)); g.drawString(rows[i][2], 560, y);
            g.setColor(new Color(162, 246, 255)); g.drawString(rows[i][3], 830, y);
        }
        g.setColor(EMERALD);
        g.drawString("Đang bật: " + (laptop ? "BỘ PHÍM LAPTOP (P2 dùng I/J/K/L/U/O + Mũi tên, không cần Numpad)"
                : "BỘ PHÍM CHUẨN 1v1 (P1: A/D/W/S/J/K/L/U/I/O • P2: Mũi tên + Numpad 0/1/3/4/5/6/Enter)") + " — Bấm [F] để đổi ngay!", 86, 638);
    }

    private void combo(Graphics2D g) {
        String[] names = {"HITSTOP & COMBO", "PERFECT PARRY (0,15s)", "3 KỸ NĂNG RIÊNG"};
        String[] details = {"KHỰNG ĐÒN 35-60ms • HIỆN HITS!", "SLOW-MO 1s • +25 EN • CHOÁNG BOSS", "Ô 1 (20) • Ô 2 (30) • ULTI (100 EN)"};
        for (int i = 0; i < names.length; i++) {
            int x = 70 + i * 390;
            drawPanelBox(g, x, 210, 360, 108, i == 1 ? CYAN : ACCENT);
            g.setFont(cardTitleFont);
            int nw = g.getFontMetrics().stringWidth(names[i]);
            g.setColor(TEXT_WHITE);
            g.drawString(names[i], x + (360 - nw) / 2, 256);

            g.setFont(colFont);
            int dw = g.getFontMetrics().stringWidth(details[i]);
            g.setColor(i == 1 ? CYAN : EMERALD);
            g.drawString(details[i], x + (360 - dw) / 2, 294);
        }
        drawPanelBox(g, 70, 338, 1140, 294, BORDER_IDLE);
        String[] lines = {
                "•  Chuỗi 3 đòn (Đánh thường 30 > Heavy 40 > Launcher 35) hồi +5 / +7 / +10 EN khi đánh trúng.",
                "•  HITSTOP: Trúng Heavy, Launcher, Tuyệt chiêu hoặc Parry sẽ khựng màn hình 35-65ms tạo lực đánh cực đã.",
                "•  COMBO COUNTER: Nối đòn liên tục trong 2,5 giây để tăng số HITS và tổng sát thương trên màn hình.",
                "•  PERFECT PARRY: Bấm Đỡ (S / Xuống) đúng trong 0,15 giây trước khi đòn chạm vào sẽ kích hoạt Chrono Slow!",
                "•  Khi Chrono Slow kích hoạt (1 giây): Boss chậm 75%, bạn đánh tốc độ gốc, hồi +25 EN và làm choáng Boss.",
                "•  Đỡ thường (sau 0,15s) vẫn chặn trọn 1 hit trong cửa sổ 0,5 giây (hồi chiêu 2 giây)."
        };
        g.setFont(bodyFont);
        g.setColor(TEXT_BODY);
        for (int i = 0; i < lines.length; i++) {
            g.setColor(i == 3 || i == 4 ? CYAN : TEXT_BODY);
            g.drawString(lines[i], 102, 386 + i * 40);
        }
    }

    private void objectives(Graphics2D g) {
        drawPanelBox(g, 70, 210, 1140, 422, ACCENT);
        String[] lines = {
                "1.  Ở Menu chính, chọn CHƠI rồi bấm Trái / Phải để chuyển giữa:  1P SOLO  •  2P CO-OP  •  1v1 PvP.",
                "2.  CHẾ ĐỘ 1v1 PvP: P1 và P2 chọn nhân vật rồi so tài trực tiếp trên cả 3 đấu trường (HP nhân đôi).",
                "3.  HỘI THOẠI CUTSCENE: Mỗi nhân vật có thoại đối đáp riêng với từng Boss trước và sau trận đấu!",
                "4.  CHƯƠNG 1 (Quá Khứ) hạ Time Guardian -> mở CHƯƠNG 2 (Tương Lai) đối đầu The Void Core.",
                "5.  TRUE ENDING: Đánh bại Boss Chương 2 để xem kết thúc thật về số phận 3 nhân vật & hậu truyện Frieza!",
                "6.  SPECIAL CHAPTER: Chọn màn Tàn Tích Đảo Nổi (bằng A/D ở Chọn Chương) để đấu Frieza 3 cấp (Base > Gold > Black).",
                "7.  Khi xem hội thoại hoặc True Ending: bấm ENTER/SPACE để tiếp, bấm TAB để bỏ qua nhanh.",
                "8.  Trong trận bấm ESC bất cứ lúc nào để tạm dừng, đấu lại hoặc quay về Menu chính."
        };
        g.setFont(bodyFont);
        for (int i = 0; i < lines.length; i++) {
            g.setColor(i == 1 || i == 4 ? CYAN : (i < 4 ? TEXT_WHITE : TEXT_BODY));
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
