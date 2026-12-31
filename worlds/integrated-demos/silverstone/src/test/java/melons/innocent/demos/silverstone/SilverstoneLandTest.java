package melons.innocent.demos.silverstone;

import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Housed;
import melons.innocent.grounds.core.Refined;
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
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The land the circuit is to be built on against what is published of it: passed over where its files are not had. */
class SilverstoneLandTest {

    /** What one lap of the circuit goes up and down from its lowest to its highest, as published, in metres. */
    private static final double LAP = 11.2;
    /** Places along the lap, degrees north and east: the bends by name, and its lowest and highest points. */
    private static final double[][] BENDS = {{52.0710, -1.0201}, {52.0712, -1.0170}, {52.0725, -1.0137}, {52.0722,
            -1.0130}, {52.0732, -1.0117}, {52.0770, -1.0185}, {52.0762, -1.0201}, {52.0777, -1.0207}, {52.0789,
            -1.0127}, {52.0752, -1.0103}, {52.0747, -1.0102}, {52.0727, -1.0099}, {52.0714, -1.0095}, {52.0696,
            -1.0114}, {52.0639, -1.0166}, {52.0663, -1.0228}, {52.0678, -1.0240}};

    private final Place place = new SilverstoneLand().place();
    private RealLand land;

    @BeforeEach
    void fetched() {
        Assumptions.assumeTrue(new Surveyed(place).had() && new KeptLand(place).had(),
                "its heights are not in the cache, or its leaves have not been filled");
        land = new SilverstoneLand().land();
    }

    @Test
    void theCircuitLiesOnAPlateauAsHighAndAsLevelAsPublished() {
        final double[] lap = Stream.of(BENDS).mapToDouble(at -> high(at[0], at[1])).sorted().toArray();
        final double lowest = lap[0];
        final double highest = lap[lap.length - 1];
        System.out.printf("the lap lies between %.1f and %.1f m%n", lowest, highest);
        // these are not quite the lowest and highest spots of the survey's lap, which goes up and down by 11.3 m
        assertEquals(LAP, highest - lowest, surveyed() ? 0.5 : 2);
        // the weather station there is at 158 m, other heights given for it are 155 and 144
        assertEquals(151, (lowest + highest) / 2, 7);
    }

    /** Whether the country's own survey of it is had, which is fetched by hand. */
    private boolean surveyed() {
        return land.shape() instanceof Refined;
    }

    @Test
    void theBankBesideTheTrackIsAsSteepAsItWasSurveyed() {
        Assumptions.assumeTrue(surveyed(), "the Environment Agency's survey has not been fetched");
        double steepest = 0;
        int steep = 0;
        for (double x = -100_000; x <= 100_000; x += 500) {
            for (double z = -200_000; z <= 0; z += 500) {
                final double slope = Math.hypot(land.shape().high(x + 200, z) - land.shape().high(x - 200, z), land
                        .shape().high(x, z + 200) - land.shape().high(x, z - 200)) / 400;
                steepest = Math.max(steepest, slope);
                steep += slope > 0.3 ? 1 : 0;
            }
        }
        System.out.printf("steepest %.2f, steeper than 0.3 at %d of 160,801%n", steepest, steep);
        // by points 30 m apart it is nowhere steeper than 0.62, and steeper than 0.3 at 374, where trees and stands are
        assertTrue(steepest > 1, "a bank as steep as " + steepest);
        assertTrue(steep > 1_000, steep + " spots of banks and mounds");
    }

    @Test
    void nothingStandsWhereTheCircuitIsToBe() {
        Assumptions.assumeTrue(new MappedWays(place).had(), "the map of its ways has not been fetched");
        final List<Housed> houses = land.shape().houses(land.shape()::high);
        assertTrue(houses.size() > 500, houses.size() + " houses in the villages round it");
        for (final double[] at : BENDS) {
            assertEquals(Ground.GRASS, cover(at[0], at[1]), at[0] + " " + at[1]);
            assertTrue(houses.stream().noneMatch(house -> Math.hypot(house.foot().across() - across(at[1]), house.foot()
                    .along() - along(at[0])) < 2_000), "a house on the lap at " + at[0] + " " + at[1]);
        }
    }

    @Test
    void itsFieldsGrowWhatTheMidlandsDo() {
        Assumptions.assumeTrue(land.heights().woods().isPresent(), "the maps have not been fetched");
        final List<Growing> crops = land.heights().woods().orElseThrow().low(300_000, 300_000, 150_000, land
                .shape()::high).stream().map(Grown::sort).filter(Growing::crop).toList();
        final double wheat = (double) crops.stream().filter(crop -> crop == Growing.WHEAT).count() / crops.size();
        System.out.println(crops.size() + " patches of crops, of wheat " + wheat);
        assertTrue(crops.stream().allMatch(crop -> crop == Growing.WHEAT || crop == Growing.BARLEY
                || crop == Growing.OILSEED_RAPE));
        assertEquals(0.58, wheat, 0.12);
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
