package melons.innocent.frame.driveline;

import melons.innocent.extended.belts.Serpentine;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.List;

/**
 * Where the belt on the engine's front runs, in a frame of its own: about the crank's line where the block begins, to
 * the right, up and ahead, tipped as the engine is. One belt, from the crank to the alternator on the right, the water
 * pump over the crank and the air conditioning's compressor on the left; an idler either side of the crank and one
 * beside the pump press on its back, so that it goes further round what it drives. That on the left is the tensioner's.
 * All chosen, about a light pickup's.
 */
record BeltLayout() {

    /** The belt: six ribs wide; how thick; how far ahead its middle is. */
    static final double WIDE = 2.14;
    static final double THICK = 0.45;
    static final double AHEAD = 8.7;

    /**
     * Something the belt runs round.
     *
     * @param at     where its middle is
     * @param round  how far round it is where the belt lies
     * @param backed whether the belt's back is on it
     */
    record Turned(Spot at, double round, boolean backed) {
    }

    Turned crank() {
        return new Turned(new Spot(0, 0), 8, false);
    }

    Turned idler() {
        return new Turned(new Spot(12.6, 6), 3.2, true);
    }

    Turned alternator() {
        return new Turned(new Spot(31, 5.5), 2.9, false);
    }

    Turned upperIdler() {
        return new Turned(new Spot(11.5, 15), 3, true);
    }

    Turned pump() {
        return new Turned(new Spot(0, 18), 6, false);
    }

    Turned compressor() {
        return new Turned(new Spot(-31, 5.5), 5.6, false);
    }

    Turned tensioner() {
        return new Turned(new Spot(-12.6, 6), 3.4, true);
    }

    /** How many times {@code turned} goes round to the crank's once: less than nought, the other way. */
    double faster(final Turned turned) {
        final double more = THICK / 2 + 0.02;
        return (crank().round() + more) / (turned.round() + more) * (turned.backed() ? -1 : 1);
    }

    /** All of them, in the order it comes to them. */
    List<Turned> all() {
        return List.of(crank(), idler(), alternator(), upperIdler(), pump(), compressor(), tensioner());
    }

    /** The line its middle runs along. */
    Serpentine line() {
        return new Serpentine(all().stream().map(t -> new Serpentine.Wheel(t.at(), t.round() + THICK / 2 + 0.02,
                t.backed())).toList());
    }
}
