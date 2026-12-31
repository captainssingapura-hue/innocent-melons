package melons.innocent.demos.aotai;

import melons.innocent.grounds.leaves.LandLeaves;
import melons.innocent.grounds.real.Gathering;
import melons.innocent.grounds.real.KeptLand;
import melons.innocent.grounds.real.Mapped;
import melons.innocent.grounds.real.Place;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.real.Valley;
import melons.innocent.grounds.works.Base;
import melons.innocent.towers.core.Tower;

import java.util.List;

/**
 * A farmed valley north of the Ao-Tai ridge as a small map of its own, 8 km by 4 km round 34.055 N, 107.56 E: a river
 * along its floor, villages beside it, fields, and woods up its sides. Small enough for every tree of its woods and
 * every patch of its fields and grass to be stood in as a stand-in, so it shows how the place looks.
 */
public record ValleyBase() {

    private static final int FINE = 5;

    /** Where it is. */
    public Place place() {
        return new Valley().place();
    }

    /** Where a walk of it begins. */
    public String start() {
        return "2086,488,251,70";
    }

    /** What its leaves are filled with, out of what was downloaded: all that is known of it. */
    public LandLeaves leaves() {
        return new Gathering(place()).leaves();
    }

    /** Its land. */
    public RealLand land() {
        return new KeptLand(place()).land(FINE);
    }

    public Base base() {
        return base(land());
    }

    /** The base on {@code real}, which is its land. */
    Base base(final RealLand real) {
        return new Mapped(real).base("A valley north of the Ao-Tai ridge, with what grows there", List.of(
                new Tower()), List.of(), start());
    }
}
