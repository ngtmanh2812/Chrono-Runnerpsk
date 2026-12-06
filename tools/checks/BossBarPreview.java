import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import chronorunner.core.Game;

public class BossBarPreview {
    static BufferedImage capture(int chapter, double hp) throws Exception {
        var fixture = new IdentitySkillsCheck.Fixture(chapter, 0, 1);
        var boss = fixture.level.boss();
        IdentitySkillsCheck.field(boss, "health").setInt(boss, (int)(boss.getMaxHealth() * hp));
        var image = new BufferedImage(Game.WIDTH, Game.HEIGHT, BufferedImage.TYPE_INT_RGB);
        var g = image.createGraphics();
        fixture.game.render(g);
        g.dispose();
        return image;
    }

    public static void main(String[] args) throws Exception {
        var full = capture(1, 1);
        var half = capture(1, .54);
        var empty = capture(1, 0);
        var future = capture(2, .2);
        int y = 75;
        if (full.getRGB(800, y) == half.getRGB(800, y)
                || full.getRGB(436, y) != half.getRGB(436, y)
                || half.getRGB(800, y) != empty.getRGB(800, y)
                || half.getRGB(436, y) == empty.getRGB(436, y)
                || full.getRGB(375, y) != empty.getRGB(375, y)) {
            throw new AssertionError("Health fill or frame did not match");
        }
        var sheet = new BufferedImage(700, 4 * 145, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = sheet.createGraphics();
        int i = 0;
        for (var image : new BufferedImage[]{full, half, empty, future}) {
            g.drawImage(image.getSubimage(290, 0, 700, 145), 0, i++ * 145, null);
        }
        g.dispose();
        ImageIO.write(sheet, "png", new File("out/boss-health-bar-preview.png"));
        System.out.println("PASS: both chapters render, bar changes with HP, hourglass remains fixed");
    }
}

