package melons.innocent.demos.silverstone;

import melons.innocent.grounds.leaves.FinerHeights;
import melons.innocent.grounds.leaves.LandLeaves;
import melons.innocent.grounds.leaves.NaturalLand;
import melons.innocent.grounds.real.Covering;
import melons.innocent.grounds.real.Farming;
import melons.innocent.grounds.real.Gathering;
import melons.innocent.grounds.real.KeptLand;
import melons.innocent.grounds.real.Place;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.real.Stone;
import melons.innocent.grounds.real.Woodland;

/**
 * The country round Silverstone in England, 16 km each way: the level top of a low hill, an airfield in its time, with
 * the villages, fields and woods round it. It is the land the racing circuit is built on, and no road is on it
 * here. Its middle is some 900 m north of the circuit's, so that all of it lies north of 52 degrees.
 */
public record SilverstoneLand() {

    /** Its middle, degrees north and east, and how far it reaches each way, in metres. */
    private static final double NORTH = 52.08;
    private static final double EAST = -1.015;
    private static final double REACH = 16_000;
    /** What no height there comes near: no snow lasts, no scree lies, and meadow is what is there if no map says. */
    private static final double NOWHERE = 9_999;
    /** How many halvings finer than its points the land is drawn near the eye and walked on, unless said. */
    private static final int FINE = 5;

    /** Where it is. */
    public Place place() {
        return new Place("Silverstone", NORTH, EAST, REACH, REACH, new Covering(NOWHERE, NOWHERE, 0,
                Stone.UNSAID, Woodland.UNSAID, Farming.ENGLISH));
    }

    /**
     * What its leaves are filled with, out of what was downloaded: all that is known of it, with its country's own
     * survey of its ground.
     */
    public LandLeaves leaves() {
        return new Gathering(place()).surveyed(FINE).leaves();
    }

    /**
     * Its land: as it is measured, made smooth between the points, and round the circuit as finely as the country has
     * surveyed it, the banks beside the track and the bed it lies in among it; with no circuit on it yet.
     */
    public RealLand land() {
        return new KeptLand(place()).land(FINE);
    }

    /**
     * Its land as it is measured the world over, and made smooth between the points: what anyone may have of it, with
     * nothing of the country's own survey.
     */
    public RealLand measured() {
        return new RealLand(new KeptLand(place()).leaves().with(new NaturalLand().finer(), new FinerHeights()), FINE);
    }

    /** Where a walk of it begins: 120 m over the south end of where the circuit is, facing north along it. */
    public String start() {
        return "-100,-2500,0,120";
    }
}
