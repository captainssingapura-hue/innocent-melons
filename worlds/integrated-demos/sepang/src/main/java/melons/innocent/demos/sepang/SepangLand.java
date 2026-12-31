package melons.innocent.demos.sepang;

import melons.innocent.grounds.leaves.LandLeaves;
import melons.innocent.grounds.real.Covering;
import melons.innocent.grounds.real.Gathering;
import melons.innocent.grounds.real.KeptLand;
import melons.innocent.grounds.real.Place;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.real.Stone;
import melons.innocent.grounds.real.Woodland;

/**
 * The country round the racing circuit of Sepang in Malaysia, 16 km each way: low hills under oil palms, with an
 * airport to the west and new towns to the north. It is the land the circuit is to be built on, and no road is on it
 * yet.
 */
public record SepangLand() {

    /** Its middle, degrees north and east, and how far it reaches each way, in metres. */
    private static final double NORTH = 2.76;
    private static final double EAST = 101.738;
    private static final double REACH = 16_000;
    /** What no height there comes near: no snow lies, trees grow everywhere, and there are some if no map says. */
    private static final double NOWHERE = 9_999;
    /** How many halvings finer than its points the land is drawn near the eye and walked on, unless said. */
    private static final int FINE = 5;

    /** Where it is. */
    public Place place() {
        return new Place("Sepang", NORTH, EAST, REACH, REACH, new Covering(NOWHERE, NOWHERE, NOWHERE,
                Stone.UNSAID, Woodland.TROPICAL));
    }

    /** What its leaves are filled with, out of what was downloaded: all that is known of it. */
    public LandLeaves leaves() {
        return new Gathering(place()).leaves();
    }

    /** Its land: as it is measured, made smooth between the points, with no circuit on it yet. */
    public RealLand land() {
        return new KeptLand(place()).land(FINE);
    }

    /** Where a walk of it begins: 120 m up south of where the circuit is, facing north over it. */
    public String start() {
        return "0,-1500,0,120";
    }
}
