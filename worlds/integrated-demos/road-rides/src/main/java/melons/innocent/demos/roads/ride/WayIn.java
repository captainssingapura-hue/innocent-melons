package melons.innocent.demos.roads.ride;

import java.util.Comparator;
import java.util.Optional;

import melons.innocent.core.onboard.Airstrip;
import melons.innocent.core.onboard.Readings;

/**
 * How an aeroplane lies to the way in to a strip: how far that is to its right, and over it, as angles seen from the
 * strip; and how far it still is to its end.
 *
 * @param to    the strip
 * @param right how far to the right of the way in it is, in radians
 * @param over  how far over the slope that is come down on
 * @param left  how far it is to the strip's end, in metres
 */
record WayIn(Airstrip.Way to, double right, double over, double left) {

    /** How far beyond a strip's end it is aimed for. */
    private static final double AIMS = 25;
    /** From how far off a way in is shown, how near its line and how nearly straight for it. */
    private static final double FAR = 6_000;
    private static final double NEAR = Math.toRadians(12);
    private static final double STRAIGHT = Math.toRadians(50);

    private WayIn(final Airstrip.Way to, final Readings now, final double left) {
        this(to, Math.atan2(to.beside(now.at()), left + to.far()), Math.atan2(now.high() - to.from().up(), left + AIMS)
                - to.use().glides(), left);
    }

    /** That of the strip among {@code strips} that an aeroplane is coming in to, if it does. */
    static final class Found {

        private final Strips strips;

        Found(final Strips strips) {
            this.strips = strips;
        }

        Optional<WayIn> by(final Readings now) {
            return strips.landed().stream().filter(way -> Math.abs(Math.IEEEremainder(now.track() - way.heading(), 2
                    * Math.PI)) < STRAIGHT && way.beyond(now.at()) < 0 && way.beyond(now.at()) > -FAR).map(way -> new
                            WayIn(way, now, -way.beyond(now.at()))).filter(in -> Math.abs(in.right) < NEAR).min(
                                    Comparator.comparingDouble(in -> Math.abs(in.right)));
        }
    }
}
