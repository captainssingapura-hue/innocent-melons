package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * How much of a tower is built, by three gauges, each nothing of it, all of it, or so much between: its core; its
 * frame, which is its floors and its columns, and is never further on than its core; and its envelope, which is
 * whatever closes it in and trims it, and is never further on than its frame.
 */
public record Built(double core, double frame, double envelope) implements Scalar {

    public Built {
        if (!(envelope >= 0 && envelope <= frame && frame <= core && core <= 1)) {
            throw new IllegalArgumentException("its envelope follows its frame and its frame its core, each so much of"
                    + " one: " + core + ", " + frame + ", " + envelope);
        }
    }

    /** All three alike. */
    public Built(final double share) {
        this(share, share, share);
    }

    /** Whether nothing is left to build. */
    public boolean whole() {
        return envelope >= 1;
    }
}
