package melons.innocent.core.vehicles;

/**
 * What is hinged to the hind edge of a wing, a tail or a fin over some of its length: a flap, an aileron, an elevator,
 * a rudder. In radians.
 *
 * @param by   what turns it
 * @param from where along the wing it begins, as a share from its root
 * @param to   and where it ends
 * @param deep how much of the wing's depth it is
 * @param more how far it is turned the way that lifts more
 * @param less and the other way
 */
public record Hinge(By by, double from, double to, double deep, double more, double less) {

    /** What turns it. */
    public enum By {
        /** The flaps' lever. */
        FLAPS,
        /** The stick to either side. */
        ROLL,
        /** The stick to and fro. */
        PITCH,
        /** The pedals. */
        YAW,
        /** What opens the spoilers. */
        SPOILS
    }

    /** How far it is turned, its control moved so far of all the way, more lift being more. */
    public double turned(final double moved) {
        return moved > 0 ? moved * more : moved * less;
    }

    public Hinge {
        if (!(from >= 0 && to > from && to <= 1 && deep > 0 && deep <= 1 && more >= 0 && less >= 0)) {
            throw new IllegalArgumentException("it is somewhere along a wing: " + from + " to " + to + ", " + deep);
        }
    }
}
