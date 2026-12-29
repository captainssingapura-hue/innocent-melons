package melons.innocent.grounds.core;

import melons.innocent.core.motion.Spot;

import java.util.Optional;

/**
 * A top that curves, asked where it is and never told in pieces: a road's, as its line goes, climbs and leans. A tyre
 * on it goes over no joins, for there are none.
 */
@FunctionalInterface
public interface Curved {

    /** How it is over or under a spot: nothing, where it says nothing of there. */
    Optional<Over> over(double across, double along);

    /**
     * It at a spot.
     *
     * @param high  how high it is
     * @param faces which way it faces there, one long
     */
    record Over(double high, Spot faces) {
    }

    /** Such a top told in lengths: of each what it is there, wherever else it goes over or under that. */
    @FunctionalInterface
    interface Along {

        /** It from one place along it to another, by how many come before them. */
        Curved between(int from, int to);
    }
}
