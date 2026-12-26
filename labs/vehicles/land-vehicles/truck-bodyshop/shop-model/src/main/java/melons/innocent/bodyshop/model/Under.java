package melons.innocent.bodyshop.model;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Pressing;
import melons.innocent.vehiclelab.forms.Spot;

/**
 * A face so far under another, square to that all over; or over it, if less than nought.
 *
 * @param face    the other
 * @param outward roughly the way that faces
 * @param deep    how far under it
 */
record Under(Pressing.Laid face, Vec3 outward, double deep) implements Pressing.Laid {

    private static final double NUDGE = 1e-3;

    @Override
    public Vec3 at(final Spot spot) {
        return face.at(spot).minus(out(spot).times(deep));
    }

    /** The way the other faces at {@code spot}. */
    Vec3 out(final Spot spot) {
        final Vec3 on = face.at(new Spot(spot.u() + NUDGE, spot.v())).minus(face.at(new Spot(spot.u() - NUDGE,
                spot.v())));
        final Vec3 up = face.at(new Spot(spot.u(), spot.v() + NUDGE)).minus(face.at(new Spot(spot.u(),
                spot.v() - NUDGE)));
        final Vec3 out = on.cross(up).unit();
        return out.dot(outward) < 0 ? out.times(-1) : out;
    }
}
