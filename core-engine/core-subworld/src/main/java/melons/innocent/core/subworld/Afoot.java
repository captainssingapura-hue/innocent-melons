package melons.innocent.core.subworld;

import melons.innocent.core.motion.Spot;

import java.util.Optional;

/**
 * A walker's tick as the world outside sees it: the engine bound for the surface it is on is run, and then the
 * world decides what the walker is on. Where the engine kept its surface, another surface lying a step or less
 * over the walker's feet is stepped up onto. Where the engine says the walker has left its surface, the world looks
 * for what lies under where it was making for, a step up at most and a drop down at most, with room for it there:
 * that is landed on, and from the next tick the engine bound for that surface walks it. Where there is nothing, the
 * walker stays at the edge it came to.
 *
 * @param grounds the surfaces there are, and which engine walks on each
 * @param drops   how far down a walker lands from an edge at once, in centimetres
 */
public record Afoot(Grounds grounds, double drops) {

    /** How a tick came out. */
    public enum Came {
        /** Still on its surface. */
        KEPT,
        /** Stepped up onto another surface lying over its own. */
        STEPPED_ONTO,
        /** Left its surface and landed on another. */
        LANDED_ON,
        /** Left its surface where nothing is to be landed on, and stayed at the edge. */
        STAYED_AT_THE_EDGE
    }

    /**
     * A walker after a tick.
     *
     * @param trod where it is and how it goes
     * @param on   the surface it is now on
     * @param came how the tick came out
     */
    public record Stood(Trod trod, Walkable on, Came came) {
    }

    /** The walker {@code seconds} later. */
    public Stood stepped(final Trod now, final Walkable on, final Pacing.Asked asked, final Pacing.Figure figure,
                         final Room room, final double seconds) {
        final Pacing pacing = grounds.pacing(on).orElseThrow(() -> new IllegalStateException(
                "a walker on " + on.provider() + ", which no engine is bound to walk on"));
        final Paced paced = pacing.paced(now, asked, figure, on, room, seconds);
        if (paced instanceof Paced.Left left) {
            final Optional<Grounds.Landed> landed = grounds.under(left.toward(), figure.steps(), drops);
            if (landed.isPresent() && landed.get().on() != on) {
                final Spot feet = new Spot(left.toward().across(), landed.get().footing().high(),
                        left.toward().along());
                if (room.clear(figure.box(feet))) {
                    return new Stood(new Trod(feet, left.trod().going()), landed.get().on(), Came.LANDED_ON);
                }
            }
            return new Stood(new Trod(left.trod().feet()), on, Came.STAYED_AT_THE_EDGE);
        }
        final Trod trod = paced.trod();
        final Optional<Grounds.Landed> over = grounds.under(trod.feet(), figure.steps(), 0);
        if (over.isPresent() && over.get().on() != on && over.get().footing().high() > trod.feet().up()) {
            final Spot feet = new Spot(trod.feet().across(), over.get().footing().high(), trod.feet().along());
            if (room.clear(figure.box(feet))) {
                return new Stood(new Trod(feet, trod.going()), over.get().on(), Came.STEPPED_ONTO);
            }
        }
        return new Stood(trod, on, Came.KEPT);
    }
}
