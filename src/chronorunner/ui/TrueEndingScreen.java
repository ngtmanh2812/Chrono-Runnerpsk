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
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;

import chronorunner.core.Game;
import chronorunner.core.GameState;
import chronorunner.core.InputHandler;
import chronorunner.core.Screen;
import chronorunner.world.LevelFactory;

/**
 * True Ending epilogue sequence revealing each hero's fate after returning home,
 * followed by a post-credit teaser of Frieza emerging at the Floating Island Ruins.
 */
public final class TrueEndingScreen extends Screen {

    private record Slide(String kicker, String title, String body, String artPath, Color accent, boolean postCredit) {}

    private static final Color CYAN = new Color(56, 218, 255);
    private static final Color GOLD = new Color(255, 206, 86);
    private static final Color CRIMSON = new Color(255, 84, 108);
    private static final Color VIOLET = new Color(206, 98, 255);
    private static final Color EMERALD = new Color(111, 227, 187);

    private final List<Slide> slides = new ArrayList<>();
    private final List<BufferedImage> artCache = new ArrayList<>();

    private final Font kickerFont;
    private final Font titleFont;
    private final Font bodyFont;
    private final Font hintFont;

    private int page;
    private double revealedChars;
    private double animTime;
    private boolean fromFrieza;

    public TrueEndingScreen(Game game) {
        super(game);
        Font disp = loadFont("assets/fonts/combat_display.ttf", Font.SANS_SERIF, Font.BOLD | Font.ITALIC);
        Font title = loadFont("assets/fonts/combat_title.ttf", Font.SANS_SERIF, Font.BOLD);
        Font bold = loadFont("assets/fonts/combat_bold.ttf", Font.SANS_SERIF, Font.BOLD);
        Font ui = loadFont("assets/fonts/combat_ui.ttf", Font.SANS_SERIF, Font.PLAIN);

        kickerFont = title.deriveFont(Font.BOLD, 14f);
        titleFont = disp.deriveFont(Font.BOLD | Font.ITALIC, 44f);
        bodyFont = ui.deriveFont(Font.PLAIN, 18f);
        hintFont = bold.deriveFont(Font.BOLD, 13f);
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

    private BufferedImage loadImage(String path) {
        File f = new File(path);
        if (!f.isFile()) return null;
        try {
            return ImageIO.read(f);
        } catch (IOException e) {
            return null;
        }
    }

    @Override
    public void onEnter() {
        fromFrieza = game.getSession().endingFromFrieza;
        slides.clear();
        artCache.clear();

        slides.add(new Slide(
                "TRUE ENDING   //   KẾT THÚC THẬT",
                "DÒNG THỜI GIAN ĐƯỢC KHÔI PHỤC",
                "Ánh sáng từ vết nứt dần khép lại trên bầu trời Thành Phố Tương Lai. "
                        + "Ba chiến binh từ ba thế giới khác nhau ngoái nhìn nhau lần cuối trước khi dòng thời gian đưa từng người trở về đúng nơi mình thuộc về.",
                "assets/ui/story/time_rift.png", CYAN, false));

        slides.add(new Slide(
                "SỐ PHẬN   //   PHAN SĨ KIÊN",
                "NGƯỜI GÁC CỔNG THỜI GIAN",
                "Trở lại phòng nghiên cứu giữa lòng Hà Nội, Phan Sĩ Kiên vẫn giữ chiếc đồng hồ vỡ kim như một lời nhắc nhở. "
                        + "Mỗi khi bầu trời lóe sáng bất thường, anh biết thanh kiếm thời gian sẽ lại sẵn sàng khai mở.",
                "assets/ui/story/phan_si_kien.png", CYAN, false));

        slides.add(new Slide(
                "SỐ PHẬN   //   RONALDO",
                "HUYỀN THOẠI KHÔNG TUỔI",
                "Ánh đèn sân vận động lại bùng cháy. Ronaldo ghi bàn bằng cú ngả bàn đèn nhanh đến mức camera quay chậm cũng chỉ bắt được vệt sáng vàng — "
                        + "khán giả hò reo vang dội, còn anh chỉ mỉm cười nhớ về trận chiến vượt thời gian.",
                "assets/ui/story/ronaldo.png", CRIMSON, false));

        slides.add(new Slide(
                "SỐ PHẬN   //   ĐỘ MIXI",
                "TRUYỀN THUYẾT BỘ TỘC",
                "Độ Mixi trở về đúng lúc phiên livestream sắp mở. Khi anh kể chuyện cầm hũ khô gà với một cú điện thoại triệu hồi sét đánh sập Lõi Hư Không, "
                        + "kênh chat chỉ toàn 'Lươn quá anh ơi!' — nhưng hũ khô gà trên bàn vẫn còn âm ấm tia điện.",
                "assets/ui/story/do_mixi.png", GOLD, false));

        if (fromFrieza) {
            slides.add(new Slide(
                    "ULTIMATE TRUE ENDING   //   CHIẾN THẮNG TUYỆT ĐỐI",
                    "BẠO CHÚA VŨ TRỤ SỤP ĐỔ",
                    "Cả ba hình thái Frieza — Final Form, Golden Frieza và Black Frieza — đều đã bại trận tại Tàn Tích Đảo Nổi. "
                            + "Mối đe dọa ngoài vũ trụ chấm dứt vĩnh viễn. Cảm ơn bạn đã chinh phục trọn vẹn CHRONO RUNNER!",
                    LevelFactory.SPECIAL_BACKDROP, EMERALD, true));
        } else {
            slides.add(new Slide(
                    "HẬU TRUYỆN   //   MỐI ĐE DỌA NGOÀI VŨ TRỤ",
                    "BÓNG TỐI TRÊN ĐẢO NỔI: FRIEZA",
                    "Xa ngoài rìa thiên hà, dư chấn từ Lõi Hư Không đã vô tình đánh thức một vết nứt mới tại Tàn Tích Đảo Nổi. "
                            + "Một luồng khí tím rợn người bùng lên kèm tiếng cười lạnh lẽo: 'Hô hô hô... Trái Đất có vẻ thú vị hơn ta nghĩ.' — SPECIAL CHAPTER ĐÃ SẴN SÀNG!",
                    LevelFactory.SPECIAL_BACKDROP, VIOLET, true));
        }

        for (Slide s : slides) {
            artCache.add(loadImage(s.artPath()));
        }
        page = 0;
        revealedChars = 0;
        animTime = 0;
    }

    @Override
    public void update(double dt) {
        animTime += dt;
        Slide current = slides.get(page);
        if (revealedChars < current.body().length()) {
            revealedChars = Math.min(current.body().length(), revealedChars + 46.0 * dt);
        }

        InputHandler in = game.getInput();
        if (in.wasPressed(KeyEvent.VK_ESCAPE)) {
            game.setState(GameState.MAIN_MENU);
            return;
        }
        if (in.wasPressed(KeyEvent.VK_LEFT) || in.wasPressed(KeyEvent.VK_A)) {
            if (page > 0) {
                page--;
                revealedChars = slides.get(page).body().length();
            }
            return;
        }

        boolean next = in.wasPressed(KeyEvent.VK_ENTER)
                || in.wasPressed(KeyEvent.VK_SPACE)
                || in.wasPressed(KeyEvent.VK_RIGHT)
                || in.wasPressed(KeyEvent.VK_D)
                || in.wasPrimaryClicked();
        if (!next) return;

        if (revealedChars < current.body().length() - 0.5) {
            revealedChars = current.body().length();
            return;
        }

        if (page < slides.size() - 1) {
            page++;
            revealedChars = 0;
        } else if (!fromFrieza && (in.wasPressed(KeyEvent.VK_F) || in.wasPressed(KeyEvent.VK_ENTER))) {
            // Jump straight into Frieza Special Chapter from the post-credit reveal!
            game.getSession().friezaChallenge = true;
            game.getSession().chapter = 3;
            game.setState(GameState.PLAYING);
        } else {
            game.setState(GameState.MAIN_MENU);
        }
    }

    @Override
    public void render(Graphics2D target) {
        Graphics2D g = (Graphics2D) target.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        Slide slide = slides.get(page);
        BufferedImage bg = artCache.get(page);
        if (bg != null) {
            double zoom = 1.03 + Math.sin(animTime * 0.45) * 0.015;
            double scale = Math.max(Game.WIDTH / (double) bg.getWidth(), Game.HEIGHT / (double) bg.getHeight()) * zoom;
            int dw = (int) Math.round(bg.getWidth() * scale);
            int dh = (int) Math.round(bg.getHeight() * scale);
            g.drawImage(bg, (Game.WIDTH - dw) / 2, (Game.HEIGHT - dh) / 2, dw, dh, null);
        } else {
            UiKit.background(g, new Color(16, 18, 28), new Color(8, 9, 14));
        }

        // Dramatic cinematic gradient scrim
        g.setPaint(new GradientPaint(0, 0, new Color(6, 8, 14, 150), 0, 140, new Color(6, 8, 14, 20)));
        g.fillRect(0, 0, Game.WIDTH, 140);
        g.setPaint(new GradientPaint(0, 320, new Color(6, 8, 14, 30), 0, Game.HEIGHT, new Color(6, 8, 14, 245)));
        g.fillRect(0, 320, Game.WIDTH, Game.HEIGHT - 320);

        // Top progress dots
        int dotGap = 18;
        int startDotX = (Game.WIDTH - (slides.size() * 34 + (slides.size() - 1) * dotGap)) / 2;
        for (int i = 0; i < slides.size(); i++) {
            int dx = startDotX + i * (34 + dotGap);
            g.setColor(i == page ? slide.accent() : new Color(255, 255, 255, 60));
            g.fillRoundRect(dx, 32, 34, i == page ? 6 : 4, 3, 3);
        }

        // Epilogue story card at bottom
        int boxX = 86;
        int boxY = 428;
        int boxW = Game.WIDTH - 172;
        int boxH = 224;
        Path2D box = chamferRect(boxX, boxY, boxW, boxH, 18);
        g.setColor(new Color(10, 12, 20, 224));
        g.fill(box);
        g.setColor(slide.accent());
        g.setStroke(new BasicStroke(2f));
        g.draw(box);
        g.setStroke(new BasicStroke(1f));

        // Kicker
        g.setColor(slide.accent());
        g.fillRect(boxX + 34, boxY + 28, 5, 16);
        g.setFont(kickerFont);
        drawShadow(g, slide.kicker(), boxX + 48, boxY + 41, slide.accent());

        // Title
        g.setFont(titleFont);
        int ty = boxY + 94;
        g.setColor(new Color(6, 7, 12, 240));
        g.drawString(slide.title(), boxX + 36, ty + 3);
        Paint oldP = g.getPaint();
        g.setPaint(new GradientPaint(0, ty - 38, Color.WHITE, 0, ty + 4, slide.accent()));
        g.drawString(slide.title(), boxX + 34, ty);
        g.setPaint(oldP);

        // Body typewriter text
        String visible = slide.body().substring(0, Math.min(slide.body().length(), (int) Math.floor(revealedChars)));
        g.setFont(bodyFont);
        List<String> lines = wrap(visible, g.getFontMetrics(), boxW - 68);
        for (int i = 0; i < lines.size() && i < 3; i++) {
            drawShadow(g, lines.get(i), boxX + 34, boxY + 132 + i * 27, new Color(236, 240, 250));
        }

        // Bottom controls
        g.setFont(hintFont);
        String prompt;
        if (page < slides.size() - 1) {
            prompt = "ENTER / SPACE: TRANG TIẾP   •   A: TRANG TRƯỚC   •   ESC: MENU CHÍNH";
        } else if (!fromFrieza) {
            prompt = "ENTER: KHIÊU CHIẾN SPECIAL CHAPTER (FRIEZA) NGAY   •   ESC: VỀ MENU CHÍNH";
        } else {
            prompt = "ENTER / ESC: VỀ MENU CHÍNH";
        }
        int pw = g.getFontMetrics().stringWidth(prompt);
        drawShadow(g, prompt, (Game.WIDTH - pw) / 2, Game.HEIGHT - 26,
                page == slides.size() - 1 ? slide.accent() : new Color(188, 196, 214));

        g.dispose();
    }

    private List<String> wrap(String text, FontMetrics fm, int maxW) {
        List<String> out = new ArrayList<>();
        if (text.isEmpty()) return out;
        StringBuilder cur = new StringBuilder();
        for (String word : text.split(" ")) {
            String cand = cur.length() == 0 ? word : cur + " " + word;
            if (fm.stringWidth(cand) > maxW && cur.length() > 0) {
                out.add(cur.toString());
                cur = new StringBuilder(word);
            } else {
                cur = new StringBuilder(cand);
            }
        }
        if (cur.length() > 0) out.add(cur.toString());
        return out;
    }

    private void drawShadow(Graphics2D g, String text, int x, int y, Color color) {
        g.setColor(new Color(6, 7, 12, 235));
        g.drawString(text, x + 1, y + 2);
        g.setColor(color);
        g.drawString(text, x, y);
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
