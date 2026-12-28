package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.pickup.axles.RollingFrame;
import melons.innocent.frame.pickup.spec.FrameSize;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Flange;
import melons.innocent.parts.core.Overlapping;
import melons.innocent.parts.core.Shared;
import melons.innocent.parts.moving.Moved;
import melons.innocent.parts.moving.Posture;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The heavy pickup's frame with its engine, its gearbox, its tank, its belts, its radiator and its exhaust in it: every
 * part reached and meeting where it is joined; nothing where something else is, standing, rocked on its rubbers, or its
 * axles gone up and down; and its long shaft held in its splines, bent alike at both its joints and far from whirling.
 */
@Tag("slow")
class HeavyDrivenTest {

    private static final double FINE = 0.25;
    private static final double NONE = 0.05;
    /** How far the engine and all bolted to it may shake on its rubbers. */
    private static final double ROCKS = 1.2;

    private final HeavyDriven driven = new HeavyDriven(new RollingFrame(new PickupFrame(FrameSize.HEAVY)));
    private final Assembled made = driven.assembled();
    private final Map<String, Mesh> standing = standing();

    private Map<String, Mesh> standing() {
        final Map<String, Mesh> all = new TreeMap<>();
        made.placed().forEach((p, at) -> all.put(p.said(), moved(p.shape().form(), new Moved(q -> q.plus(at)))));
        return all;
    }

    private Mesh moved(final Mesh mesh, final Moved by) {
        return new Mesh(mesh.points().stream().map(by::of).toList(), mesh.facings().stream().map(by::turned).toList(),
                mesh.corners());
    }

    @Test
    void everyPartReachedAndMeetingWhereItIsJoinedAndOfAKind() {
        assertEquals(List.of(), made.problems(1e-6));
        assertEquals(List.of(), made.placed().keySet().stream().filter(p -> p.part().kind().isEmpty()).toList());
    }

    /** What is inside the engine its own tests see to. */
    @Test
    void nothingWhereSomethingElseIs() {
        assertEquals(List.of(), new Overlapping(driven.platform(), made, FINE).found(NONE).stream()
                .filter(p -> !inside(p.one().said()) || !inside(p.other().said()))
                .map(p -> p.one().said() + " in " + p.other().said() + ": " + p.volume()).toList());
    }

    private boolean inside(final String name) {
        return name.startsWith("Pushrod V8 ") && !name.endsWith("oil pan");
    }

    /** The engine, the gearbox, the transfer case and the exhaust, as one body on its rubbers. */
    private boolean rocks(final String name) {
        return name.equals("gearbox") || name.equals("transfer case") || exhaust(name) || name.endsWith("oil pan")
                || turnedByIt(name) || name.equals("Pushrod V8 block") || name.startsWith("Pushrod V8 cylinder head");
    }

    /** What is on its front. */
    private boolean turnedByIt(final String name) {
        return !name.contains("rubber") && Stream.of("pulley", "belt", "alternator", "compressor", "steering pump",
                "water pump", "fan clutch", "cooling fan").anyMatch(name::contains);
    }

    private boolean exhaust(final String name) {
        return !inside(name) && Stream.of("exhaust manifold", "downpipe", "exhaust silencer", "exhaust tailpipe")
                .anyMatch(name::contains);
    }

    /** What it is held by gives with it, and its shafts slide in their splines. */
    private boolean gives(final String name) {
        return name.contains("rubber") || name.contains("engine mount") || name.endsWith("radiator hose")
                || name.equals("gearbox mount") || name.equals(RearDrive.SHAFT) || name.equals(HeavyFrontDrive.SHAFT);
    }

    @ParameterizedTest
    @CsvSource({"1,0,0", "-1,0,0", "0,1,0", "0,-1,0", "0,0,1", "0,0,-1"})
    void clearOfItsFrameAndItsAxlesThoughItRocks(final double x, final double y, final double z) {
        final Moved by = new Moved(p -> p.plus(new Vec3(x, y, z).times(ROCKS)));
        assertEquals(List.of(), named(this::rocks).flatMap(n -> met(n, moved(standing.get(n), by),
                other -> !rocks(other) && !inside(other) && !gives(other))).sorted().toList());
    }

    /** Its springs' whole travel, both wheels alike and leaning each way. */
    @ParameterizedTest
    @CsvSource({"10,10", "-10,-10", "8,-8", "-8,8"})
    void clearOfItsAxlesWhereverTheyAre(final double left, final double right) {
        final RollingFrame rolling = driven.rolling();
        assertEquals(List.of(), Stream.concat(met(rolling.frontPosed(left, right)),
                met(rolling.rear().posed(left, right))).sorted().toList());
        final Mesh shaft = driven.drive().shaft().mesh(rolling.rear().flange(left, right));
        assertEquals(List.of(), met(RearDrive.SHAFT, shaft, n -> !n.equals("rear pinion") && !inside(n)).toList());
    }

    private Stream<String> met(final Posture posture) {
        return posture.parts().entrySet().parallelStream().flatMap(e -> met(e.getKey(), moved(e.getValue().form()
                .orElseGet(() -> standing.get(e.getKey())), e.getValue().moved()), n -> rocks(n)
                || n.contains("engine mount") || n.contains("crossmember") || n.contains("exhaust hook")
                || n.contains("fuel tank")));
    }

    /** At 160 km/h, more than such a truck is let go, on tyres 79.9 cm high, its axle geared 3.73 to 1. */
    @Test
    void itsShaftHeldBentAlikeAndFarFromWhirling() {
        final var shaft = driven.drive().shaft();
        for (int up = -10; up <= 10; up++) {
            final Flange now = driven.rolling().rear().flange(up);
            final double[] bent = shaft.bent(now);
            assertTrue(Math.abs(shaft.slid(now)) < 3, "in its splines: " + shaft.slid(now));
            assertEquals(bent[0], bent[1], 1, "bent alike at " + up);
            assertTrue(bent[0] < 12, "bent " + bent[0]);
        }
        assertTrue(shaft.whirls() > 1.15 * 160 / 3.6 / (Math.PI * 0.799) * 60 * 3.73, "whirls at " + shaft.whirls());
    }

    /** One pipe from each bank, the left one longer for crossing under; out behind the wheel, clear of the ground. */
    @Test
    void itsExhaustAsLongAsItsTruck() {
        final HeavyPipes.Lengths is = new HeavyExhaust(driven.engine()).pipes().lengths();
        assertEquals(119, is.right(), 2);
        assertEquals(154, is.left(), 2);
        assertEquals(370, is.tail(), 4);
        assertEquals(0.044, is.room(), 0.001);
        final Mesh tail = standing.get(HeavyExhaust.TAIL);
        assertTrue(tail.points().stream().mapToDouble(Vec3::y).min().orElseThrow() > 24.5, "no lower than its axles");
        assertTrue(tail.points().stream().mapToDouble(Vec3::x).max().orElseThrow() < 98, "no wider than its tyres");
    }

    private Stream<String> named(final Predicate<String> which) {
        return standing.keySet().parallelStream().filter(which);
    }

    /** Which of those {@code with} {@code mesh} is in. */
    private Stream<String> met(final String name, final Mesh mesh, final Predicate<String> with) {
        return standing.keySet().stream().filter(n -> !n.equals(name)).filter(with)
                .filter(n -> new Shared(mesh, standing.get(n), FINE).volume() > NONE).map(n -> name + " in " + n);
    }
}
