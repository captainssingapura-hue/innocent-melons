package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.travel.Hinge;
import melons.innocent.extended.travel.Moved;
import melons.innocent.frame.spec.LeafMounts;
import melons.innocent.frame.spec.PickupFrame;
import melons.innocent.frame.spec.RearKind;
import melons.innocent.glm.core.Assembled;
import melons.innocent.glm.core.Shared;
import melons.innocent.glm.core.Side;
import melons.innocent.vehiclelab.forms.Shapes;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The live rear axle on leaf springs under the pickup's frame: every part reached and meeting where it is joined, its
 * tyres on the ground; its springs as long as they were as they bend, stiff enough for a pickup; and nothing where
 * something else is but what is fitted into it, with both wheels up or down or one each way.
 */
class LeafRearTest {

    private static final Set<String> ON_THE_AXLE = Set.of("rear axle", "rear spring U-bolts", "rear wheel carrier",
            "rear hub", "rear brake shield", "rear brake disc", "rear brake caliper", ParkingBrake.NAME, "rear wheel",
            "rear tyre");
    /** What is fitted into what: each pair of parts that may take up the same room, and how much of it. */
    private static final Map<String, Double> FITTED = Map.of("rear hub in rear wheel", 40.0,
            "rear hub in rear wheel carrier", 165.0, "rear brake caliper in rear wheel carrier", 15.0);
    /** Clamped together, so that a spring twists as the axle leans; that twist is not drawn here. */
    private static final Set<String> CLAMPED = Set.of("rear axle in rear leaf spring",
            "rear leaf spring in rear spring U-bolts");
    private static final double FINE = 0.25;

    private final PickupFrame frame = new PickupFrame(RearKind.LEAF);
    private final LeafPoints points = new LeafPoints(frame);
    private final Assembled made = new RollingFrame(frame).assembled();
    private final Map<String, Mesh> right = right();

    private Map<String, Mesh> right() {
        final Map<String, Mesh> all = new TreeMap<>();
        made.placed().forEach((p, at) -> {
            if (p.side() != Side.LEFT && (at.z() < -200 || p.part().name().equals("front spring hanger"))) {
                all.put(p.part().name(), moved(p.shape().form(), new Mat4(at)));
            }
        });
        return all;
    }

    @Test
    void everyPartReachedAndMeetingWhereItIsJoined() {
        assertEquals(List.of(), made.problems(1e-6));
        assertTrue(right.keySet().containsAll(ON_THE_AXLE));
        final Mesh tyre = right.get("rear tyre");
        assertEquals(0, tyre.points().stream().mapToDouble(Vec3::y).min().orElseThrow(), 0.01);
        assertEquals(187, tyre.points().stream().mapToDouble(Vec3::x).min().orElseThrow()
                + tyre.points().stream().mapToDouble(Vec3::x).max().orElseThrow(), 0.05);
    }

    @Test
    void onlyUnderAFrameMadeForIt() {
        assertThrows(IllegalArgumentException.class, () -> new LeafPoints(new PickupFrame()).seat());
        assertThrows(IllegalArgumentException.class, () -> new IndependentPoints(frame).mountFront());
    }

    @Test
    void itsSpringsHeldAtBothEndsAsTheyBend() {
        final LeafTravel travel = new LeafTravel(points);
        final LeafSpring spring = points.spring();
        assertEquals(72.4, spring.ahead(), 0.1, "as long as a light pickup's, from the middle to the front eye");
        double curve = Double.POSITIVE_INFINITY;
        for (int up = -10; up <= 10; up++) {
            final LeafTravel.Pose pose = travel.at(up);
            assertEquals(up, pose.axle().of(points.middle()).y() - points.middle().y(), 1e-9);
            assertEquals(0, pose.spring().place(spring.ahead(), 0).minus(points.frontEye()).length(), 1e-6);
            final Vec3 eye = pose.spring().place(-spring.behind(), 0);
            assertEquals(0, pose.shackle().of(points.rearEye()).minus(eye).length(), 1e-6);
            assertTrue(eye.y() < points.pivot().y() - 5, "its shackle hanging, not turned over");
            assertTrue(pose.spring().curve() < curve, "flatter the higher it goes");
            assertTrue(Math.abs(pose.axle().of(points.middle()).z() - points.middle().z()) < 2, "hardly ahead");
            assertTrue(Math.abs(pose.tipped()) < 1.5, "hardly tipped: " + pose.tipped());
            curve = pose.spring().curve();
        }
    }

    /** Half a pickup's rear on each, 450 kg: some ten centimetres down from where it would be with nothing on it. */
    @Test
    void itsSpringsStiffEnoughForAPickup() {
        final double down = 450 * 9.81 / points.spring().stiffness();
        assertTrue(down > 80 && down < 140, down + " mm");
    }

    @ParameterizedTest
    @CsvSource({"-10,-10", "-5,-5", "0,0", "5,5", "10,10", "8,-8", "-8,8"})
    void clearOfEverythingWithItsWheelsUpAndDown(final double up, final double other) {
        final Map<String, Mesh> now = posed(up, other);
        final List<String> names = List.copyOf(now.keySet());
        assertEquals(List.of(), IntStream.range(0, names.size()).parallel().boxed()
                .flatMap(i -> IntStream.range(i + 1, names.size()).mapToObj(j -> met(now, names.get(i),
                        names.get(j)))).filter(Objects::nonNull)
                .filter(s -> up == other || CLAMPED.stream().noneMatch(s::startsWith)).toList());
    }

    /** Every part near the rear axle, where it is with the right wheel {@code up} and the left one {@code other}. */
    private Map<String, Mesh> posed(final double up, final double other) {
        final double lean = Math.asin((up - other) / points.end().track());
        final double rise = (up + other) / 2 + points.seat().x() * Math.sin(lean);
        final LeafTravel.Pose pose = new LeafTravel(points).at(rise);
        final Hinge along = new Hinge(points.middle(), new Vec3(0, 0, 1));
        final Vec3 level = new Vec3(0, (up + other) / 2 - rise, 0);
        final Moved axle = new Moved(p -> pose.axle().of(along.turned(p, lean)).plus(level));
        final Map<String, Mesh> now = new TreeMap<>(right);
        ON_THE_AXLE.forEach(n -> now.computeIfPresent(n, (k, m) -> moved(m, axle.placing())));
        now.computeIfPresent("rear spring shackle", (k, m) -> moved(m, pose.shackle().placing()));
        now.put("rear leaf spring", points.spring().mesh(pose.spring()));
        now.put(LeafMounts.STOP, new RailStop(points).with(under(axle)));
        final Vec3 foot = axle.of(points.damperFoot());
        final Vec3 top = points.damperTop();
        now.put("rear damper", new Merged(List.of(new Merged.Placed(new EyedDamper(foot, top, new Shapes(24))
                .part("rear damper").form(), new Mat4(foot)))).mesh());
        return now;
    }

    /** How high the middle of the axle's tube is under its stop. */
    private double under(final Moved axle) {
        return axle.of(new Vec3(new RailStop(points).top().x(), points.middle().y(), points.middle().z())).y();
    }

    @Test
    void itsStopsSqueezedOnlyAtTheEndOfTheTravel() {
        final RailStop stop = new RailStop(points);
        for (int up = -10; up <= 10; up++) {
            final double out = stop.squeezed(under(new LeafTravel(points).at(up).axle()));
            assertTrue(up < 8 ? out == 0 : up < 10 || out > 0.2 && out < 0.5, "at " + up + " squeezed by " + out);
        }
    }

    private String met(final Map<String, Mesh> now, final String a, final String b) {
        final double both = new Shared(now.get(a), now.get(b), FINE).volume();
        return both < Math.max(0.05, FITTED.getOrDefault(a + " in " + b, 0.0)) ? null
                : a + " in " + b + ": " + Math.round(both * 10) / 10.0;
    }

    private Mesh moved(final Mesh mesh, final Mat4 to) {
        return new Merged(List.of(new Merged.Placed(mesh, to))).mesh();
    }
}
