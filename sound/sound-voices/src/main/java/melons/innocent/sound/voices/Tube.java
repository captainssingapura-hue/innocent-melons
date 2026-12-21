package melons.innocent.sound.voices;

/**
 * A tube a pulse of pressure travels down: as long as it is, in a gas through which sound goes so fast; at each end
 * part of what arrives is thrown back, more at a closed end and turned over at an open one, and a little of its
 * highest is lost each time round. So a tube rings at the note its length gives: a quarter wave where one end throws
 * back and the other turns it over, as a pipe from a shut valve to the open air; a half wave where both do alike. In
 * metres and metres a second; what it holds between samples is its {@link Rails}.
 *
 * @param length how long it is
 * @param speed  how fast sound goes in the gas in it
 * @param near   how much of what arrives at its near end, where it is fed, is thrown back: one all, minus one turned
 *               over, nought none
 * @param far    the same at its far end, where it passes on what it carries
 * @param keeps  how much of its highest it keeps each time round: one all, toward nought a duller ring
 */
public record Tube(double length, double speed, double near, double far, double keeps) {

    public Tube {
        if (!(length > 0 && speed > 0 && Math.abs(near) < 1 && Math.abs(far) < 1 && keeps > 0 && keeps <= 1)) {
            throw new IllegalArgumentException("a tube of some length, throwing back less than all it is given: "
                    + length + " m, " + near + ", " + far + ", " + keeps);
        }
    }

    /** How many samples sound takes to go its length, at {@code rate} samples a second, to the nearest. */
    public int samples(final int rate) {
        return Math.max(1, (int) Math.round(length / speed * rate));
    }

    /** The note it rings at, in hertz: a quarter wave where its ends throw back unlike, a half wave where alike. */
    public double note() {
        return near * far < 0 ? speed / (4 * length) : speed / (2 * length);
    }

    /** It still, at {@code rate} samples a second: nothing travelling in it. */
    public Rails still(final int rate) {
        final int n = samples(rate);
        return new Rails(new double[n], new double[n], 0, 0);
    }
}
