package melons.innocent.demos.aotai;

import melons.innocent.grounds.leaves.LandLeaves;
import melons.innocent.grounds.real.Gathering;
import melons.innocent.grounds.real.KeptLand;
import melons.innocent.grounds.real.Mapped;
import melons.innocent.grounds.real.Place;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.real.Start;
import melons.innocent.grounds.works.Base;
import melons.innocent.towers.core.Tower;

import java.util.List;

/**
 * The Ao-Tai ridge as a base to build on, with what is built there: what its own walk opens, and what a variant of it
 * begins from.
 */
public record AoTaiBase() {

    /** How many halvings finer than its points the land is drawn near the eye and walked on, unless said. */
    private static final int FINE = 5;

    /** Where it is. */
    public Place place() {
        return new Place("aotai");
    }

    /** What its leaves are filled with, out of what was downloaded: all that is known of it, with its lakes. */
    public LandLeaves leaves() {
        return new Gathering(place()).sized(new AoTaiLakes().all()).leaves();
    }

    /** Its land. */
    public RealLand land() {
        return new KeptLand(place()).land(FINE);
    }

    public Base base() {
        final RealLand real = land();
        return new Mapped(real).base("The Ao-Tai ridge, from real elevation data, and what is built there",
                List.of(new Tower()), new OnAoTai().composed(), new Start(real).at());
    }
}
