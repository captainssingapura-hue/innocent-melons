package melons.innocent.grounds.real;

import com.example.fxsuite.vulkan.worked.Picture;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/**
 * Two pictures of one view, a wood baked and the same wood every tree of it: how far apart they are where they differ
 * from the sky, at a pixel and evened over eight pixels each way, and how much brighter the baked is.
 */
record Beside(Picture baked, Picture real, int sky) {

    private static final int BLOCK = 8;

    /** How far apart. */
    record Apart(int looked, int most, double mean, double evened, double brighter, double bright) {

        String said() {
            return String.format(Locale.ROOT, "%d pixels, %d of 255 apart at the most, %.1f on the mean, %.1f evened"
                    + " over 8 by 8; the trees %.1f bright and the bake %+.1f (%+.0f%%)", looked, most, mean, evened,
                    bright, brighter, 100 * brighter / bright);
        }
    }

    Apart apart() {
        final double[] all = new double[6];
        for (int down = 0; down + BLOCK <= real.height(); down += BLOCK) {
            for (int across = 0; across + BLOCK <= real.width(); across += BLOCK) {
                block(all, across, down);
            }
        }
        return new Apart((int) all[0], (int) all[1], all[2] / all[0], all[3] / all[0], all[4] / all[0], all[5]
                / all[0]);
    }

    /** How much of the picture the two are not the same in, and how far apart and how much brighter they are there. */
    String changed() {
        long many = 0;
        double apart = 0;
        double brighter = 0;
        double bright = 0;
        for (int y = 0; y < real.height(); y++) {
            for (int x = 0; x < real.width(); x++) {
                if (baked.at(x, y) != real.at(x, y)) {
                    int most = 0;
                    for (int part = 0; part < 3; part++) {
                        most = Math.max(most, Math.abs(baked.part(x, y, part) - real.part(x, y, part)));
                        brighter += (baked.part(x, y, part) - real.part(x, y, part)) / 3.0;
                        bright += real.part(x, y, part) / 3.0;
                    }
                    many++;
                    apart += most;
                }
            }
        }
        final double each = Math.max(1, many);
        return String.format(Locale.ROOT, "%.1f%% of the picture, where the two are %.1f of 255 apart on the mean and"
                + " the sheets %+.1f brighter than the trees' %.1f", 100.0 * many / real.width() / real.height(), apart
                        / each, brighter / each, bright / each);
    }

    private boolean open(final Picture of, final int x, final int y) {
        return (of.at(x, y) & 0xffffff) == (sky & 0xffffff);
    }

    private void block(final double[] all, final int across, final int down) {
        final double[] less = new double[3];
        for (int y = down; y < down + BLOCK; y++) {
            for (int x = across; x < across + BLOCK; x++) {
                if (open(baked, x, y) && open(real, x, y)) {
                    continue;
                }
                int most = 0;
                for (int part = 0; part < 3; part++) {
                    final int apart = baked.part(x, y, part) - real.part(x, y, part);
                    less[part] += apart;
                    most = Math.max(most, Math.abs(apart));
                    all[4] += apart / 3.0;
                    all[5] += real.part(x, y, part) / 3.0;
                }
                all[0]++;
                all[1] = Math.max(all[1], most);
                all[2] += most;
            }
        }
        all[3] += Math.max(Math.abs(less[0]), Math.max(Math.abs(less[1]), Math.abs(less[2])));
    }

    /** The two one over the other, the real above, written as {@code name}. */
    void kept(final String name) throws IOException {
        final BufferedImage both = new BufferedImage(real.width(), 2 * real.height() + 6, BufferedImage.TYPE_INT_RGB);
        final Graphics2D pen = both.createGraphics();
        pen.drawImage(real.image(), 0, 0, null);
        pen.drawImage(baked.image(), 0, real.height() + 6, null);
        pen.dispose();
        Files.createDirectories(Path.of("target", "card"));
        ImageIO.write(both, "png", Path.of("target", "card", name + ".png").toFile());
    }
}
