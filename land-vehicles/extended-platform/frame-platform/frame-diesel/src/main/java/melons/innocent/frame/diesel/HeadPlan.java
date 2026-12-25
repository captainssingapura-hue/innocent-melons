package melons.innocent.frame.diesel;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.List;

/**
 * Where what is in and on a diesel's head is, in the engine's frame, and how far each valve is lifted as its crank
 * turns: inlets on the left, exhausts on the right.
 *
 * @param figures what the engine is made to
 * @param top     what its top is made to
 */
record HeadPlan(DieselFigures figures, TopFigures top) {

    static final Vec3 UP = new Vec3(0, 1, 0);
    static final Vec3 ALONG = new Vec3(0, 0, 1);

    /** What {@code what} of cylinder {@code k}'s inlets or exhausts is called: inlet rocker 1. */
    String called(final boolean in, final String what, final int k) {
        return (in ? "inlet " : "exhaust ") + what + " " + (k + 1);
    }

    /** Which side they are on: -1 the left, 1 the right. */
    int side(final boolean in) {
        return in ? -1 : 1;
    }

    /** Where {@code spot}, out and up from the head's face, is on the inlets' side or the exhausts', so far ahead. */
    Vec3 at(final boolean in, final Spot spot, final double ahead) {
        return new Vec3(side(in) * spot.u(), figures.face() + spot.v(), ahead);
    }

    /** Where cylinder {@code k}'s valve's seat is, the one ahead ({@code end} 1) or the one behind (-1). */
    Vec3 seat(final boolean in, final int k, final int end) {
        return at(in, new Spot(top.valves().out(), 0), figures.along(k) + end * top.valves().bridge().apart());
    }

    /** How far cylinder {@code k}'s are lifted, the crank turned {@code turned} degrees on from rest. */
    double lift(final boolean in, final int k, final double turned) {
        return top.row(in).times().lift(since(k, turned));
    }

    /** How far cylinder {@code k}'s rear exhaust valve is lifted, which its brake opens too when that is on. */
    double rear(final int k, final double turned, final Braking braking) {
        final double lifted = lift(false, k, turned);
        return braking.on(k, figures.cylinders().count())
                ? Math.max(lifted, top.brake().opened(since(k, turned))) : lifted;
    }

    /** How far the crank has turned since cylinder {@code k} fired, {@code turned} degrees on from rest. */
    double since(final int k, final double turned) {
        final DieselFigures.Cylinders c = figures.cylinders();
        return turned - c.order().indexOf(k + 1) * ValveTimes.CYCLE / c.count();
    }

    /** How a rocker of theirs swings. */
    Swinging swinging(final boolean in) {
        return new Swinging(top, in);
    }

    /** Where its head's bolts' heads sit. */
    List<Vec3> bolts() {
        final double high = figures.face() + top.head().bolts().seat();
        return new DieselBlock(figures).bolts().stream().map(b -> new Vec3(b.u(), high, b.v())).toList();
    }
}
