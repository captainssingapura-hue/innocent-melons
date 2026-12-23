package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.frame.spec.LeafMounts;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The rubber stop under the rail, over a live axle's tube, which comes up against it with the wheel some eight up. The
 * bolt that holds it is not drawn.
 *
 * @param points the axle's points
 */
record RailStop(LeafPoints points) {

    private static final Vec3 DOWN = new Vec3(0, -1, 0);
    private static final double GAP = 0.03;
    /** How far the axle goes up before it meets it. */
    private static final double FREE = 8;

    /** It, left alone. */
    Part part() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("rail", new Vec3(points.frame().across().at(top().z()).near(),
                points.frame().upright().at(top().z()).middle(), top().z()));
        return new Making(new Made(Material.RUBBER, true)).part(LeafMounts.STOP, Group.DAMPERS, true, named,
                with(points.middle().y()));
    }

    /** As it is with the tube's middle under it at {@code up} over the ground. */
    Mesh with(final double up) {
        return stop().mesh(top(), DOWN, room(up));
    }

    /** How much of its length is squeezed out of it then. */
    double squeezed(final double up) {
        return stop().squeezed(room(up));
    }

    /** Where it stands: under the middle of the rail. */
    Vec3 top() {
        final double along = points.middle().z();
        return new Vec3(points.frame().across().at(along).middle(), points.frame().upright().at(along).near() - GAP,
                along);
    }

    private BumpStop stop() {
        return new BumpStop(room(points.middle().y()) - FREE, 3.2, 0.6);
    }

    private double room(final double up) {
        return top().y() - up - LeafPoints.TUBE;
    }
}
