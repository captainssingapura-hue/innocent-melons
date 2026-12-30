package melons.innocent.grounds.real;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Sheets of a survey as Britain's are written, packed by LZW and tied at a corner, laid side by side. */
class SurveySheetsTest {

    private static final int POINTS = 32;
    private static final int ENTRIES = 11;
    private static final double WEST = 465_000;
    private static final double NORTH = 245_000;

    @TempDir
    private Path folder;

    /** How high it is made to be, by where it is on the grid: a plane, which is straight between any points. */
    private double high(final double east, final double north) {
        return 100 + (east - WEST) / 16 + (NORTH - north) / 8;
    }

    /** A sheet of points 2 m apart, in four tiles, so many sheets across and down from the first. */
    private SurveyFile sheet(final double across, final double down) throws IOException {
        final double west = WEST + across * POINTS * 2;
        final double north = NORTH - down * POINTS * 2;
        final int tile = POINTS / 2;
        final byte[][] tiles = new byte[4][];
        for (int which = 0; which < 4; which++) {
            final ByteBuffer heights = ByteBuffer.allocate(tile * tile * 4).order(ByteOrder.LITTLE_ENDIAN);
            for (int point = 0; point < tile * tile; point++) {
                heights.putFloat((float) high(west + 1 + 2 * (which % 2 * tile + point % tile), north - 1 - 2 * (which
                        / 2 * tile + point / tile)));
            }
            tiles[which] = new Packing().packed(heights.array());
        }
        final int after = 10 + ENTRIES * 12;
        final ByteBuffer all = ByteBuffer.allocate(after + 120 + 4 * tile * tile * 8).order(ByteOrder.LITTLE_ENDIAN);
        all.put(0, (byte) 'I').put(1, (byte) 'I').putShort(2, (short) 42).putInt(4, 8).putShort(8, (short) ENTRIES);
        final int[][] said = {{256, 4, 1, POINTS}, {257, 4, 1, POINTS}, {258, 4, 1, 32}, {259, 4, 1, 5}, {322, 4, 1,
            tile}, {323, 4, 1, tile}, {324, 4, 4, after}, {325, 4, 4, after + 16}, {33550, 12, 3, after + 32}, {33922,
                12, 6, after + 56}, {34735, 3, 8, after + 104}};
        for (int entry = 0; entry < ENTRIES; entry++) {
            all.putShort(10 + entry * 12, (short) said[entry][0]).putShort(12 + entry * 12, (short) said[entry][1])
                    .putInt(14 + entry * 12, said[entry][2]).putInt(18 + entry * 12, said[entry][3]);
        }
        all.putDouble(after + 32, 2).putDouble(after + 40, 2).putDouble(after + 80, west).putDouble(after + 88, north);
        final int[] keys = {1, 1, 0, 1, 3072, 0, 1, 27_700};
        for (int key = 0; key < keys.length; key++) {
            all.putShort(after + 104 + key * 2, (short) keys[key]);
        }
        int at = after + 120;
        for (int which = 0; which < 4; which++) {
            all.putInt(after + which * 4, at).putInt(after + 16 + which * 4, tiles[which].length);
            all.put(at, tiles[which]);
            at += tiles[which].length;
        }
        return new SurveyFile(Files.write(folder.resolve(across + "-" + down + ".tif"), all.array()));
    }

    private double metres(final SurveySheets sheets, final double east, final double north) {
        final Grid.On on = new Grid.On(east, north);
        return sheets.metres(sheets.across(on), sheets.down(on));
    }

    private double within(final SurveySheets sheets, final double east, final double north) {
        final Grid.On on = new Grid.On(east, north);
        return sheets.within(sheets.across(on), sheets.down(on));
    }

    @Test
    void aPackedSheetIsAsHighAsItWasWritten() throws IOException {
        final SurveyFile file = sheet(0, 0);
        assertEquals(new BritishGrid(), file.grid());
        assertEquals(2, file.apart());
        final SurveySheets sheets = new SurveySheets(List.of(file));
        assertEquals(high(WEST + 21.5, NORTH - 40.25), metres(sheets, WEST + 21.5, NORTH - 40.25), 1e-4);
        assertEquals(9, within(sheets, WEST + 10, NORTH - 30), 1e-9);
        assertTrue(within(sheets, WEST - 1, NORTH - 30) < 0);
    }

    @Test
    void thereIsNoBorderWhereTwoSheetsMeet() throws IOException {
        // the second named lies west of the first
        final SurveySheets sheets = new SurveySheets(List.of(sheet(1, 0), sheet(0, 0)));
        final double seam = WEST + POINTS * 2;
        for (double aside = -3; aside <= 3; aside += 0.25) {
            assertEquals(high(seam + aside, NORTH - 30), metres(sheets, seam + aside, NORTH - 30), 1e-4);
            assertEquals(29, within(sheets, seam + aside, NORTH - 30), 1e-9);
        }
    }

    @Test
    void whereASheetIsMissingIsABorder() throws IOException {
        final SurveySheets sheets = new SurveySheets(List.of(sheet(0, 0), sheet(1, 0), sheet(0, 1)));
        final double side = POINTS * 2;
        assertEquals(9, within(sheets, WEST + side - 10, NORTH - side - 30), 1e-9);
        assertEquals(Math.hypot(4, 3), within(sheets, WEST + side - 5, NORTH - side + 4), 1e-9);
        assertTrue(within(sheets, WEST + side + 10, NORTH - side - 10) < 0);
        assertTrue(within(sheets, WEST + side - 20, NORTH - side) > 0, "whole across, where the third goes on");
    }

    @Test
    void onlySheetsWhosePointsAreInLineAreOfOneSurvey() throws IOException {
        final SurveyFile first = sheet(0, 0);
        assertTrue(sheet(3, 2).besides(first));
        assertFalse(sheet(1.01, 0).besides(first));
    }
}
