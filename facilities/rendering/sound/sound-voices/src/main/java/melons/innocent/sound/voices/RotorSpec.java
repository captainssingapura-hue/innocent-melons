package melons.innocent.sound.voices;

/**
 * What a rotor is, for its voice. In metres.
 *
 * @param reach  how far a blade reaches from the hub
 * @param blades how many there are
 * @param wide   how wide they are together
 * @param sings  how many times a turn its motor sings
 */
public record RotorSpec(double reach, int blades, double wide, int sings) {

    public RotorSpec {
        if (!(reach > 0 && blades > 0 && wide > 0 && sings > 0)) {
            throw new IllegalArgumentException("a rotor has blades that reach some way, and a motor: " + reach + ", "
                    + blades + ", " + wide + ", " + sings);
        }
    }

    /** With a motor of 21 pairs of poles, which sings twice for each. */
    public RotorSpec(final double reach, final int blades, final double wide) {
        this(reach, blades, wide, 42);
    }
}
