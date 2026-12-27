package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Hull;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What lets oil to an engine brake: a round valve with its coil round it, upright, held by an ear at its foot, its plug
 * to one side.
 *
 * @param coil  how far round it is, and how high
 * @param top   the same of what stands on that
 * @param ear   how far out its bolt is, and how far round its ear is there
 * @param thick how thick that is
 * @param bolt  how far round its bolt's head is, and how high
 * @param plug  how wide its plug is, how high, and how far out it goes
 * @param round how many flat sides it is round in
 * @param made  what it is made of
 */
public record BrakeSolenoid(Spot coil, Spot top, Spot ear, double thick, Spot bolt, Vec3 plug, int round, Made made) {

    private static final Vec3 UP = new Vec3(0, 1, 0);

    /** It, called {@code name}, standing on {@code foot}, its ear {@code way} from that. Its point: "foot". */
    public Part part(final String name, final Vec3 foot, final Vec3 way) {
        final Shapes shapes = new Shapes(round);
        final Outlines outlines = new Outlines(round);
        final Vec3 side = UP.cross(way);
        final List<Spot> flat = new ArrayList<>(outlines.circle(new Spot(0, 0), coil.u()));
        flat.addAll(outlines.circle(new Spot(ear.u(), 0), ear.v()));
        final Vec3 on = foot.plus(UP.times(thick));
        final Vec3 high = on.plus(UP.times(coil.v()));
        final Vec3 bolted = on.plus(way.times(ear.u()));
        final Vec3 out = way.times(-(coil.u() + plug.z() / 2 - 0.2));
        return new Part(name, Group.ENGINE, false, List.of(new Point("foot", foot)), shapes.joined(List.of(
                new Plate(new Hull(flat).outline(), List.of(), foot.plus(UP.times(thick / 2)), way, side.times(-1),
                        thick).mesh(), shapes.drum(on, high, coil.u()),
                shapes.drum(high, high.plus(UP.times(top.v())), top.u()),
                shapes.drum(bolted, bolted.plus(UP.times(bolt.v())), bolt.u()),
                shapes.box(on.plus(UP.times(coil.v() / 2)).plus(out), Math.abs(way.x()) > 0.5 ? plug.z() : plug.x(),
                        plug.y(), Math.abs(way.x()) > 0.5 ? plug.x() : plug.z()))), made)
                .as(new EngineParts.EngineBrakeSolenoid());
    }
}
