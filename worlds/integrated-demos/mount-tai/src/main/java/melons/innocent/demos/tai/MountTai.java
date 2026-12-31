package melons.innocent.demos.tai;

import melons.innocent.grounds.leaves.LandLeaves;
import melons.innocent.grounds.real.Covering;
import melons.innocent.grounds.real.Gathering;
import melons.innocent.grounds.real.KeptLand;
import melons.innocent.grounds.real.Place;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.real.Stone;

/**
 * Mount Tai (泰山) of Shandong and the land round it, 32 km each way: the whole mountain, the city of Tai'an at its
 * foot, and the hills behind it to the north. The summit is not in the middle but some 7 km to the west of it, so that
 * all of the place lies within one file of the elevation data and one of the land cover; west of the summit there are
 * still 9 km, down to the plain.
 */
public record MountTai() {

    /** Its middle, degrees north and east, and how far it reaches each way, in metres. */
    private static final double NORTH = 36.27;
    private static final double EAST = 117.18;
    private static final double REACH = 32_000;
    /**
     * What covers it where the land cover map says nothing: woods up to where the top's low shrubs and meadow begin,
     * and neither scree nor lasting snow anywhere, so high that nothing reaches it. Its rock is granite and old gneiss;
     * the limestone round it to the north is not told apart from that yet.
     */
    private static final double WOODS = 1_400;
    private static final double NOWHERE = 9_999;
    /** How many halvings finer than its points the land is drawn near the eye and walked on, unless said. */
    private static final int FINE = 5;

    /** Where it is. */
    public Place place() {
        return new Place("Mount Tai", NORTH, EAST, REACH, REACH, new Covering(NOWHERE, NOWHERE, WOODS, Stone.GRANITE));
    }

    /** What its leaves are filled with, out of what was downloaded: all that is known of it. */
    public LandLeaves leaves() {
        return new Gathering(place()).leaves();
    }

    /** Its land: as it is measured, made smooth between the points. */
    public RealLand land() {
        return new KeptLand(place()).land(FINE);
    }

    /**
     * Where a walk of it begins: over Tai'an, 9 km south of the summit and 400 m over the ground, facing the summit,
     * the side it is known by.
     */
    public String start() {
        return "-5000,-10500,-10,400";
    }
}
