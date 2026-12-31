package melons.innocent.core.onboard;

/** How far a flight from standing to standing has come. */
public enum Phase {
    /** Along the ground, to the end of the strip it takes off from. */
    TAXIES("Taxiing"),
    /** On its brakes at the end of the strip, its power coming up. */
    LINES_UP("Lined up"),
    /** Along the strip, faster and faster. */
    RUNS("Take-off run"),
    /** Its nose brought up, till it is off the ground. */
    LIFTS("Lifting off"),
    /** Straight on from the strip, till it is high enough to turn. */
    CLIMBS("Climbing out"),
    /** Off its line as it ran, an engine failed or the wind too strong: braked, and not taken off. */
    STOPS("Take-off given up"),
    /** On its way, as high as it is to go. */
    GOES("On its way"),
    /** Coming down on its way. */
    SINKS("Descending"),
    /** Straight in to the strip, down its slope. */
    COMES_IN("On the approach"),
    /** Over the strip, let down on it. */
    FLARES("Flaring"),
    /** With no engine left, straight on and down onto whatever is there, and braked on it. */
    GLIDES("Gliding, no engine"),
    /** On the strip, braked. */
    ROLLS_OUT("Rolling out"),
    /** Standing. */
    STANDS("Standing");

    private final String said;

    Phase(final String said) {
        this.said = said;
    }

    /** In words. */
    public String said() {
        return said;
    }
}
