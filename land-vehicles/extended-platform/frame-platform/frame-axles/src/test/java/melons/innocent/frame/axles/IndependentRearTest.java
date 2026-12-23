package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.rear.AirSpring;
import melons.innocent.extended.rear.CoilSpring;
import melons.innocent.extended.rear.FinalDrive;
import melons.innocent.extended.rear.RearSpring;
import melons.innocent.extended.rear.RearSprings;
import melons.innocent.extended.travel.FiveLinkTravel;
import melons.innocent.extended.travel.Moved;
import melons.innocent.extended.travel.Tipped;
import melons.innocent.frame.spec.PickupFrame;
import melons.innocent.glm.core.Assembled;
import melons.innocent.glm.core.Connection;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Joining;
import melons.innocent.glm.core.Shared;
import melons.innocent.glm.core.Side;
import melons.innocent.vehiclelab.forms.Shapes;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The independent rear axle on the pickup's frame: every part reached and meeting where it is joined, its tyres on the
 * ground; its wheel keeping its toe as it goes up and down, each link as long as it was; and nothing where something
 * else is but what is fitted into it, standing or with the wheel up or down.
 */
class IndependentRearTest {

    private static final Set<String> CARRIED = Set.of("rear wheel carrier", "rear hub", "rear brake shield",
            "rear brake disc", "rear brake caliper", ParkingBrake.NAME, "rear wheel", "rear tyre");
    /** What is fitted into what: each pair of parts that may take up the same room, and how much of it. */
    private static final Map<String, Double> FITTED = Map.ofEntries(
            Map.entry("rear hub in rear wheel", 40.0), Map.entry("rear hub in rear wheel carrier", 165.0),
            Map.entry("rear brake caliper in rear wheel carrier", 15.0),
            Map.entry("rear damper in rear spring link", 40.0),
            Map.entry("rear spring link in rear spring link ball joint", 21.0),
            Map.entry("rear spring link ball joint in rear wheel carrier", 16.0),
            Map.entry("rear toe link in rear wheel carrier", 0.3),
            Map.entry("rear upper front link in rear wheel carrier", 0.3),
            Map.entry("rear spring link in spring link clevis", 5.0),
            Map.entry("rear upper front link in upper front link clevis", 0.2),
            Map.entry("rear air spring in rear spring link", 3.0),
            Map.entry("rear differential in tube cross member", 14.0));
    private static final double FINE = 0.25;

    private final PickupFrame frame = new PickupFrame();
    private final IndependentPoints points = new IndependentPoints(frame);
    private final Assembled made = new RollingFrame(frame).assembled();
    private final Map<String, Mesh> right = right(made);

    private Map<String, Mesh> right(final Assembled made) {
        final Map<String, Mesh> all = new TreeMap<>();
        made.placed().forEach((p, at) -> {
            final boolean near = at.z() < -200 || p.part().name().contains("rear");
            if (p.side() != Side.LEFT && near && !p.part().name().startsWith("front ") || p.part().group()
                    == Group.SUBFRAMES && p.side() != Side.LEFT) {
                all.put(p.part().name(), moved(p.shape().form(), new Mat4(at)));
            }
        });
        return all;
    }

    @Test
    void everyPartReachedAndMeetingWhereItIsJoined() {
        assertEquals(List.of(), made.problems(1e-6));
        final Mesh tyre = right.get("rear tyre");
        assertEquals(0, tyre.points().stream().mapToDouble(Vec3::y).min().orElseThrow(), 0.01);
        assertEquals(187, tyre.points().stream().mapToDouble(Vec3::x).min().orElseThrow()
                + tyre.points().stream().mapToDouble(Vec3::x).max().orElseThrow(), 0.05);
    }

    @Test
    void eachPieceOfItsSubframeInWhatItIsWeldedTo() {
        final List<Connection> welds = new RollingFrame(frame).platform().connections().stream()
                .filter(c -> c.joining() == Joining.WELDED && c.carried().group() == Group.SUBFRAMES).toList();
        assertEquals(11, welds.size());
        assertEquals(List.of("pressed cross member to differential rear mount sleeve: 0"),
                welds.stream().map(c -> c.carrier().name() + " to " + c.carried().name() + ": "
                + Math.round(new Shared(right.get(c.carrier().name()), right.get(c.carried().name()), FINE).volume()))
                .filter(s -> s.endsWith(": 0")).toList(), "that one in a hole as big as it is round");
    }

    @Test
    void onAirAsOnCoilsAllButTheSpringTheSame() {
        final Assembled air = new RollingFrame(frame, new AirSpring()).assembled();
        assertEquals(List.of(), air.problems(1e-6));
        final Map<String, Mesh> other = right(air);
        assertTrue(other.containsKey("rear air spring") && right.containsKey("rear coil spring"));
        final Set<String> rest = new TreeSet<>(right.keySet());
        rest.remove("rear coil spring");
        final Set<String> others = new TreeSet<>(other.keySet());
        others.remove("rear air spring");
        assertEquals(rest, others);
    }

    /** Half a pickup's rear on each, 450 kg, the spring half way along its link: about six centimetres down. */
    @Test
    void itsCoilStiffEnoughForAPickup() {
        assertEquals(152, new CoilSpring().stiffness(), 2);
        final FiveLinkTravel travel = new FiveLinkTravel(points);
        final double share = (travel.at(-1).spring() - travel.at(1).spring()) / 2;
        final double down = 450 * 9.81 / share / new CoilSpring().stiffness();
        assertTrue(down > 40 && down < 80, down + " mm shorter than with nothing on it");
    }

    @Test
    void itsWheelKeepsItsToeAndLeansInAsItGoesUp() {
        final FiveLinkTravel travel = new FiveLinkTravel(points);
        for (int up = -10; up <= 10; up++) {
            assertEquals(0, travel.at(up).turned(), 0.1, "with the wheel " + up + " up");
        }
        assertEquals(0, travel.at(0).leaned(), 1e-9);
        assertTrue(travel.at(10).leaned() > 0.5 && travel.at(10).leaned() < 4, "in " + travel.at(10).leaned());
        assertTrue(travel.at(-10).leaned() > -4, "out " + travel.at(-10).leaned());
    }

    @Test
    void eachLinkAsLongAsItWasAndMeetingItsCarrier() {
        final FiveLinkTravel.Pose pose = new FiveLinkTravel(points).at(8);
        final Moved toe = pose.links().get("toe link");
        assertEquals(0, toe.of(points.toeInner()).minus(points.toeInner()).length(), 1e-9);
        assertEquals(0, toe.of(points.toeOuter()).minus(pose.wheel().of(points.toeOuter())).length(), 1e-6);
        assertEquals(8, pose.wheel().of(points.wheel()).y() - points.wheel().y(), 1e-9);
    }

    @ParameterizedTest
    @CsvSource({"-10,air", "-5,air", "0,air", "5,air", "10,air", "-10,coil", "-5,coil", "0,coil", "5,coil", "10,coil"})
    void clearOfEverythingWithTheWheelUpAndDown(final double up, final String kind) {
        final Map<String, Mesh> now = posed(up, kind.equals("air") ? new AirSpring() : new CoilSpring());
        final List<String> names = List.copyOf(now.keySet());
        assertEquals(List.of(), IntStream.range(0, names.size()).parallel().boxed()
                .flatMap(i -> IntStream.range(i + 1, names.size()).mapToObj(j -> met(now, names.get(i),
                        names.get(j)))).filter(Objects::nonNull).toList());
    }

    private DamperStop stop(final RearSpring spring) {
        return new DamperStop(points, new RearSprings(points, spring, new Shapes(24)));
    }

    @Test
    void itsStopsSqueezedOnlyAtTheEndOfTheTravel() {
        final FiveLinkTravel travel = new FiveLinkTravel(points);
        for (int up = -10; up <= 10; up++) {
            final double out = stop(new CoilSpring()).squeezed(
                    travel.at(up).links().get("spring link").of(points.damperFoot()));
            assertTrue(up < 8 ? out == 0 : up < 10 || out > 0.2 && out < 0.5, "at " + up + " squeezed by " + out);
        }
    }

    /** Every part near the rear axle on {@code spring}, where it is with the wheel {@code up}. */
    private Map<String, Mesh> posed(final double up, final RearSpring spring) {
        final FiveLinkTravel.Pose pose = new FiveLinkTravel(points).at(up);
        final Shapes shapes = new Shapes(24);
        final Map<String, Mesh> now = new TreeMap<>(right);
        CARRIED.forEach(n -> now.computeIfPresent(n, (k, m) -> moved(m, pose.wheel().placing())));
        pose.links().forEach((n, by) -> now.computeIfPresent("rear " + n, (k, m) -> moved(m, by.placing())));
        final Moved carrying = pose.links().get("spring link");
        now.computeIfPresent("rear spring link ball joint", (k, m) -> moved(m, carrying.placing()));
        now.keySet().removeIf(n -> n.equals("rear coil spring"));
        now.put("rear " + spring.called(), spring.between(carrying.of(points.springSeat()),
                carrying.turned(new RearSprings(points, spring, shapes).square()), points.springTop(), shapes));
        final Vec3 on = carrying.of(points.damperFoot()).minus(points.damperFoot());
        final Moved tipped = new Tipped(points.damperFoot(), points.damperTop(), points.damperTop().minus(on)).moved();
        now.computeIfPresent("rear damper", (k, m) -> moved(m, new Moved(p -> tipped.of(p).plus(on)).placing()));
        now.put(DamperStop.NAME, stop(spring).with(points.damperFoot().plus(on)));
        now.put("rear half shaft", new FinalDrive(points, points.run(), shapes).halfShaft().to(
                pose.wheel().of(points.hub()), pose.wheel().right()));
        return now;
    }

    /** Whether it is a piece of the subframe, all of which is welded together. */
    private boolean welded(final String name) {
        return made.placed().keySet().stream().anyMatch(p -> p.part().name().equals(name)
                && p.part().group() == Group.SUBFRAMES);
    }

    private String met(final Map<String, Mesh> now, final String a, final String b) {
        final double both = new Shared(now.get(a), now.get(b), FINE).volume();
        return both < Math.max(0.05, FITTED.getOrDefault(a + " in " + b, 0.0)) || welded(a) && welded(b) ? null
                : a + " in " + b + ": " + Math.round(both * 10) / 10.0;
    }

    private Mesh moved(final Mesh mesh, final Mat4 to) {
        return new Merged(List.of(new Merged.Placed(mesh, to))).mesh();
    }
}
