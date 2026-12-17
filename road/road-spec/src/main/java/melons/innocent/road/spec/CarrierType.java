package melons.innocent.road.spec;

/**
 * What sort of thing carries a place on a road, and no more of it than that: what a default may turn on. A
 * {@link Carrier} is one of them, stated with all its sizes.
 */
public enum CarrierType {

    /** The ground, made up or cut down to the road. */
    EARTH,
    /** A deck, on piers. */
    DECK,
    /** Open to the sky, between walls that hold the ground back. */
    TRENCH,
    /** A box or a bore under the ground. */
    TUNNEL;

    /** Whether the road is dug into the ground there. */
    public boolean dug() {
        return this == TRENCH || this == TUNNEL;
    }
}
