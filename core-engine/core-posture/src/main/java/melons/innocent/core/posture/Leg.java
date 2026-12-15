package melons.innocent.core.posture;

/** One of a two-legged body's legs. */
public enum Leg {
    LEFT, RIGHT;

    /** The other one. */
    public Leg other() {
        return this == LEFT ? RIGHT : LEFT;
    }
}
