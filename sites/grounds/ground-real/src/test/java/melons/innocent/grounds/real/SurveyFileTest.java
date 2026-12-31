package melons.innocent.grounds.real;

import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Refined;
import melons.innocent.grounds.leaves.FinerHeights;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SurveyFileTest {

    private static final int POINTS = 64;
    private static final double WEST = 731_000;
    private static final double NORTH = 5_176_000;

    @TempDir
    private Path cache;

    /** A file of points 100 m apart, each as high in metres as it is far across and twice as far down. */
    private Path file(final ByteOrder order, final int packing) throws IOException {
        final Path folder = Files.createDirectories(cache.resolve("someone-dtm-100m"));
        final int entries = 10;
        final int after = 8 + 2 + entries * 12;
        final ByteBuffer all = ByteBuffer.allocate(after + 16 * 8 + 16 + POINTS * POINTS * 4).order(order);
        final byte letter = (byte) (order == ByteOrder.BIG_ENDIAN ? 'M' : 'I');
        all.put(0, letter).put(1, letter).putShort(2, (short) 42).putInt(4, 8).putShort(8, (short) entries);
        final int data = after + 16 * 8 + 16;
        final int[][] said = {{256, 3, 1, POINTS}, {257, 3, 1, POINTS}, {258, 3, 1, 32}, {259, 3, 1, packing}, {322, 3,
            1, POINTS}, {323, 3, 1, POINTS}, {324, 4, 1, data}, {325, 4, 1, POINTS * POINTS * 4}, {34264, 12, 16,
                after}, {34735, 3, 8, after + 16 * 8}};
        for (int entry = 0; entry < entries; entry++) {
            final int at = 10 + entry * 12;
            all.putShort(at, (short) said[entry][0]).putShort(at + 2, (short) said[entry][1]).putInt(at + 4,
                    said[entry][2]);
            if (said[entry][1] == 3 && said[entry][2] == 1) {
                all.putShort(at + 8, (short) said[entry][3]);
            } else {
                all.putInt(at + 8, said[entry][3]);
            }
        }
        all.putDouble(after, 100).putDouble(after + 24, WEST).putDouble(after + 40, -100).putDouble(after + 56, NORTH);
        final int[] keys = {1, 1, 0, 1, 3072, 0, 1, 25832};
        for (int key = 0; key < keys.length; key++) {
            all.putShort(after + 128 + key * 2, (short) keys[key]);
        }
        for (int point = 0; point < POINTS * POINTS; point++) {
            all.putFloat(data + point * 4, 1_500 + point % POINTS + 2 * (point / POINTS));
        }
        return Files.write(folder.resolve("some.tif"), all.array());
    }

    @Test
    void theGridOfAZoneIsMetresFromItsMiddleLine() {
        final Grid.On middle = new Utm(32).on(0, 9);
        assertEquals(500_000, middle.east(), 1e-3);
        assertEquals(0, middle.north(), 1e-3);
        // a quarter of the way round the Earth on the middle line, 10,001,965.7 m, by the map's scale
        assertEquals(0.9996 * 10_001_965.73, new Utm(32).on(89.9999999, 9).north(), 0.1);
    }

    @Test
    void itIsReadWhicheverByteIsFirst() throws IOException {
        for (final ByteOrder order : new ByteOrder[] {ByteOrder.BIG_ENDIAN, ByteOrder.LITTLE_ENDIAN}) {
            final SurveyFile file = new SurveyFile(file(order, 1));
            assertEquals(new Utm(32), file.grid());
            assertEquals(100, file.apart());
            assertEquals(1_500 + 3 + 2 * 5, file.at(3, 5), 1e-3);
            assertEquals(3, file.across(new Grid.On(WEST + 350, NORTH)), 1e-9);
            assertEquals(5, file.down(new Grid.On(WEST, NORTH - 550)), 1e-9);
        }
        final Path packed = file(ByteOrder.BIG_ENDIAN, 8);
        assertThrows(IllegalArgumentException.class, () -> new SurveyFile(packed));
    }

    @Test
    void aPlaceIsAsFineAsItsSurveyAndOneElsewhereIsAsItWas() throws IOException {
        file(ByteOrder.BIG_ENDIAN, 1);
        final FineSurveys surveys = new FineSurveys(cache);
        final Heights flat = new Flat();
        final Place there = new Place("there", 46.68, 12.05, 4_000, 4_000, new Covering(9_999, 2_400, 2_000));
        final Heights now = new Refined(flat, surveys.in(flat, there, 1_000, 500).grids().getFirst());
        final Grid.On on = new Utm(32).on(there.north(), there.east());
        final double metres = 1_500 + (on.east() - WEST) / 100 - 0.5 + 2 * ((NORTH - on.north()) / 100 - 0.5);
        assertEquals((metres - 1_000) * 100, now.high(0, 0), 5);
        final Place elsewhere = new Place("elsewhere", 30, 12.05, 4_000, 4_000, there.covering());
        assertEquals(new FinerHeights(), surveys.in(flat, elsewhere, 1_000, 500));
        assertEquals(new FinerHeights(), new FineSurveys(cache.resolve("none")).in(flat, there, 1_000, 500));
    }

    /** Level land 1,560 m over the sea, over a base of 1,000. */
    private static final class Flat implements Heights {

        @Override
        public double high(final double across, final double along) {
            return 56_000;
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.GRASS;
        }
    }
}
