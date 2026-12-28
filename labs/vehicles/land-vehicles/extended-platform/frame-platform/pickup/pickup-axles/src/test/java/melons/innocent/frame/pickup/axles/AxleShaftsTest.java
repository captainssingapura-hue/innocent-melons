package melons.innocent.frame.pickup.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.axles.AxleGears;
import melons.innocent.frame.pickup.spec.FrameSize;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.parts.core.Closing;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Shared;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.moving.Moved;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What drives the heavy pickup's front wheels: its shafts about as long as those sold for it, bending on the line its
 * wheels are steered about, so that nothing slides; clear of each other, of the axle and of the wheels' carriers
 * however far they are steered and turned; its gears meeting, geared as the rear axle's, and turning the wheels ahead.
 */
@Tag("slow")
class AxleShaftsTest {

    private static final double INCH = 2.54;
    private static final double FINE = 0.2;
    private static final double NONE = 0.05;
    private static final double LOCK = Math.toRadians(45);

    private final LiveFrontPoints points = new LiveFrontPoints(new PickupFrame(FrameSize.HEAVY));
    private final Shapes shapes = new Shapes(24);
    private final AxleShafts shafts = new AxleShafts(points, shapes);
    private final AxleGears gears = new AxleGears(points.geared(), shapes);
    private final Map<String, Mesh> standing = standing();

    private Map<String, Mesh> standing() {
        final Map<String, Mesh> all = new LinkedHashMap<>();
        new RollingFrame(points.frame()).assembled().placed().forEach((p, at) -> all.put(p.said(),
                moved(p.shape().form(), new Moved(q -> q.plus(at)))));
        return all;
    }

    /** Listed: 38.929 and 17.7 inches. The left one is the shorter there too, its gears being to the left. */
    @Test
    void aboutAsLongAsThoseSold() {
        assertEquals(38.929 * INCH, length(shafts.inner(1)), 3.5);
        assertEquals(17.7 * INCH, length(shafts.inner(-1)), 1.5);
    }

    private double length(final Part shaft) {
        return shaft.point("joint").at().minus(shaft.point("gears").at()).length();
    }

    @Test
    void eachClosed() {
        Stream.of(shafts.inner(1), shafts.inner(-1), shafts.cross(), shafts.stub(), shafts.lock(), gears.pinion(),
                gears.crown(), new LiveFrontHousing(points, shapes).part())
                .forEach(p -> assertEquals(0, new Closing().open(p.form()), p.name()));
    }

    @ParameterizedTest
    @CsvSource({"0,0,0", "0,0,1", "0,0,-1", "8,-8,1", "10,10,-1"})
    void bendingWhereItsWheelsAreSteeredItsForksSquareOnItsCross(final double left, final double right,
                                                                final int turned) {
        final LiveFrontTravel.Pose pose = new LiveFrontTravel(points).at(left, right, turned * LOCK);
        final Vec3 joint = points.joint();
        near(pose.axle().of(joint), pose.right().of(joint));
        for (int k = 0; k < 8; k++) {
            final var now = shafts.posed(pose, k * Math.PI / 4).parts();
            final Moved cross = now.get("right " + AxleShafts.JOINT).moved();
            final Moved stub = now.get("right " + AxleShafts.STUB).moved();
            near(pose.axle().of(joint), cross.of(joint));
            near(cross.up(), now.get(AxleShafts.LONG).moved().up());
            near(cross.ahead(), stub.ahead());
            near(pose.right().right(), stub.right());
            near(pose.right().of(points.hub()), stub.of(points.hub()));
            assertEquals(0, cross.up().dot(cross.ahead()), 1e-9);
        }
    }

    @ParameterizedTest
    @CsvSource({"0,0,0,0", "0,0,0,1", "0,0,1,0", "0,0,1,1", "0,0,1,2", "0,0,1,3", "0,0,-1,0", "0,0,-1,1", "0,0,-1,2",
        "0,0,-1,3", "8,-8,1,0", "-8,8,-1,2"})
    void clearHoweverFarSteeredAndTurned(final double left, final double right, final int steered, final int turn) {
        final LiveFrontTravel.Pose pose = new LiveFrontTravel(points).at(left, right, steered * LOCK);
        final Map<String, Mesh> now = new LinkedHashMap<>(standing);
        new LiveFrontPosed(points).at(left, right, steered * LOCK).with(shafts.posed(pose, turn * Math.PI / 4)).parts()
                .forEach((name, at) -> now.put(name, moved(at.form().orElseGet(() -> standing.get(name)),
                        at.moved())));
        final List<String> turning = List.of(AxleShafts.LONG, AxleShafts.SHORT, "right " + AxleShafts.JOINT,
                "left " + AxleShafts.JOINT, "right " + AxleShafts.STUB, "left " + AxleShafts.STUB);
        assertEquals(List.of(), turning.parallelStream().flatMap(a -> now.keySet().stream()
                .filter(b -> !turning.contains(b) || a.compareTo(b) < 0)
                .filter(b -> new Shared(now.get(a), now.get(b), FINE).volume() > NONE)
                .map(b -> a + " in " + b)).toList());
    }

    /** The propeller shaft goes round as the engine does, its top to the left: its pinion pushes the crown wheel up. */
    @Test
    void itsGearsMeetingAndTurningItsWheelsAhead() {
        assertEquals(3.73, points.axle().drive().gears().ratio(), 0.01);
        final Mesh pinion = standing.get("front " + AxleGears.PINION);
        final Mesh crown = standing.get("front " + AxleGears.CROWN);
        assertEquals(0, new Shared(pinion, crown, FINE).volume(), 1e-9);
        final Mesh nearer = moved(crown, new Moved(p -> p.minus(new Vec3(0.3, 0, 0))));
        assertTrue(new Shared(pinion, nearer, 0.1).volume() > 0, "a gap between them as wide as their teeth");
        final double rim = crown.points().stream().filter(p -> p.minus(points.gears()).z() < -12)
                .mapToDouble(Vec3::x).average().orElseThrow();
        final Vec3 meet = new Vec3(Math.signum(rim - points.gears().x()), 0, 0);
        final Vec3 pushed = new Vec3(0, 0, 1).cross(meet);
        final Vec3 ahead = new Vec3(1, 0, 0).cross(new Vec3(0, 0, -1));
        assertTrue(pushed.dot(ahead) > 0, "the crown wheel's back goes up as the wheels roll ahead");
    }

    private void near(final Vec3 a, final Vec3 b) {
        assertEquals(0, a.minus(b).length(), 1e-6);
    }

    private Mesh moved(final Mesh mesh, final Moved by) {
        return new Mesh(mesh.points().stream().map(by::of).toList(), mesh.facings().stream().map(by::turned).toList(),
                mesh.corners());
    }
}
