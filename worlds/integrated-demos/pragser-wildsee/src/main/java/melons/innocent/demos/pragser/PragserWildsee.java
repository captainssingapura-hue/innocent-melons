package melons.innocent.demos.pragser;

import melons.innocent.grounds.leaves.LandLeaves;
import melons.innocent.grounds.real.Covering;
import melons.innocent.grounds.real.Gathering;
import melons.innocent.grounds.real.KeptLand;
import melons.innocent.grounds.real.Place;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.real.Sounded;
import melons.innocent.grounds.real.Stone;
import melons.innocent.grounds.real.Woodland;

import java.util.List;

/**
 * Pragser Wildsee (Lago di Braies) in the Dolomites and the mountains round it, 16 km each way: a lake that a slide
 * from the mountains dammed, at the head of its valley, with the Seekofel's face over its south end. The lake is not in
 * the middle but some 2 km to the west and north of it, so that all of the place lies within one file of the elevation
 * data.
 */
public record PragserWildsee() {

    /** Its middle, degrees north and east, and how far it reaches each way, in metres. */
    private static final double NORTH = 46.68;
    private static final double EAST = 12.11;
    private static final double REACH = 16_000;
    /**
     * What covers it where the land cover map says nothing, as it is in summer: woods up to some 2,000 m, meadow over
     * them, scree from 2,400 m, and lasting snow nowhere. Rough figures, not measured. Its mountains are of the Main
     * Dolomite, as all the eastern Dolomites are, and its woods of spruce and larch.
     */
    private static final double WOODS = 2_000;
    private static final double SCREE = 2_400;
    private static final double NOWHERE = 9_999;
    /** The lake as the map writes it, and how deep it is known to go, in metres. */
    private static final Sounded LAKE = new Sounded("Pragser Wildsee - Lago di Braies", 36);
    /** How many halvings finer than its points the land is drawn near the eye and walked on, unless said. */
    static final int FINE = 5;

    /** Where it is. */
    public Place place() {
        return new Place("Pragser Wildsee", NORTH, EAST, REACH, REACH, new Covering(NOWHERE, SCREE, WOODS,
                Stone.DOLOMITE, Woodland.ALPINE));
    }

    /**
     * What its leaves are filled with, out of what was downloaded: all that is known of it, with the province's own
     * survey of its ground and the depth of its lake.
     */
    public LandLeaves leaves() {
        return new Gathering(place()).surveyed(FINE).sounded(List.of(LAKE)).leaves();
    }

    /**
     * Its land: as it is measured, made smooth between the points, and round the lake as finely as the province has
     * surveyed it; with the lake and its bed in it.
     */
    public RealLand land() {
        return new KeptLand(place()).land(FINE);
    }

    /** Where a walk of it begins: 60 m over the lake's north end, facing the Seekofel down the length of it. */
    public String start() {
        return "-1970,1960,198,60";
    }
}
