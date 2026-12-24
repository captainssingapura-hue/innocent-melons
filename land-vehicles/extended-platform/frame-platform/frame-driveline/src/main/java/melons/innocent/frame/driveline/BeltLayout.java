package melons.innocent.frame.driveline;

import melons.innocent.extended.belts.Serpentine;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.List;

/**
 * Where a belt on an engine's front runs, in a frame of its own: about the crank's line where the block begins, to the
 * right, up and ahead, tipped as the engine is.
 *
 * @param wide  how wide the belt is
 * @param rim   how wide the pulleys it runs on are
 * @param ahead how far ahead its middle is
 * @param all   what it runs round, in the order it comes to them, round to the left
 */
record BeltLayout(double wide, double rim, double ahead, List<Turned> all) {

    /** How thick a belt is, ribs and all. */
    static final double THICK = 0.45;
    /** How wide a belt of six ribs is, and its pulleys. */
    private static final double SIX = 2.14;
    private static final double SIX_RIM = 2.7;

    /** What a belt runs round. */
    enum What { CRANK, IDLER, ALTERNATOR, UPPER_IDLER, PUMP, COMPRESSOR, TENSIONER, STEERING }

    /**
     * Something the belt runs round.
     *
     * @param what   what it is
     * @param at     where its middle is
     * @param round  how far round it is where the belt lies
     * @param backed whether the belt's back is on it
     */
    record Turned(What what, Spot at, double round, boolean backed) {
    }

    BeltLayout {
        all = List.copyOf(all);
    }

    /**
     * The light pickup's. One belt, from the crank to the alternator on the right, the water pump over the crank and
     * the air conditioning's compressor on the left; an idler either side of the crank and one beside the pump press on
     * its back, so that it goes further round what it drives. That on the left is the tensioner's. All chosen.
     */
    BeltLayout() {
        this(SIX, SIX_RIM, 8.7, List.of(new Turned(What.CRANK, new Spot(0, 0), 8, false),
                new Turned(What.IDLER, new Spot(12.6, 6), 3.2, true),
                new Turned(What.ALTERNATOR, new Spot(31, 5.5), 2.9, false),
                new Turned(What.UPPER_IDLER, new Spot(11.5, 15), 3, true),
                new Turned(What.PUMP, new Spot(0, 18), 6, false),
                new Turned(What.COMPRESSOR, new Spot(-31, 5.5), 5.6, false),
                new Turned(What.TENSIONER, new Spot(-12.6, 6), 3.4, true)));
    }

    /** What of it is {@code what}. */
    Turned of(final What what) {
        return all.stream().filter(t -> t.what() == what).findFirst().orElseThrow();
    }

    Turned crank() {
        return of(What.CRANK);
    }

    Turned alternator() {
        return of(What.ALTERNATOR);
    }

    Turned pump() {
        return of(What.PUMP);
    }

    Turned compressor() {
        return of(What.COMPRESSOR);
    }

    /** How many times {@code turned} goes round to the crank's once: less than nought, the other way. */
    double faster(final Turned turned) {
        final double more = THICK / 2 + 0.02;
        return (crank().round() + more) / (turned.round() + more) * (turned.backed() ? -1 : 1);
    }

    /** The line its middle runs along. */
    Serpentine line() {
        return new Serpentine(all().stream().map(t -> new Serpentine.Wheel(t.at(), t.round() + THICK / 2 + 0.02,
                t.backed())).toList());
    }

    /**
     * The heavy one's, for all but the air conditioning, as its engine's is said to run: crank, tensioner, water pump,
     * idler, alternator, idler, steering pump; 80.2 inches of six ribs, as one sold for it is. Where each is is chosen
     * to come to that.
     */
    BeltLayout heavy() {
        return new BeltLayout(SIX, SIX_RIM, 15, List.of(new Turned(What.CRANK, new Spot(0, 0), 8.5, false),
                new Turned(What.TENSIONER, new Spot(8.6, 11.4), 3.6, true),
                new Turned(What.PUMP, new Spot(0, 20.5), 6.5, false),
                new Turned(What.UPPER_IDLER, new Spot(-12.5, 17.5), 3.2, true),
                new Turned(What.ALTERNATOR, new Spot(-40, 21), 3.1, false),
                new Turned(What.IDLER, new Spot(-16, 8.5), 3.2, true),
                new Turned(What.STEERING, new Spot(-27.5, 2), 7, false)));
    }

    /** Its second belt, behind that, of four ribs: from the crank to the compressor and back. All chosen. */
    BeltLayout climate() {
        return new BeltLayout(1.42, 2, 11, List.of(new Turned(What.CRANK, new Spot(0, 0), 8.2, false),
                new Turned(What.COMPRESSOR, new Spot(40, 21), 6.2, false)));
    }
}
