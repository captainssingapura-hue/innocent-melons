package melons.innocent.demos.pragser;

import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Refined;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Still;
import melons.innocent.grounds.real.Gathering;
import melons.innocent.grounds.real.KeptLand;
import melons.innocent.grounds.real.LandCover;
import melons.innocent.grounds.real.Place;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.real.Sampled;
import melons.innocent.grounds.real.Surveyed;
import melons.innocent.plants.mocks.Growing;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
        Assumptions.assumeTrue(new Surveyed(place).had() && new KeptLand(place).had(),
                "its heights are not in the cache, or its leaves have not been filled");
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
        final Heights before = new Gathering(place).land(PragserWildsee.FINE).shape();
        final Heights shape = new RealLand(new Gathering(place).surveyed(PragserWildsee.FINE).leaves(),
                PragserWildsee.FINE).shape();
        Assumptions.assumeTrue(shape instanceof Refined, "the province's survey has not been fetched");
        assertEquals(0.002, walls(before), 0.002, "thirty metres apart, points know next to no wall");
        // of the survey itself, by its points 2.5 m apart, 3.1 in a hundred
        assertEquals(0.027, walls(shape), 0.006);
    }

    @Test
    void itsWallsAreDolomiteOverTheirScreeWithNeitherSnowNorWaterOnThem() {
        Assumptions.assumeTrue(land.shape().lakes().isPresent() && new LandCover().had(NORTH, EAST),
                "the maps have not been fetched");
        final Relief relief = land.relief();
        final double across = (EAST - place.east()) * place.eastward() * 100;
        final double along = (NORTH - place.north()) * place.northward() * 100;
        final Map<Ground, Integer> met = new EnumMap<>(Ground.class);
        int steep = 0;
        for (double x = across - AROUND; x <= across + AROUND; x += 3_000) {
            for (double z = along - AROUND; z <= along + AROUND; z += 3_000) {
                final double upward = relief.faces(x, z).orElseThrow().up();
                final Ground covers = relief.cover(x, z, relief.natural(x, z), upward);
                met.merge(covers, 1, Integer::sum);
                steep += covers == Ground.DOLOMITE_SCREE && upward < Math.cos(Math.toRadians(51)) ? 1 : 0;
            }
        }
        assertFalse(met.containsKey(Ground.SNOW), "no snow lasts there: " + met);
        assertFalse(met.containsKey(Ground.ROCK) || met.containsKey(Ground.SCREE), "all is of its rock: " + met);
        assertTrue(met.get(Ground.DOLOMITE) > 5_000 && met.get(Ground.DOLOMITE_SCREE) > 4_000, met.toString());
        assertEquals(0, steep, "no scree beyond where the rule, spread twelve degrees about 38, leaves any");
        assertEquals(0, heights.standing(land.shape()::high).stream().map(Still.Lying::middle).filter(water -> Math.max(
                Math.abs(water.across() - across), Math.abs(water.along() - along)) < AROUND && water.up() / 100
                        + heights.base() > 1_700).count(), "waters on its walls");
    }

    @Test
    void itsWoodsAreSpruceAndEveryFourthOrSoALarch() {
        Assumptions.assumeTrue(land.heights().woods().isPresent(), "the maps have not been fetched");
        final double across = (EAST - place.east()) * place.eastward() * 100;
        final double along = (NORTH - place.north()) * place.northward() * 100;
        final Map<Growing, Long> trees = land.heights().woods().orElseThrow().standing(across, along, AROUND,
                land.shape()::high).stream().collect(Collectors.groupingBy(Grown::sort, Collectors.counting()));
        assertEquals(Set.of(Growing.SPRUCE, Growing.LARCH), trees.keySet());
        final double larch = (double) trees.get(Growing.LARCH) / (trees.get(Growing.LARCH) + trees.get(Growing.SPRUCE));
        System.out.println("trees round the lake: " + trees + ", larch " + larch);
        assertEquals(0.25, larch, 0.08);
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
