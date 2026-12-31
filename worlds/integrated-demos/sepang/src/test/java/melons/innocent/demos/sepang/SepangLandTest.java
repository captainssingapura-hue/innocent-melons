package melons.innocent.demos.sepang;

import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Housed;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.real.KeptLand;
import melons.innocent.grounds.real.MappedWays;
import melons.innocent.grounds.real.Place;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.real.Surveyed;
import melons.innocent.plants.mocks.Growing;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The land the circuit is to be built on against what is published of it: passed over where its files are not had. */
class SepangLandTest {

    /** How far the circuit's highest point, about its turn 11, is over its lowest, about its turn 3, as published. */
    private static final double LAP = 22;
    private static final double[] HIGHEST = {2.75675, 101.73885};
    private static final double[] LOWEST = {2.76391, 101.73412};
    /** Places along the lap, degrees north and east. */
    private static final double[][] BENDS = {HIGHEST, LOWEST, {2.7603, 101.7413}, {2.7590, 101.7338}, {2.7583,
            101.7359}, {2.7590, 101.7384}, {2.7608, 101.7429}, {2.7631, 101.7380}, {2.7651, 101.7373}, {2.7615,
                    101.7333}, {2.7603, 101.7329}};

    private final Place place = new SepangLand().place();
    private RealLand land;

    @BeforeEach
    void fetched() {
        Assumptions.assumeTrue(new Surveyed(place).had() && new KeptLand(place).had(),
                "its heights are not in the cache, or its leaves have not been filled");
        land = new SepangLand().land();
    }

    @Test
    void theCircuitRisesAsFarAsPublishedAndBetweenTheSameTurns() {
        final double lowest = high(LOWEST[0], LOWEST[1]);
        final double highest = high(HIGHEST[0], HIGHEST[1]);
        System.out.printf("the lap lies between %.1f and %.1f m%n", lowest, highest);
        assertEquals(LAP, highest - lowest, 3);
        assertTrue(Stream.of(BENDS).mapToDouble(at -> high(at[0], at[1])).allMatch(high -> high >= lowest
                && high <= highest));
    }

    @Test
    void nothingStandsWhereTheCircuitIsToBe() {
        Assumptions.assumeTrue(new MappedWays(place).had(), "the map of its ways has not been fetched");
        final List<Housed> houses = land.shape().houses(land.shape()::high);
        assertTrue(houses.size() > 500, houses.size() + " houses in the towns round it");
        for (final double[] at : BENDS) {
            assertTrue(cover(at[0], at[1]) != Ground.SCREE, at[0] + " " + at[1]);
            assertTrue(houses.stream().noneMatch(house -> Math.hypot(house.foot().across() - across(at[1]), house.foot()
                    .along() - along(at[0])) < 2_000), "a house on the lap at " + at[0] + " " + at[1]);
        }
    }

    @Test
    void itsTreesArePalmsWhereTheyArePlantedAndNowhereConifers() {
        Assumptions.assumeTrue(land.heights().woods().isPresent() && new MappedWays(place).had(),
                "the maps have not been fetched");
        final Map<Growing, Long> trees = land.heights().woods().orElseThrow().standing(0, 0, 400_000, land
                .shape()::high).stream().collect(Collectors.groupingBy(Grown::sort, Collectors.counting()));
        System.out.println("trees round the circuit: " + trees);
        final double all = trees.values().stream().mapToLong(Long::longValue).sum();
        assertEquals(java.util.Set.of(Growing.OIL_PALM, Growing.BROADLEAF, Growing.PALE_BROADLEAF), trees.keySet());
        assertEquals(0.4, trees.get(Growing.OIL_PALM) / all, 0.15);
    }

    private double high(final double north, final double east) {
        return land.heights().base() + land.shape().high(across(east), along(north)) / 100;
    }

    private double across(final double east) {
        return (east - place.east()) * place.eastward() * 100;
    }

    private double along(final double north) {
        return (north - place.north()) * place.northward() * 100;
    }

    /** What covers the land there. */
    private Ground cover(final double north, final double east) {
        final Relief relief = land.relief();
        return relief.cover(across(east), along(north), relief.high(across(east), along(north)), 1);
    }
}
