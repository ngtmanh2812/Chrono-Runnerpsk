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
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import chronorunner.core.Game;
import chronorunner.core.InputHandler;
import chronorunner.gfx.Art;
import chronorunner.gfx.PixelSprite;

/**
 * Pixel-art fighting-game cutscene dialogue box with character/boss portrait
 * and typewriter text progression rendered directly over the arena.
 */
public final class DialogueOverlay {

    private static final double CHARS_PER_SECOND = 48.0;

    private final List<DialogueScripts.Line> lines;
    private final Runnable onFinish;
    private final Font nameFont;
    private final Font textFont;
    private final Font hintFont;

    private int index;
    private double revealedChars;
    private double blinkTime;
    private boolean finished;

    public DialogueOverlay(List<DialogueScripts.Line> lines, Runnable onFinish) {
        this.lines = lines == null ? List.of() : List.copyOf(lines);
        this.onFinish = onFinish;
        this.finished = this.lines.isEmpty();

        Font titleBase = loadFont("assets/fonts/combat_title.ttf", Font.SANS_SERIF, Font.BOLD);
        Font boldBase = loadFont("assets/fonts/combat_bold.ttf", Font.SANS_SERIF, Font.BOLD);
        Font uiBase = loadFont("assets/fonts/combat_ui.ttf", Font.SANS_SERIF, Font.PLAIN);

        nameFont = titleBase.deriveFont(Font.BOLD, 16f);
        textFont = uiBase.deriveFont(Font.PLAIN, 18.5f);
        hintFont = boldBase.deriveFont(Font.BOLD, 12f);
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
        return new Font(fallbackFamily, fallbackStyle, 16);
    }

    public boolean isActive() {
        return !finished;
    }

    public void update(double dt, InputHandler in) {
        if (finished) return;
        blinkTime += dt;

        DialogueScripts.Line current = lines.get(index);
        int totalChars = current.text().length();
        if (revealedChars < totalChars) {
            revealedChars = Math.min(totalChars, revealedChars + CHARS_PER_SECOND * dt);
        }

        if (in.wasPressed(KeyEvent.VK_TAB) || in.wasPressed(KeyEvent.VK_ESCAPE)) {
            complete();
            return;
        }

        boolean advance = in.wasPressed(KeyEvent.VK_ENTER)
                || in.wasPressed(KeyEvent.VK_SPACE)
                || in.wasPressed(KeyEvent.VK_J)
                || in.wasPressed(KeyEvent.VK_F)
                || in.wasPrimaryClicked();
        if (!advance) return;

        if (revealedChars < totalChars - 0.5) {
            revealedChars = totalChars;
        } else {
            index++;
            revealedChars = 0;
            if (index >= lines.size()) {
                complete();
            }
        }
    }

    private void complete() {
        finished = true;
        if (onFinish != null) onFinish.run();
    }

    public void render(Graphics2D target) {
        if (finished || index >= lines.size()) return;

        DialogueScripts.Line line = lines.get(index);
        Color accent = line.accent();

        Graphics2D g = (Graphics2D) target.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Subtle cinematic letterbox bars top & bottom
        g.setColor(new Color(6, 8, 14, 155));
        g.fillRect(0, 0, Game.WIDTH, 42);
        g.setPaint(new GradientPaint(0, Game.HEIGHT - 250, new Color(6, 8, 14, 0),
                0, Game.HEIGHT, new Color(6, 8, 14, 210)));
        g.fillRect(0, Game.HEIGHT - 250, Game.WIDTH, 250);

        int boxW = 980;
        int boxH = 156;
        int boxX = (Game.WIDTH - boxW) / 2;
        int boxY = Game.HEIGHT - boxH - 26;

        // Chamfered dark armor dialogue panel
        Path2D panel = chamferRect(boxX, boxY, boxW, boxH, 16);
        g.setColor(new Color(12, 14, 22, 238));
        g.fill(panel);
        g.setColor(accent);
        g.setStroke(new BasicStroke(2.2f));
        g.draw(panel);
        g.setStroke(new BasicStroke(1f));

        // Inner pixel-art corner accents
        g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 80));
        g.draw(chamferRect(boxX + 5, boxY + 5, boxW - 10, boxH - 10, 12));

        // Portrait frame on left (heroes) or right (boss / P2)
        int pSize = 118;
        int pX = line.rightSide() ? (boxX + boxW - pSize - 22) : (boxX + 22);
        int pY = boxY + (boxH - pSize) / 2;

        Path2D pFrame = chamferRect(pX, pY, pSize, pSize, 10);
        Paint oldP = g.getPaint();
        g.setPaint(new GradientPaint(pX, pY, new Color(accent.getRed() / 4, accent.getGreen() / 4, accent.getBlue() / 4, 235),
                pX, pY + pSize, new Color(10, 12, 18, 245)));
        g.fill(pFrame);
        g.setPaint(oldP);
        g.setColor(accent);
        g.setStroke(new BasicStroke(1.8f));
        g.draw(pFrame);
        g.setStroke(new BasicStroke(1f));

        PixelSprite portrait = resolvePortrait(line);
        if (portrait != null) {
            portrait.drawPreview(g, pX + pSize / 2, pY + pSize - 10, pSize - 16, pSize - 16);
        }

        // Speaker name ribbon sitting on top edge of dialogue box
        g.setFont(nameFont);
        FontMetrics nfm = g.getFontMetrics();
        int nw = nfm.stringWidth(line.speaker()) + 34;
        int nh = 28;
        int nx = line.rightSide() ? (pX - nw - 16) : (pX + pSize + 18);
        int ny = boxY - 14;
        Path2D nameTag = skewRect(nx, ny, nw, nh, 8);
        g.setColor(new Color(14, 16, 26, 245));
        g.fill(nameTag);
        g.setColor(accent);
        g.setStroke(new BasicStroke(1.8f));
        g.draw(nameTag);
        g.setStroke(new BasicStroke(1f));
        drawShadow(g, line.speaker(), nx + 17, ny + 19, accent);

        // Line progress counter (e.g. 2 / 4)
        g.setFont(hintFont);
        String counter = (index + 1) + " / " + lines.size();
        int cw = g.getFontMetrics().stringWidth(counter);
        int cx = line.rightSide() ? (boxX + 28) : (boxX + boxW - cw - 28);
        drawShadow(g, counter, cx, boxY + 26, new Color(156, 166, 184));

        // Typewriter dialogue body text
        int textX = line.rightSide() ? (boxX + 32) : (pX + pSize + 24);
        int textMaxW = boxW - pSize - 76;
        String visible = line.text().substring(0, Math.min(line.text().length(), (int) Math.floor(revealedChars)));
        g.setFont(textFont);
        List<String> wrapped = wrap(visible, g.getFontMetrics(), textMaxW);
        for (int i = 0; i < wrapped.size() && i < 3; i++) {
            drawShadow(g, wrapped.get(i), textX, boxY + 58 + i * 28, new Color(244, 247, 255));
        }

        // Bottom prompt (blinking Next indicator + Skip)
        g.setFont(hintFont);
        boolean doneTyping = revealedChars >= line.text().length() - 0.5;
        String nextHint = doneTyping ? "ENTER / SPACE: TIẾP TỤC  ▼" : "ENTER: HIỆN NHANH";
        int hintY = boxY + boxH - 14;
        int hintRight = line.rightSide() ? (pX - 18) : (boxX + boxW - 24);
        int nwHint = g.getFontMetrics().stringWidth(nextHint);
        Color nextCol = doneTyping && ((int) (blinkTime * 3.5) % 2 == 0) ? accent : new Color(214, 222, 236);
        drawShadow(g, nextHint, hintRight - nwHint, hintY, nextCol);
        drawShadow(g, "TAB: BỎ QUA", textX, hintY, new Color(138, 148, 166));

        g.dispose();
    }

    private PixelSprite resolvePortrait(DialogueScripts.Line line) {
        if (line.kind() == DialogueScripts.PortraitKind.PLAYER) {
            return Art.playerPortrait(line.portraitKey());
        }
        return Art.bossAnimation(line.portraitKey(), "idle").frame(0);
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

    private Path2D skewRect(int x, int y, int w, int h, int skew) {
        Path2D p = new Path2D.Double();
        p.moveTo(x + skew, y);
        p.lineTo(x + w, y);
        p.lineTo(x + w - skew, y + h);
        p.lineTo(x, y + h);
        p.closePath();
        return p;
    }
}
