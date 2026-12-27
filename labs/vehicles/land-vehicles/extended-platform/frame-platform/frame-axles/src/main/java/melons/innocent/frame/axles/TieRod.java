package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.AxleParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.extended.corner.Making;
import melons.innocent.vehiclelab.forms.BallJoint;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A tie rod, steel, said as the right one: a ball joint on the rack's end, the rod, its sleeve, and a ball joint up into
 * the wheel's carrier.
 *
 * @param points the axle's points
 * @param shapes what it is shaped with
 */
record TieRod(FrontPoints points, Shapes shapes) {

    Part part() {
        final Vec3 in = points.rackEnd();
        final Vec3 out = points.tieRodOuter();
        final Vec3 way = out.minus(in).unit();
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("inner", in);
        named.put("outer", out);
        return new Making(new Made(Material.STEEL, true)).part("front tie rod", Group.STEERING, true, named,
                shapes.joined(List.of(shapes.capsule(in, in.plus(way.times(3.5)), 1.8),
                        shapes.drum(in, out.minus(way.times(3)), 1), shapes.drum(out.minus(way.times(9)),
                                out.minus(way.times(1)), 1.4), new BallJoint(out, new Vec3(0, 1, 0), 1.4, 6,
                                shapes.round()).mesh()))).as(new AxleParts.TieRod());
    }
}
