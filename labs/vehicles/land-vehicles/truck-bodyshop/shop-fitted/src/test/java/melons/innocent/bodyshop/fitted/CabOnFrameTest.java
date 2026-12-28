package melons.innocent.bodyshop.fitted;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.CabParts;
import melons.innocent.bodyshop.spec.CabStance;
import melons.innocent.bodyshop.spec.SafetyCell;
import melons.innocent.frame.truck.TruckChassis;
import melons.innocent.frame.truck.model.TruckLadder;
import melons.innocent.frame.truck.spec.CabKind;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.frame.truck.spec.TruckKind;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Platform;
import melons.innocent.parts.core.Shared;
import melons.innocent.parts.core.Side;
import melons.innocent.parts.core.Weighing;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A cab's safety cell on a truck's frame, a tractor's and a rigid one's: every part of its mounts closed; all reached,
 * the cell where its front mounts and its rear ones both have it; none of it in another; its springs pressed no harder
 * than a truck's air is; and of a whole truck nothing in its way, nor in its
 * mounts'.
 */
@Tag("slow")
class CabOnFrameTest {

    private static final double FINE = 0.3;
    private static final double NONE = 0.1;
    /** What a finished cab and two in it weigh, about, in kilograms, and how much of that is behind. */
    private static final double CAB = 1_100;
    private static final double BEHIND = 0.55;

    @ParameterizedTest
    @EnumSource(TruckKind.class)
    void allReachedAndTheCellHeldAtBothItsEnds(final TruckKind kind) {
        final TruckFrame frame = new TruckFrame(kind);
        final CabOnFrame fitted = new CabOnFrame(frame);
        final Platform platform = fitted.joined(new TruckLadder(frame).platform());
        assertEquals(List.of(), platform.problems());
        final Assembled made = fitted.assembled();
        assertEquals(List.of(), made.problems(1e-6));
        assertEquals(new TruckLadder(frame).assembled().placed().size() + 45 + 14, made.placed().size(),
                "the cell, its four sheets in front and seven more a side");
        final double low = made.placed().entrySet().stream().filter(e -> e.getKey().part().is(new CabParts.FloorRail()))
                .flatMap(e -> e.getKey().shape().form().points().stream().map(p -> p.y() + e.getValue().y()))
                .mapToDouble(y -> y).min().orElseThrow();
        assertEquals(new CabStance().under(), low, 1e-6);
    }

    @ParameterizedTest
    @EnumSource(TruckKind.class)
    void nothingInAnythingElseOnTheBareFrame(final TruckKind kind) {
        final CabOnFrame fitted = new CabOnFrame(new TruckFrame(kind));
        final Assembled made = fitted.assembled();
        final List<PartAt> right = made.placed().keySet().stream().filter(p -> p.side() != Side.LEFT).toList();
        final List<PartAt> its = right.stream().filter(this::ofTheCab).toList();
        assertEquals(List.of(), its.parallelStream().flatMap(a -> right.stream()
                .filter(b -> !ofTheCab(b) || right.indexOf(b) > right.indexOf(a)).filter(b -> both(made, a, b) > NONE)
                .map(b -> a.said() + " in " + b.said())).toList());
    }

    @ParameterizedTest
    @EnumSource(TruckKind.class)
    void nothingOfAWholeTruckInItsWay(final TruckKind kind) {
        final TruckChassis.Made truck = new TruckChassis(kind).made();
        final Assembled made = new CabOnFrame(truck.frame()).on(truck.platform());
        final Predicate<PartAt> mount = p -> p.part().name().startsWith("cab ")
                || p.part().name().endsWith(" cab bracket");
        final List<PartAt> mounts = made.placed().keySet().stream().filter(mount).toList();
        assertEquals(18, mounts.size());
        final List<PartAt> all = made.placed().keySet().stream().filter(mount.or(this::ofTheCab)).toList();
        assertTrue(all.size() > 50, "its cell too: " + all.size());
        assertEquals(List.of(), all.parallelStream().flatMap(a -> made.placed().keySet().stream()
                .filter(b -> !mount.test(b) && !ofTheCab(b)).filter(b -> both(made, a, b) > NONE)
                .map(b -> a.said() + " in " + b.said())).toList());
    }

    @Test
    void everyFormOfItsMountsClosed() {
        final TruckFrame frame = new TruckFrame();
        final FrontMount front = new FrontMount(frame, new CabStance());
        final RearMount rear = new RearMount(frame, new CabStance(), new SafetyCell());
        Stream.concat(Stream.of(front.mount().round().form(), front.foot().form(), rear.piston().form(),
                rear.bellows().form()), rear.seat(0.8, 123.7).stream()).forEach(form -> {
                    new Closed(form).checked();
                    assertTrue(new Weighing().volume(form) > 0, "facing out");
                });
    }

    /** The published bolt is 65 mm long. */
    @Test
    void itsBoltAsLongAsPublishedAndItsAirPressedNoHarderThanATrucksIs() {
        assertEquals(6.5, new FrontMount(new TruckFrame(), new CabStance()).mount().bolted(), 0.2);
        final double bar = new RearMount(new TruckFrame(), new CabStance(), new SafetyCell())
                .pressure(CAB * BEHIND * 9.81 / 2);
        assertTrue(bar > 1 && bar < 6, "pressed to " + bar);
    }

    /** A sleeper cab, its springs inside the rails: reached, and nothing of the tractor in it or in its mounts. */
    @Test
    void aSleeperOnATractor() {
        final TruckFrame frame = new TruckFrame().carrying(CabKind.SLEEPER);
        final Assembled made = new CabOnFrame(frame).on(new TruckChassis(frame).made().platform());
        assertEquals(List.of(), made.problems(1e-6));
        final Predicate<PartAt> its = p -> ofTheCab(p) || p.part().name().endsWith(" cab bracket");
        final List<PartAt> all = made.placed().keySet().stream().toList();
        assertEquals(List.of(), all.parallelStream().filter(its).flatMap(a -> all.stream()
                .filter(b -> !its.test(b) || all.indexOf(b) > all.indexOf(a)).filter(b -> both(made, a, b) > NONE)
                .map(b -> a.said() + " in " + b.said())).toList());
    }

    private boolean ofTheCab(final PartAt part) {
        return part.part().name().startsWith("cab ") || part.part().kind().map(k -> k.parent().getClass()
                .getEnclosingClass() == CabParts.class).orElse(false);
    }

    private double both(final Assembled made, final PartAt a, final PartAt b) {
        return new Shared(form(made, a), form(made, b), FINE).volume();
    }

    private Mesh form(final Assembled made, final PartAt part) {
        final Vec3 at = made.at(part);
        final Mesh form = part.shape().form();
        return new Mesh(form.points().stream().map(p -> p.plus(at)).toList(), form.facings(), form.corners(),
                form.ons());
    }
}
