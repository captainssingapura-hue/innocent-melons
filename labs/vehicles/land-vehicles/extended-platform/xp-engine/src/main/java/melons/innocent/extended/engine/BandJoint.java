package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.AirAndFuel;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.List;

/**
 * Where two hot pipes are held end to end: a rim on each, and one band round both, drawn tight by a bolt across it, so
 * that they come apart without a flange to unbolt.
 *
 * @param rim   how far round a rim is
 * @param thick how thick
 * @param band  the band: how wide, and how thick
 * @param bolt  its bolt: how far round, and how long
 * @param round how many flat sides it is round in
 * @param made  what the band is made of
 */
public record BandJoint(double rim, double thick, Spot band, Spot bolt, int round, Made made) {

    private static final double GAP = 0.03;

    /** The rim on a pipe {@code outer} round outside, its face at {@code face}, the pipe {@code back} from that. */
    public Mesh rim(final Vec3 face, final Vec3 back, final double outer) {
        return new Sleeve(face.plus(back.times(thick / 2)), back, thick, rim, outer - 0.1, round).mesh();
    }

    /** The band, called {@code name}, round two rims that meet at {@code at}, the pipes {@code way}, its bolt to the
     * side {@code bolted}. Its point: where they meet, "joint". */
    public Part part(final String name, final Vec3 at, final Vec3 way, final Vec3 bolted) {
        final double outer = rim + GAP + band.v();
        final Vec3 on = at.plus(bolted.times(outer + bolt.u() - GAP));
        final Vec3 across = way.cross(bolted).unit().times(bolt.v() / 2);
        final Shapes shapes = new Shapes(round);
        return new Part(name, Group.EXHAUST, false, List.of(new Point("joint", at)), shapes.joined(List.of(
                new Sleeve(at, way, band.u(), outer, rim + GAP, round).mesh(),
                shapes.drum(on.minus(across), on.plus(across), bolt.u()))), made).as(new AirAndFuel.PipeBand());
    }
}
