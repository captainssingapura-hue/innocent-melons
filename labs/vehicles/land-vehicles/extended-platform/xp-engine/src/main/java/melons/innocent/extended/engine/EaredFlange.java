package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Hull;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What a pipe is bolted on by: a flat ring round its end, with an ear either side and a bolt through each.
 *
 * @param ring  how far past the pipe its ring goes
 * @param bolts how far past the pipe the middle of each bolt is
 * @param ear   how far round an ear is
 * @param hole  how far round its hole is
 * @param thick how thick it is
 * @param round how many flat sides it is round in
 */
public record EaredFlange(double ring, double bolts, double ear, double hole, double thick, int round) {

    public EaredFlange {
        if (hole >= ear || bolts <= hole) {
            throw new IllegalArgumentException("a hole of " + hole + " in an ear of " + ear);
        }
    }

    /**
     * It, its face at {@code face} and the pipe back {@code back} from that, its ears to the two sides {@code ears},
     * on a pipe {@code outer} round outside.
     */
    public Mesh mesh(final Vec3 face, final Vec3 back, final Vec3 ears, final double outer) {
        final Outlines outlines = new Outlines(round);
        final List<Spot> all = new ArrayList<>(outlines.circle(new Spot(0, 0), outer + ring));
        final List<List<Spot>> holes = new ArrayList<>(List.of(outlines.circle(new Spot(0, 0), outer - 0.1)));
        for (final int side : List.of(1, -1)) {
            final Spot at = new Spot(side * (outer + bolts), 0);
            all.addAll(outlines.circle(at, ear));
            holes.add(outlines.circle(at, hole));
        }
        return new Plate(new Hull(all).outline(), holes, face.plus(back.times(thick / 2)), ears, back.cross(ears),
                thick).mesh();
    }
}
