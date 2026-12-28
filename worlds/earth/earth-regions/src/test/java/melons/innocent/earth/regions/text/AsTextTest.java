package melons.innocent.earth.regions.text;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.regions.Cells;
import melons.innocent.earth.regions.Made;
import melons.innocent.earth.regions.OnLand;
import melons.innocent.earth.studies.Place;
import melons.innocent.earth.studies.Region;
import melons.innocent.earth.studies.Study;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Regions written as text are read back as they were, and a text that does not agree with itself is refused. */
class AsTextTest {

    private final Made made = new Made();

    /** Rows of cells from 2 degrees north and 180 east: each a region's number, a dot for the sea, or nobody's. */
    private OnLand drawn(final int regions, final String... rows) {
        final byte[] of = new byte[rows.length * rows[0].length()];
        for (int cell = 0; cell < of.length; cell++) {
            final char one = rows[cell / rows[0].length()].charAt(cell % rows[0].length());
            of[cell] = one == '.' ? Cells.SEA : one == ' ' ? 0 : (byte) (one - '0');
        }
        final List<Region> all = List.of(made.region("one", 1.9, 180.1), made.region("two", 1.9, 180.1), made.region(
                "three", 1.9, 180.1)).subList(0, regions);
        return new OnLand(new Study("small", "made up", new Spot(1.9, 180), 5, List.of(), all, List.of(), List.of()),
                new Cells(120, 10_800, rows.length, rows[0].length(), of));
    }

    private String text(final int regions, final String... rows) {
        return new AsText(drawn(regions, rows), "a mark").text();
    }

    private String wrong(final String text) {
        return assertThrows(IllegalArgumentException.class, () -> new FromText(text).told()).getMessage();
    }

    @Test
    void theWayRoundIsCutByWhatIsBeside() {
        final String text = text(2, "......", ".1122.", ".1122 ", "......");
        assertTrue(text.contains("""
                  size 4 cells, 14 km2
                  from N1:59 to N1:57, E180:01 to E180:03
                  outline from N1:57 E180:03
                    beside the sea
                      w2 n2 e2
                    beside two
                      s2
                """), text);
        assertTrue(text.contains("    beside no region\n      s1\n"), text);
    }

    /** With a hole, an island in it, pieces that touch at a corner, and one that goes to the edge of the cells. */
    @Test
    void theSameCellsComeBack() {
        final OnLand land = drawn(3, "1111111.", "1.....1.", "1.2 3.11", "1..22..1", "11.....1", ".1111111");
        final String text = new AsText(land, "a mark").text();
        final Told told = new FromText(text).told();
        final Cells cells = told.land().cells();
        for (int row = 0; row < cells.rows(); row++) {
            for (int column = 0; column < cells.columns(); column++) {
                assertEquals(Math.max(0, land.cells().whose(row, column)), Math.max(0, cells.whose(row, column)));
            }
        }
        assertEquals("a mark", told.mark());
        assertEquals(land.study(), told.land().study());
        assertEquals(text, new AsText(told.land(), "a mark").text());
    }

    /** Borders come back to a hundredth of a minute, and all else as it was; written again it is the same text. */
    @Test
    void aStudyOnTheLandComesBack() {
        final Study drawn = made.study();
        final OnLand land = new OnLand(new Study(drawn.name(), "said; of it", drawn.middle(), drawn.wide(), drawn
                .borders(), drawn.regions(), List.of(new Place("A town, small", Place.Kind.TOWN, new Spot(1.25, 9))),
                List.of("a book", "another")), made);
        final String text = new AsText(land, "m").text();
        final OnLand back = new FromText(text).told().land();
        assertEquals(text, new AsText(back, "m").text());
        assertEquals(land.study().regions(), back.study().regions());
        assertEquals(land.study().places(), back.study().places());
        assertEquals(land.study().read(), back.study().read());
        assertEquals("mountains", back.at(new Spot(1.5, 9.6)).map(Region::name).orElseThrow());
        for (int border = 0; border < drawn.borders().size(); border++) {
            final List<Spot> was = land.study().borders().get(border).line();
            final List<Spot> is = back.study().borders().get(border).line();
            assertEquals(was.size(), is.size());
            for (int spot = 0; spot < was.size(); spot++) {
                assertTrue(was.get(spot).km(is.get(spot)) < 0.02);
            }
        }
    }

    @Test
    void linesMayEndAsOnWindows() {
        final String text = text(1, "11", "1 ");
        assertEquals(text, new AsText(new FromText(text.replace("\n", "\r\n")).told().land(), "a mark").text());
    }

    @Test
    void whatDoesNotAgreeIsRefused() {
        final String text = text(2, "....", ".12.", "....");
        assertTrue(wrong(text.substring(0, text.indexOf("end of"))).contains("no \"end\""));
        assertTrue(wrong(text.replace("form 1", "form 2")).contains("another form"));
        assertTrue(wrong(text.replace("size 1 cells", "size 2 cells")).contains("shut in 1 cells"));
        assertTrue(wrong(text.replaceFirst("beside two", "beside the sea")).contains("does not say the same"));
        assertTrue(wrong(text.replace("beside two", "beside three")).contains("no region of this study"));
        assertTrue(wrong(text.replaceFirst("e1", "e2")).contains("does not end where it begins"));
        assertTrue(wrong(text.replaceFirst("e1", "x1")).contains("no way to go"));
        assertTrue(wrong(text.replace("3 down", "2000000000 down")).contains("so many cells"));
        assertTrue(wrong(text.replace("regions 2", "regions 200")).contains("200 regions are said"));
        assertTrue(wrong("").contains("earth regions"));
    }

    @Test
    void regionsThatRunTogetherAreNotWritten() {
        final Study drawn = made.study();
        final OnLand open = new OnLand(new Study("open", "", drawn.middle(), drawn.wide(), drawn.borders().subList(0,
                2), drawn.regions(), List.of(), List.of()), made);
        assertThrows(IllegalArgumentException.class, () -> new AsText(open, "").text());
    }
}
