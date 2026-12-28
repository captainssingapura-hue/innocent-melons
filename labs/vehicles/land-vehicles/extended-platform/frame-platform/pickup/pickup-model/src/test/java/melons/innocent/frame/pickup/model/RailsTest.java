package melons.innocent.frame.pickup.model;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.model.Section;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.frame.spec.Thicknesses;
import melons.innocent.parts.checks.Closed;
import melons.innocent.parts.checks.CutAcross;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Weighing;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The three rails of a side: each closed everywhere; the bent ones of as much steel as their sheet has, worked out apart
 * from how they are drawn; standing end in mouth, no steel of one where another's is, however thick each is; and all of
 * them as far apart and as high as the frame's figures.
 */
class RailsTest {

    private final PickupFrame frame = new PickupFrame();
    private final List<Leaf<?>> kinds = List.of(new FrameParts.FrontRail(), new FrameParts.MiddleRail(),
            new FrameParts.RearRail());

    @Test
    void eachPieceOfEachClosedEverywhere() {
        for (final Box box : List.of(new FrontRail(frame).rail().box(), new MiddleRail(frame).box(),
                new RearRail(frame).rail().box())) {
            for (final Mesh mesh : List.of(box.outside(), box.inside(), box.weld(1), box.weld(-1))) {
                new Closed(mesh).checked();
            }
        }
    }

    @Test
    void theBentOnesOfAsMuchSteelAsTheirSheetHas() {
        for (final EndRail rail : List.of(new FrontRail(frame).rail(), new RearRail(frame).rail())) {
            final Box box = rail.box();
            final double sheet = sheet(box);
            final double form = new Weighing().volume(box.form());
            assertEquals(1, form / sheet, 0.006, rail.name() + ": " + form + " of " + sheet);
        }
    }

    @Test
    void endInMouthNoSteelWhereAnothersIsHoweverThickEach() {
        for (final double end : new double[] {Thicknesses.THINNEST, 0.35, 0.5, Thicknesses.THICKEST}) {
            for (final double middle : new double[] {Thicknesses.THINNEST, 0.35, 0.5, Thicknesses.THICKEST}) {
                final PickupFrame made = frame.thickened(kinds.getFirst(), end).thickened(kinds.getLast(), end)
                        .thickened(kinds.get(1), middle);
                final Mesh rail = new MiddleRail(made).part().form();
                final Mesh front = new FrontRail(made).part().form();
                final Mesh rear = new RearRail(made).part().form();
                final double back = made.middle().length();
                assertEquals(0, shared(rail, front, new Vec3(0, 0, 0), -5), end + " over " + middle + ", ahead");
                assertEquals(0, shared(rail, rear, new Vec3(0, 0, -back), 5 - back), end + " over " + middle
                        + ", behind");
            }
        }
    }

    @Test
    void theirEndsMeetingAndAsFarApartAndAsHighAsTheFramesFigures() {
        final Map<PartAt, Vec3> placed = new FrameSoFar(frame).assembled().placed();
        assertEquals(6, placed.keySet().stream().filter(p -> p.part().is(new FrameParts.Rails())).count());
        final Map<String, Vec3> at = new HashMap<>();
        placed.forEach((part, where) -> part.shape().points().forEach(p -> at.put(part.said() + ", " + p.name(),
                p.at().plus(where))));
        for (final String side : List.of("right ", "left ")) {
            same(at.get(side + "front rail, middle rail lap"), at.get(side + "middle rail, front lap"));
            same(at.get(side + "rear rail, middle rail lap"), at.get(side + "middle rail, rear lap"));
        }
        assertEquals(95.8, across(at, "front rail, front body mount"), 0.1, "at the front, over all");
        assertEquals(121.2, across(at, "middle rail, middle cab mount"), 1e-6, "under the cab");
        assertEquals(97.2, across(at, "rear rail, rear bed mount"), 1e-6, "at the rear, as published");
        assertEquals(77.6 + 89 + 369.4, at.get("right front rail, bumper bracket").z()
                - at.get("right rear rail, bumper bracket").z(), 1e-9, "from end to end");
    }

    @Test
    void bothSidesInTheFramesWeightAndEachKindsThicknessItsOwn() {
        final Weighing weighing = new Weighing();
        final double all = new FrameSoFar(frame).assembled().placed().keySet().stream().map(PartAt::part)
                .filter(p -> p.is(new FrameParts.Rails())).mapToDouble(weighing::kilograms).sum();
        double one = 0;
        for (final Part part : List.of(new FrontRail(frame).part(), new MiddleRail(frame).part(),
                new RearRail(frame).part())) {
            assertTrue(part.is(new FrameParts.Rails()));
            one += weighing.kilograms(part);
        }
        assertEquals(2 * one, all, 1e-9);
        final PickupFrame thinner = frame.thickened(kinds.getFirst(), 0.35);
        final double front = weighing.kilograms(new FrontRail(frame).part());
        assertEquals(0.7, weighing.kilograms(new FrontRail(thinner).part()) / front, 0.02);
        assertEquals(weighing.kilograms(new RearRail(frame).part()), weighing.kilograms(new RearRail(thinner).part()));
    }

    /** What two channels and two welds hold, added up along: each sheet's own length across by its thickness. */
    private double sheet(final Box box) {
        final double t = box.thick();
        final double bent = Math.PI / 2 * (box.pressed().bend() + t / 2);
        final double round = box.pressed().bend() + t;
        double held = 0;
        final int steps = 20_000;
        final double step = (box.run().first() - box.run().last()) / steps;
        for (int k = 0; k < steps; k++) {
            final double along = box.run().first() - (k + 0.5) * step;
            final Section here = box.run().at(along);
            final Section steep = box.run().steep(along);
            final double high = here.top() - here.bottom();
            final double sides = (high - 2 * round) * Math.hypot(1, steep.outer())
                    + (high - 2 * t - 2 * round) * Math.hypot(1, steep.inner());
            final double flat = here.wide() + box.pressed().lap() - 2 * round;
            final double flats = flat * (Math.hypot(1, steep.top()) + Math.hypot(1, steep.bottom()));
            held += step * (t * (sides + flats + 4 * bent) + 2 * Math.PI * t * t / 4);
        }
        for (final List<Box.Punched> side : List.of(box.outer(), box.inner())) {
            for (final Box.Punched h : side) {
                held -= t * (Math.PI * h.high() * h.high() / 4 + (h.length() - h.high()) * h.high());
            }
        }
        return held;
    }

    /** How many places in a cut across at {@code along} are in the steel of both, {@code other} at {@code at}. */
    private int shared(final Mesh mesh, final Mesh other, final Vec3 at, final double along) {
        final CutAcross a = new CutAcross(mesh, along);
        final CutAcross b = new CutAcross(other, along - at.z());
        int both = 0;
        int one = 0;
        int another = 0;
        for (double x = -7.013; x < 7; x += 0.05) {
            for (double y = -14.017; y < 14; y += 0.05) {
                final boolean here = a.steel(x, y);
                final boolean there = b.steel(x, y);
                both += here && there ? 1 : 0;
                one += here ? 1 : 0;
                another += there ? 1 : 0;
            }
        }
        assertTrue(one > 1_000 && another > 1_000, "steel in both cuts: " + one + " and " + another);
        return both;
    }

    private void same(final Vec3 a, final Vec3 b) {
        assertEquals(0, a.minus(b).length(), 1e-9);
    }

    private double across(final Map<String, Vec3> at, final String point) {
        return at.get("right " + point).x() - at.get("left " + point).x();
    }
}
