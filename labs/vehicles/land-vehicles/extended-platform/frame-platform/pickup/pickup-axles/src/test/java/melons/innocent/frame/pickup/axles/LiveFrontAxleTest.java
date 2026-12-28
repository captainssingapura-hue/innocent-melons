package melons.innocent.frame.pickup.axles;

import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.travel.Springing;
import melons.innocent.frame.pickup.spec.FrameSize;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Shared;
import melons.innocent.parts.core.Side;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.moving.Moved;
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
 * The heavy pickup's live front axle under its frame: all reached and meeting, its tyres on the ground and as far apart
 * as published; whatever holds it as long as it was, wherever its wheels are; its dampers never pushed all the way in;
 * hardly steered by going up and down; and nothing where something else is, its wheels up, down or turned.
 */
@Tag("slow")
class LiveFrontAxleTest {

    /**
     * What is fitted into what: each pair of parts that may take up the same room, and how much of it. The radius arms'
     * bolts are drawn with them, and stand a little aside in their brackets where the rubber round them gives. The hub
     * is drawn as one drum set into the carrier's ring and the roots of its arms.
     */
    private static final Map<String, Double> FITTED = Map.ofEntries(
            Map.entry("front hub in front wheel", 59.0),
            Map.entry("front hub in front wheel carrier", 213.0),
            Map.entry("front brake caliper in front wheel carrier", 8.0),
            Map.entry("front axle in front wheel carrier", 14.0),
            Map.entry("front tie rod in front wheel carrier", 13.0),
            Map.entry("drag link in front tie rod", 10.0),
            Map.entry("drag link in pitman arm", 10.0),
            Map.entry("pitman arm in steering gear", 16.0),
            Map.entry("front axle in front radius arm", 1.3),
            Map.entry("front radius arm in front radius arm hanger", 0.9),
            Map.entry("front anti-roll bar in front anti-roll bar link", 0.2));
    private static final double FINE = 0.25;
    /** How far the steering gear's arm turns each way. */
    private static final double LOCK = Math.toRadians(45);

    private final PickupFrame frame = new PickupFrame(FrameSize.HEAVY);
    private final LiveFrontPoints points = new LiveFrontPoints(frame);
    private final LiveFrontTravel travel = new LiveFrontTravel(points);
    private final RollingFrame rolling = new RollingFrame(frame);
    private final Assembled made = rolling.assembled();
    private final Map<String, Mesh> standing = standing();

    /** Every part of the front of it, both sides', where it stands. */
    private Map<String, Mesh> standing() {
        final Map<String, Mesh> all = new TreeMap<>();
        made.placed().forEach((p, at) -> {
            if (at.z() > -200) {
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
        assertEquals(List.of(173.5 / 2, 170.6 / 2), rolling.wheels().stream().map(s -> s.middle().x()).toList());
    }

    @Test
    void itsTyresOnTheGroundAsFarApartAsPublished() {
        final Mesh tyre = standing.get("right front tyre");
        assertEquals(0, tyre.points().stream().mapToDouble(Vec3::y).min().orElseThrow(), 0.01);
        assertEquals(173.5, tyre.points().stream().mapToDouble(Vec3::x).min().orElseThrow()
                + tyre.points().stream().mapToDouble(Vec3::x).max().orElseThrow(), 0.05);
    }

    @ParameterizedTest
    @CsvSource({"-10,-10", "-5,-5", "0,0", "5,5", "10,10", "8,-8", "-8,8"})
    void heldAsItIsWhereverItsWheelsAre(final double left, final double right) {
        for (final double steered : List.of(-LOCK, 0.0, LOCK)) {
            final LiveFrontTravel.Pose pose = travel.at(left, right, steered);
            final Vec3 rod = pose.axle().of(points.rod());
            assertEquals(points.rod().minus(points.rodEye()).length(), rod.minus(points.rodEye()).length(), 1e-6);
            assertEquals(right, pose.axle().of(points.wheel()).y() - points.wheel().y(), 1e-6);
            assertEquals(left, pose.axle().of(points.mirrored(points.wheel())).y() - points.wheel().y(), 1e-6);
            near(pose.right().of(points.tie()), pose.tie().of(points.tie()));
            near(pose.left().of(points.mirrored(points.tie())), pose.tie().of(points.mirrored(points.tie())));
            near(pose.tie().of(points.drag()), pose.drag().of(points.drag()));
            near(pose.pitman().of(points.pitman()), pose.drag().of(points.pitman()));
            final Vec3 eye = new LiveFrontPosed(points).at(left, right, steered).parts().get("right front radius arm")
                    .moved().of(points.armEye());
            assertEquals(0, eye.minus(points.armEye()).length(), 0.6, "its bush gives");
            final double damper = points.damperTop().minus(pose.axle().of(points.damperFoot())).length();
            assertTrue(damper > points.axle().damper().shut() + 0.5 && damper < 65.7, "damper " + damper);
        }
    }

    @ParameterizedTest
    @CsvSource({"-10,-10", "0,0", "10,10", "8,-8", "-8,8"})
    void itsAntiRollBarsLinksAsLongAsTheyAre(final double left, final double right) {
        final LiveFrontBar bar = new LiveFrontBar(points);
        final Moved axle = travel.axle(left, right);
        final double reach = bar.made().reach();
        assertEquals(reach, bar.end(axle).minus(bar.top()).length(), 1e-9);
        near(bar.end(axle), bar.linked(axle).of(bar.made().end()));
        assertTrue(bar.top().minus(bar.end(axle)).unit().y() > 0.9, "standing nearly straight up");
        final double twist = Math.toDegrees(bar.turn(axle) - bar.turn(axle.mirrored()));
        assertEquals(Math.signum(right - left), Math.abs(twist) < 0.5 ? 0 : Math.signum(-twist), "twisted by leaning");
    }

    @Test
    void stifferAsItLeansThanItsCoilsAlone() {
        final Springing springs = rolling.frontSprings(10_000);
        final Springing.Pushed up = springs.at(2, 2);
        final Springing.Pushed leaning = springs.at(-2, 2);
        assertEquals(up.left(), up.right(), 1e-6);
        assertEquals(20_000, leaning.left() + leaning.right(), 200);
        final double stiff = (leaning.right() - leaning.left()) / 40;
        assertEquals(79, (up.left() - 10_000) / 20, 2, "the coils alone, both wheels up as far");
        assertEquals(73, stiff, 3, "and 33 of them alone, one up and the other down");
    }

    @Test
    void hardlySteeredByGoingUpAndDown() {
        for (double up = -8; up <= 8; up += 2) {
            assertEquals(0, travel.at(up, up, 0).turnedRight(), 0.3, "up " + up);
            assertEquals(0, travel.axle(up, up).at().x(), 1.8, "nor pushed far aside");
        }
    }

    @Test
    void turnedByItsSteeringGearTheInnerWheelTheFurther() {
        final LiveFrontTravel.Pose right = travel.at(0, 0, -LOCK);
        final LiveFrontTravel.Pose left = travel.at(0, 0, LOCK);
        final LiveFrontTravel.Pose one = right.turnedRight() > 0 ? right : left;
        final LiveFrontTravel.Pose other = one == right ? left : right;
        assertTrue(one.turnedRight() > one.turnedLeft() + 0.5 && one.turnedLeft() > 25, "to the right");
        assertTrue(-other.turnedLeft() > -other.turnedRight() + 0.5 && -other.turnedRight() > 25, "to the left");
        assertEquals(30, (one.turnedRight() - other.turnedLeft()) / 2, 1.5);
    }

    /** What is published for its front axle, about 5,000 lb with nothing in the back, half on each coil. */
    @Test
    void itsCoilsStiffEnoughForItsLoad() {
        final double stiff = new LiveFrontSprings(points, new Shapes(8)).stiffness();
        final double down = 1000 * 9.81 / stiff;
        assertTrue(down > 90 && down < 180, down + " mm");
    }

    @ParameterizedTest
    @CsvSource({"0,0,0", "10,10,0", "-10,-10,0", "8,-8,0", "-8,8,0", "0,0,1", "0,0,-1", "8,8,1", "8,8,-1"})
    void clearOfEverythingUpDownAndTurned(final double left, final double right, final int turned) {
        final Map<String, Mesh> now = posed(new LiveFrontPosed(points).at(left, right, turned * LOCK));
        final List<String> names = List.copyOf(now.keySet());
        assertEquals(List.of(), IntStream.range(0, names.size()).parallel().boxed()
                .flatMap(i -> IntStream.range(i + 1, names.size()).mapToObj(j -> met(now, names.get(i),
                        names.get(j)))).filter(Objects::nonNull).toList());
    }

    @Test
    void itsStopsMetWhereItsFiguresSay() {
        final RailStop stop = new RailStop(points);
        final double free = points.axle().free();
        assertEquals(0, stop.squeezed(points.middle().y() + free - 0.1), 1e-9);
        assertTrue(stop.squeezed(points.middle().y() + free + 1) > 0);
    }

    private Map<String, Mesh> posed(final Posture posture) {
        final Map<String, Mesh> now = new TreeMap<>(standing);
        posture.parts().forEach((name, placed) -> {
            assertTrue(standing.containsKey(name), name);
            now.put(name, moved(placed.form().orElse(standing.get(name)), placed.moved().placing()));
        });
        return now;
    }

    private String met(final Map<String, Mesh> now, final String a, final String b) {
        final double both = new Shared(now.get(a), now.get(b), FINE).volume();
        final double fitted = FITTED.getOrDefault(plain(a) + " in " + plain(b), 0.0);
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
