package melons.innocent.frame.pickup.model;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.pickup.spec.BoltHanger;
import melons.innocent.frame.pickup.spec.IndependentMounts;
import melons.innocent.frame.pickup.spec.LeafMounts;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.frame.pickup.spec.RearKind;
import melons.innocent.frame.spec.Thicknesses;
import melons.innocent.parts.checks.Closed;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Weighing;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What the rear suspension is carried by, on a frame made for either kind of rear axle: each closed however thick, all
 * of them reached, and the rest of the frame the same but for what they are.
 */
class RearMountsTest {

    private static final double[] THICK = {Thicknesses.THINNEST, 0.35, 0.5, Thicknesses.THICKEST};

    private PickupFrame frame(final RearKind kind, final double thick) {
        final PickupFrame said = new PickupFrame(kind);
        return new PickupFrame(said.wheelbase(), said.ground(), said.pressed(), new Thicknesses(thick), kind);
    }

    @Test
    void anIndependentOnesEachClosedEverywhereHoweverThick() {
        for (final double thick : THICK) {
            final PickupFrame made = frame(RearKind.INDEPENDENT, thick);
            final IndependentMounts mounts = (IndependentMounts) made.rearSuspension();
            new Closed(new Shelf(made, mounts.shelf()).form()).checked();
            mounts.subframe().forEach(m -> assertTrue(new Weighing().volume(new Boss(made, m).form()) > 0));
        }
    }

    @Test
    void aLeafSpringsHangersWeighAsMuchAsTheirPlates() {
        for (final double thick : THICK) {
            final PickupFrame made = frame(RearKind.LEAF, thick);
            final LeafMounts mounts = (LeafMounts) made.rearSuspension();
            for (final BoltHanger is : List.of(mounts.front(), mounts.back(), mounts.damper())) {
                final double cheek = new Weighing().volume(new Hanger(made, is).form()) / thick;
                assertTrue(cheek > 2 * is.wide() * is.over() * 0.8 && cheek < 420, is.name() + ": " + cheek);
            }
        }
    }

    @Test
    void onlyWhatCarriesTheAxleDiffersBetweenTheTwo() {
        final Assembled one = new FrameSoFar(new PickupFrame(RearKind.INDEPENDENT)).assembled();
        final Assembled other = new FrameSoFar(new PickupFrame(RearKind.LEAF)).assembled();
        assertEquals(List.of(), other.problems(1e-9));
        assertEquals(names(one), names(other));
        assertEquals(6, other.placed().keySet().stream().filter(p -> p.part().is(new FrameParts.RearSuspensionMounts()))
                .count(), "two hangers and a damper bracket a side");
        final BoltHanger front = ((LeafMounts) new PickupFrame(RearKind.LEAF).rearSuspension()).front();
        assertTrue(other.placed().entrySet().stream().anyMatch(e -> e.getKey().part().name().equals(front.name())
                && e.getValue().minus(new Vec3(front.out(), front.up(), front.along())).length() < 1e-9));
    }

    private List<String> names(final Assembled made) {
        return made.placed().keySet().stream().filter(p -> !p.part().is(new FrameParts.RearSuspensionMounts()))
                .map(p -> p.said()).sorted().toList();
    }
}
