package melons.innocent.maps.offroad;

import com.example.fxsuite.texture.materials.Materials;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.roads.LaidMap;
import melons.innocent.grounds.works.Course;
import melons.innocent.grounds.works.Stretch;
import melons.innocent.grounds.works.under.Earthwork;
import melons.innocent.road.sections.Lengthwise;
import melons.innocent.road.sections.PlainWorks;
import melons.innocent.road.sections.Way;
import melons.innocent.road.spec.Pose;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The park's oval: one smooth section that comes back to where it began, on earth, with level land beside it. */
class OvalTest {

    private static final double METRE = 100;

    private final ParkLand land = new ParkLand();
    private final Relief relief = land.relief();
    private final Track track = new Oval(relief, land.datum()).track();
    private final PlainWorks works = new PlainWorks(track.section());
    private final List<Course.Gate> gates = land.courses().getLast().gates();

    /** Its inner edge, or its outer one, every so many metres. */
    private List<Pose> edge(final Lengthwise of, final double apart, final boolean outer) {
        final List<List<Pose>> lines = of.lines(apart * METRE, 0, of.length());
        return outer ? lines.getLast() : lines.getFirst();
    }

    private double over(final double x, final double z) {
        return (land.high(x, z) + land.datum()) / METRE;
    }

    @Test
    void itComesBackToWhereItBeganGoingTheSameWay() {
        final Pose begins = works.in(Way.MAIN).at();
        final Pose ends = works.out(Way.MAIN).at();
        assertEquals(begins.x(), ends.x(), 0.01);
        assertEquals(begins.z(), ends.z(), 0.01);
        assertEquals(begins.up(), ends.up(), 0.01);
        assertEquals(0, Math.IEEEremainder(begins.heading() - ends.heading(), 360), 1e-6);
        assertTrue(works.length() > 450_000 && works.length() < 550_000, "about five kilometres");
    }

    @Test
    void itsInnerEdgeIsLevelAndItsBendsAreBankedByTwentyFourDegrees() {
        final List<Pose> inner = edge(works, 20, false);
        final List<Pose> outer = edge(works, 20, true);
        double most = 0;
        for (int k = 0; k < inner.size(); k++) {
            assertEquals(2, inner.get(k).up(), 1e-6);
            final double wide = Math.hypot(outer.get(k).x() - inner.get(k).x(), outer.get(k).z() - inner.get(k).z());
            most = Math.max(most, Math.toDegrees(Math.atan((outer.get(k).up() - inner.get(k).up()) / wide)));
        }
        assertEquals(24, most, 1e-6);
    }

    @Test
    void theLandIsLevelUnderItAndBesideIt() {
        for (final Pose at : Stream.concat(edge(works, 20, false).stream(), edge(works, 20, true).stream()).toList()) {
            for (double x = -15; x <= 15; x += 15) {
                for (double z = -15; z <= 15; z += 15) {
                    assertEquals(0, over(at.x() + x * METRE, at.z() + z * METRE), 1e-9, at.x() + ", " + at.z());
                }
            }
        }
    }

    @Test
    void besideItsInnerEdgeThereIsTarmacAllTheWayRound() {
        for (final Pose at : edge(works, 20, false)) {
            final double way = Math.toRadians(at.heading());
            for (final double in : new double[] {0, 5, 11}) {
                final double x = at.x() - in * METRE * Math.cos(way);
                final double z = at.z() + in * METRE * Math.sin(way);
                assertEquals(Ground.ASPHALT, land.cover(x, z, land.high(x, z), 1), in + " in of " + at);
            }
        }
    }

    @Test
    void thereIsALevelWayOfTarmacOutToItFromTheField() {
        for (double z = Oval.ALONG; z < -300; z += 5) {
            final double x = Levelled.WAY * METRE;
            assertEquals(0, over(x, z * METRE), 1e-9);
            assertEquals(Ground.ASPHALT, land.cover(x, z * METRE, land.high(x, z * METRE), 1));
        }
    }

    @Test
    void itGoesRoundEverythingElse() {
        final Track rally = new RallyLoop(relief, land.datum()).track();
        for (final Pose loop : edge((Lengthwise) rally.section().works(), 10, false)) {
            for (final Pose at : edge(works, 10, false)) {
                assertTrue(Math.hypot(at.x() - loop.x(), at.z() - loop.z()) > 50 * METRE, "near " + at);
            }
        }
        for (final Pose at : edge(works, 20, false)) {
            assertTrue(Math.hypot(at.x(), at.z()) > 400 * METRE, "near the field at " + at);
        }
    }

    @Test
    void allOfItStandsOnEarthAndIsOfAsphalt() {
        final LaidMap laid = track.laid();
        assertEquals(List.of(), laid.problems());
        assertTrue(laid.works().stream().allMatch(Earthwork.class::isInstance));
        for (final Stretch.Laid one : laid.laid().getFirst().on(relief).laid()) {
            assertEquals(new Materials.Asphalt(), one.body().faces().sheets().getFirst().cover().material());
        }
    }

    /** What stands along it, each length as it lies in the land. */
    private List<Umbrella.Fitted> barriers() {
        return track.laid().laid().stream().flatMap(laying -> laying.on(relief).laid().stream()).flatMap(one -> one
                .body().solid().barring().stream().map(length -> new Umbrella.Fitted(new Frame(length.stands().at()
                        .plus(one.body().at()), length.stands().turned()), length.umbrella()))).toList();
    }

    private double off(final List<Umbrella.Fitted> barriers, final Spot spot) {
        return barriers.stream().filter(one -> one.round().overlaps(new Bounds(spot, 200))).mapToDouble(one -> one
                .umbrella().form().orElseThrow().off(one.stands().inward(spot)).far()).min().orElse(200);
    }

    @Test
    void aWallStandsAllAlongItsOuterEdgeAsSmoothAsThatIsAndNothingAlongItsInnerOne() {
        final List<Umbrella.Fitted> barriers = barriers();
        final List<Pose> inner = edge(works, 3, false);
        final List<Pose> outer = edge(works, 3, true);
        for (int k = 0; k < outer.size(); k++) {
            final Spot in = new Spot(inner.get(k).x(), inner.get(k).up() - land.datum(), inner.get(k).z());
            final Spot out = new Spot(outer.get(k).x(), outer.get(k).up() - land.datum(), outer.get(k).z());
            final Spot over = out.minus(in).unit();
            final double level = Math.hypot(over.across(), over.along());
            final Spot square = new Spot(-over.across() * over.up() / level, level, -over.along() * over.up() / level);
            // a metre from it, as high as a car's door is
            assertEquals(100, off(barriers, out.minus(over.times(100)).plus(square.times(60))), 1.5, "at " + out);
            assertEquals(200, off(barriers, in.plus(square.times(60))), "at " + in);
        }
    }

    @Test
    void whoeverGoesRoundItGoesThroughEachOfItsGatesOnceInTheirOrder() {
        for (final boolean outer : new boolean[] {false, true}) {
            final List<Pose> way = edge(works, 7, outer);
            final List<Integer> through = new ArrayList<>();
            for (int k = 0; k < way.size(); k++) {
                final Pose from = way.get(k);
                final Pose to = way.get((k + 1) % way.size());
                for (int gate = 0; gate < gates.size(); gate++) {
                    if (gates.get(gate).crossed(new Spot(from.x(), 0, from.z()), new Spot(to.x(), 0, to.z()))
                            .isPresent()) {
                        through.add(gate);
                    }
                }
            }
            assertEquals(List.of(0, 1, 2, 3), through);
        }
    }

    @Test
    @Tag("slow")
    void itsGroundworksAreWrittenDownAsTheyAreFound() {
        assertEquals(track.found(), track.laid().works());
    }
}
