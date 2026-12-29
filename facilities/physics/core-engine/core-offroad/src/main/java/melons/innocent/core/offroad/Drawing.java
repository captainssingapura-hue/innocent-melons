package melons.innocent.core.offroad;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.vehicles.Hitch;
import melons.innocent.core.vehicles.Sheet;

/**
 * A vehicle and one it draws, put together from their sheets: what the engine goes by of each, the one ahead set up for
 * the load on it, and how they are joined.
 *
 * @param ahead  the one that draws
 * @param behind the one it draws
 * @param by     how they are joined
 */
public record Drawing(Build ahead, Build behind, Coupling by) {

    /** How far what lies on a plate rocks, and what hangs on a hook, in degrees. */
    private static final double PLATE = 13;
    private static final double EYE = 25;

    /**
     * Refused, where the one ahead has nothing to draw by, or the other nothing to be drawn by, or not of that
     * sort.
     */
    public Drawing(final Sheet ahead, final Sheet behind) {
        this(new FromSheet(ahead), new FromSheet(behind));
    }

    private Drawing(final FromSheet ahead, final FromSheet behind) {
        this(ahead, behind, ahead.hitch(true).orElseThrow(() -> new IllegalArgumentException("it draws nothing")),
                behind .hitch(false).orElseThrow(() -> new IllegalArgumentException("nothing draws it")));
    }

    private Drawing(final FromSheet ahead, final FromSheet behind, final Hitch draws, final Hitch drawn) {
        this(ahead.bearing(behind.borne()).build(), behind.build(), draws, drawn, new Swings(ahead.sheet(), draws,
                behind .sheet(), drawn).most());
    }

    private Drawing(final Build ahead, final Build behind, final Hitch draws, final Hitch drawn, final double swings) {
        this(ahead, behind, new Coupling(new Spot(0, draws.up(), -draws.behind()).minus(ahead.middle()), new Spot(0,
                drawn.up(), -drawn.behind()).minus(behind.middle()), draws.sort() == Hitch.Sort.EYE, swings,
                        Math.toRadians(draws.sort() == Hitch.Sort.EYE ? EYE : PLATE)));
        if (draws.sort() != drawn.sort()) {
            throw new IllegalArgumentException("a pin goes into a plate and an eye over a hook");
        }
    }

    /** {@code head} drawing the other, which is turned as {@code turned} says, standing where the two then meet. */
    public Rough drawn(final Rough head, final Turn turned) {
        final Spot pin = head.moves().at().plus(head.moves().turned().turned(by.ahead()));
        final Spot nought = pin.minus(turned.turned(by.behind().plus(behind.middle())));
        return head.drawing(new Behind(new Rough(behind, nought, turned, head.gravity(), head.round()), by));
    }
}
