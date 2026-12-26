package melons.innocent.signs.lettering;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class WritingTest {

    private final Typeface typeface = new Typeface();
    private final Writing writing = new Writing(new Glyphs(typeface));
    private final Fit box = new Fit(300, 60, true);

    @Test
    void anOHasAHoleSoItsFaceIsLessThanWhatItsOutsideRingHolds() {
        final Glyph o = new Glyphs(typeface).of('O');
        assertEquals(2, o.rings().size(), "an outside and a hole");
        final double outside = o.rings().stream().mapToDouble(Ring::area).max().orElseThrow();
        final double face = o.triangles().stream().mapToDouble(Triangle::area).sum();
        assertTrue(face < 0.8 * outside, face + " of " + outside);
        assertTrue(o.rings().stream().anyMatch(ring -> ring.area() < 0), "the hole goes round the other way");
    }

    @Test
    void theTrianglesOfEveryLetterCoverExactlyWhatItsOutlineHolds() {
        final String text = typeface.draws("蜜树冰城") ? "Kotti Coffee 7-Twelve &@ 蜜树冰城霸王茶记" : "Kotti Coffee 7-Twelve &@";
        for (final Letter letter : writing.written(text, box)) {
            assertEquals(letter.outlined(), letter.area(), 1e-6 * Math.max(1, letter.outlined()),
                    "the face of " + Character.toString(letter.code()));
            assertTrue(letter.area() > 0);
        }
    }

    @Test
    void nothingWrittenLiesOutsideTheBoxItWasFittedToEvenWhenItIsSqueezed() {
        for (final String text : List.of("Lucky Deer coffee", "BASE CAMP EQUIPMENT AND MORE BESIDES", "DK", "M")) {
            for (final Fit fit : List.of(box, new Fit(120, 40, false), new Fit(40, 40, true))) {
                for (final Letter letter : writing.written(text, fit)) {
                    final double[] reach = letter.reach();
                    assertTrue(reach[0] >= -fit.wide() / 2 - 1e-6 && reach[2] <= fit.wide() / 2 + 1e-6, text);
                    assertTrue(reach[1] >= -fit.high() / 2 - 1e-6 && reach[3] <= fit.high() / 2 + 1e-6, text);
                }
            }
        }
    }

    @Test
    void aLineIsAsHighAsItsBoxAndALongOneIsSqueezedAcrossToItsWidth() {
        final List<Letter> line = writing.written("BASE CAMP EQUIPMENT AND MORE BESIDES", box);
        final double left = line.stream().mapToDouble(one -> one.reach()[0]).min().orElseThrow();
        final double right = line.stream().mapToDouble(one -> one.reach()[2]).max().orElseThrow();
        final double low = line.stream().mapToDouble(one -> one.reach()[1]).min().orElseThrow();
        final double high = line.stream().mapToDouble(one -> one.reach()[3]).max().orElseThrow();
        assertEquals(300, right - left, 1e-6);
        assertEquals(60, high - low, 1e-6);
    }

    @Test
    void mixedCaseIsDrawnOtherwiseThanCapitals() {
        final Glyphs glyphs = new Glyphs(typeface);
        assertNotEquals(glyphs.of('a').rings(), glyphs.of('A').rings());
        final double small = glyphs.of('o').rings().stream().mapToDouble(Ring::area).max().orElseThrow();
        final double large = glyphs.of('O').rings().stream().mapToDouble(Ring::area).max().orElseThrow();
        assertTrue(small < 0.8 * large, "a small o is smaller than a capital");
    }

    @Test
    void theChineseOneIsOneBar() {
        assumeTrue(typeface.draws("一"), "no font installed here draws Chinese");
        final Glyph one = new Glyphs(typeface).of('一');
        assertEquals(1, one.rings().size());
        final Ring bar = one.rings().getFirst();
        final double wide = bar.points().stream().mapToDouble(Flat::x).max().orElseThrow()
                - bar.points().stream().mapToDouble(Flat::x).min().orElseThrow();
        final double high = bar.points().stream().mapToDouble(Flat::y).max().orElseThrow()
                - bar.points().stream().mapToDouble(Flat::y).min().orElseThrow();
        assertTrue(wide > 4 * high, "a bar lying across: " + wide + " by " + high);
        assertTrue(bar.area() > 0.8 * wide * high, "nearly an oblong");
    }

    @Test
    void aChineseLineOfFourCharactersIsFourGroupsApart() {
        assumeTrue(typeface.draws("沪上姑妈"), "no font installed here draws Chinese");
        final List<Letter> line = writing.written("沪上姑妈", box);
        assertEquals(4, line.size());
        for (int at = 0; at + 1 < line.size(); at++) {
            assertTrue(line.get(at).reach()[2] < line.get(at + 1).reach()[0], "apart: " + at);
        }
        assertTrue(new Glyphs(typeface).of('沪').family().matches("(?i).*(yahei|simhei|noto).*"),
                "drawn in a Chinese face");
    }

    @Test
    void anEmojiOfTwoCodeUnitsIsOneGlyphAndOneLetter() {
        final Typeface emoji = new Typeface(List.of("Segoe UI Emoji", "Segoe UI Symbol"));
        assumeTrue(emoji.draws("\uD83E\uDD8C"), "no emoji font installed here");
        final List<Letter> line = new Writing(new Glyphs(emoji)).written("\uD83E\uDD8C", box);
        assertEquals(1, line.size());
        assertEquals(0x1F98C, line.getFirst().code());
        assertEquals(line.getFirst().outlined(), line.getFirst().area(), 1e-6 * line.getFirst().outlined());
    }

    @Test
    void latinIsTakenFromALatinFaceWhereOneIsInstalled() {
        assumeTrue(typeface.installed().contains("Arial"), "Arial is not installed here");
        assertEquals("Arial", new Glyphs(typeface).of('K').family());
    }
}
