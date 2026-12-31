package melons.innocent.grounds.real;

import melons.innocent.grounds.leaves.Cover;
import melons.innocent.grounds.leaves.CoverGrid;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The land-cover map with its edges made to wander, against the map as it is, in the valley north of the Ao-Tai ridge.
 * Passed over where the map's file has not been fetched.
 */
class EdgedTest {

    private static final double SQUARE = 1.0 / 12_000;

    private final Place place = new Valley().place();
    private final CoverGrid seen = new LandCover().over(place);
    private final Edged edged = new Edged(place, seen);

    @BeforeEach
    void fetched() {
        Assumptions.assumeTrue(seen.known(), "the cover cache has not the file");
    }

    private Cover asMapped(final double across, final double along) {
        return seen.at(place.north(along / 100), place.east(across / 100));
    }

    /** Whether the map has one kind all over the square a spot is in and those within two of it. */
    private boolean amid(final double across, final double along) {
        final Cover here = asMapped(across, along);
        for (int at = 0; at < 25; at++) {
            if (seen.at(place.north(along / 100) + (at / 5 - 2) * SQUARE, place.east(across / 100) + (at % 5 - 2)
                    * SQUARE) != here) {
                return false;
            }
        }
        return true;
    }

    @Test
    void inTheMidstOfAWoodOrAMeadowItIsAsTheMapHasIt() {
        int looked = 0;
        for (double across = -390_000; across < 390_000; across += 3_700) {
            for (double along = -190_000; along < 190_000; along += 3_700) {
                if (amid(across, along)) {
                    assertEquals(asMapped(across, along), edged.at(across, along));
                    looked++;
                }
            }
        }
        assertTrue(looked > 1_000, "looked at " + looked);
    }

    @Test
    void eachKindKeepsItsShareThoughItsEdgesHaveMoved() {
        final Map<Cover, Integer> more = new EnumMap<>(Cover.class);
        int looked = 0;
        int moved = 0;
        for (double across = -390_000; across < 390_000; across += 900) {
            for (double along = -190_000; along < 190_000; along += 900) {
                final Cover was = asMapped(across, along);
                final Cover now = edged.at(across, along);
                more.merge(now, 1, Integer::sum);
                more.merge(was, -1, Integer::sum);
                moved += was == now ? 0 : 1;
                looked++;
            }
        }
        final int all = looked;
        more.forEach((kind, by) -> assertEquals(0, (double) by / all, 0.005, "the share of " + kind));
        assertTrue(moved > 0.01 * all, "moved: " + moved + " of " + all);
    }
}
