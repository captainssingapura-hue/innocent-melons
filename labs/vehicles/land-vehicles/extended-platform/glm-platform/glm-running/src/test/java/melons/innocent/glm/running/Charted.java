package melons.innocent.glm.running;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.Locale;
import javax.imageio.ImageIO;
import melons.innocent.sound.core.Spectrum;

/**
 * A spectrum drawn as a picture, to be judged by eye: its strength in decibels from nothing up to so many hertz, a
 * faint mark at every so many hertz (an engine's cycle rate, say) and a stronger one at every other.
 *
 * @param spectrum what is drawn
 * @param top      the highest frequency drawn
 * @param marked   the frequency marked at each multiple
 */
record Charted(Spectrum spectrum, double top, double marked) {

    private static final int WIDE = 1600;
    private static final int HIGH = 700;
    private static final double FLOOR = -100;

    void written(final Path path, final String title) {
        final BufferedImage picture = new BufferedImage(WIDE, HIGH, BufferedImage.TYPE_INT_RGB);
        final Graphics2D g = picture.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, WIDE, HIGH);
        for (int m = 1; m * marked <= top; m++) {
            g.setColor(m % 2 == 0 ? new Color(70, 70, 130) : new Color(45, 45, 60));
            final int x = (int) (m * marked / top * WIDE);
            g.drawLine(x, 30, x, HIGH);
        }
        g.setColor(new Color(60, 60, 60));
        for (int db = 0; db >= FLOOR; db -= 20) {
            final int y = y(db);
            g.drawLine(0, y, WIDE, y);
            g.drawString(db + " dB", 4, y - 2);
        }
        g.setColor(new Color(255, 200, 60));
        int lastX = 0;
        int lastY = HIGH;
        for (int k = 0; k <= spectrum.bin(top); k++) {
            final int x = (int) (spectrum.hertz(k) / top * WIDE);
            final int y = y(spectrum.decibels(k));
            g.drawLine(lastX, lastY, x, y);
            lastX = x;
            lastY = y;
        }
        g.setColor(Color.WHITE);
        g.drawString(title + String.format(Locale.ROOT, "   (0 to %.0f Hz; lines every %.2f Hz, brighter every other)",
                top, marked), 10, 20);
        g.dispose();
        try {
            ImageIO.write(picture, "png", path.toFile());
        } catch (final IOException failed) {
            throw new UncheckedIOException(failed);
        }
    }

    private int y(final double db) {
        return 30 + (int) ((Math.max(FLOOR, db) / FLOOR) * (HIGH - 40));
    }
}
