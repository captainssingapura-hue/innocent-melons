package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.travel.Moved;
import melons.innocent.frame.spec.FrameSize;
import melons.innocent.frame.spec.LeafMounts;
import melons.innocent.frame.spec.PickupFrame;
import melons.innocent.frame.spec.RearKind;
import melons.innocent.glm.core.Assembled;
import melons.innocent.glm.core.Shared;
import melons.innocent.glm.core.Side;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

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
 * The same parts made to a heavy pickup's figures, under its own frame: all reached and meeting, its tyres on the
 * ground; its springs held as they bend and stiff enough for its load; its dampers never pushed all the way in; and
 * nothing where something else is, the frame's parts too, but what is fitted into it.
 */
class HeavyAxleTest {

    /** What is fitted into what: each pair of parts that may take up the same room, and how much of it. */
    private static final Map<String, Double> FITTED = Map.of("rear hub in rear wheel", 59.0,
            "rear hub in rear wheel carrier", 196.0, "rear brake caliper in rear wheel carrier", 12.0);
    private static final Set<String> CLAMPED = Set.of("rear axle in rear leaf spring",
            "rear leaf spring in rear spring U-bolts");
    private static final double FINE = 0.25;

    private final LeafPoints points = new LeafPoints(new PickupFrame(FrameSize.HEAVY));
    private final RollingFrame rolling = new RollingFrame(new PickupFrame(FrameSize.HEAVY));
    private final Assembled made = rolling.assembled();
    private final Map<String, Mesh> right = right();

    /** What is on the right or in the middle of the frame's back half. */
    private Map<String, Mesh> right() {
        final Map<String, Mesh> all = new TreeMap<>();
        made.placed().forEach((p, at) -> {
            if (p.side() != Side.LEFT && at.z() < -200) {
                all.put(p.part().name(), moved(p.shape().form(), new Mat4(at)));
            }
        });
        return all;
    }

    @ParameterizedTest
    @EnumSource(FrameSize.class)
    void eachSizeOfItReachedAndMeetingWithNoFrame(final FrameSize size) {
        final Assembled alone = new LeafAxleAlone(size).assembled();
        assertEquals(List.of(), alone.problems(1e-6));
        assertEquals(List.of(), alone.unreached());
        assertTrue(alone.placed().keySet().stream().allMatch(p -> p.part().kind().isPresent()));
    }

    @Test
    void underItsFrameReachedAndMeetingWithNoFrontAxleYet() {
        assertEquals(List.of(), made.problems(1e-6));
        assertTrue(right.keySet().containsAll(Set.of("rear axle", "rear rail", "front spring hanger",
                LeafMounts.STOP)));
        assertThrows(IllegalStateException.class, rolling::wheels);
    }

    @Test
    void itsTyresOnTheGroundAsFarApartAsPublished() {
        final Mesh tyre = right.get("rear tyre");
        assertEquals(0, tyre.points().stream().mapToDouble(Vec3::y).min().orElseThrow(), 0.01);
        assertEquals(170.6, tyre.points().stream().mapToDouble(Vec3::x).min().orElseThrow()
                + tyre.points().stream().mapToDouble(Vec3::x).max().orElseThrow(), 0.05);
        // Measured, 80.7; by the figures in its name a little less.
        assertEquals(80.7, tyre.points().stream().mapToDouble(Vec3::y).max().orElseThrow(), 1);
    }

    @Test
    void itsSpringsHeldAtBothEndsAsTheyBend() {
        final LeafTravel travel = new LeafTravel(points);
        final LeafSpring spring = points.spring();
        assertEquals(84.3, spring.ahead(), 4, "nearly as long ahead as behind, as published");
        for (int up = -10; up <= 10; up++) {
            final LeafTravel.Pose pose = travel.at(up);
            assertEquals(0, pose.spring().place(spring.ahead(), 0).minus(points.frontEye()).length(), 1e-6);
            final Vec3 eye = pose.spring().place(-spring.behind(), 0);
            assertEquals(0, pose.shackle().of(points.rearEye()).minus(eye).length(), 1e-6);
            assertTrue(eye.y() < points.pivot().y() - 5, "its shackle hanging, not turned over");
            assertTrue(Math.abs(pose.tipped()) < 2, "hardly tipped: " + pose.tipped());
            final double damper = points.damperTop().minus(pose.axle().of(points.damperFoot())).length();
            assertTrue(damper > points.axle().damper().shut() + 0.5 && damper < 78, up + ": damper " + damper);
        }
    }

    /** What is published for one of its springs, 2,700 lb, on its upper leaves alone. */
    @Test
    void itsSpringsStiffEnoughForItsLoad() {
        final double down = 1225 * 9.81 / points.spring().stiffness();
        assertTrue(down > 100 && down < 170, down + " mm");
        final double light = new LeafPoints(new PickupFrame(
                RearKind.LEAF)).spring().stiffness();
        assertTrue(points.spring().stiffness() > 1.5 * light);
    }

    @ParameterizedTest
    @CsvSource({"-10,-10", "0,0", "10,10", "8,-8", "-8,8"})
    void clearOfEverythingWithItsWheelsUpAndDown(final double up, final double other) {
        final Map<String, Mesh> now = posed(up, other);
        final List<String> names = List.copyOf(now.keySet());
        assertEquals(List.of(), IntStream.range(0, names.size()).parallel().boxed()
                .flatMap(i -> IntStream.range(i + 1, names.size()).mapToObj(j -> met(now, names.get(i),
                        names.get(j)))).filter(Objects::nonNull)
                .filter(s -> up == other || CLAMPED.stream().noneMatch(s::startsWith)).toList());
    }

    @Test
    void itsStopsMetWhereItsFiguresSay() {
        final RailStop stop = new RailStop(points);
        final LeafTravel travel = new LeafTravel(points);
        assertEquals(0, stop.squeezed(under(travel.at(points.axle().free() - 0.5).axle())));
        assertTrue(stop.squeezed(under(travel.at(points.axle().free() + 1).axle())) > 0);
    }

    private double under(final Moved axle) {
        return axle.of(new Vec3(new RailStop(points).top().x(), points.middle().y(), points.middle().z())).y();
    }

    private Map<String, Mesh> posed(final double up, final double other) {
        final Map<String, Mesh> now = new TreeMap<>(right);
        rolling.rear().posed(other, up).parts().forEach((name, placed) -> {
            final String own = name.replace("right ", "");
            if (right.containsKey(own)) {
                now.put(own, moved(placed.form().orElse(right.get(own)), placed.moved().placing()));
            }
        });
        return now;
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
