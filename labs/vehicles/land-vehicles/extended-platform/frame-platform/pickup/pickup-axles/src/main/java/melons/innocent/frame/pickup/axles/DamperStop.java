package melons.innocent.frame.pickup.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.AxleParts;
import melons.innocent.extended.rear.RearSprings;
import melons.innocent.frame.axles.BumpStop;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Making;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The rubber stop round an independent rear damper's rod, under the arm its top is held in: the damper's body comes up
 * against it with the wheel some eight up.
 *
 * @param points  the axle's points
 * @param springs its spring and its damper
 */
record DamperStop(IndependentPoints points, RearSprings springs) {

    /** What it is called. */
    static final String NAME = "rear bump stop";
    /** How far down from the damper's top it stands, clear of the arm. */
    private static final double DOWN = 5.2;
    private static final BumpStop STOP = new BumpStop(3.3, 2.45, 1.23);

    /** It, left alone. */
    Part part() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("top", points.damperTop());
        return new Making(new Made(Material.RUBBER, true)).part(NAME, Group.DAMPERS, true, named,
                with(points.damperFoot())).as(new AxleParts.BumpStop());
    }

    /** As it is with the damper's foot at {@code foot}. */
    Mesh with(final Vec3 foot) {
        final Vec3 way = foot.minus(points.damperTop()).unit();
        return STOP.mesh(points.damperTop().plus(way.times(DOWN)), way, room(foot));
    }

    /** How much of its length is squeezed out of it then. */
    double squeezed(final Vec3 foot) {
        return STOP.squeezed(room(foot));
    }

    private double room(final Vec3 foot) {
        return points.damperTop().minus(foot).length() - springs.bodyTop() - DOWN - 0.03;
    }
}
