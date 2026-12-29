package melons.innocent.demos.pragser;

import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Refined;
import melons.innocent.grounds.core.Still;
import melons.innocent.grounds.real.Place;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.real.Sampled;
import melons.innocent.grounds.real.Surveyed;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The lake's land against what is published of it. Passed over where its elevation file has not been fetched. */
class PragserWildseeTest {

    /** The lake as it is published: how high it lies, in metres, and where, in degrees north and east. */
    private static final double SURFACE = 1_496;
    private static final double NORTH = 46.6947;
    private static final double EAST = 12.0844;
    /** How deep it is, in metres, and how much water it holds, in cubic metres, as published. */
    private static final double DEEPEST = 36;
    private static final double VOLUME = 5.3e6;
    /** The Seekofel: how high it is as published, and where the province's survey has its top. */
    private static final double SEEKOFEL = 2_810;
    private static final double SEEKOFEL_NORTH = 46.6750;
    private static final double SEEKOFEL_EAST = 12.0725;

    /** How far round the lake its walls are looked for, in centimetres: within what the province's file has. */
    private static final double AROUND = 360_000;

    private final Place place = new PragserWildsee().place();
    private RealLand land;
    private Sampled heights;

    @BeforeEach
    void fetched() {
        Assumptions.assumeTrue(new Surveyed(place).had(), "the elevation cache has not the file");
        land = new PragserWildsee().land();
        heights = land.heights();
    }

    @Test
    void theLakeLiesAsHighAsItIsPublished() {
        assertEquals(SURFACE, high(NORTH, EAST), 10);
    }

    @Test
    void theSeekofelStandsOverItsSouthEnd() {
        double most = 0;
        for (double north = -0.002; north <= 0.002; north += 0.0001) {
            for (double east = -0.003; east <= 0.003; east += 0.0001) {
                most = Math.max(most, high(SEEKOFEL_NORTH + north, SEEKOFEL_EAST + east));
            }
        }
        assertEquals(SEEKOFEL, most, 30);
        assertTrue(SEEKOFEL_NORTH < NORTH && most - high(NORTH, EAST) > 1_250, "far over the lake, to its south");
    }

    @Test
    void theLakeIsLevelAndHoldsAboutAsMuchWaterAsIsPublished() {
        Assumptions.assumeTrue(land.shape().lakes().isPresent(), "the map of its waters has not been fetched");
        final List<Still.Lying> waters = land.shape().lakes().get().waters();
        assertEquals(1, waters.size());
        final double level = waters.getFirst().middle().up();
        assertEquals(high(NORTH, EAST), heights.base() + level / 100, 2, "where the land was measured");
        double deepest = 0;
        double volume = 0;
        for (double x = -500; x <= 500; x += 5) {
            for (double z = -800; z <= 800; z += 5) {
                final double across = (EAST - place.east()) * place.eastward() * 100 + x * 100;
                final double along = (NORTH - place.north()) * place.northward() * 100 + z * 100;
                if (land.shape().lakes().get().holds(across, along, 0)) {
                    final double deep = (level - land.shape().high(across, along)) / 100;
                    assertTrue(deep > -0.01, "no island is known of");
                    deepest = Math.max(deepest, deep);
                    volume += deep * 25;
                }
            }
        }
        assertEquals(DEEPEST, deepest, 1);
        assertEquals(VOLUME, volume, 0.15 * VOLUME, "though its bed is worked out and not measured");
    }

    @Test
    void theWallsRoundItAreAsSteepAsTheProvinceSurveyedThem() {
        final Heights before = new RealLand(place, PragserWildsee.FINE).shape();
        final Heights shape = new RealLand(place, PragserWildsee.FINE).refined().shape();
        Assumptions.assumeTrue(shape instanceof Refined, "the province's survey has not been fetched");
        assertEquals(0.002, walls(before), 0.002, "thirty metres apart, points know next to no wall");
        // of the survey itself, by its points 2.5 m apart, 3.1 in a hundred
        assertEquals(0.027, walls(shape), 0.006);
    }

    /** How much of the ground within some four kilometres of the lake is steeper than 65 degrees, of one. */
    private double walls(final Heights shape) {
        final double across = (EAST - place.east()) * place.eastward() * 100;
        final double along = (NORTH - place.north()) * place.northward() * 100;
        int walls = 0;
        int all = 0;
        for (double x = -AROUND; x <= AROUND; x += 1_500) {
            for (double z = -AROUND; z <= AROUND; z += 1_500) {
                all++;
                if (shape.faces(across + x, along + z).orElseThrow().up() < Math.cos(Math.toRadians(65))) {
                    walls++;
                }
            }
        }
        return (double) walls / all;
    }

    private double high(final double north, final double east) {
        return heights.base() + heights.high((east - place.east()) * place.eastward() * 100, (north - place.north())
                * place.northward() * 100) / 100;
    }
}
