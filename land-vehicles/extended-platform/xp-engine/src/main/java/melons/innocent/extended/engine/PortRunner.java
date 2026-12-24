package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Duct;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Section;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * One cylinder's way between a head and the manifold on its side: a flange on the head, holed for each of the
 * cylinder's ports there, and one passage from both to the manifold.
 *
 * @param port   one port at the head's side: how wide along the engine, and how high
 * @param apart  how far either side of the cylinder's middle its two ports are
 * @param flange its flange: how far either side of its middle it goes along the engine, and up and down
 * @param thick  how thick that is
 * @param from   its passage at the flange, round both ports
 * @param to     its passage where it meets the manifold
 * @param wall   how thick its wall is
 * @param round  how many points round a passage is drawn in
 */
public record PortRunner(Section port, double apart, Spot flange, double thick, Section from, Section to, double wall,
                         int round) {

    /**
     * It, its flange on the head at {@code at}, the middle of the cylinder's two ports, its passage going {@code out}
     * from the head, {@code reach} from it in all.
     */
    public List<Mesh> meshes(final Vec3 at, final Vec3 out, final double reach) {
        final Vec3 up = new Vec3(0, 1, 0);
        final Vec3 along = up.cross(out).unit();
        final List<List<Spot>> holes = new ArrayList<>();
        for (final int side : List.of(1, -1)) {
            final List<Spot> hole = new ArrayList<>();
            for (int i = 0; i < round; i++) {
                final double[] on = port.at(2 * Math.PI * i / round);
                hole.add(new Spot(side * apart + on[0], on[1]));
            }
            holes.add(hole);
        }
        final Mesh plate = new Plate(List.of(new Spot(-flange.u(), -flange.v()), new Spot(flange.u(), -flange.v()),
                new Spot(flange.u(), flange.v()), new Spot(-flange.u(), flange.v())), holes,
                at.plus(out.times(thick / 2)), along, up, thick).mesh();
        return List.of(plate, new Duct(List.of(new Duct.Station(at.plus(out.times(thick)), along, up, from, wall),
                new Duct.Station(at.plus(out.times(reach)), along, up, to, wall)), round).mesh());
    }
}
