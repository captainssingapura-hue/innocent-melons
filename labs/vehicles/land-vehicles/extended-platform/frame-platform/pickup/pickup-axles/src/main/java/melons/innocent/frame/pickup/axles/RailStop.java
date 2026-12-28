package melons.innocent.frame.pickup.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.AxleParts;
import melons.innocent.frame.axles.BumpStop;
import melons.innocent.frame.pickup.spec.LeafMounts;
import melons.innocent.frame.pickup.spec.LiveMounts;
import melons.innocent.frame.spec.Station;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Making;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The rubber stop under the rail, over a live axle's tube, which comes up against it with the wheel as
 * far up as the axle's figures say. The bolt that holds it is not drawn.
 *
 * @param name    what it is called
 * @param across  the rail's sides over the axle
 * @param upright its bottom and top there
 * @param middle  the axle's middle
 * @param tube    how far round its tube is
 * @param free    how far up it goes before it meets the stop
 * @param round   how far round the stop is
 */
record RailStop(String name, Station across, Station upright, Vec3 middle, double tube, double free, double round) {

    private static final Vec3 DOWN = new Vec3(0, -1, 0);
    private static final double GAP = 0.03;

    /** The one over a live rear axle on leaf springs. */
    RailStop(final LeafPoints points) {
        this(LeafMounts.STOP, points.over().across(), points.over().upright(), points.middle(),
                points.axle().housing().tube(), points.axle().free(), points.axle().stop());
    }

    /** The one over a live front one. */
    RailStop(final LiveFrontPoints points) {
        this(LiveMounts.STOP, points.frame().across().at(points.middle().z()),
                points.frame().upright().at(points.middle().z()), points.middle(), points.axle().housing().tube(),
                points.axle().free(), points.axle().stop());
    }

    /** It, left alone. */
    Part part() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("rail", new Vec3(across.near(), upright.middle(), top().z()));
        return new Making(new Made(Material.RUBBER, true)).part(name, Group.DAMPERS, true, named,
                with(middle.y())).as(new AxleParts.BumpStop());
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
        return new Vec3(across.middle(), upright.near() - GAP, middle.z());
    }

    private BumpStop stop() {
        return new BumpStop(room(middle.y()) - free, round, 0.6);
    }

    private double room(final double up) {
        return top().y() - up - tube;
    }
}
