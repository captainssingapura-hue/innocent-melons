package melons.innocent.demos.roads.ride;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;
import javax.imageio.ImageIO;
import melons.innocent.sound.core.Fourier;
import melons.innocent.sound.core.Spectrum;

/**
 * A run of sound drawn as a spectrogram, to be judged by eye: time across, a column every twentieth of a second; the
 * frequency up, from 30 Hz to 12 kHz by its logarithm, each octave marked; the strength in colour, from black at 100
 * dB under full scale through blue, red and yellow to white at full scale. Under it, what the drivetrain said at each
 * step: its revs in white, from nothing to 7,000, its boost in cyan, from nothing to all, and its gear where it
 * changed.
 *
 * @param samples what is drawn, 48,000 a second
 * @param revs    the engine's revs at each step of 1/120 s
 * @param boost   its boost at each step
 * @param gears   its gear at each step, as its dashboard shows it
 */
record Spectrogram(double[] samples, double[] revs, double[] boost, String[] gears) {

    private static final int RATE = 48_000;
    private static final int STEP = 400;
    private static final int HOP = 960;
    private static final int SIZE = 4_096;
    private static final double LOW = 30;
    private static final double HIGH = 12_000;
    private static final int HIGH_PX = 480;
    private static final int STRIP = 110;
    private static final int TOP = 26;
    private static final double FLOOR = -100;
    private static final double MOST_REVS = 7_000;

    void written(final Path path, final String title) {
        final int columns = samples.length / HOP;
        final BufferedImage picture = new BufferedImage(columns + 60, TOP + HIGH_PX + STRIP,
                BufferedImage.TYPE_INT_RGB);
        final Graphics2D g = picture.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        final Fourier fourier = new Fourier(SIZE);
        for (int c = 0; c < columns; c++) {
            final int end = Math.min(samples.length, c * HOP + SIZE / 2);
            final Spectrum s = fourier.spectrum(Arrays.copyOfRange(samples, Math.max(0, end - SIZE), end), RATE);
            for (int y = 0; y < HIGH_PX; y++) {
                final double hertz = LOW * Math.pow(HIGH / LOW, 1 - (y + 0.5) / HIGH_PX);
                picture.setRGB(60 + c, TOP + y, shade(s.decibels(s.bin(hertz))).getRGB());
            }
        }
        g.setColor(Color.WHITE);
        for (double hertz = 62.5; hertz <= HIGH; hertz *= 2) {
            final int y = TOP + (int) ((1 - Math.log(hertz / LOW) / Math.log(HIGH / LOW)) * HIGH_PX);
            g.drawLine(54, y, 59, y);
            g.drawString(hertz >= 1_000 ? String.format(Locale.ROOT, "%.0fk", hertz / 1_000)
                    : String.format(Locale.ROOT, "%.0f", hertz), 4, y + 4);
        }
        strip(g, columns);
        g.setColor(Color.WHITE);
        g.drawString(title, 6, 17);
        g.dispose();
        try {
            ImageIO.write(picture, "png", path.toFile());
        } catch (final IOException failed) {
            throw new UncheckedIOException(failed);
        }
    }

    /** The drivetrain's revs, boost and gear under the picture, and a mark each second. */
    private void strip(final Graphics2D g, final int columns) {
        final int base = TOP + HIGH_PX + STRIP - 6;
        final int tall = STRIP - 22;
        g.setColor(new Color(20, 20, 20));
        g.fillRect(60, TOP + HIGH_PX, columns, STRIP);
        String last = "";
        for (int c = 1; c < columns; c++) {
            final int s = Math.min(revs.length - 1, c * HOP / STEP);
            final int was = Math.min(revs.length - 1, (c - 1) * HOP / STEP);
            g.setColor(Color.WHITE);
            g.drawLine(59 + c, base - (int) (revs[was] / MOST_REVS * tall), 60 + c,
                    base - (int) (revs[s] / MOST_REVS * tall));
            g.setColor(Color.CYAN);
            g.drawLine(59 + c, base - (int) (boost[was] * tall), 60 + c, base - (int) (boost[s] * tall));
            if (!gears[s].equals(last)) {
                g.setColor(Color.ORANGE);
                g.drawString(gears[s], 60 + c, TOP + HIGH_PX + 13);
                last = gears[s];
            }
            if (c * HOP % RATE == 0) {
                g.setColor(Color.GRAY);
                g.drawLine(60 + c, base, 60 + c, base + 5);
            }
        }
        g.setColor(Color.LIGHT_GRAY);
        g.drawString("rpm", 6, base - tall + 10);
        g.setColor(Color.CYAN);
        g.drawString("boost", 6, base - tall + 24);
    }

    /** The colour of {@code db}: black, blue, red, yellow, white. */
    private Color shade(final double db) {
        final double x = Math.clamp((db - FLOOR) / -FLOOR, 0, 1);
        final double r = Math.clamp(3 * x - 1, 0, 1);
        final double gr = Math.clamp(3 * x - 2, 0, 1);
        final double b = x < 1.0 / 3 ? 3 * x : Math.clamp(2 - 3 * x, 0, 1) + Math.clamp(3 * x - 2.5, 0, 1) * 2;
        return new Color((float) r, (float) gr, (float) Math.clamp(b, 0, 1));
    }
}
