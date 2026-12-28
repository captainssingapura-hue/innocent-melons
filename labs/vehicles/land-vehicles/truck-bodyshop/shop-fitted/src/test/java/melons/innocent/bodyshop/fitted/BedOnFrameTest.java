package melons.innocent.bodyshop.fitted;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.BedParts;
import melons.innocent.bodyshop.model.BedMade;
import melons.innocent.frame.truck.TruckChassis;
import melons.innocent.frame.truck.model.TruckLadder;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.frame.truck.spec.TruckKind;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Platform;
import melons.innocent.parts.core.Shared;
import melons.innocent.parts.core.Side;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * An open cargo bed on a rigid truck's frame, with its panels and without: all reached, held by both its feet and all
 * five plates without a gap; none of it in the frame, nor in anything of the whole truck with a cab's cell on; its back
 * level with the rails' ends; and room over the tyres for the axles to come up.
 */
class BedOnFrameTest {

    private static final double FINE = 0.3;
    private static final double NONE = 0.1;
    /** How far a loaded axle comes up at the most, and a little. */
    private static final double RISES = 12;
    private final TruckFrame frame = new TruckFrame(TruckKind.RIGID);

    @Test
    void allReachedAndHeldWithoutAGap() {
        for (final BedOnFrame fitted : List.of(new BedOnFrame(frame), new BedOnFrame(frame).panelled())) {
            assertEquals(List.of(), fitted.joined(new TruckLadder(frame).platform()).problems());
            final Assembled made = fitted.assembled();
            assertEquals(List.of(), made.problems(1e-6));
            assertEquals(new TruckLadder(frame).assembled().placed().size() + new BedMade(fitted.bed()).assembled()
                    .placed().size() + 8, made.placed().size(), "two rubbers and two bolts a side besides");
        }
    }

    @Test
    void nothingOfTheWholeTruckInIt() {
        final TruckChassis.Made truck = new TruckChassis(frame).made();
        final Platform cabbed = new CabOnFrame(truck.frame()).joined(truck.platform());
        final Assembled made = new BedOnFrame(truck.frame()).panelled().on(cabbed);
        final List<PartAt> right = made.placed().keySet().stream().filter(p -> p.side() != Side.LEFT).toList();
        final List<PartAt> its = right.stream().filter(this::ofTheBed).toList();
        assertTrue(its.size() > 90, "all of it looked at: " + its.size());
        final Predicate<PartAt> other = p -> !ofTheBed(p);
        assertEquals(List.of(), its.parallelStream().flatMap(a -> made.placed().keySet().stream().filter(other)
                .filter(b -> both(made, a, b) > NONE).map(b -> a.said() + " in " + b.said())).toList());
        final double under = its.stream().filter(p -> p.part().is(new BedParts.BedSideRail())).flatMap(p ->
                form(made, p).points().stream()).mapToDouble(Vec3::y).min().orElseThrow();
        final double tyres = made.placed().keySet().stream().filter(p -> p.part().group() == Group.TYRES)
                .flatMap(p -> form(made, p).points().stream()).mapToDouble(Vec3::y).max().orElseThrow();
        assertTrue(under - tyres > RISES, "over the tyres " + (under - tyres));
    }

    @Test
    void itsDeckLevelWithTheRailsEnds() {
        final Assembled made = new BedOnFrame(frame).assembled();
        final double back = made.placed().keySet().stream().filter(p -> p.part().is(new BedParts.FloorSheet()))
                .flatMap(p -> form(made, p).points().stream()).mapToDouble(Vec3::z).min().orElseThrow();
        assertEquals(frame.back(), back, 1e-6);
    }

    @Test
    void itsMountsClosedAndTheirBoltsThroughAllThree() {
        final RubberMount mount = new BedOnFrame(frame).mount(0);
        new Closed(mount.round().form()).checked();
        assertTrue(mount.bolted() > mount.foot() - mount.ledge().y() + mount.under() + mount.deep());
    }

    private boolean ofTheBed(final PartAt part) {
        return part.part().name().startsWith("bed mount ") || part.part().kind().map(k -> k.parent().getClass()
                .getEnclosingClass() == BedParts.class).orElse(false);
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
