package melons.innocent.demos.resort;

import melons.innocent.grounds.pictures.Open;
import melons.innocent.grounds.real.MappedPistes;
import melons.innocent.grounds.real.Surveyed;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** The resort's runs searched for from its top and its feet: passed over where the views or the data are not kept. */
class ResortSoughtTest {

    @Test
    void whatBothSearchesReachIsMostOfTheOpenGroundTheMappedRunsLieOn() throws IOException {
        final ResortOpen resort = new ResortOpen();
        final Surveyed surveyed = new Surveyed(resort.place());
        Assumptions.assumeTrue(resort.had() && surveyed.had() && new MappedPistes(resort.place()).had());
        final Open open = resort.open();
        final ResortSought sought = new ResortSought(resort, open, new Evened(surveyed.heights(), 30));
        final long began = System.currentTimeMillis();
        final List<int[]> down = sought.down();
        final List<int[]> up = sought.up();
        final int[] state = new int[open.columns() * open.rows()];
        down.forEach(wave -> {
            for (final int tile : wave) {
                state[tile] |= 1;
            }
        });
        up.forEach(wave -> {
            for (final int tile : wave) {
                state[tile] |= 2;
            }
        });
        final int[] counted = new int[4];
        for (final int one : state) {
            counted[one]++;
        }
        final double hectares = open.side() * open.side() / 10_000;
        System.out.printf("top %.0f m, foot %.0f m; down %d waves, up %d waves, in %d ms%n", sought.top(),
                sought.foot(), down.size(), up.size(), System.currentTimeMillis() - began);
        System.out.printf("down only %.1f ha, up only %.1f ha, both %.1f ha, of %.1f ha open%n", counted[1] * hectares,
                counted[2] * hectares, counted[3] * hectares, open.squareMetres() / 10_000);
        int on = 0;
        int all = 0;
        for (final MappedPistes.Mapped run : new MappedPistes(resort.place()).of(MappedPistes.Sort.RUN)) {
            for (int at = 1; at < run.points().size(); at++) {
                final double x = resort.east(run.points().get(at).east());
                final double y = resort.north(run.points().get(at).north());
                boolean near = false;
                for (int way = 0; way < 81 && !near; way++) {
                    final int column = (int) Math.floor((x - open.west()) / open.side()) + way % 9 - 4;
                    final int row = (int) Math.floor((y - open.south()) / open.side()) + way / 9 - 4;
                    near = open.tile(column, row) && state[row * open.columns() + column] == 3;
                }
                on += near ? 1 : 0;
                all++;
            }
        }
        System.out.println("mapped runs' points within 10 m of what both reach: " + on + " of " + all);
        final BufferedImage image = new BufferedImage(open.columns(), open.rows(), BufferedImage.TYPE_INT_RGB);
        final int[] colours = {0x203020, 0x3a78d8, 0xe08a2a, 0xffffff};
        for (int row = 0; row < open.rows(); row++) {
            for (int column = 0; column < open.columns(); column++) {
                final int tile = row * open.columns() + column;
                image.setRGB(column, open.rows() - 1 - row, state[tile] > 0 ? colours[state[tile]] : open.tile(column,
                        row) ? 0x6a6a6a : colours[0]);
            }
        }
        final Path to = Path.of("target", "open", "resort-sought.png");
        Files.createDirectories(to.getParent());
        ImageIO.write(image, "png", to.toFile());
        assertTrue(on > 0.75 * all, on + " of " + all);
    }
}
