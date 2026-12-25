package melons.innocent.demos.resort;

import melons.innocent.grounds.pictures.Centred;
import melons.innocent.grounds.pictures.Open;
import melons.innocent.grounds.pictures.Strip;
import melons.innocent.grounds.real.MappedPistes;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** The resort's known runs put in the middle of the open ground found for them: passed over without the views. */
class ResortCentredTest {

    @Test
    void mostOfEveryKnownRunHasOpenGroundFoundForIt() throws IOException {
        final ResortOpen resort = new ResortOpen();
        final MappedPistes mapped = new MappedPistes(resort.place());
        Assumptions.assumeTrue(resort.had() && mapped.had());
        final Open open = resort.open();
        final StringBuilder said = new StringBuilder();
        double least = 1;
        for (final MappedPistes.Mapped run : mapped.of(MappedPistes.Sort.RUN)) {
            final double[] east = run.points().stream().mapToDouble(at -> resort.east(at.east())).toArray();
            final double[] north = run.points().stream().mapToDouble(at -> resort.north(at.north())).toArray();
            final Strip strip = new Strip(new Centred(open).of(east, north));
            double moved = 0;
            for (final Centred.Across one : strip.along()) {
                double nearest = Double.MAX_VALUE;
                for (int at = 0; at < east.length; at++) {
                    nearest = Math.min(nearest, Math.hypot(east[at] - one.east(), north[at] - one.north()));
                }
                moved = Math.max(moved, one.wide() > 0 ? nearest : 0);
            }
            said.append(String.format("%-12s found %3.0f%%  usually %3.0f m wide, narrowest %3.0f m, opens out %3.0f%%"
                    + "%n", run.name(), 100 * strip.found(), strip.typical(), strip.narrowest(), 100 * strip.open()));
            least = Math.min(least, strip.found());
        }
        Files.createDirectories(Path.of("target", "open"));
        Files.writeString(Path.of("target", "open", "resort-centred.txt"), said, StandardCharsets.UTF_8);
        assertTrue(least > 0.5, "the least found of any run: " + least);
    }
}
