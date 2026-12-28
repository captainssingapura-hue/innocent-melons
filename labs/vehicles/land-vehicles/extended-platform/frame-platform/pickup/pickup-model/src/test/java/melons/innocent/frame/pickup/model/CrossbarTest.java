package melons.innocent.frame.pickup.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.frame.spec.Crossmember;
import melons.innocent.frame.spec.Hole;
import melons.innocent.parts.checks.Closed;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Weighing;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The crossmembers: eight, each closed everywhere; a straight one of as much steel as its sheet has; each as wide as
 * the drawings have it; and the whole put together from one of them, every part reached and meeting where it is
 * joined, none lower than what is lowest by its figures.
 */
class CrossbarTest {

    private final PickupFrame frame = new PickupFrame();

    @Test
    void eightEachClosedEverywhere() {
        assertEquals(8, frame.crossmembers().size());
        for (final Crossmember c : frame.crossmembers()) {
            final Crossbar bar = new Crossbar(frame, c);
            bar.meshes().forEach(m -> new Closed(m).checked());
            assertTrue(bar.part().is(new FrameParts.Crossmembers()), c.name());
            assertEquals(c.wide(), most(bar.meshes().getFirst(), 2) - least(bar.meshes().getFirst(), 2), 1e-9);
        }
    }

    @Test
    void straightOnesOfAsMuchSteelAsTheirSheetHas() {
        for (final Crossmember c : frame.crossmembers()) {
            if (c.dip() == 0) {
                final double t = 0.5;
                final double middle = c.round() - t / 2;
                final double round = 2 * (c.wide() + c.high() - 4 * c.round()) + 2 * Math.PI * middle;
                final double across = 2 * most(new Crossbar(frame, c).meshes().getFirst(), 0);
                double sheet = t * round * across;
                for (final Hole h : c.holes()) {
                    sheet -= 2 * t * Math.PI * h.high() * h.high() / 4;
                }
                final double form = new Weighing().volume(new Crossbar(frame, c).meshes().getFirst());
                assertEquals(1, form / sheet, 0.02, c.name());
            }
        }
    }

    @Test
    void putTogetherFromOneOfThemEveryPartReachedAndMeetingWhereItIsJoined() {
        final Assembled made = new FrameSoFar(frame).assembled();
        assertEquals(List.of(), new FrameSoFar(frame).platform().problems());
        assertEquals(List.of(), made.problems(1e-9));
        assertEquals(42, made.placed().size(), "six rails, eight across, ten mounts a side, six more across");
        made.placed().forEach((part, at) -> frame.crossmembers().stream().filter(c -> c.name()
                .equals(part.part().name())).forEach(c -> assertEquals(0, new Crossbar(frame, c).at().minus(at)
                .length(), 1e-9, c.name())));
        double lowest = Double.POSITIVE_INFINITY;
        for (final Map.Entry<PartAt, Vec3> p : made.placed().entrySet()) {
            lowest = Math.min(lowest, least(p.getKey().shape().form(), 1) + p.getValue().y());
        }
        assertEquals(32.5, lowest, 0.01, "nothing under the lower arms' brackets");
    }

    private double most(final Mesh mesh, final int way) {
        return mesh.points().stream().mapToDouble(p -> way(p, way)).max().orElseThrow();
    }

    private double least(final Mesh mesh, final int way) {
        return mesh.points().stream().mapToDouble(p -> way(p, way)).min().orElseThrow();
    }

    private double way(final Vec3 at, final int way) {
        return way == 0 ? at.x() : way == 1 ? at.y() : at.z();
    }
}
