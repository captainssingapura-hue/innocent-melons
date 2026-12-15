package melons.innocent.road.spec;

/** A side of a road, going along it. */
public enum Side {
    LEFT, RIGHT;

    /** Across a road, the right is above nothing and the left below: -1 for the left, 1 for the right. */
    public int sign() {
        return this == LEFT ? -1 : 1;
    }
}
