package melons.innocent.sound.voices;

/**
 * Gas going through a cylinder's exhaust valves once a cycle, as its voice needs it: when it begins, how long it lasts,
 * and how strong it is, by how fast the engine turns. As strong as one is a cylinder's that burnt all it can; under
 * nought, gas going back in.
 *
 * @param after how far after the cylinder fires it begins, in degrees of crank
 * @param lasts how long it lasts, in degrees of crank
 * @param slow  how strong it is at the idle
 * @param fast  how strong it is at the limit, evenly between
 */
public record Gust(double after, double lasts, double slow, double fast) {

    public Gust {
        if (!(after >= 0 && lasts > 0 && Math.abs(slow) <= 4 && Math.abs(fast) <= 4)) {
            throw new IllegalArgumentException("a gust some way through the cycle, of some length: " + after + ", "
                    + lasts + ", " + slow + ", " + fast);
        }
    }

    /** How strong it is {@code share} of the way from the idle to the limit. */
    public double strength(final double share) {
        return slow + (fast - slow) * share;
    }
}
