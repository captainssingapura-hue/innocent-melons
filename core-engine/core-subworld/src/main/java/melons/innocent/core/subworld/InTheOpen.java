package melons.innocent.core.subworld;

import melons.innocent.core.motion.Spot;

import java.util.Optional;

/**
 * Walking in the open: the engine for a walker on open ground. It goes much as one on its jets does, asking before
 * it moves whether there is room and taking a step one way at a time, across and then along, so it stops against
 * what bars it and slides along it. Two things are otherwise. It follows its surface: its feet are set to the
 * surface's height wherever it steps, and a rise higher than it steps bars it as a wall does. And where the surface
 * is not, it does not go: it stays at the last spot it had and says it has left, with where it was making for.
 *
 * @param eases how quickly it comes to the speed it is asked on a surface that grips fully, a second
 */
public record InTheOpen(double eases) implements Pacing {

    /** A walker that comes to its speed in about a tenth of a second. */
    public InTheOpen() {
        this(10);
    }

    @Override
    public Paced paced(final Trod now, final Asked asked, final Figure figure, final Walkable on, final Room room,
                       final double seconds) {
        final double grip = on.at(now.feet().across(), now.feet().along()).map(Footing::grip).orElse(1.0);
        final double share = Math.min(1, eases * grip * seconds);
        Spot going = now.going().plus(asked.wanted().minus(now.going()).times(share));
        going = new Spot(going.across(), 0, going.along());
        Spot feet = now.feet();
        Optional<Spot> left = Optional.empty();
        // across, then along: each way taken only if the surface goes on there and there is room
        for (final Spot way : new Spot[] {new Spot(going.across() * seconds, 0, 0),
                new Spot(0, 0, going.along() * seconds)}) {
            if (way.length() == 0) {
                continue;
            }
            final Spot wanted = feet.plus(way);
            final Optional<Footing> there = on.at(wanted.across(), wanted.along());
            if (there.isEmpty()) {
                left = Optional.of(left.orElse(feet).plus(way));
                continue;
            }
            final Spot stood = new Spot(wanted.across(), there.get().high(), wanted.along());
            if (Math.abs(stood.up() - feet.up()) <= figure.steps() && room.clear(figure.box(stood))) {
                feet = stood;
            } else {
                going = way.across() != 0 ? new Spot(0, 0, going.along()) : new Spot(going.across(), 0, 0);
            }
        }
        final Trod trod = new Trod(feet, going);
        return left.<Paced>map(toward -> new Paced.Left(trod, toward)).orElse(new Paced.Kept(trod));
    }
}
