package chronorunner.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import javax.imageio.ImageIO;

import chronorunner.core.Game;
import chronorunner.core.GameState;
import chronorunner.core.InputHandler;
import chronorunner.core.Screen;

/** Full-screen atlas. The labels and portraits are part of the supplied artwork. */
public final class StoryMapScreen extends Screen {
    private static final Path ART = Path.of("assets", "ui", "story");

    // Map markers and the embedded back label, measured in the artwork.
    private static final Rectangle BACK = area(9.4, 8.1, 11.2, 10);
    private static final Destination[] DESTINATIONS = {
        new Destination("phan_si_kien.png", area(13, 47, 11, 17)),
        new Destination("ronaldo.png", area(47.8, 60.7, 13, 16)),
        new Destination("do_mixi.png", area(71.4, 60.6, 19, 16)),
        new Destination("transfer_station.png", area(44.4, 36.1, 17.5, 17)),
        new Destination("time_rift.png", area(62.3, 26.7, 18, 13))
    };

    private record Destination(String artwork, Rectangle bounds) {
    }

    private BufferedImage map;
    private final BufferedImage[] details = new BufferedImage[DESTINATIONS.length];
    private int detailIndex;
    private int keyboardIndex;

    public StoryMapScreen(Game game) {
        super(game);
    }

    @Override
    public void onEnter() {
        detailIndex = -1;
        keyboardIndex = -1;
        if (map == null) map = load("world.png");
    }

    @Override
    public void update(double dt) {
        InputHandler input = game.getInput();
        boolean cancel = input.wasPressed(KeyEvent.VK_ESCAPE);
        if (detailIndex >= 0) {
            if (cancel || (input.wasPrimaryClicked() && BACK.contains(input.clickX(), input.clickY()))) {
                detailIndex = -1;
            }
            return;
        }
        if (cancel) {
            game.setState(GameState.MAIN_MENU);
            return;
        }

        if (input.wasPrimaryClicked()) {
            for (int i = 0; i < DESTINATIONS.length; i++) {
                if (DESTINATIONS[i].bounds().contains(input.clickX(), input.clickY())) {
                    keyboardIndex = -1;
                    openDestination(i);
                    return;
                }
            }
        }

        if (input.wasPressed(KeyEvent.VK_LEFT) || input.wasPressed(KeyEvent.VK_A)) {
            keyboardIndex = keyboardIndex < 0 ? DESTINATIONS.length - 1
                    : Math.floorMod(keyboardIndex - 1, DESTINATIONS.length);
        } else if (input.wasPressed(KeyEvent.VK_RIGHT) || input.wasPressed(KeyEvent.VK_D)) {
            keyboardIndex = (keyboardIndex + 1) % DESTINATIONS.length;
        }
        if (input.wasPressed(KeyEvent.VK_ENTER) || input.wasPressed(KeyEvent.VK_SPACE)) {
            if (keyboardIndex < 0) keyboardIndex = 0;
            openDestination(keyboardIndex);
        }
    }

    @Override
    public void render(Graphics2D target) {
        Graphics2D g = (Graphics2D) target.create();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        BufferedImage art = detailIndex < 0 ? map : details[detailIndex];
        g.drawImage(art, 0, 0, Game.WIDTH, Game.HEIGHT, null);
        if (detailIndex < 0 && keyboardIndex >= 0) {
            Rectangle bounds = DESTINATIONS[keyboardIndex].bounds();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setStroke(new BasicStroke(2));
            g.setColor(new Color(255, 226, 163));
            g.drawRoundRect(bounds.x, bounds.y, bounds.width - 1, bounds.height - 1, 8, 8);
        }
        g.dispose();
    }

    private void openDestination(int index) {
        if (details[index] == null) details[index] = load(DESTINATIONS[index].artwork());
        detailIndex = index;
    }

    private static BufferedImage load(String name) {
        Path path = ART.resolve(name);
        try {
            BufferedImage image = ImageIO.read(path.toFile());
            if (image == null) throw new IOException("Unsupported image");
            return image;
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read story artwork: " + path, e);
        }
    }

    private static Rectangle area(double centerX, double centerY, double width, double height) {
        int x = (int) Math.round((centerX - width / 2) * Game.WIDTH / 100);
        int y = (int) Math.round((centerY - height / 2) * Game.HEIGHT / 100);
        return new Rectangle(x, y, (int) Math.round(width * Game.WIDTH / 100),
                (int) Math.round(height * Game.HEIGHT / 100));
    }
}
