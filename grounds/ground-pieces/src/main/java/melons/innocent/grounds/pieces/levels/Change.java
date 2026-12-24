package melons.innocent.grounds.pieces.levels;

/** How land goes from as fine as it is made to the plainer level. */
public enum Change {

    /** A square of it at a time, at once: the plainer level lit by its own few points and covered patch by patch. */
    AT_ONCE("swap", "Land that changes at once, as it does today"),
    /** The same, but lit and covered as the finest shape is at either level: only its height changes. */
    AT_ONCE_LIT("lit", "Land that changes at once, lit as the finest"),
    /** Every point sliding between the two heights as the eye moves, lit and covered as the finest shape is. */
    BLENDED("blend", "Land that slides from one level to the other"),
    /** Not at all: as fine as it is made everywhere. What the others are held to. */
    NEVER("finest", "Land as fine as it is made, everywhere");

    private final String title;
    private final String said;

    Change(final String title, final String said) {
        this.title = title;
        this.said = said;
    }

    /** What it is called where a run is told of it. */
    public String title() {
        return title;
    }

    /** What it is called where it is chosen. */
    public String said() {
        return said;
    }

    /** Whether the plainer level is lit and covered as the finest shape is. */
    boolean lit() {
        return this != AT_ONCE;
    }
}
