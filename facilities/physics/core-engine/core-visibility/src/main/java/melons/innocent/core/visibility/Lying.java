package melons.innocent.core.visibility;

/** How a box lies to a region that is asked about. */
public enum Lying {
    /** None of it is in the region. */
    OUT,
    /** Some of it is, or may be. */
    PARTLY,
    /** All of it is, and so is whatever is in it. */
    WHOLLY
}
