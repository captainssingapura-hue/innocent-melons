package melons.innocent.frame.truck.axles;

import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Shared;
import melons.innocent.parts.core.Side;
import melons.innocent.parts.moving.Posture;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A truck's front axle under its frame: all reached and meeting, its tyres on the ground, its springs and its pins as
 * published; whatever holds or steers it as long as it was, wherever its wheels are; the inner wheel turned the
 * further; and nothing where something else is, its wheels up, down or turned.
 */
@Tag("slow")
class SteerAxleTest {

    /**
     * What is fitted into what: each pair of parts that may take up the same room, and how much of it. Its springs are
     * drawn untwisted, so where it leans what is clamped to them stands a little aside in them.
     */
    private static final Map<String, Double> FITTED = Map.ofEntries(
            Map.entry("drag link in pitman arm", 9.5),
            Map.entry("drag link in steering arm", 10.5),
            Map.entry("front tie rod in front tie rod arm", 10.5),
            Map.entry("pitman arm in steering gear", 35.0),
            Map.entry("front brake caliper in front wheel carrier", 0.4));
    private static final Map<String, Double> LEANING = Map.ofEntries(
            Map.entry("front axle beam in front leaf spring", 18.0),
            Map.entry("front axle beam in front damper", 0.4),
            Map.entry("front leaf spring in front spring U-bolts", 20.0));
    private static final double FINE = 0.25;

    private final TruckFrame frame = new TruckFrame();
    private final SteerPoints points = new SteerPoints(frame);
    private final SteerTravel travel = new SteerTravel(points);
    private final RollingTruck rolling = new RollingTruck(frame);
    private final Assembled made = rolling.assembled();
    private final Map<String, Mesh> standing = standing();

    /** Every part of the front of it, both sides', where it stands. */
    private Map<String, Mesh> standing() {
        final Map<String, Mesh> all = new TreeMap<>();
        made.placed().forEach((p, at) -> {
            if (at.z() > -160) {
                all.put(side(p.side()) + p.part().name(), moved(p.shape().form(), new Mat4(at)));
            }
        });
        return all;
    }

    private String side(final Side side) {
        return switch (side) {
            case LEFT -> "left ";
            case RIGHT -> "right ";
            default -> "";
        };
    }

    @Test
    void underItsFrameReachedAndMeeting() {
        assertEquals(List.of(), made.problems(1e-6));
        assertTrue(made.placed().keySet().stream().allMatch(p -> p.part().kind().isPresent()));
    }

    @Test
    void itsTyresOnTheGround() {
        final Mesh tyre = standing.get("right front tyre");
        assertEquals(0, tyre.points().stream().mapToDouble(Vec3::y).min().orElseThrow(), 0.01);
        assertEquals(207, tyre.points().stream().mapToDouble(Vec3::x).min().orElseThrow()
                + tyre.points().stream().mapToDouble(Vec3::x).max().orElseThrow(), 0.05);
    }

    @Test
    void itsPinsAndSpringsAsPublished() {
        final Vec3 pin = points.pin();
        final Vec3 way = points.upright();
        assertEquals(181.61, 2 * (pin.x() - way.x() * pin.y() / way.y()), 1e-6, "its pins' lines at the ground");
        assertEquals(9.6, points.wheel().y() - points.seat().y(), 1e-9, "its beam's drop");
        assertEquals(66.2, points.spring().ahead(), 0.3);
        assertEquals(76.2, points.spring().behind(), 1e-9);
        assertEquals(4.6, points.spring().high(), 1e-9);
        assertEquals(83.8, 2 * points.seat().x(), 1e-9);
    }

    @ParameterizedTest
    @CsvSource({"-8,-8", "-4,-4", "0,0", "5,5", "9,9", "6,-6", "-6,6"})
    void heldAsItIsWhereverItsWheelsAre(final double left, final double right) {
        for (final int turned : List.of(-1, 0, 1)) {
            final SteerTravel.Pose pose = travel.at(left, right, lock(turned));
            assertEquals(right, pose.springs().axle().of(points.wheel()).y() - points.wheel().y(), 0.35);
            assertEquals(left, pose.springs().axle().of(points.mirrored(points.wheel())).y() - points.wheel().y(),
                    0.35);
            near(pose.right().of(points.tie()), pose.tie().of(points.tie()));
            near(pose.left().of(points.mirrored(points.tie())), pose.tie().of(points.mirrored(points.tie())));
            near(pose.left().of(points.arm()), pose.drag().of(points.arm()));
            near(pose.pitman().of(points.pitman()), pose.drag().of(points.pitman()));
            final double damper = points.damperTop().minus(pose.springs().axle().of(points.damperFoot())).length();
            assertTrue(damper > points.axle().damper().shut() + 0.5, "damper " + damper);
        }
    }

    @Test
    void hardlySteeredByGoingUpAndDown() {
        for (double up = -8; up <= 8; up += 2) {
            assertEquals(0, travel.at(up, up, 0).turnedLeft(), 1.2, "up " + up);
        }
    }

    @Test
    void turnedByItsSteeringGearTheInnerWheelTheFurther() {
        final SteerTravel.Pose one = travel.at(0, 0, lock(1));
        final SteerTravel.Pose other = travel.at(0, 0, lock(-1));
        final SteerTravel.Pose right = one.turnedRight() > 0 ? one : other;
        final SteerTravel.Pose left = right == one ? other : one;
        final String turned = right.turnedRight() + " " + right.turnedLeft() + ", " + left.turnedRight() + " "
                + left.turnedLeft();
        assertTrue(right.turnedRight() > right.turnedLeft() + 3 && right.turnedLeft() > 30, turned);
        assertTrue(-left.turnedLeft() > -left.turnedRight() + 3 && -left.turnedRight() > 30, turned);
        assertTrue(right.turnedRight() < 55 && -left.turnedLeft() < 55, turned);
    }

    /** Each spring is listed for 6,000 lb: it gives about as much as such springs do under that. */
    @Test
    void itsSpringsStiffEnoughForTheirLoad() {
        final double down = 2722 * 9.81 / points.spring().stiffness();
        assertTrue(down > 90 && down < 180, down + " mm");
    }

    /** How far its gear's arm is swung, right back or right ahead. */
    private double lock(final int turned) {
        return Math.toRadians(turned > 0 ? points.axle().rods().back() : turned * points.axle().rods().ahead());
    }

    @ParameterizedTest
    @CsvSource({"0,0,0", "9,9,0", "-8,-8,0", "6,-6,0", "-6,6,0", "0,0,1", "0,0,-1", "8,8,1", "8,8,-1"})
    void clearOfEverythingUpDownAndTurned(final double left, final double right, final int turned) {
        final Map<String, Mesh> now = posed(new SteerPosed(points).at(left, right, lock(turned)));
        final List<String> names = List.copyOf(now.keySet());
        assertEquals(List.of(), IntStream.range(0, names.size()).parallel().boxed()
                .flatMap(i -> IntStream.range(i + 1, names.size()).mapToObj(j -> met(now, names.get(i),
                        names.get(j), left == right ? Map.of() : LEANING))).filter(Objects::nonNull).toList());
    }

    private Map<String, Mesh> posed(final Posture posture) {
        final Map<String, Mesh> now = new TreeMap<>(standing);
        posture.parts().forEach((name, placed) -> {
            assertTrue(standing.containsKey(name), name);
            now.put(name, moved(placed.form().orElse(standing.get(name)), placed.moved().placing()));
        });
        return now;
    }

    private String met(final Map<String, Mesh> now, final String a, final String b,
                       final Map<String, Double> more) {
        final double both = new Shared(now.get(a), now.get(b), FINE).volume();
        final double fitted = FITTED.getOrDefault(plain(a) + " in " + plain(b),
                more.getOrDefault(plain(a) + " in " + plain(b), 0.0));
        return both < Math.max(0.05, fitted) ? null : a + " in " + b + ": " + Math.round(both * 10) / 10.0;
    }

    private String plain(final String name) {
        return name.replace("right ", "").replace("left ", "");
    }

    private void near(final Vec3 a, final Vec3 b) {
        assertEquals(0, a.minus(b).length(), 1e-6);
    }

    private Mesh moved(final Mesh mesh, final Mat4 to) {
        return new Merged(List.of(new Merged.Placed(mesh, to))).mesh();
    }
}
