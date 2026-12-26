package melons.innocent.tenancies.core;

import melons.innocent.signs.lettering.Letter;
import melons.innocent.signs.lettering.Typeface;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** A brand's emblem, an emoji taken from a font installed on the machine, drawn as its lettering is. */
class EmblemsTest {

    private final Typeface emoji = new Typeface(List.of("Segoe UI Emoji", "Segoe UI Symbol"));
    private final Colour blue = new Colour(0.1, 0.3, 0.7);
    private final Colour white = new Colour(1, 1, 1);

    @Test
    void anEmojiOfTwoCodeUnitsIsOneGlyphWhoseTrianglesCoverItsOutlineWithinTheRoomGiven() {
        assumeTrue(emoji.draws("🦌"), "no emoji font installed here");
        final List<Letter> deer = new Emblems(new Emblem("🦌", white)).written(50);
        assertEquals(1, deer.size(), "one glyph");
        final Letter one = deer.getFirst();
        assertEquals(one.outlined(), one.area(), 1e-6 * one.outlined());
        final double[] reach = one.reach();
        assertTrue(reach[0] >= -25 - 1e-6 && reach[2] <= 25 + 1e-6 && reach[1] >= -25 - 1e-6
                && reach[3] <= 25 + 1e-6, "within the room given");
        assertTrue(one.edges().size() > 20, "a silhouette, not a box");
    }

    @Test
    void aSignWhoseEmblemNoFontHasIsStillMadeWithoutIt() {
        final Sign lit = new Sign.LitBox(new Wording("Nameless"), blue, white, white, white);
        final Restaurant none = new Restaurant(new Tenancy(), new FastFood(new Signage(lit)));
        final Restaurant unknown = new Restaurant(new Tenancy(), new FastFood(new Signage(lit,
                new Projecting.Disc("N", blue, white), new Emblem(new String(Character.toChars(0x10FFFD)), white))));
        assertEquals(List.of(), unknown.renovation(unknown.stair()).problems());
        assertEquals(none.renovation(none.stair()).faces().sheets().size() + 5, unknown.renovation(unknown.stair())
                .faces().sheets().size(), "the disc's letter on each face, their walls, and its round; no emblem");
    }

    @Test
    void anEmblemStandsLeftOfTheMainLineOnALitBoxAndOnBothFacesOfADisc() {
        assumeTrue(emoji.draws("🍔"), "no emoji font installed here");
        final Sign lit = new Sign.LitBox(new Wording("McDaniels", "麦当乐"), blue, white, white, white);
        final Restaurant with = new Restaurant(new Tenancy(), new FastFood(new Signage(lit,
                new Projecting.Disc("M", blue, white), new Emblem("🍔", white))));
        final Restaurant without = new Restaurant(new Tenancy(), new FastFood(new Signage(lit,
                new Projecting.Disc("M", blue, white))));
        final Renovation renovation = with.renovation(with.stair());
        assertEquals(List.of(), renovation.problems());
        final int more = renovation.faces().sheets().size() - without.renovation(without.stair()).faces().sheets()
                .size();
        assertEquals(2, more, "the emblem's face and walls on the box; on the disc in place of the letter");
        final double name = renovation.faces().sheets().getFirst().patches().stream().flatMap(patch -> patch
                .corners().stream()).mapToDouble(corner -> corner.across()).min().orElseThrow();
        final double emblem = renovation.faces().sheets().get(2).patches().stream().flatMap(patch -> patch
                .corners().stream()).mapToDouble(corner -> corner.across()).max().orElseThrow();
        assertTrue(emblem < name, "left of the name: " + emblem + " and " + name);
    }
}
