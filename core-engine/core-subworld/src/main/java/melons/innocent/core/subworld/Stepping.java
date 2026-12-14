package melons.innocent.core.subworld;

import melons.innocent.core.motion.Spot;

import java.util.Optional;

/**
 * A tick of walking as the engines that follow a surface share it: eased toward the speed asked by the surface's
 * grip, then a step one way at a time, across and then along, each taken only where the surface goes on, is no
 * steeper than said and there is room for the figure; barred, it stops that way and goes on the other. Where the
 * surface is not, it stays and says it has left, with where it was making for.
 *
 * @param eases  how quickly it comes to the speed it is asked on a surface that grips fully, a second
 * @param climbs how steep a slope it walks up or down, a rise for a run
 */
record Stepping(double eases, double climbs) {

    Paced paced(final Trod now, final Pacing.Asked asked, final Pacing.Figure figure, final Walkable on,
                final Room room, final double seconds) {
        final double over = figure.steps();
        final double grip = on.under(now.feet().across(), now.feet().along(), now.feet().up() + over, 3 * over)
                .map(Footing::grip).orElse(1.0);
        final double share = Math.min(1, eases * grip * seconds);
        Spot going = now.going().plus(asked.wanted().minus(now.going()).times(share));
        going = new Spot(going.across(), 0, going.along());
        Spot feet = now.feet();
        Optional<Spot> left = Optional.empty();
        for (final Spot way : new Spot[] {new Spot(going.across() * seconds, 0, 0),
                new Spot(0, 0, going.along() * seconds)}) {
            if (way.length() == 0) {
                continue;
            }
            final Spot wanted = feet.plus(way);
            final Optional<Footing> there = on.under(wanted.across(), wanted.along(), feet.up() + over, 3 * over);
            if (there.isEmpty()) {
                left = Optional.of(left.orElse(feet).plus(way));
                continue;
            }
            final Spot stood = new Spot(wanted.across(), there.get().high(), wanted.along());
            if (Math.abs(there.get().rises(way.unit())) <= climbs && figure.fits(room, stood)) {
                feet = stood;
            } else {
                going = way.across() != 0 ? new Spot(0, 0, going.along()) : new Spot(going.across(), 0, 0);
            }
        }
        final Trod trod = new Trod(feet, going);
        return left.<Paced>map(toward -> new Paced.Left(trod, toward)).orElse(new Paced.Kept(trod));
    }
}
