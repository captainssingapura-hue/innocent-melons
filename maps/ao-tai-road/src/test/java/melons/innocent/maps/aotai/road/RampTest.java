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
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The ramps, and both carriageways wound round each. */
class RampTest {

    private static final Owned.Owner ROAD = new Owned.Owner.OfRoad(RidgeRoads.NAME);
    private final RidgeRoads roads = new RidgeRoads();

    @Test
    void itComesOutAlongTheLineItWentInBy() {
        roads.ramps().forEach(this::comesOut);
    }

    private void comesOut(final Ramp ramp) {
        for (final boolean westbound : new boolean[] {false, true}) {
            final Trace round = ramp.wound("round", westbound);
            final End out = round.cut(List.of(), ROAD).out();
            final End asked = westbound ? ramp.westward(true) : ramp.eastward(false);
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
        final RoadMap all = roads.map();
        for (final Ramp ramp : roads.ramps()) {
            final List<Owned> near = all.sections().stream().filter(one -> near(ramp, one)).toList();
            final MapWorks works = new MapWorks(new RoadMap(all.roads(), List.of(), near));
            double least = Double.POSITIVE_INFINITY;
            int over = 0;
            for (final Owned one : near) {
                for (final Pose at : one.section().works().path(new Way(Way.MAIN, 1, Way.MAIN, 1), 500)) {
                    final List<Double> heights = works.heights(at.x(), at.z()).values().stream().sorted().toList();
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

    /** Whether a section comes near enough a ramp to pass over it, or under: none is as long as that is far. */
    private boolean near(final Ramp ramp, final Owned one) {
        return Stream.of(one.section().works().in(Way.MAIN), one.section().works().out(Way.MAIN)).anyMatch(end -> Math
                .hypot(end.at().x() / 100 - ramp.x(), end.at().z() / 100 - ramp.z()) < 400);
    }

    @Test
    void oneWoundTooCloseIsFound() {
        // so many turns for as much height that there are six metres from each to the next
        roads.ramps().forEach(ramp -> assertEquals(List.of(), sharing(ramp)));
        final Ramp ramp = roads.ramps().getFirst();
        assertTrue(sharing(new Ramp(ramp.x(), ramp.z(), ramp.way(), ramp.west(), ramp.east(), 20, ramp.inner(), ramp
                .outer())).stream().anyMatch(one -> one.startsWith("Eastbound") && one.contains("at one place, 5.")));
    }

    private List<String> sharing(final Ramp ramp) {
        final List<Owned> sections = Stream.of(ramp.wound("Eastbound", false), ramp.wound("Westbound", true)).flatMap(
                trace -> trace.cut(List.of(), ROAD).sections().stream()).toList();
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
        for (final Ramp ramp : roads.ramps()) {
            for (final boolean westbound : new boolean[] {false, true}) {
                over.deck("a ramp", List.of(ramp.wound("round", westbound))).stops().forEach(stop -> assertTrue(stop
                        .over() > 8, "too near the ground at " + stop));
            }
        }
    }
}
