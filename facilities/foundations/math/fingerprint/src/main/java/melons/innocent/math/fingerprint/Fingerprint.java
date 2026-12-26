package melons.innocent.math.fingerprint;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * A fingerprint of numbers, taken one after another: the same for the same numbers in the same order, and another, as
 * good as surely, if the last digit of any one differs. It tells whether two machines worked out the same; it does not
 * stand up to someone who means to deceive.
 *
 * @param bits it
 */
public record Fingerprint(long bits) implements Scalar {

    private static final long STEP = 0x9E3779B97F4A7C15L;
    private static final long ONE = 0xBF58476D1CE4E5B9L;
    private static final long OTHER = 0x94D049BB133111EBL;

    /** Of nothing yet. */
    public Fingerprint() {
        this(0);
    }

    /** This, and then {@code number}. */
    public Fingerprint with(final long number) {
        long mixed = bits * STEP + number + STEP;
        mixed = (mixed ^ mixed >>> 30) * ONE;
        mixed = (mixed ^ mixed >>> 27) * OTHER;
        return new Fingerprint(mixed ^ mixed >>> 31);
    }

    /** This, and then {@code number}, to its last digit; nothing below nothing is nothing. */
    public Fingerprint with(final double number) {
        return with(Double.doubleToLongBits(number + 0.0));
    }

    /** This, and then {@code other}'s. */
    public Fingerprint with(final Fingerprint other) {
        return with(other.bits);
    }

    @Override
    public String toString() {
        return String.format("%016x", bits);
    }
}
