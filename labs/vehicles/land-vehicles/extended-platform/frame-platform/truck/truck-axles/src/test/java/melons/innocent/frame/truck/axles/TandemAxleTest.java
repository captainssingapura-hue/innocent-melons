package melons.innocent.frame.truck.axles;

import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.driveline.PropellerShaft;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Closing;
import melons.innocent.parts.core.Shared;
import melons.innocent.parts.core.Side;
import melons.innocent.parts.core.Weighing;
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
 * A truck's two driven rear axles under its frame: all reached and meeting, their tyres on the ground, as far apart as
 * they should be; whatever holds them as long as it was, wherever their wheels are; both turning the wheels ahead
 * at one speed; their air springs at a pressure such springs work at; and nothing where something else is, up or down.
 */
@Tag("slow")
class TandemAxleTest {

    /**
     * What is fitted into what: each pair of parts that may take up the same room, and how much of it. The rod across
     * is drawn with its bolts, so where it is swung they stand askew in the ears that hold them; and its leaves
     * are drawn untwisted, so where it goes aside or leans they stand a little askew in what clamps them.
     */
    private static final Map<String, Double> FITTED = Map.ofEntries(
            Map.entry("axle housing in trailing leaf spring", 0.4),
            Map.entry("trailing leaf spring in axle housing", 0.4),
            Map.entry("axle housing in transverse rod", 6.0),
            Map.entry("rod bracket in transverse rod", 1.5));
    private static final Map<String, Double> LEANING = Map.ofEntries(
            Map.entry("axle housing in trailing leaf spring", 11.0),
            Map.entry("trailing leaf spring in axle housing", 11.0),
            Map.entry("spring U-bolts in trailing leaf spring", 13.0),
            Map.entry("brake chamber in trailing leaf spring", 14.0));
    private static final double FINE = 0.25;

    private final TruckFrame frame = new TruckFrame();
    private final TandemPoints first = new TandemPoints(frame, frame.rear().getFirst());
    private final TandemPoints second = new TandemPoints(frame, frame.rear().getLast());
    private final Assembled made = new RollingTruck(frame).assembled();
    private final Map<String, Mesh> standing = standing();

    /** Every part of the back of it, both sides', where it stands. */
    private Map<String, Mesh> standing() {
        final Map<String, Mesh> all = new TreeMap<>();
        made.placed().forEach((p, at) -> {
            final Mesh form = moved(p.shape().form(), new Mat4(at));
            if (form.points().stream().anyMatch(v -> v.z() < -440)) {
                all.put(side(p.side()) + p.part().name(), form);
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
    void underTheirFrameReachedAndMeeting() {
        assertEquals(List.of(), made.problems(1e-6));
        assertTrue(made.placed().keySet().stream().allMatch(p -> p.part().kind().isPresent()));
    }

    @Test
    void theirTwinWheelsOnTheGroundAsFarApartAsMeant() {
        for (final String axle : List.of("right first rear ", "right second rear ")) {
            final double inner = middle(axle + "inner tyre");
            final double outer = middle(axle + "outer tyre");
            assertEquals(0, low(axle + "inner tyre"), 0.01);
            assertEquals(0, low(axle + "outer tyre"), 0.01);
            assertEquals(184, inner + outer, 0.05, "their track, an estimate");
            assertEquals(33.5, outer - inner, 0.05, "their twins, as published for the wheels");
        }
        assertEquals(-129.5, second.inner().z() - first.inner().z(), 1e-9);
    }

    private double low(final String name) {
        return standing.get(name).points().stream().mapToDouble(Vec3::y).min().orElseThrow();
    }

    private double middle(final String name) {
        final List<Vec3> all = standing.get(name).points();
        return (all.stream().mapToDouble(Vec3::x).min().orElseThrow()
                + all.stream().mapToDouble(Vec3::x).max().orElseThrow()) / 2;
    }

    @Test
    void everyFormOfThemClosed() {
        new RollingTruck(frame).rear().placed().keySet().stream().filter(p -> p.side() != Side.LEFT)
                .forEach(p -> assertEquals(0, new Closing().open(p.part().form()), p.part().name()));
    }

    /** A truck with one driven axle has no divider before it, and its crown wheel where any other has. */
    @Test
    void oneAloneWithNoDivider() {
        final RollingTruck one = new RollingTruck(new TruckFrame(480, 0, frame.tail(), frame.ground(), frame.rail(),
                frame.thick(), frame.carries()));
        assertEquals(List.of(), one.assembled().problems(1e-6));
        assertEquals(32, one.rear().placed().size());
        assertEquals(3, one.wheels().size());
    }

    @Test
    void asHeavyAsSuchAxlesAre() {
        final Assembled rear = new RollingTruck(frame).rear();
        assertEquals(69, rear.placed().size());
        final double kilograms = new Weighing().kilograms(rear);
        assertTrue(kilograms > 1700 && kilograms < 2300, kilograms + " kg");
    }

    @ParameterizedTest
    @CsvSource({"-8,-8", "-4,-4", "0,0", "4,4", "7.2,7.2", "5,-5", "-5,5"})
    void heldAsTheyAreWhereverTheirWheelsAre(final double left, final double right) {
        for (final TandemPoints points : List.of(first, second)) {
            final TandemTravel.Pose pose = new TandemTravel(points).at(left, right);
            final Vec3 wheels = points.between();
            assertEquals(right, pose.axle().of(wheels).y() - wheels.y(), 0.06);
            assertEquals(left, pose.axle().of(points.mirrored(wheels)).y() - wheels.y(), 0.06);
            near(points.rodHeld(), pose.rod().of(points.rodHeld()), 1e-9);
            near(pose.axle().of(points.rodFoot()), pose.rod().of(points.rodFoot()), 1e-9);
            near(pose.axle().of(points.seat()), pose.right().of(points.seat()), left == right ? 0.02 : 0.6);
            near(points.eye(), pose.right().of(points.eye()), 1e-9);
            final double damper = points.damperTop().minus(pose.axle().of(points.damperFoot())).length();
            assertTrue(damper > points.axle().damper().shut() + 0.5, "damper " + damper);
        }
    }

    /** A joint that bends far shakes and wears: they are kept within ten degrees or so. */
    @Test
    void theShaftBetweenThemLittleBent() {
        final PropellerShaft between = new TandemRear(first).between(new TandemRear(second));
        for (final double bent : between.bent(between.to())) {
            assertTrue(bent < 8, "bent " + bent);
        }
    }

    /** Followed from the propeller shaft on: each pair of gears turning opposite ways, and every wheel ahead alike. */
    @Test
    void everyWheelTurnedAheadAtOneSpeed() {
        final Map<String, Double> per = new TreeMap<>();
        for (final TandemPoints points : List.of(first, second)) {
            new TandemRear(points).turning("shaft").forEach(s -> per.put(s.part(), s.per()));
        }
        assertEquals(-per.get("first rear upper drop gear"), per.get("first rear lower drop gear"));
        assertEquals(per.get("first rear lower drop gear"), per.get("first rear pinion"));
        assertEquals(per.get("first rear through shaft"), per.get("second rear pinion"));
        for (final TandemPoints points : List.of(first, second)) {
            final String called = points.called();
            final double pinion = per.get(called + "pinion");
            assertEquals(Math.signum(pinion), -Math.signum(crownSide(called)), "the crown wheel on the side that "
                    + "turns the wheels ahead");
            for (final String wheel : List.of("right " + called + "inner wheel", "left " + called + "outer wheel")) {
                assertEquals(17 / 41.0, per.get(wheel), 1e-12, wheel);
            }
        }
    }

    /** Which side its crown wheel is on: more than nought, the right. */
    private double crownSide(final String called) {
        return standing.get(called + "crown wheel").points().stream()
                .filter(v -> Math.hypot(v.y() - first.inner().y(), v.z() - (called.startsWith("first") ? first
                        : second).inner().z()) > 19).mapToDouble(Vec3::x).average().orElseThrow();
    }

    /** Each axle listed for 23,000 lb, less what it weighs itself: its leaves carry as levers about their eyes. */
    @Test
    void theirAirAtAPressureSuchSpringsWorkAt() {
        final double side = (10_432 - 1_100) * 9.81 / 2;
        final double lever = (first.eye().z() - first.seat().z()) / (first.eye().z() - first.base().z());
        final double bar = first.axle().air().pressure(side * lever);
        assertTrue(bar > 5 && bar < 7.5, bar + " bar");
    }

    @ParameterizedTest
    @CsvSource({"0,0,0,0", "7.2,7.2,7.2,7.2", "-8,-8,-8,-8", "7.2,7.2,-8,-8", "-8,-8,7.2,7.2", "5,-5,-5,5",
            "-5,5,-5,5"})
    void clearOfEverythingUpAndDown(final double left, final double right, final double left2, final double right2) {
        final Posture posture = new TandemPosed(first).at(left, right).with(new TandemPosed(second).at(left2, right2));
        final Map<String, Mesh> now = new TreeMap<>(standing);
        posture.parts().forEach((name, placed) -> put(now, name, placed));
        put(now, TandemRear.BETWEEN, new TandemPosed(first).between(second,
                new TandemTravel(first).at(left, right).axle(), new TandemTravel(second).at(left2, right2).axle()));
        final List<String> names = List.copyOf(now.keySet());
        assertEquals(List.of(), IntStream.range(0, names.size()).parallel().boxed()
                .flatMap(i -> IntStream.range(i + 1, names.size()).mapToObj(j -> met(now, names.get(i),
                        names.get(j), left == right ? Map.of() : LEANING))).filter(Objects::nonNull).toList());
    }

    private void put(final Map<String, Mesh> now, final String name, final Posture.Placed placed) {
        assertTrue(standing.containsKey(name), name);
        now.put(name, moved(placed.form().orElse(standing.get(name)), placed.moved().placing()));
    }

    private String met(final Map<String, Mesh> now, final String a, final String b,
                       final Map<String, Double> more) {
        final double both = new Shared(now.get(a), now.get(b), FINE).volume();
        final String said = plain(a) + " in " + plain(b);
        final double fitted = Math.max(FITTED.getOrDefault(said, 0.0), more.getOrDefault(said, 0.0));
        return both < Math.max(0.05, fitted) ? null : a + " in " + b + ": " + Math.round(both * 10) / 10.0;
    }

    private String plain(final String name) {
        return name.replace("right ", "").replace("left ", "").replace("first rear ", "").replace("second rear ", "");
    }

    private void near(final Vec3 a, final Vec3 b, final double within) {
        assertEquals(0, a.minus(b).length(), within);
    }

    private Mesh moved(final Mesh mesh, final Mat4 to) {
        return new Merged(List.of(new Merged.Placed(mesh, to))).mesh();
    }
}
