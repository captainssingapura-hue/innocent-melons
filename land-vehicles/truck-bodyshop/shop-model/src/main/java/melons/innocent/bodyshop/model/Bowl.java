package melons.innocent.bodyshop.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Blocks;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Sheet;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A bowl behind an edge that need not be flat: its side straight back from that all round, its back flat. It goes back
 * square to how the edge lies as a whole.
 *
 * @param edge    the edge, once round
 * @param outward roughly the way it is open
 * @param deep    how far behind the hindmost place of its edge its back is
 * @param thick   how thick it is
 */
record Bowl(List<Vec3> edge, Vec3 outward, double deep, double thick) {

    Mesh mesh() {
        final Vec3 out = out();
        final List<List<Vec3>> side = new ArrayList<>();
        for (int k = 0; k <= edge.size(); k++) {
            final Vec3 at = edge.get(k % edge.size());
            side.add(List.of(at, back(at)));
        }
        final Vec3 across = across();
        final Vec3 up = out.cross(across);
        final List<Spot> round = edge.stream().map(p -> new Spot(p.dot(across), p.dot(up))).toList();
        return new Blocks().joined(List.of(new Sheet(side, thick).mesh(), new Plate(round, List.of(),
                out.times(level() - thick / 2), across, up, thick).mesh()));
    }

    /** The way it is open. */
    Vec3 out() {
        Vec3 sum = new Vec3(0, 0, 0);
        for (int k = 0; k < edge.size(); k++) {
            sum = sum.plus(edge.get(k).minus(edge.getFirst()).cross(edge.get((k + 1) % edge.size())
                    .minus(edge.getFirst())));
        }
        return sum.dot(outward) < 0 ? sum.unit().times(-1) : sum.unit();
    }

    /** The place on its back straight behind {@code at}. */
    Vec3 back(final Vec3 at) {
        final Vec3 out = out();
        return at.minus(out.times(at.dot(out) - level()));
    }

    private Vec3 across() {
        return new Vec3(0, 1, 0).cross(out()).unit();
    }

    /** How far out its back's inner side is. */
    private double level() {
        final Vec3 out = out();
        return edge.stream().mapToDouble(p -> p.dot(out)).min().orElseThrow() - deep;
    }
}
