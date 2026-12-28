package melons.innocent.powertrain.petrol.front;

import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.belts.BeltLayout;

import java.util.List;

/** Where the belts on the petrol engines' fronts run, each of a belt's own ribs' width. */
public record BeltRuns() {

    /** How wide a belt of six ribs is, and its pulleys. */
    private static final double SIX = 2.14;
    private static final double SIX_RIM = 2.7;

    /**
     * One belt for all of it, from the crank to the alternator on the right, the water pump over the crank and
     * the air conditioning's compressor on the left; an idler either side of the crank and one beside the pump press on
     * its back, so that it goes further round what it drives. That on the left is the tensioner's. All chosen.
     */
    public BeltLayout one() {
        return new BeltLayout(SIX, SIX_RIM, 8.7, List.of(turned(BeltLayout.What.CRANK, new Spot(0, 0), 8),
                pressing(BeltLayout.What.IDLER, new Spot(12.6, 6), 3.2),
                turned(BeltLayout.What.ALTERNATOR, new Spot(31, 5.5), 2.9),
                pressing(BeltLayout.What.UPPER_IDLER, new Spot(11.5, 15), 3),
                turned(BeltLayout.What.PUMP, new Spot(0, 18), 6),
                turned(BeltLayout.What.COMPRESSOR, new Spot(-31, 5.5), 5.6),
                pressing(BeltLayout.What.TENSIONER, new Spot(-12.6, 6), 3.4)));
    }

    /**
     * The first of two, for all but the air conditioning, as the pushrod V8's is said to run: crank, tensioner, water
     * pump, idler, alternator, idler, steering pump; 80.2 inches of six ribs, as one sold for it is. Where each is is
     * chosen to come to that.
     */
    public BeltLayout main() {
        return new BeltLayout(SIX, SIX_RIM, 15, List.of(turned(BeltLayout.What.CRANK, new Spot(0, 0), 8.5),
                pressing(BeltLayout.What.TENSIONER, new Spot(8.6, 11.4), 3.6),
                turned(BeltLayout.What.PUMP, new Spot(0, 20.5), 6.5),
                pressing(BeltLayout.What.UPPER_IDLER, new Spot(-12.5, 17.5), 3.2),
                turned(BeltLayout.What.ALTERNATOR, new Spot(-40, 21), 3.1),
                pressing(BeltLayout.What.IDLER, new Spot(-16, 8.5), 3.2),
                turned(BeltLayout.What.STEERING, new Spot(-27.5, 2), 7)));
    }

    /** The second, behind that, of four ribs: from the crank to the compressor and back. All chosen. */
    public BeltLayout climate() {
        return new BeltLayout(1.42, 2, 11, List.of(turned(BeltLayout.What.CRANK, new Spot(0, 0), 8.2),
                turned(BeltLayout.What.COMPRESSOR, new Spot(40, 21), 6.2)));
    }

    private BeltLayout.Turned turned(final BeltLayout.What what, final Spot at, final double round) {
        return new BeltLayout.Turned(what, at, round, false);
    }

    /** One the belt's back is on. */
    private BeltLayout.Turned pressing(final BeltLayout.What what, final Spot at, final double round) {
        return new BeltLayout.Turned(what, at, round, true);
    }
}
