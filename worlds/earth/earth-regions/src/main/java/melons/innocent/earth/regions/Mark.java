package melons.innocent.earth.regions;

import melons.innocent.earth.globe.Hollows;
import melons.innocent.earth.globe.Relief;
import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;

/**
 * What a study's regions are found from, in a few letters: another mark is another outcome, and the same mark the same
 * one on every computer. It is made of where the study's borders and seeds are, of how high the land round them is,
 * looked at here and there, and of the rules they are found by. What is only told of a region is not in it.
 *
 * @param study  the study as it is drawn
 * @param relief how high the Earth is
 */
public record Mark(Study study, Relief relief) {

    /** The rules a border is brought to the land and a region is filled by: one more whenever they find another. */
    static final int RULES = 1;

    private static final int EVERY = 10;
    private static final int LETTERS = 32;

    /** It, in letters and digits. */
    public String said() {
        final ByteArrayOutputStream all = new ByteArrayOutputStream();
        try (DataOutputStream out = new DataOutputStream(all)) {
            out.writeInt(RULES);
            out.writeInt(study.borders().size());
            for (final var border : study.borders()) {
                out.writeUTF(border.follows().name());
                spots(border.line(), out);
            }
            out.writeInt(study.regions().size());
            for (final var region : study.regions()) {
                spots(region.seeds(), out);
            }
            land(out);
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(all.toByteArray())).substring(0,
                    LETTERS);
        } catch (final IOException failed) {
            throw new UncheckedIOException("memory could not be written to", failed);
        } catch (final NoSuchAlgorithmException missing) {
            throw new IllegalStateException("every Java has SHA-256", missing);
        }
    }

    private void spots(final List<Spot> spots, final DataOutputStream out) throws IOException {
        out.writeInt(spots.size());
        for (final Spot spot : spots) {
            out.writeDouble(spot.north());
            out.writeDouble(spot.east());
        }
    }

    /** Some of the cells the regions are found on, as high as they are taken for there. */
    private void land(final DataOutputStream out) throws IOException {
        final Extent extent = new Extent(study);
        final double top = extent.north();
        final double left = extent.west();
        final int rows = extent.down() * Cells.TO_A_DEGREE;
        final int columns = extent.across() * Cells.TO_A_DEGREE;
        final Hollows hollows = new Hollows();
        final double cell = 1.0 / Cells.TO_A_DEGREE;
        for (int row = 0; row < rows; row += EVERY) {
            for (int column = 0; column < columns; column += EVERY) {
                final double north = top - (row + 0.5) * cell;
                final double east = left + (column + 0.5) * cell;
                final float metres = (float) relief.metres(north, east, cell);
                out.writeFloat(metres);
                out.writeFloat((float) hollows.over(north, east, metres));
                out.writeBoolean(hollows.water(north, east, metres));
            }
        }
    }
}
