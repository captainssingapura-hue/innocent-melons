package melons.innocent.core.onboard;

/** How far a flight of what can stand in the air has come. */
public enum Leg {
    /** Straight up from where it stood. */
    RISES("Taking off"),
    /** On its way, over whatever is in that. */
    GOES("On its way"),
    /** Slower and lower, to stand in the air over where it is to come down. */
    COMES("Coming in"),
    /** Far too high over that: round it, lower and lower. */
    CIRCLES("Coming down in circles"),
    /** From those to over it. */
    NEARS("Coming in"),
    /** Straight down. */
    SETS("Setting down"),
    /** With nothing to turn its rotors but the air, to the ground ahead of it. */
    GLIDES("Gliding down, nothing turning its rotors"),
    /** On the ground. */
    STANDS("Standing");

    private final String said;

    Leg(final String said) {
        this.said = said;
    }

    /** In words. */
    public String said() {
        return said;
    }
}
