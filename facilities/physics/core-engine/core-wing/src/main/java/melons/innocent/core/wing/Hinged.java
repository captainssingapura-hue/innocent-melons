package melons.innocent.core.wing;

/**
 * What is hinged to the hind edge of a strip, if anything is, and which control turns it. In radians, as much as the
 * air seems to come steeper for it, less than it is turned itself.
 *
 * @param by   what turns it
 * @param more how far the control all the way over makes it lift more
 * @param less and the other way, less
 */
public record Hinged(By by, double more, double less) {

    /** Which control turns it. */
    public enum By {
        /** None: nothing is hinged to it. */
        NOTHING,
        /** The flaps' lever, down only. */
        FLAPS,
        /** The stick to the right and left: less lift on the side it is moved to. */
        ROLL,
        /** The stick back and forward: back, less lift at the tail. */
        PITCH,
        /** The pedals. */
        YAW
    }

    public Hinged {
        if (!(more >= 0 && less >= 0)) {
            throw new IllegalArgumentException("it is turned some way or none: " + more + ", " + less);
        }
    }

    /** Nothing. */
    public Hinged() {
        this(By.NOTHING, 0, 0);
    }

    /** How much steeper the air seems to come for it, its control moved so far, one all the way. */
    double turned(final double moved) {
        return moved > 0 ? moved * more : moved * less;
    }
}
