package melons.innocent.demos.tai;

import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.leaves.Cover;
import melons.innocent.grounds.real.KeptLand;
import melons.innocent.grounds.real.LandCover;
import melons.innocent.grounds.real.Place;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.real.Sampled;
import melons.innocent.grounds.real.Surveyed;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Mount Tai's land against what is published of it. Passed over where its elevation file has not been fetched.
 */
class MountTaiTest {

    /** The summit as it is published: how high over the sea, in metres, and where, in degrees north and east. */
    private static final double SUMMIT = 1_532.7;
    private static final double NORTH = 36.25583;
    private static final double EAST = 117.10750;
    /** Which way its south side falls, across its three faults: south by a little east; and half the band looked at. */
    private static final double DOWN = Math.toRadians(160);
    private static final double BAND = 2_000;

    private final Place place = new MountTai().place();

    @BeforeEach
    void fetched() {
        Assumptions.assumeTrue(new Surveyed(place).had() && new KeptLand(place).had(),
                "its heights are not in the cache, or its leaves have not been filled");
    }

    @Test
    void itsHighestPointIsTheSummitAsItIsPublished() {
        final RealLand land = new MountTai().land();
        final Sampled heights = land.heights();
        final double[] summit = heights.summit();
        assertEquals(SUMMIT, heights.most(), 30);
        final double across = (EAST - place.east()) * place.eastward();
        final double along = (NORTH - place.north()) * place.northward();
        assertEquals(0, Math.hypot(summit[0] / 100 - across, summit[2] / 100 - along), 300);
    }

    @Test
    void itsSouthSideClimbsInSteps() {
        final double plain = level(7_500);
        final double shelf = level(2_500);
        assertTrue(plain < 200, "the plain at its foot: " + plain);
        // hardly any fall across the shelf, and a steep one both above and below it
        assertTrue(level(2_000) - level(2_750) < 60, "the shelf falls " + (level(2_000) - level(2_750)));
        assertTrue(level(500) - shelf > 300, "the step over the shelf: " + (level(500) - shelf));
        assertTrue(shelf - level(5_500) > 400, "the steps under the shelf: " + (shelf - level(5_500)));
    }

    /** How high the land is on the whole so many metres down from the summit, over a band 4 km wide. */
    private double level(final double down) {
        final var heights = new Surveyed(place).heights();
        final double across = (EAST - place.east()) * place.eastward() + Math.sin(DOWN) * down;
        final double along = (NORTH - place.north()) * place.northward() + Math.cos(DOWN) * down;
        double all = 0;
        int looked = 0;
        for (double aside = -BAND; aside <= BAND; aside += 50) {
            all += heights.applyAsDouble(across - Math.cos(DOWN) * aside, along + Math.sin(DOWN) * aside);
            looked++;
        }
        return all / looked;
    }

    @Test
    void itsGraniteShowsOnTheMountainAndNotOnThePlain() {
        Assumptions.assumeTrue(new LandCover().had(place.north(), place.east()), "the cover cache has not the file");
        final Relief land = new MountTai().land().relief();
        // no share of it is published: these are what the rule gives on the land as it is drawn, and that leaves room
        // for the four fifths that are wooded
        assertEquals(0.19, bare(land, 1_000, 2_000), 0.04);
        assertEquals(0.13, bare(land, 700, 1_000), 0.04);
        assertTrue(bare(land, 0, 200) < 0.001);
    }

    /** The share of the land between two heights, in metres, that is bare rock. */
    private double bare(final Relief land, final double from, final double to) {
        int looked = 0;
        int rock = 0;
        for (double across = -1_590_000; across < 1_600_000; across += 10_000) {
            for (double along = -1_590_000; along < 1_600_000; along += 10_000) {
                final double high = land.natural(across, along);
                if (high >= from * 100 && high < to * 100) {
                    final double east = (land.natural(across + 1_562, along) - land.natural(across - 1_562, along))
                            / 3_124;
                    final double north = (land.natural(across, along + 1_562) - land.natural(across, along - 1_562))
                            / 3_124;
                    looked++;
                    rock += land.cover(across, along, high, 1 / Math.sqrt(1 + east * east + north * north))
                            == Ground.ROCK ? 1 : 0;
                }
            }
        }
        return (double) rock / looked;
    }

    @Test
    void woodsCoverMostOfTheMountain() {
        final LandCover cover = new LandCover();
        Assumptions.assumeTrue(cover.had(place.north(), place.east()), "the cover cache has not the file");
        final var heights = new Surveyed(place).heights();
        int mountain = 0;
        int woods = 0;
        for (double across = -15_900; across < 16_000; across += 100) {
            for (double along = -15_900; along < 16_000; along += 100) {
                if (heights.applyAsDouble(across, along) > 700) {
                    mountain++;
                    woods += cover.at(place.north(along), place.east(across)) == Cover.TREES ? 1 : 0;
                }
            }
        }
        // the local chronicle has woods on 79.9 % of the mountain
        assertEquals(0.8, (double) woods / mountain, 0.1);
    }
}
