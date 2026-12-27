package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Coil;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.AxleParts;
import melons.innocent.extended.rear.CoilSpring;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A live front axle's springs, said as the right ones: a coil standing on the axle, and the seat its top is held square
 * against under its tower. Its damper is beside it, not in it.
 *
 * @param points the axle's points
 * @param shapes what they are shaped with
 */
record LiveFrontSprings(LiveFrontPoints points, Shapes shapes) {

    private static final Making STEEL = new Making(new Made(Material.STEEL, false));
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final double GAP = 0.05;
    /** The seat: how thick its rim is, and how far down into the coil it reaches. */
    private static final double RIM = 1.2;
    private static final double INTO = 2.5;

    /** The coil. */
    Part coil() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("seat", points.seat());
        named.put("top", points.coil());
        return STEEL.part("front coil spring", Group.SPRINGS, true, named, between(points.seat(),
                UP)).as(new AxleParts.CoilSpring());
    }

    /** It as it lies with its foot at {@code foot} on the axle, square to which is {@code square}. */
    Mesh between(final Vec3 foot, final Vec3 square) {
        return new Coil(foot, square, points.coil(), UP, size().reach(), size().wire(), size().turns())
                .mesh(new Shapes(12));
    }

    /** What it is up against. */
    Part seat() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        final Vec3 coil = points.coil();
        named.put("tower", points.tower());
        named.put("coil", coil);
        final double sheet = points.frame().thick().of(new FrameParts.SpringTower());
        final double inside = size().reach() - size().wire() - 0.3;
        return STEEL.part("front spring seat", Group.SPRINGS, true, named, shapes.joined(List.of(
                shapes.drum(coil, coil.plus(UP.times(RIM)), size().cup()),
                shapes.drum(coil.minus(UP.times(INTO)), points.tower().minus(UP.times(sheet + GAP)), inside))))
                .as(new AxleParts.CoilSeat());
    }

    /** How stiff the coil is, in newtons to the millimetre. */
    double stiffness() {
        return new CoilSpring(size().reach(), size().wire(), size().turns()).stiffness();
    }

    private CoilSize size() {
        return points.axle().coil();
    }
}
