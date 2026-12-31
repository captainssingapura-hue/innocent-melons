package melons.innocent.demos.everest;

import melons.innocent.grounds.leaves.LandLeaves;
import melons.innocent.grounds.real.Gathering;
import melons.innocent.grounds.real.KeptLand;
import melons.innocent.grounds.real.Place;
import melons.innocent.grounds.real.RealLand;

/** The land of Mount Everest, with nothing built on it. */
public record EverestLand() {

    /** How many halvings finer than its points the land is drawn near the eye and walked on, unless said. */
    private static final int FINE = 5;

    /** Where it is. */
    public Place place() {
        return new Place("everest");
    }

    /** What its leaves are filled with, out of what was downloaded: all that is known of it. */
    public LandLeaves leaves() {
        return new Gathering(place()).leaves();
    }

    /** Its land: as it is measured, made smooth between the points. */
    public RealLand land() {
        return new KeptLand(place()).land(FINE);
    }
}
