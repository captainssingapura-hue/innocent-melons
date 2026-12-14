package melons.innocent.core.subworld;

import melons.innocent.core.motion.Spot;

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
        if (room.clear(figure.box(across))) {
            feet = across;
        } else {
            going = new Spot(0, going.up(), going.along());
        }
        final Spot along = feet.plus(new Spot(0, 0, mean.along() * seconds));
        if (room.clear(figure.box(along))) {
            feet = along;
        } else {
            going = new Spot(going.across(), going.up(), 0);
        }
        final Spot up = feet.plus(new Spot(0, mean.up() * seconds, 0));
        if (room.clear(figure.box(up))) {
            feet = up;
        } else {
            going = new Spot(going.across(), 0, going.along());
        }
        return new Fallen(new Fell(feet, going), now.feet());
    }
}
