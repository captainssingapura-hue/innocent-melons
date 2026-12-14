package melons.innocent.core.subworld;

import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * Free fall: the engine for whatever is on nothing and driven by nothing, a walker gone off an edge, a figure whose
 * jets are turned off in the air, one that has jumped. The place pulls it down, by as much as the world says the
 * place pulls; it keeps the way it was going over the ground and steers nothing. It is moved by the mean of how it
 * went and how it goes, so a tick lands on the curve. Before it moves it asks whether there is room, one way at a
 * time, across, along and then up or down: a wall stops it that way and it falls on, and what it comes down onto
 * that has room for nothing stops its fall. Its body is asked for from a little over its feet, as a walker's is, so
 * its feet come down to a surface though a low piece of what provides it stands a little over it.
 *
 * <p>It says where its feet were and where they are; whether it has come down onto something to walk on is the
 * world's to say, which knows what surfaces there are.
 */
public record FreeFall() {

    /** How fast it slips aside off what holds a part of it, in centimetres a second, and how far clear it looks. */
    private static final double SLIPS = 150;
    private static final double CLEAR = 2;

    /**
     * A tick of a fall.
     *
     * @param fell where it now is and how it goes
     * @param from where its feet were before the tick
     */
    public record Fallen(Fell fell, Spot from) {
    }

    /** {@code now} a tick of {@code seconds} later, pulled down by {@code pull} centimetres a second each second. */
    public Fallen fallen(final Fell now, final Pacing.Figure figure, final Room room, final double pull,
                         final double seconds) {
        final Spot pulled = new Spot(now.going().across(), now.going().up() - pull * seconds, now.going().along());
        final Spot mean = now.going().plus(pulled).times(0.5);
        Spot going = pulled;
        Spot feet = now.feet();
        final Spot across = feet.plus(new Spot(mean.across() * seconds, 0, 0));
        if (figure.fits(room, across)) {
            feet = across;
        } else {
            going = new Spot(0, going.up(), going.along());
        }
        final Spot along = feet.plus(new Spot(0, 0, mean.along() * seconds));
        if (figure.fits(room, along)) {
            feet = along;
        } else {
            going = new Spot(going.across(), going.up(), 0);
        }
        final Spot up = feet.plus(new Spot(0, mean.up() * seconds, 0));
        if (figure.fits(room, up)) {
            feet = up;
        } else {
            going = new Spot(going.across(), 0, going.along());
            feet = slipped(feet, up, mean, figure, room, seconds);
        }
        return new Fallen(new Fell(feet, going), now.feet());
    }

    /**
     * Where its feet are, held from going on to {@code next} by something under a part of it only: a wall's top
     * under one shoulder, a rail under its middle. Where it would have room no more than half its width and a little
     * to one side, the way it goes first and then each way across and along, it slips that way, a little a tick, and
     * so comes off what held it and falls on; where there is no such side, it stays, at rest on what is under it.
     */
    private Spot slipped(final Spot feet, final Spot next, final Spot mean, final Pacing.Figure figure,
                         final Room room, final double seconds) {
        final List<Spot> ways = new ArrayList<>();
        if (Math.hypot(mean.across(), mean.along()) > 1) {
            ways.add(new Spot(mean.across(), 0, mean.along()).unit());
        }
        ways.addAll(List.of(new Spot(1, 0, 0), new Spot(-1, 0, 0), new Spot(0, 0, 1), new Spot(0, 0, -1)));
        for (final Spot way : ways) {
            final Spot little = feet.plus(way.times(SLIPS * seconds));
            if (figure.fits(room, next.plus(way.times(figure.wide() / 2 + CLEAR))) && figure.fits(room, little)) {
                return little;
            }
        }
        return feet;
    }
}
