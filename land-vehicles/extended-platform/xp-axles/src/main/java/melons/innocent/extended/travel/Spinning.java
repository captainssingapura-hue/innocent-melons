package melons.innocent.extended.travel;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * A part that goes round with a shaft.
 *
 * @param part  what it is called, its side said
 * @param about what it goes round, where it stands: the way a right-handed screw turned so would go
 * @param shaft what it goes with
 * @param per   how many times it goes round to that once; less than nought, the other way
 */
public record Spinning(String part, Hinge about, String shaft, double per) {

    /** How it has moved from where it stands, {@code turns} made. */
    public Moved moved(final Turns turns) {
        final double angle = 2 * Math.PI * Math.IEEEremainder(turns.of(shaft) * per, 1);
        return new Moved(p -> about.turned(p, angle));
    }

    /** The same of a vehicle that stands {@code up} higher. */
    public Spinning raised(final double up) {
        return new Spinning(part, new Hinge(about.at().plus(new Vec3(0, up, 0)), about.way()), shaft, per);
    }
}
