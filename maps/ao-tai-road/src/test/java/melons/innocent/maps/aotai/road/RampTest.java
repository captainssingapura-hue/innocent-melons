package melons.innocent.maps.aotai.road;

import melons.innocent.maps.aotai.AoTai;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.MapChecks;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.Road;
import melons.innocent.road.sections.RoadMap;
import melons.innocent.road.sections.Way;
import melons.innocent.road.sections.making.Trace;
import melons.innocent.road.spec.Pose;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Spiral ramps, and both carriageways wound round each: those the road had, before it wound up and down the mountain's
 * side instead.
 */
@Tag("slow")
class RampTest {

    private static final Owned.Owner ROAD = new Owned.Owner.OfRoad(RidgeRoads.NAME);
    private final List<Ramp> ramps = List.of(new Ramp(-3_483.5, -3_297.3, 120, 3_350, 3_230, 7, 67, Optional.empty()),
            new Ramp(3_302.3, -4_697.8, 127, 3_086, 3_284, 12, 63.8, Optional.empty()),
            new Ramp(10_308.3, -5_656.3, 95, 3_251, 3_333, 5, 60, 76),
            new Ramp(13_498.5, -4_086.2, 90, 3_263, 3_378, 7, 63.8, Optional.empty()),
            new Ramp(16_978.1, -3_042.3, 48, 3_525, 3_624, 6, 63.8, Optional.empty()));

    @Test
    void itComesOutAlongTheLineItWentInBy() {
        ramps.forEach(this::comesOut);
    }

    /** The carriageways that go round it, or the one road for both, which is told as the eastbound is. */
    private List<Boolean> ways(final Ramp ramp) {
        return ramp.together() ? List.of(false) : List.of(false, true);
    }

    @Test
    void whereBothCarriagewaysGoRoundAsOneTheyComeToItSideBySideInOnePlane() {
        final RidgeStandard standard = new RidgeStandard();
        final List<Ramp> together = ramps.stream().filter(Ramp::together).toList();
        assertEquals(4, together.size(), "all but the third");
        for (final Ramp ramp : together) {
            final Trace round = ramp.wound("both", false);
            final End out = round.cut(List.of(), ROAD).out();
            assertEquals(1_440, standard.bothWays().width(), 1e-9);
            assertEquals(standard.bothWays(), round.from().lanes());
            lies(round.from(), ramp.westward(false), ramp.westward(true));
            lies(out, ramp.eastward(false), ramp.eastward(true));
            assertEquals(ramp.slope(false), -ramp.slope(true));
            assertThrows(IllegalArgumentException.class, () -> ramp.wound("the westbound alone", true));
        }
    }

    /** That the eastbound is at one edge of the road for both, and the westbound at the other; and all in a plane. */
    private void lies(final End whole, final End east, final End west) {
        final double wide = new RidgeStandard().lanes().width();
        final double apart = new RidgeStandard().apart();
        assertEquals(new RidgeStandard().bothWays().width(), 2 * wide + apart, 1e-9);
        same(whole.across(wide + apart), east.across(0));
        same(whole.across(2 * wide + apart), east.across(wide));
        same(whole.across(0), west.across(wide));
        same(whole.across(wide), west.across(0));
        assertEquals(0, Math.abs(Math.IEEEremainder(east.at().heading() - west.at().heading(), 360)) - 180, 1e-9);
    }

    private void same(final Pose one, final Pose other) {
        assertEquals(one.x(), other.x(), 0.05);
        assertEquals(one.z(), other.z(), 0.05);
        assertEquals(one.up(), other.up(), 0.05);
    }

    private void comesOut(final Ramp ramp) {
        for (final boolean westbound : ways(ramp)) {
            final Trace round = ramp.wound("round", westbound);
            final End out = round.cut(List.of(), ROAD).out();
            // the one road for both begins at the westbound's edge, where that comes to it going the other way
            final End asked = ramp.together() ? ramp.eastward(true).reversed() : westbound ? ramp.westward(true) : ramp
                    .eastward(false);
            assertEquals(asked.at().x(), out.at().x(), 0.01);
            assertEquals(asked.at().z(), out.at().z(), 0.01);
            assertEquals(asked.at().up(), out.at().up(), 0.01);
            assertEquals(0, Math.IEEEremainder(asked.at().heading() - out.at().heading(), 360), 1e-6);
            assertEquals(asked.fall(), out.fall());
            // straight on from where it went in: the way there is the way it heads
            final Pose in = round.from().at();
            assertEquals(0, Math.IEEEremainder(Math.toDegrees(Math.atan2(out.at().x() - in.x(), out.at().z() - in.z()))
                    - in.heading(), 360), 1e-6);
        }
    }

    @Test
    void thereIsRoomForALorryUnderEveryTurnAndCrossing() {
        for (final Ramp ramp : ramps) {
            final List<Owned> near = ways(ramp).stream().map(way -> new Owned(ramp.wound(way ? "Westbound"
                    : "Eastbound", way).whole(), ROAD)).toList();
            final MapWorks works = new MapWorks(new RoadMap(List.of(new Road(RidgeRoads.NAME, RidgeRoad.WINDING)), List
                    .of(), near));
            double least = Double.POSITIVE_INFINITY;
            int over = 0;
            for (final Owned one : near) {
                for (final Pose at : one.section().works().path(new Way(Way.MAIN, 1, Way.MAIN, 1), 500)) {
                    final List<Double> heights = works.levels(at.x(), at.z());
                    for (int k = 1; k < heights.size(); k++) {
                        final double room = heights.get(k) - heights.get(k - 1);
                        // where one piece goes on from another both are there, at one height
                        if (room > 1) {
                            least = Math.min(least, room);
                            over++;
                        }
                    }
                }
            }
            assertTrue(over > 1_000, "" + over);
            assertTrue(least > 900, "only " + least / 100 + " m at " + ramp);
        }
    }

    @Test
    void aRampLiesAcrossTheCrestWithEitherWayOnItsOwnSide() {
        for (final Ramp ramp : ramps) {
            final double way = Math.toRadians(ramp.way());
            for (final boolean westbound : new boolean[] {false, true}) {
                for (final End end : List.of(ramp.westward(westbound), ramp.eastward(westbound))) {
                    final double right = (end.at().x() / 100 - ramp.x()) * Math.cos(way) - (end.at().z() / 100 - ramp
                            .z()) * Math.sin(way);
                    assertTrue(westbound && !ramp.together() ? right < -60 : right > 50, "" + right);
                }
            }
        }
    }

    @Test
    void oneWoundTooCloseIsFound() {
        // so many turns for as much height that there are six metres from each to the next
        ramps.forEach(ramp -> assertEquals(List.of(), sharing(ramp)));
        final Ramp ramp = ramps.getFirst();
        assertTrue(sharing(new Ramp(ramp.x(), ramp.z(), ramp.way(), ramp.west(), ramp.east(), 20, ramp.inner(), ramp
                .outer())).stream().anyMatch(one -> one.startsWith("Eastbound goes over itself, 5.")));
    }

    private List<String> sharing(final Ramp ramp) {
        final List<Owned> sections = ways(ramp).stream().map(way -> ramp.wound(way ? "Westbound" : "Eastbound", way))
                .flatMap(trace -> Stream.of(new Owned(trace.whole(), ROAD))).toList();
        final RidgeStandard standard = new RidgeStandard();
        return new MapChecks(new MapWorks(new RoadMap(List.of(new Road(RidgeRoads.NAME, RidgeRoad.WINDING)), List.of(),
                sections)), asked -> standard.rules((RidgeRoad) asked)).together().sharing();
    }

    @Test
    void itStandsClearOfTheMountain() {
        final Path cache = Path.of(System.getProperty("elevation.cache", System.getProperty("user.home")
                + "/.innocent-melons/elevation/copernicus-glo30"));
        Assumptions.assumeTrue(Files.isRegularFile(cache.resolve("Copernicus_DSM_COG_10_N33_00_E107_00_DEM.tif")),
                "the elevation cache has not the file");
        final AoTai ridge = new AoTai();
        final OverLand over = new OverLand(ridge.chart().base().natural(), ridge.chart().base().called().datum());
        for (final Ramp ramp : ramps) {
            for (final boolean westbound : ways(ramp)) {
                over.deck("a ramp", List.of(ramp.wound("round", westbound))).stops().forEach(stop -> assertTrue(stop
                        .over() > 8, "too near the ground at " + stop));
            }
        }
    }
}
