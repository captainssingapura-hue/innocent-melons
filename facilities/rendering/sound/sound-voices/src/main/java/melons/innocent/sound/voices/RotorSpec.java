package melons.innocent.sound.voices;

/**
 * What a rotor is, for its voice. In metres.
 *
 * @param reach  how far a blade reaches from the hub
 * @param blades how many there are
 * @param wide   how wide they are together
 * @param sings  how many times a turn its motor sings, or the gears that turn it
 * @param loud   how many times as loud as a small motor that is
 * @param far    how many times further off it is heard from than a small one is, which is so many times less loud: a
 *               large one near by is louder than anything here can be
 */
public record RotorSpec(double reach, int blades, double wide, int sings, double loud, double far) {

    public RotorSpec {
        if (!(reach > 0 && blades > 0 && wide > 0 && sings > 0 && loud >= 0 && far >= 1)) {
            throw new IllegalArgumentException("a rotor has blades that reach some way, and a motor: " + reach + ", "
                    + blades + ", " + wide + ", " + sings + ", " + loud + ", " + far);
        }
    }

    /** With a motor of 21 pairs of poles, which sings twice for each. */
    public RotorSpec(final double reach, final int blades, final double wide) {
        this(reach, blades, wide, 42, 1, 1);
    }

    /** The same, turned by gears whose teeth meet so many times a turn, so many times as loud as a small motor. */
    public RotorSpec geared(final int teeth, final double louder) {
        return new RotorSpec(reach, blades, wide, teeth, louder, far);
    }

    /** The same, so many times further off. */
    public RotorSpec from(final double times) {
        return new RotorSpec(reach, blades, wide, sings, loud, times);
    }
}
