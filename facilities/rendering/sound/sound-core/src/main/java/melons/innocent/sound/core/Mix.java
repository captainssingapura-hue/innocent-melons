package melons.innocent.sound.core;

import java.util.List;

/**
 * Several voices' steps made one: each weighed as the tuning has its kind, added, and brought within minus one and one
 * by a soft knee, untouched below it and bending smoothly toward one above it, so nothing is clipped hard and nothing
 * quiet is changed. A pure function of its parts.
 *
 * @param tuning how the kinds are weighed
 * @param knee   where the bending begins, a share of one
 */
public record Mix(Tuning tuning, double knee) {

    public Mix {
        if (!(knee > 0 && knee < 1)) {
            throw new IllegalArgumentException("a knee between nought and one: " + knee);
        }
    }

    /** Under {@code tuning}, bending from 0.7. */
    public Mix(final Tuning tuning) {
        this(tuning, 0.7);
    }

    /** {@code parts}, all of one length, made one. */
    public Block mixed(final List<Part> parts) {
        if (parts.isEmpty()) {
            throw new IllegalArgumentException("a mix of something");
        }
        final int size = parts.getFirst().block().size();
        final double[] out = new double[size];
        for (final Part part : parts) {
            if (part.block().size() != size) {
                throw new IllegalArgumentException("parts of a mix are as long as each other");
            }
            final double weight = tuning.of(part.kind());
            for (int i = 0; i < size; i++) {
                out[i] += weight * part.block().at(i);
            }
        }
        for (int i = 0; i < size; i++) {
            out[i] = bent(out[i]);
        }
        return new Block(out);
    }

    /** {@code x} through the knee: as it is up to the knee; beyond, nearer one the further, never reaching it. */
    public double bent(final double x) {
        final double far = Math.abs(x);
        if (far <= knee) {
            return x;
        }
        final double over = (far - knee) / (1 - knee);
        return Math.signum(x) * (knee + (1 - knee) * over / (1 + over));
    }
}
