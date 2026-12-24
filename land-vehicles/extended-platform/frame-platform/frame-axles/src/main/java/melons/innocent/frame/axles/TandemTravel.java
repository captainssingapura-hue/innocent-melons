package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.travel.Hinge;
import melons.innocent.extended.travel.Moved;
import melons.innocent.extended.travel.Solved;
import melons.innocent.extended.travel.Swung;

/**
 * How one of a truck's driven rear axles goes up and down: its leaves swing stiff about their eyes, and tip it with
 * them; it leans as one side goes further than the other; and the rod across swings it a little aside, its leaves
 * turning after it in their rubber eyes. How the leaves give and twist is left out.
 *
 * @param points the axle's points
 */
record TandemTravel(TandemPoints points) {

    /**
     * Where all of it is.
     *
     * @param axle  how the axle has moved, and all that is fast to it
     * @param right how the right leaf has
     * @param left  how the left one has
     * @param rod   how the rod across has
     */
    record Pose(Moved axle, Moved right, Moved left, Moved rod) {
    }

    /** The left wheels {@code left} up from where they stand, the right ones {@code right}. */
    Pose at(final double left, final double right) {
        final double lean = Math.asin((right - left) / points.axle().track());
        final double middle = (left + right) / 2;
        final Vec3 centre = points.at(0, 0, 0);
        final Moved tipped = swung(tip(middle));
        final Hinge over = new Hinge(tipped.of(centre), new Vec3(0, 0, 1));
        final Moved leaning = tipped.then(new Moved(p -> over.turned(p, lean)));
        final Vec3 foot = leaning.of(points.rodFoot());
        final Vec3 held = points.rodHeld();
        final Vec3 off = foot.minus(held);
        final double length = points.rodFoot().minus(held).length();
        final double aside = Math.sqrt(length * length - off.y() * off.y() - off.z() * off.z()) - off.x();
        final Moved shifted = new Moved(p -> p.plus(new Vec3(aside, 0, 0)));
        final Moved axle = leaning.then(shifted);
        final double out = points.seat().x() * Math.sin(lean);
        return new Pose(axle, aside(swung(tip(middle + out)), points.seat(), axle),
                aside(swung(tip(middle - out)), points.mirrored(points.seat()), axle),
                new Swung(held, points.rodFoot(), held, axle.of(points.rodFoot())).moved());
    }

    /** A leaf {@code swung} up, then turned aside about its eye as far as the axle has gone where it stands on it. */
    private Moved aside(final Moved swung, final Vec3 seat, final Moved axle) {
        final Vec3 here = swung.of(seat);
        final Hinge eye = new Hinge(new Vec3(seat.x(), points.eye().y(), points.eye().z()), new Vec3(0, 1, 0));
        final double turn = Math.asin((axle.of(seat).x() - here.x()) / (here.z() - points.eye().z()));
        return swung.then(new Moved(p -> eye.turned(p, turn)));
    }

    private Moved swung(final double turn) {
        final Hinge eyes = new Hinge(new Vec3(0, points.eye().y(), points.eye().z()), new Vec3(1, 0, 0));
        return new Moved(p -> eyes.turned(p, turn));
    }

    /** How far a leaf swings to lift the axle's line {@code up}, in radians. */
    private double tip(final double up) {
        final Vec3 centre = points.at(0, 0, 0);
        return new Solved(turn -> new double[] {swung(turn[0]).of(centre).y() - centre.y() - up})
                .from(new double[] {0})[0];
    }
}
