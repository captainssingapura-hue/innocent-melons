package melons.innocent.plants.mocks;

/**
 * How a plant looks at a time of the year.
 *
 * @param leaf   how it has its leaves
 * @param snowed whether snow lies on it
 */
public record Look(InLeaf leaf, boolean snowed) {

    /** One in full leaf with nothing on it: how each is where nothing is said of the time of the year. */
    public Look() {
        this(InLeaf.FULL, false);
    }
}
