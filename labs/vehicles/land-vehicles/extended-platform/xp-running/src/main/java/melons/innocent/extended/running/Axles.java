package melons.innocent.extended.running;

/** Which axles a transfer case drives, and how. */
public enum Axles {

    /** The rear one alone. */
    REAR("2H: the rear wheels"),

    /** Both, turning alike. */
    BOTH("4H: all four wheels"),

    /** Both, through its low gears. */
    LOW("4L: all four, in low");

    private final String title;

    Axles(final String title) {
        this.title = title;
    }

    /** What it is called. */
    public String title() {
        return title;
    }

    /** Whether the front axle is driven. */
    public boolean front() {
        return this != REAR;
    }
}
