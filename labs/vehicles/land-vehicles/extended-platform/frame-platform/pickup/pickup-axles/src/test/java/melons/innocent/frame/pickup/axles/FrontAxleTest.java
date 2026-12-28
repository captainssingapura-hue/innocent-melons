package melons.innocent.frame.pickup.axles;

import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Shared;
import melons.innocent.parts.core.Side;
import melons.innocent.parts.moving.Hinge;
import melons.innocent.parts.moving.Moved;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The front axle on the pickup's frame: every part reached and meeting where it is joined, its tyres on the ground as
 * far apart as they should be, its disc the size it is said to be; and nothing where something else is but what is
 * fitted into it, standing or with the wheel up, down and turned.
 */
class FrontAxleTest {

    private static final Set<String> TURNED = Set.of("front wheel carrier", "front hub", "front brake shield",
            "front brake disc", "front brake caliper", "front wheel", "front tyre");
    private static final Set<String> SPRUNG = Set.of("front damper", "front coil spring");
    private static final double FINE = 0.25;

    private final FrontPoints points = new FrontPoints(new PickupFrame());
    private final Assembled made = new RollingFrame(new PickupFrame()).assembled();
    private final Map<String, Mesh> right = right();

    private Map<String, Mesh> right() {
        final Map<String, Mesh> all = new HashMap<>();
        made.placed().forEach((p, at) -> {
            if (p.side() != Side.LEFT) {
                all.put(p.part().name(), moved(p.shape().form(), new Mat4(at)));
            }
        });
        return all;
    }

    @Test
    void everyPartReachedAndMeetingWhereItIsJoined() {
        assertEquals(List.of(), made.problems(1e-6));
        final long axle = made.placed().keySet().stream().filter(p -> p.part().group() != Group.FRAME
                && !p.part().name().startsWith("rear ") && p.part().group() != Group.SUBFRAMES).count();
        assertEquals(37, axle, "seventeen a side, the steering gear, the anti-roll bar and its rubbers");
    }

    @Test
    void itsTyresOnTheGroundAndItsDiscAsBigAsSaid() {
        final Mesh tyre = right.get("front tyre");
        assertEquals(0, tyre.points().stream().mapToDouble(Vec3::y).min().orElseThrow(), 0.01);
        assertEquals(188, tyre.points().stream().mapToDouble(Vec3::x).min().orElseThrow()
                + tyre.points().stream().mapToDouble(Vec3::x).max().orElseThrow(), 0.05);
        final Mesh disc = right.get("front brake disc");
        assertEquals(35, disc.points().stream().mapToDouble(Vec3::y).max().orElseThrow()
                - disc.points().stream().mapToDouble(Vec3::y).min().orElseThrow(), 0.05);
    }

    @Test
    void nothingInTheFrameItIsUnder() {
        final List<String> frame = named(true);
        assertEquals(List.of(), named(false).parallelStream().flatMap(a -> frame.stream()
                .map(f -> met(a, right.get(a), f, right.get(f)))).filter(Objects::nonNull).toList());
    }

    @ParameterizedTest
    @CsvSource({"0,0", "0,6", "0,-6", "10,0", "10,6", "10,-6", "-10,0", "-10,6", "-10,-6"})
    void clearOfEverythingWithTheWheelUpDownAndTurned(final double up, final double rack) {
        final FrontTravel.Pose pose = new FrontTravel(points).at(up, rack);
        final Map<String, Mesh> now = new HashMap<>(right);
        TURNED.forEach(n -> now.computeIfPresent(n, (k, m) -> moved(m, pose.wheel().placing())));
        now.computeIfPresent("front lower wishbone", (k, m) -> moved(m, pose.lower().placing()));
        now.computeIfPresent("front upper wishbone", (k, m) -> moved(m, pose.upper().placing()));
        final Mat4 leaned = damper(pose).placing();
        SPRUNG.forEach(n -> now.computeIfPresent(n, (k, m) -> moved(m, leaned)));
        final List<String> frame = named(true);
        final Stream<String[]> pairs = Stream.concat(TURNED.stream().flatMap(t -> Stream.concat(frame.stream(),
                        Stream.concat(SPRUNG.stream(), Stream.of("steering gear"))).map(o -> new String[] {t, o})),
                Stream.of(new String[] {"front tyre", "front lower wishbone"}, new String[] {"front tyre",
                        "front upper wishbone"}, new String[] {"front wheel", "front lower wishbone"},
                        new String[] {"front upper wishbone", "front coil spring"},
                        new String[] {"front lower wishbone", "right"}));
        final List<String[]> arms = frame.stream().flatMap(f -> Stream.of("front lower wishbone",
                "front upper wishbone").map(w -> new String[] {w, f})).toList();
        assertEquals(List.of(), Stream.concat(pairs.filter(p -> now.containsKey(p[1])), arms.stream()).toList()
                .parallelStream().map(p -> met(p[0], now.get(p[0]), p[1], now.get(p[1]))).filter(Objects::nonNull)
                .toList());
    }

    @Test
    void whatLooksForItFindsIt() {
        final double fork = new Shared(right.get("front hub"), right.get("front wheel carrier"), FINE).volume();
        assertTrue(fork > 50, "the hub is in its bearing: " + fork);
    }

    /** The damper and its coil, on their foot, turned to where their top is now. */
    private Moved damper(final FrontTravel.Pose pose) {
        final Vec3 foot = pose.lower().of(points.damperFoot());
        final Vec3 was = points.damperTop().minus(points.damperFoot()).unit();
        final Vec3 way = points.damperTop().minus(foot).unit();
        final Vec3 about = was.cross(way);
        if (about.length() < 1e-9) {
            return new Moved(p -> p.minus(points.damperFoot()).plus(foot));
        }
        final Hinge tip = new Hinge(new Vec3(0, 0, 0), about.unit());
        return new Moved(p -> tip.turned(p.minus(points.damperFoot()), Math.asin(about.length())).plus(foot));
    }

    private List<String> named(final boolean frame) {
        return made.placed().keySet().stream().filter(p -> p.side() != Side.LEFT)
                .filter(p -> frame || p.part().name().startsWith("front ") || p.part().group() == Group.STEERING)
                .filter(p -> (p.part().group() == Group.FRAME) == frame).map(PartAt::part).map(p -> p.name()).toList();
    }

    @Test
    void aFormPlacedByItIsWhereEachOfItsPlacesHasGot() {
        final Moved pose = new FrontTravel(points).at(7, 4).wheel();
        final Mesh hub = right.get("front hub");
        final Mesh there = moved(hub, pose.placing());
        for (int k = 0; k < hub.points().size(); k++) {
            assertEquals(0, pose.of(hub.points().get(k)).minus(there.points().get(k)).length(), 1e-9);
        }
    }

    private String met(final String a, final Mesh one, final String b, final Mesh other) {
        final double both = new Shared(one, other, FINE).volume();
        return both == 0 ? null : a + " in " + b + ": " + Math.round(both * 100) / 100.0;
    }

    private Mesh moved(final Mesh mesh, final Mat4 to) {
        return new Merged(List.of(new Merged.Placed(mesh, to))).mesh();
    }
}
