package melons.innocent.frame.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.spec.Crossmember;
import melons.innocent.frame.spec.Hole;
import melons.innocent.frame.spec.PickupFrame;
import melons.innocent.frame.spec.Thicknesses;
import melons.innocent.glm.core.Assembled;
import melons.innocent.glm.core.PartAt;
import melons.innocent.glm.core.Side;
import melons.innocent.glm.core.Weighing;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The crossmembers: eight, each closed everywhere; a straight one of as much steel as its sheet has; each as wide as the
 * drawings have it and no lower than the rails' bottoms; none with its steel where a rail's is, however thick; and the
 * whole put together from one of them, every part reached and meeting where it is joined.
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
    void noneWithItsSteelWhereARailsIsHoweverThick() {
        for (final double thick : new double[] {Thicknesses.THINNEST, 0.35, 0.5, Thicknesses.THICKEST}) {
            final PickupFrame made = new PickupFrame(frame.wheelbase(), frame.ground(), frame.pressed(),
                    new Thicknesses(thick));
            final Map<PartAt, Vec3> placed = new FrameSoFar(made).assembled().placed();
            for (final PartAt bar : placed.keySet()) {
                if (bar.part().is(new FrameParts.Crossmembers())) {
                    placed.keySet().stream().filter(p -> p.side() == Side.RIGHT).forEach(rail ->
                            apart(bar, placed.get(bar), rail, placed.get(rail), thick));
                }
            }
        }
    }

    @Test
    void putTogetherFromOneOfThemEveryPartReachedAndMeetingWhereItIsJoined() {
        final Assembled made = new FrameSoFar(frame).assembled();
        assertEquals(List.of(), new FrameSoFar(frame).platform().problems());
        assertEquals(List.of(), made.problems(1e-9));
        assertEquals(14, made.placed().size());
        made.placed().forEach((part, at) -> frame.crossmembers().stream().filter(c -> c.name()
                .equals(part.part().name())).forEach(c -> assertEquals(0, new Crossbar(frame, c).at().minus(at)
                .length(), 1e-9, c.name())));
        double lowest = Double.POSITIVE_INFINITY;
        for (final Map.Entry<PartAt, Vec3> p : made.placed().entrySet()) {
            lowest = Math.min(lowest, least(p.getKey().shape().form(), 1) + p.getValue().y());
        }
        assertEquals(34.5, lowest, 0.01, "nothing under the rails' own mouths");
    }

    /** Refused if there is steel of both at one place, looked for across the rail at five places along the bar. */
    private void apart(final PartAt bar, final Vec3 at, final PartAt rail, final Vec3 there, final double thick) {
        final Mesh form = bar.shape().form();
        final double wide = most(form, 2);
        for (final double along : new double[] {-0.93, -0.61, 0.013, 0.47, 0.91}) {
            final double z = at.z() + along * wide;
            if (z > there.z() + most(rail.shape().form(), 2) || z < there.z() + least(rail.shape().form(), 2)) {
                continue;
            }
            final CutAcross a = new CutAcross(form, z - at.z());
            final CutAcross b = new CutAcross(rail.shape().form(), z - there.z());
            int both = 0;
            int either = 0;
            for (double x = 36.013; x < 64; x += 0.1) {
                for (double y = -11.017; y < 11; y += 0.1) {
                    final boolean here = a.steel(x - at.x(), y);
                    final boolean other = b.steel(x - there.x(), y + at.y() - there.y());
                    both += here && other ? 1 : 0;
                    either += here || other ? 1 : 0;
                }
            }
            assertTrue(either > 100, bar.said() + " and " + rail.said() + " both looked at");
            assertEquals(0, both, bar.said() + " in " + rail.said() + ", " + thick + " cm thick, at " + along);
        }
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
