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
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import javax.imageio.ImageIO;

import chronorunner.core.Game;
import chronorunner.entity.Player;
import chronorunner.entity.boss.Boss;
import chronorunner.gfx.Art;
import chronorunner.world.Level;
import chronorunner.world.TileType;

/** In-game combat HUD with Boss/PvP header, Combo Counter, Perfect Parry Slow-Mo bar and dynamic keys. */
public class Hud {

    private static final int BOSS_ART_X = 80, BOSS_ART_Y = 158;
    private static final int BOSS_TRACK_LEFT = 395 - BOSS_ART_X, BOSS_TRACK_RIGHT = 2005 - BOSS_ART_X;
    private static final int BOSS_TRACK_TOP = 301 - BOSS_ART_Y, BOSS_TRACK_BOTTOM = 431 - BOSS_ART_Y;
    private static final BufferedImage BOSS_BAR = loadBossBar();
    private static final BufferedImage BOSS_BAR_EMPTY = emptyBossBar();

    private static final Color P1_ACCENT = new Color(255, 184, 54);
    private static final Color P2_ACCENT = new Color(56, 226, 255);
    private static final Color PANEL_BG = new Color(12, 14, 22, 224);
    private static final Color TEXT_WHITE = new Color(248, 250, 255);
    private static final Color TEXT_DIM = new Color(164, 174, 192);
    private static final Color TEXT_SHADOW = new Color(6, 7, 12, 235);

    private final Font chapterFont;
    private final Font phaseFont;
    private final Font nameFont;
    private final Font statFont;
    private final Font tinyBoldFont;
    private final Font tinyFont;
    private final Font downFont;
    private final Font comboNumFont;
    private final Font comboLabelFont;
    private final Font pvpBannerFont;

    public Hud() {
        Font displayBase = loadFont("assets/fonts/combat_display.ttf", Font.SANS_SERIF, Font.BOLD | Font.ITALIC);
        Font titleBase = loadFont("assets/fonts/combat_title.ttf", Font.SANS_SERIF, Font.BOLD);
        Font boldBase = loadFont("assets/fonts/combat_bold.ttf", Font.SANS_SERIF, Font.BOLD);
        Font uiBase = loadFont("assets/fonts/combat_ui.ttf", Font.SANS_SERIF, Font.PLAIN);

        chapterFont = titleBase.deriveFont(Font.BOLD, 14f);
        phaseFont = titleBase.deriveFont(Font.BOLD, 12.5f);
        nameFont = titleBase.deriveFont(Font.BOLD, 16f);
        statFont = boldBase.deriveFont(Font.BOLD, 11.5f);
        tinyBoldFont = boldBase.deriveFont(Font.BOLD, 10.5f);
        tinyFont = uiBase.deriveFont(Font.PLAIN, 10.5f);
        downFont = titleBase.deriveFont(Font.BOLD, 14f);
        comboNumFont = displayBase.deriveFont(Font.BOLD | Font.ITALIC, 40f);
        comboLabelFont = titleBase.deriveFont(Font.BOLD, 13f);
        pvpBannerFont = displayBase.deriveFont(Font.BOLD | Font.ITALIC, 22f);
    }

    private static Font loadFont(String path, String fallbackFamily, int fallbackStyle) {
        File file = new File(path);
        if (file.isFile()) {
            try {
                return Font.createFont(Font.TRUETYPE_FONT, file);
            } catch (FontFormatException | IOException ignored) {
                // Fall back below
            }
        }
        return new Font(fallbackFamily, fallbackStyle, 12);
    }

    private static BufferedImage loadBossBar() {
        File file = new File("assets/ui/boss_health_bar.png");
        try {
            BufferedImage image = ImageIO.read(file);
            if (image == null || image.getWidth() != 2172 || image.getHeight() != 724) {
                throw new IOException("Expected a 2172 x 724 boss health bar");
            }
            return image.getSubimage(BOSS_ART_X, BOSS_ART_Y, 2028, 377);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load " + file, e);
        }
    }

    private static BufferedImage emptyBossBar() {
        BufferedImage empty = new BufferedImage(BOSS_BAR.getWidth(), BOSS_BAR.getHeight(), BufferedImage.TYPE_INT_ARGB);
        empty.setData(BOSS_BAR.getRaster());
        for (int y = BOSS_TRACK_TOP; y < BOSS_TRACK_BOTTOM; y++) {
            for (int x = BOSS_TRACK_LEFT; x < BOSS_TRACK_RIGHT; x++) {
                int argb = BOSS_BAR.getRGB(x, y);
                int brightness = Math.max((argb >>> 16) & 255, Math.max((argb >>> 8) & 255, argb & 255));
                if (brightness <= 70) continue;
                int shade = brightness / 12;
                empty.setRGB(x, y, (argb & 0xff000000) | ((17 + shade) << 16) | ((12 + shade) << 8) | (22 + shade));
            }
        }
        return empty;
    }

    private void drawBossBar(Graphics2D g, Boss boss) {
        int width = 640;
        double scale = width / (double) BOSS_BAR.getWidth();
        int height = (int) Math.round(BOSS_BAR.getHeight() * scale);
        int x = (Game.WIDTH - width) / 2, y = 10;
        double ratio = Math.max(0, Math.min(1, boss.healthRatio()));
        int split = x + (int) Math.round((BOSS_TRACK_LEFT + ratio * (BOSS_TRACK_RIGHT - BOSS_TRACK_LEFT)) * scale);

        Graphics2D bar = (Graphics2D) g.create();
        bar.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        if (ratio < 1) {
            bar.clipRect(split, y, x + width - split, height);
            bar.drawImage(BOSS_BAR_EMPTY, x, y, width, height, null);
            bar.dispose();
            bar = (Graphics2D) g.create();
            bar.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            bar.clipRect(x, y, split - x, height);
        }
        bar.drawImage(BOSS_BAR, x, y, width, height, null);
        bar.dispose();

        g.setFont(phaseFont);
        String phase = boss.getName().toUpperCase(Locale.ROOT) + "  •  PHASE " + boss.getPhase();
        int pw = g.getFontMetrics().stringWidth(phase);
        drawShadow(g, phase, (Game.WIDTH - pw) / 2 + 24, y + height + 13, TEXT_DIM);
    }

    private void drawPvpBanner(Graphics2D g, List<Player> players) {
        int bw = 380;
        int bh = 42;
        int bx = (Game.WIDTH - bw) / 2;
        int by = 14;
        Path2D box = skewRect(bx, by, bw, bh, 12);
        g.setColor(new Color(14, 16, 26, 225));
        g.fill(box);
        g.setColor(new Color(255, 86, 102));
        g.setStroke(new BasicStroke(1.8f));
        g.draw(box);
        g.setStroke(new BasicStroke(1f));

        String title = "1v1  ĐỐI KHÁNG";
        if (players.size() >= 2) {
            title = "P1  " + players.get(0).getName().toUpperCase(Locale.ROOT)
                    + "   VS   "
                    + players.get(1).getName().toUpperCase(Locale.ROOT) + "  P2";
        }
        g.setFont(pvpBannerFont);
        FontMetrics fm = g.getFontMetrics();
        if (fm.stringWidth(title) > bw - 28) {
            g.setFont(phaseFont.deriveFont(Font.BOLD, 14f));
            fm = g.getFontMetrics();
        }
        int tx = bx + (bw - fm.stringWidth(title)) / 2;
        int ty = by + (bh - fm.getHeight()) / 2 + fm.getAscent();
        drawShadow(g, title, tx, ty, TEXT_WHITE);
    }

    /** Legacy entrypoint kept for existing checks. */
    public void render(Graphics2D g, Level level, List<Player> players) {
        render(g, level, players, false, null, null, null, 0);
    }

    public void render(Graphics2D target, Level level, List<Player> players, boolean pvpMode,
                       int[] comboCount, int[] comboDamage, double[] comboPulse, double slowMoRatio) {
        Graphics2D g = (Graphics2D) target.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g.setFont(chapterFont);
        String chapterLabel = pvpMode
                ? "1v1 PvP"
                : (level.tile() == TileType.SPECIAL ? "SPECIAL CHAPTER" : "CHƯƠNG " + level.chapter());
        drawShadow(g, chapterLabel + "  //  " + level.tile().placeName.toUpperCase(Locale.ROOT), 22, 28, TEXT_DIM);
        if (Player.isGodModeEnabled() && !pvpMode) {
            drawShadow(g, "TEST: GOD MODE", Game.WIDTH - 156, 28, P2_ACCENT);
        }

        if (pvpMode) {
            drawPvpBanner(g, players);
        } else {
            Boss boss = level.boss();
            if (boss != null) {
                drawBossBar(g, boss);
            }
        }

        // Chrono Slow-Motion banner when Perfect Parry is active
        if (slowMoRatio > 0.01) {
            drawChronoSlowBar(g, slowMoRatio);
        }

        for (int i = 0; i < players.size(); i++) {
            drawPlayerPanel(g, players.get(i), i);
            if (comboCount != null && i < comboCount.length && comboCount[i] >= 2) {
                int dmg = comboDamage != null && i < comboDamage.length ? comboDamage[i] : 0;
                double pulse = comboPulse != null && i < comboPulse.length ? comboPulse[i] : 0;
                drawComboCounter(g, i, comboCount[i], dmg, pulse);
            }
        }

        drawControlStrip(g, players);
        g.dispose();
    }

    private void drawChronoSlowBar(Graphics2D g, double ratio) {
        int bw = 270;
        int bh = 22;
        int bx = (Game.WIDTH - bw) / 2;
        int by = 148;
        Path2D box = skewRect(bx, by, bw, bh, 7);
        g.setColor(new Color(10, 22, 34, 215));
        g.fill(box);
        g.setColor(P2_ACCENT);
        g.setStroke(new BasicStroke(1.5f));
        g.draw(box);
        g.setStroke(new BasicStroke(1f));

        int fillW = (int) Math.round((bw - 12) * Math.max(0, Math.min(1, ratio)));
        g.setColor(new Color(62, 224, 255, 90));
        g.fillRect(bx + 6, by + 3, fillW, bh - 6);

        g.setFont(tinyBoldFont);
        String txt = "CHRONO SLOW  •  PERFECT PARRY!";
        int tw = g.getFontMetrics().stringWidth(txt);
        drawShadow(g, txt, bx + (bw - tw) / 2, by + 15, new Color(224, 252, 255));
    }

    private void drawComboCounter(Graphics2D g, int playerIdx, int hits, int totalDmg, double pulse) {
        Color tierCol = hits >= 8 ? new Color(255, 76, 98)
                : hits >= 5 ? new Color(255, 206, 68)
                : hits >= 3 ? P2_ACCENT
                : TEXT_WHITE;

        float scaleBoost = (float) (1.0 + Math.max(0, pulse) * 0.28);
        Font fNum = comboNumFont.deriveFont(40f * scaleBoost);

        int baseX = playerIdx == 0 ? 34 : (Game.WIDTH - 190);
        int baseY = 472;

        g.setFont(fNum);
        String numStr = hits + " HITS!";
        g.setColor(TEXT_SHADOW);
        g.drawString(numStr, baseX + 3, baseY + 3);
        Paint oldP = g.getPaint();
        g.setPaint(new GradientPaint(0, baseY - 36, Color.WHITE, 0, baseY + 4, tierCol));
        g.drawString(numStr, baseX, baseY);
        g.setPaint(oldP);

        g.setFont(comboLabelFont);
        String sub = "P" + (playerIdx + 1) + " COMBO  •  " + totalDmg + " DMG";
        drawShadow(g, sub, baseX + 2, baseY + 20, tierCol);
    }

    private void drawPlayerPanel(Graphics2D g, Player p, int i) {
        Color accent = i == 0 ? P1_ACCENT : P2_ACCENT;
        int pw = 312;
        int ph = 134;
        int px = i == 0 ? 18 : Game.WIDTH - pw - 18;
        int py = Game.HEIGHT - 166;

        // Guard / Parry bar right underneath main panel
        int guardY = py + ph + 4;
        drawPanel(g, px, guardY, pw, 22, PANEL_BG, new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 110));
        Color guardColor = p.isDead() ? TEXT_DIM
                : p.isPerfectParryFlashVisible() ? new Color(255, 232, 98)
                : p.isBlocking() ? Color.WHITE : accent;
        g.setFont(tinyBoldFont);
        drawShadow(g, "ĐỠ / PARRY [" + p.getBlockKeyLabel() + "]", px + 10, guardY + 15, guardColor);
        String guardStatus = p.isDead() ? "—"
                : p.isPerfectParryFlashVisible() ? "PARRY!"
                : p.isBlocking() ? "ĐANG ĐỠ"
                : p.getBlockCooldownRemaining() > 0
                ? String.format(Locale.ROOT, "%.1fs", p.getBlockCooldownRemaining()) : "SẴN SÀNG";
        drawShadow(g, guardStatus, px + 136, guardY + 15, guardColor);
        UiKit.bar(g, px + 216, guardY + 7, 84, 8, p.isDead() ? 0 : p.getBlockCooldownRatio(),
                guardColor, new Color(6, 8, 14, 185));

        Color border = p.isDead() ? new Color(235, 62, 78, 195)
                : new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 180);
        drawPanel(g, px, py, pw, ph, PANEL_BG, border);

        Art.playerPortrait(p.characterId()).drawPreview(g, px + 24, py + 34, 36, 40);

        g.setFont(nameFont);
        drawShadow(g, "P" + (i + 1), px + 44, py + 24, accent);
        drawShadow(g, p.getName().toUpperCase(Locale.ROOT), px + 72, py + 24, TEXT_WHITE);

        if (p.isDead()) {
            g.setFont(downFont);
            String downTxt = "K.O.";
            int dw = g.getFontMetrics().stringWidth(downTxt);
            drawShadow(g, downTxt, px + pw - dw - 12, py + 24, new Color(255, 86, 102));
        }

        Color hpColor = p.healthRatio() > 0.5 ? new Color(76, 224, 134)
                : p.healthRatio() > 0.25 ? new Color(248, 196, 68)
                : new Color(242, 68, 84);
        UiKit.bar(g, px + 12, py + 34, 212, 15, p.healthRatio(), hpColor, new Color(6, 8, 14, 185));
        g.setFont(statFont);
        drawShadow(g, p.getHealth() + "/" + p.getMaxHealth(), px + 232, py + 46, TEXT_WHITE);

        Color energyColor = p.isCharging() ? new Color(210, 250, 255) : accent;
        g.setFont(tinyBoldFont);
        drawShadow(g, "NĂNG LƯỢNG " + (int) p.getEnergy() + "/100   [" + p.getChargeKeyLabel() + "] GIỮ NẠP",
                px + 12, py + 64, energyColor);
        UiKit.bar(g, px + 12, py + 70, pw - 24, 7, p.getEnergyRatio(), energyColor, new Color(6, 8, 14, 185));

        int slotW = 92;
        for (int slot = 0; slot < 3; slot++) {
            int sx = px + 12 + slot * (slotW + 6);
            int sy = py + 84;
            boolean ready = p.getSkillCooldownRemaining(slot) <= 0
                    && p.getEnergy() >= p.getSkillCost(slot) && !p.isDead();
            boolean isUlt = slot == 2;
            Color slotAccent = ready ? (isUlt ? new Color(255, 206, 78) : accent) : TEXT_DIM;
            Color slotFill = ready
                    ? new Color(slotAccent.getRed() / 6, slotAccent.getGreen() / 6, slotAccent.getBlue() / 6, 230)
                    : new Color(8, 10, 16, 215);
            drawPanel(g, sx, sy, slotW, 42, slotFill,
                    new Color(slotAccent.getRed(), slotAccent.getGreen(), slotAccent.getBlue(), ready ? 220 : 80));

            String costOrCd = p.getSkillCooldownRemaining(slot) > 0
                    ? String.format(Locale.ROOT, "%.1fs", p.getSkillCooldownRemaining(slot))
                    : p.getSkillCost(slot) + " EN";
            g.setFont(tinyBoldFont);
            drawShadow(g, "[" + p.getSkillKeyLabel(slot) + "] " + costOrCd, sx + 6, sy + 14, slotAccent);

            String name = p.getSkillName(slot);
            g.setFont(tinyFont);
            FontMetrics nfm = g.getFontMetrics();
            while (name.length() > 4 && nfm.stringWidth(name) > slotW - 10) {
                name = name.substring(0, name.length() - 2) + ".";
            }
            drawShadow(g, name, sx + 6, sy + 29, ready ? TEXT_WHITE : TEXT_DIM);
            UiKit.bar(g, sx + 6, sy + 35, slotW - 12, 3, p.getSkillCooldownRatio(slot),
                    slotAccent, new Color(6, 8, 14, 185));
        }
    }

    private void drawControlStrip(Graphics2D g, List<Player> players) {
        if (players.isEmpty()) return;
        g.setFont(tinyFont);
        if (players.size() == 1) {
            Player p1 = players.get(0);
            String line = "P1:  " + p1.getMoveKeyLabel() + " chạy • " + p1.getJumpKeyLabel() + " nhảy • "
                    + p1.getAttackKeyLabel() + " combo • " + p1.getDashKeyLabel() + " dash • "
                    + p1.getBlockKeyLabel() + " đỡ/parry (0.15s) • " + p1.getChargeKeyLabel() + " nạp";
            drawCenteredStrip(g, line, Game.HEIGHT - 16, TEXT_DIM);
        } else {
            Player p1 = players.get(0);
            Player p2 = players.get(1);
            String l1 = "P1: " + p1.getMoveKeyLabel() + " • " + p1.getJumpKeyLabel() + " nhảy • "
                    + p1.getAttackKeyLabel() + " đánh • " + p1.getDashKeyLabel() + " dash • "
                    + p1.getBlockKeyLabel() + " parry • " + p1.getSkillKeyLabel(0) + "/" + p1.getSkillKeyLabel(1) + "/" + p1.getSkillKeyLabel(2);
            String l2 = "P2: " + p2.getMoveKeyLabel() + " • " + p2.getJumpKeyLabel() + " nhảy • "
                    + p2.getAttackKeyLabel() + " đánh • " + p2.getDashKeyLabel() + " dash • "
                    + p2.getBlockKeyLabel() + " parry • " + p2.getSkillKeyLabel(0) + "/" + p2.getSkillKeyLabel(1) + "/" + p2.getSkillKeyLabel(2);
            drawCenteredStrip(g, l1, Game.HEIGHT - 30, new Color(255, 214, 126, 220));
            drawCenteredStrip(g, l2, Game.HEIGHT - 13, new Color(144, 236, 255, 220));
        }
    }

    private void drawCenteredStrip(Graphics2D g, String text, int y, Color color) {
        int tw = g.getFontMetrics().stringWidth(text);
        int x = (Game.WIDTH - tw) / 2;
        g.setColor(new Color(8, 10, 16, 175));
        g.fillRoundRect(x - 10, y - 12, tw + 20, 16, 6, 6);
        drawShadow(g, text, x, y, color);
    }

    private void drawPanel(Graphics2D g, int x, int y, int w, int h, Color fill, Color border) {
        Path2D p = new Path2D.Double();
        int c = 6;
        p.moveTo(x + c, y);
        p.lineTo(x + w - c, y);
        p.lineTo(x + w, y + c);
        p.lineTo(x + w, y + h - c);
        p.lineTo(x + w - c, y + h);
        p.lineTo(x + c, y + h);
        p.lineTo(x, y + h - c);
        p.lineTo(x, y + c);
        p.closePath();
        g.setColor(fill);
        g.fill(p);
        g.setColor(border);
        g.setStroke(new BasicStroke(1.3f));
        g.draw(p);
        g.setStroke(new BasicStroke(1f));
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

    private void drawShadow(Graphics2D g, String text, int x, int y, Color color) {
        g.setColor(TEXT_SHADOW);
        g.drawString(text, x + 1, y + 1);
        g.setColor(color);
        g.drawString(text, x, y);
    }
}
