package melons.innocent.core.subworld;

import melons.innocent.core.motion.Spot;

import java.util.Optional;

/**
 * A fall's tick as the world outside sees it: the free-fall engine is run, and then the world decides whether the
 * thing has come down onto something. It has where its feet, going down, passed the height of a surface under them
 * that some engine is bound to walk on: it is stood there, going on over the ground as it was, and from the next
 * tick the engine bound for that surface walks it. Otherwise it is falling still.
 *
 * @param grounds the surfaces there are, and which engine walks on each
 * @param fall    the free-fall engine
 * @param pull    how hard the place pulls down, in centimetres a second each second
 */
public record Descent(Grounds grounds, FreeFall fall, double pull) {

    /**
     * What came of a tick of a fall: still falling, or come down.
     *
     * @param fell   where it is and how it goes, if it is falling still; where it came down, if it has
     * @param landed what it came down onto, with what that surface tells it there; nothing, falling still
     */
    public record Came(Fell fell, Optional<Grounds.Landed> landed) {

        /** On its feet where it came down, going over the ground as it fell. */
        public Trod trod() {
            return new Trod(fell.feet(), new Spot(fell.going().across(), 0, fell.going().along()));
        }
    }

    /** The falling thing {@code seconds} later. */
    public Came stepped(final Fell now, final Pacing.Figure figure, final Room room, final double seconds) {
        final FreeFall.Fallen fallen = fall.fallen(now, figure, room, pull, seconds);
        final Spot feet = fallen.fell().feet();
        if (fallen.fell().going().up() <= 0 || feet.up() < fallen.from().up()) {
            // the highest surface under where it now is that its feet were over and are now at or under
            final Optional<Grounds.Landed> under = grounds.under(new Spot(feet.across(), fallen.from().up(),
                    feet.along()), 0, fallen.from().up() - feet.up());
            if (under.isPresent()) {
                final Spot down = new Spot(feet.across(), under.get().footing().high(), feet.along());
                return new Came(new Fell(down, fallen.fell().going()), under);
            }
        }
        return new Came(fallen.fell(), Optional.empty());
    }
}
