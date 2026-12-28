package melons.innocent.demos.roads.ride;

import java.util.List;
import java.util.Optional;
import melons.innocent.core.driving.Brought;
import melons.innocent.core.driving.Going;
import melons.innocent.core.driving.Told;
import melons.innocent.core.driving.balance.Balance;
import melons.innocent.core.driving.balance.Balanced;
import melons.innocent.core.driving.balance.Leant;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.tick.Tick;

/**
 * A motorcycle on the roads and on no line along them: it goes wherever its rider steers, over whichever section it
 * comes to, by any way out of a junction and either way at a fork, for as far as there is road. Its engine is told of
 * the road just under it each step. Where the road ends it is brought along the edge, and loses speed for coming at it
 * squarely.
 *
 * @param surface the roads
 * @param engine  what moves it
 */
record Loose(Surface surface, Balance engine) {

    private static final double CM = 100;
    /** How far before its middle it reaches, and how far off its middle the road is looked at for how it lies. */
    private static final double NOSE = 0.9;
    private static final double LONG = 0.6;
    /** How finely another way is looked for at an edge, in degrees; how far round; how fast it is turned back. */
    private static final int FINE = 3;
    private static final int ROUND = 180;
    private static final double TURNED = 1;
    private static final double LOSES = 0.5;

    /** The motorcycle, and the section it is on. */
    record Stood(Balanced now, String section) {
    }

    /** Somewhere it may be, heading some way in radians. */
    private record Place(double x, double z, double up, double heading) {

        Place gone(final double far, final double heading) {
            return new Place(x + far * Math.sin(heading), z + far * Math.cos(heading), up, heading);
        }

        Place beside(final double far) {
            return new Place(x + far * Math.cos(heading), z - far * Math.sin(heading), up, heading);
        }
    }

    /** {@code now} let go of its line, where it is, on {@code section}. */
    Stood loosed(final Balanced now, final String section) {
        return stood(now, place(now), now.speed(), section);
    }

    Stood stepped(final Stood stood, final Told told, final Tick tick) {
        final Balanced next = engine.simulated(stood.now(), tick, List.of(told)).state();
        final Place from = place(stood.now());
        final Place to = place(next);
        if (clear(to, next, stood.section())) {
            return stood(next, to, next.speed(), stood.section());
        }
        final double far = Math.hypot(to.x() - from.x(), to.z() - from.z());
        for (int turn = FINE; turn < ROUND; turn += FINE) {
            for (final int side : new int[] {1, -1}) {
                final double off = Math.toRadians(side * turn);
                final Place along = from.gone(Math.max(far, 0) * Math.max(0, Math.cos(off)), to.heading() + off);
                if (clear(along, next, stood.section())) {
                    return turn < 90 ? stood(next, along, next.speed() * Math.cos(off) * (1 - LOSES * Math.abs(Math.sin(
                            off))), stood.section()) : stood(next, from.gone(0, from.heading() + side * Math.toRadians(
                                    TURNED)), 0, stood.section());
                }
            }
        }
        return stood(next, from, 0, stood.section());
    }

    /** {@code stood} where the core brought it to, something having been in its way, and going on as that left it. */
    Stood brought(final Stood stood, final Brought by) {
        final Balanced as = stood.now();
        final Leant own = as.own();
        final Leant turning = new Leant(own.along(), own.aside(), own.off(), own.lean(), own.leaning(), own.aimed(), by
                .yaw());
        return stood(new Balanced(as.bike(), as.course(), as.going(), as.drive(), as.facts(), turning), new Place(by.at()
                .across() / CM, by.at().along() / CM, by.at().up() / CM, Math.toRadians(by.heading())), as.speed() * by
                        .kept(), stood.section());
    }

    /** Whether there is road under all of it there. */
    private boolean clear(final Place at, final Balanced bike, final String section) {
        final double reach = bike.bike().reach();
        return there(at, section) && there(at.gone(NOSE, at.heading()), section) && there(at.beside(reach), section)
                && there(at.beside(-reach), section);
    }

    private boolean there(final Place at, final String section) {
        return surface.at(section, at.x(), at.z(), at.up()).isPresent();
    }

    private Place place(final Balanced now) {
        final Going going = now.going();
        return new Place(going.at().across() / CM, going.at().along() / CM, going.at().up() / CM, Math.toRadians(going
                .heading()));
    }

    /** It there, on the road as that lies there. */
    private Stood stood(final Balanced as, final Place at, final double speed, final String section) {
        final Optional<Surface.On> on = surface.at(section, at.x(), at.z(), at.up());
        final double up = on.map(Surface.On::up).orElse(at.up());
        final double climb = rises(at.gone(LONG, at.heading()), at.gone(-LONG, at.heading()), up, section) / 2 / LONG;
        final double tilt = rises(at.beside(-LONG), at.beside(LONG), up, section) / 2 / LONG;
        final Plane plane = new Plane(at.x(), at.z(), up, at.heading(), climb, tilt);
        final Leant own = as.own();
        final Going going = new Going(new Spot(at.x() * CM, up * CM, at.z() * CM), Math.toDegrees(at.heading()), speed
                * CM, as.going().rolled());
        return new Stood(new Balanced(as.bike(), plane, going, as.drive(), as.facts(), new Leant(Plane.HERE, 0, 0, own
                .lean(), own.leaning(), own.aimed(), own.yaw())), on.map(Surface.On::section).orElse(section));
    }

    /** How much higher one place is than another, each as high as {@code up} where there is no road. */
    private double rises(final Place one, final Place other, final double up, final String section) {
        return surface.at(section, one.x(), one.z(), up).map(Surface.On::up).orElse(up) - surface.at(section, other.x(),
                other.z(), up).map(Surface.On::up).orElse(up);
    }
}
