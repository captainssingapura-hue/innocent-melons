package melons.innocent.demos.roads.ride;

/** Where a vehicle driven off the road is seen from. */
enum View {

    BEHIND("From behind"),
    SEAT("From the seat"),
    DASH("Dash-cam"),
    TAIL("Camera on the back"),
    ROUND("360 camera");

    private final String said;

    View(final String said) {
        this.said = said;
    }

    /** What it is called. */
    String said() {
        return said;
    }

    /** The one after it, and after the last the first. */
    View next() {
        return values()[(ordinal() + 1) % values().length];
    }

    /** Whether it is from where whoever drives it sits: neither the windows nor their own head is seen. */
    boolean within() {
        return this == SEAT || this == DASH;
    }
}
