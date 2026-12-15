package melons.innocent.core.subworld;

import melons.innocent.core.motion.Spot;

import java.util.Optional;

/**
 * A walker's tick as the world outside sees it: the engine bound for the surface it is on is run, and then the
 * world decides what the walker is on. Where the engine kept its surface, another surface lying no more than a
 * threshold over the walker's feet is gone up onto. Where the engine says the walker has left its surface, the
 * world looks for what lies under where it was making for, the threshold up at most and a drop down at most, with
 * room for it there: that is gone onto, and from the next tick the engine bound for that surface walks it. Where
 * there is nothing, the walker goes off the edge, going as it was, and is on nothing: it is free fall's from then,
 * which the world hands it to. Only where there is no room beyond the edge does it stay there.
 *
 * <p>Going from one surface to another is made without a jump: the walker's feet come to the height of what it is
 * now on a little at a time, by so much for the way it has gone and by a little even standing, so a walker runs
 * up onto a kerb as up a short ramp. On one smooth surface its feet are simply where the surface is.
 *
 * @param grounds the surfaces there are, and which engine walks on each
 * @param drops   how far down a walker goes from an edge onto what lies under it, in centimetres
 */
public record Afoot(Grounds grounds, double drops) {

    /** How much its feet rise or sink for the way it has gone, and how fast standing, centimetres a second. */
    private static final double RISES = 0.7;
    private static final double SETTLES = 90;

    /** How a tick came out. */
    public enum Came {
        /** Still on its surface. */
        KEPT,
        /** Gone up onto another surface lying over its own. */
        STEPPED_ONTO,
        /** Left its surface and gone onto another. */
        LANDED_ON,
        /** Left its surface where nothing is to be gone onto, and gone off its edge: it is on nothing now. */
        WALKED_OFF,
        /** Left its surface where nothing is to be gone onto and there is no room beyond, and stayed at the edge. */
        STAYED_AT_THE_EDGE
    }

    /**
     * A walker after a tick.
     *
     * @param trod    where it is and how it goes, its feet as high as they have come to
     * @param on      the surface it is now on
     * @param footing what that surface tells it where it stands
     * @param came    how the tick came out
     */
    public record Stood(Trod trod, Walkable on, Footing footing, Came came) {
    }

    /** The walker {@code seconds} later. */
    public Stood stepped(final Trod now, final Walkable on, final Pacing.Asked asked, final Pacing.Figure figure,
                         final Room room, final double seconds) {
        final Stood next = decided(now, on, asked, figure, room, seconds);
        final Spot feet = next.trod().feet();
        final double gone = Math.hypot(feet.across() - now.feet().across(), feet.along() - now.feet().along());
        final double most = Math.max(gone * RISES, SETTLES * seconds);
        final double high = now.feet().up() + Math.clamp(next.footing().high() - now.feet().up(), -most, most);
        return new Stood(new Trod(new Spot(feet.across(), high, feet.along()), next.trod().going()), next.on(),
                next.footing(), next.came());
    }

    /** Where the walker is and what it is on, its feet at its surface's own height. */
    private Stood decided(final Trod now, final Walkable on, final Pacing.Asked asked, final Pacing.Figure figure,
                          final Room room, final double seconds) {
        final Pacing pacing = grounds.pacing(on).orElseThrow(() -> new IllegalStateException(
                "a walker on " + on.provider() + ", which no engine is bound to walk on"));
        final Paced paced = pacing.paced(now, asked, figure, on, room, seconds);
        if (paced instanceof Paced.Left left) {
            final Optional<Grounds.Landed> landed = grounds.under(here(left.toward(), on, now), figure.steps(),
                    drops);
            if (landed.isPresent() && landed.get().on() != on) {
                final Spot feet = new Spot(left.toward().across(), landed.get().footing().high(),
                        left.toward().along());
                if (figure.fits(room, feet)) {
                    return new Stood(new Trod(feet, left.trod().going()), landed.get().on(),
                            landed.get().footing(), Came.LANDED_ON);
                }
            }
            // nothing to go onto: off the edge it goes, on nothing, if there is room for it there
            final Spot off = here(left.toward(), on, now);
            if (figure.fits(room, off)) {
                return new Stood(new Trod(off, left.trod().going()), on, footing(on, left.trod().feet()),
                        Came.WALKED_OFF);
            }
            return new Stood(new Trod(left.trod().feet()), on, footing(on, left.trod().feet()),
                    Came.STAYED_AT_THE_EDGE);
        }
        final Trod trod = paced.trod();
        final Optional<Grounds.Landed> over = grounds.under(trod.feet(), figure.steps(), 0);
        if (over.isPresent() && over.get().on() != on && over.get().footing().high() > trod.feet().up()) {
            final Spot feet = new Spot(trod.feet().across(), over.get().footing().high(), trod.feet().along());
            if (figure.fits(room, feet)) {
                return new Stood(new Trod(feet, trod.going()), over.get().on(), over.get().footing(),
                        Came.STEPPED_ONTO);
            }
        }
        return new Stood(trod, on, footing(on, trod.feet()), Came.KEPT);
    }

    /** {@code toward} as high as the surface {@code on} is where the walker last stood on it. */
    private Spot here(final Spot toward, final Walkable on, final Trod now) {
        return new Spot(toward.across(), footing(on, now.feet()).high(), toward.along());
    }

    private Footing footing(final Walkable on, final Spot feet) {
        return on.under(feet.across(), feet.along(), feet.up() + drops, 2 * drops)
                .orElse(new Footing(feet.up(), 1));
    }
}
