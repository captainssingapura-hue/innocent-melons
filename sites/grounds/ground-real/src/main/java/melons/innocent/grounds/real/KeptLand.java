package melons.innocent.grounds.real;

import melons.innocent.grounds.kept.KeptLeaves;
import melons.innocent.grounds.leaves.LandLeaves;

/**
 * The land of a real place as it is opened: out of the leaves that are kept of it, and nothing else. Nothing that was
 * downloaded is looked at, and nothing is gathered: where they are not kept, or are of the place as it was said before,
 * it is said how they are filled.
 *
 * @param place the place, as the project says it
 */
public record KeptLand(Place place) {

    private static final String FILL = "fill them first, in innocent-melons: mvn -o -pl"
            + " worlds/integrated-demos/the-leaves exec:java";

    /** Whether its leaves are kept. */
    public boolean had() {
        return new KeptLeaves().had(place.name());
    }

    /** Its leaves. */
    public LandLeaves leaves() {
        final KeptLeaves kept = new KeptLeaves();
        if (!had()) {
            throw new IllegalStateException("no leaves are kept of " + place.name() + " in " + kept.of(place.name())
                    + "; " + FILL);
        }
        final LandLeaves leaves = read(kept);
        if (!new Place(leaves).equals(place)) {
            throw new IllegalStateException("the leaves kept in " + kept.of(place.name()) + " are of "
                    + new Place(leaves) + " and not of " + place + "; " + FILL);
        }
        return leaves;
    }

    private LandLeaves read(final KeptLeaves kept) {
        try {
            return kept.leaves(place.name());
        } catch (final IllegalArgumentException wrong) {
            throw new IllegalStateException("the leaves kept in " + kept.of(place.name()) + " are not to be read; "
                    + FILL, wrong);
        }
    }

    /** Its land, as fine as {@code -Dland.fine=} says; else {@code usual} halvings finer than its points. */
    public RealLand land(final int usual) {
        return new RealLand(leaves(), usual);
    }
}
