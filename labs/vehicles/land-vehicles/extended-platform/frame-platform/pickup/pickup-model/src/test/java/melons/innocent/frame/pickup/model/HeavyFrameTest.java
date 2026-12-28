package melons.innocent.frame.pickup.model;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.pickup.spec.BoltHanger;
import melons.innocent.frame.pickup.spec.FrameSize;
import melons.innocent.frame.pickup.spec.LeafMounts;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.frame.spec.Crossmember;
import melons.innocent.frame.spec.Thicknesses;
import melons.innocent.parts.checks.Closed;
import melons.innocent.parts.checks.Overlap;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Side;
import melons.innocent.parts.core.Weighing;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The heavy pickup's frame, made of the same parts as the light one's: each rail and crossmember closed everywhere;
 * all put together and meeting; no steel of one part where another's is, however thick; and its springs' front eyes
 * hung from under the rails.
 */
class HeavyFrameTest {

    /**
     * How deep a crossmember may be in a rail it is welded or bolted against: both are drawn in short straight pieces,
     * and here the rail's side curves.
     */
    private static final Vec3 TOUCHING = new Vec3(0.02, 0, 0);

    private final PickupFrame frame = new PickupFrame(FrameSize.HEAVY);

    private PickupFrame frame(final double thick) {
        return new PickupFrame(frame.wheelbase(), frame.ground(), frame.pressed(), new Thicknesses(thick),
                frame.kind(), frame.size());
    }

    @Test
    void eachRailAndEachCrossmemberClosedEverywhere() {
        for (final Box box : List.of(new FrontRail(frame).rail().box(), new MiddleRail(frame).box(),
                new RearRail(frame).rail().box())) {
            Stream.of(box.outside(), box.inside(), box.weld(1), box.weld(-1)).forEach(m -> new Closed(m).checked());
        }
        assertEquals(7, frame.crossmembers().size(), "as many as are seen from above");
        for (final Crossmember c : frame.crossmembers()) {
            new Crossbar(frame, c).meshes().forEach(m -> new Closed(m).checked());
        }
    }

    @Test
    void putTogetherEveryPartReachedAndMeetingWhereItIsJoined() {
        final Assembled made = new FrameSoFar(frame).assembled();
        assertEquals(List.of(), new FrameSoFar(frame).platform().problems());
        assertEquals(List.of(), made.problems(1e-9));
        assertEquals(35, made.placed().size(), "six rails, seven across, eight mounts a side, one on the left, "
                + "two hangers for the tank and three hooks");
        assertTrue(made.placed().keySet().stream().allMatch(p -> p.part().kind().isPresent()));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.1, 0.35, 0.6, 1.2})
    void noSteelOfOneWhereAnothersIs(final double thick) {
        final Map<PartAt, Vec3> placed = new FrameSoFar(frame(thick)).assembled().placed();
        final List<PartAt> parts = new ArrayList<>(placed.keySet());
        parts.removeIf(p -> p.side() == Side.LEFT);
        final List<String> wrong = IntStream.range(0, parts.size()).parallel().boxed()
                .flatMap(i -> IntStream.range(i + 1, parts.size()).mapToObj(j -> {
                    final PartAt a = parts.get(i);
                    final PartAt b = parts.get(j);
                    final int both = new Overlap(a, stands(placed, a), b, stands(placed, b)).places();
                    return both == 0 ? null : a.said() + " in " + b.said() + ": " + both;
                }).filter(Objects::nonNull)).toList();
        assertEquals(List.of(), wrong);
    }

    private Vec3 stands(final Map<PartAt, Vec3> placed, final PartAt part) {
        return part.side() == Side.MIDDLE ? placed.get(part) : placed.get(part).plus(TOUCHING);
    }

    /** Each as heavy as its plates; and none of the front one's anywhere over the rail's bottom. */
    @ParameterizedTest
    @ValueSource(doubles = {0.1, 0.35, 0.6, 1.2})
    void itsHangersOfAsMuchSteelAsTheirPlatesAndTheFrontOneUnderTheRail(final double thick) {
        final PickupFrame made = frame(thick);
        final LeafMounts mounts = made.rearSuspension().leaves();
        for (final BoltHanger is : List.of(mounts.front(), mounts.back(), mounts.damper())) {
            final double plates = new Weighing().volume(new Hanger(made, is).form()) / thick;
            assertTrue(plates > 2 * is.wide() * is.over() * 0.8 && plates < 420, is.name() + ": " + plates);
        }
        final Hanger front = new Hanger(made, mounts.front());
        front.form().points().forEach(p -> assertTrue(p.y() + front.at().y()
                < made.upright().at(p.z() + front.at().z()).near(), "under the rail at " + p));
    }
}
