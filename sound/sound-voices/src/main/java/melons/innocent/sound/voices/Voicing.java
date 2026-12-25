package melons.innocent.sound.voices;

/**
 * How a piston engine's voice mixes what it is made of: what leaves its tail, the thump of its firings through the
 * engine itself, and what its intake gives. Unless said, as the twin was first heard: 0.9, 0.5 and 0.7, figures set
 * by eye on its spectrum and by ear, Claude's.
 *
 * @param exhaust how much of what leaves the tail is heard
 * @param thump   how much of the firings' thump through the engine
 * @param breath  how much of the intake
 * @param over    over how many hertz what comes out of its ends is heard in full: an open end gives off the less the
 *                slower it comes and goes, and what only streams steadily not at all, which would else drive the
 *                whole into its limit; nought, all of it is heard
 */
public record Voicing(double exhaust, double thump, double breath, double over) {

    public Voicing {
        if (!(exhaust >= 0 && thump >= 0 && breath >= 0 && exhaust + thump + breath > 0 && over >= 0)) {
            throw new IllegalArgumentException("something of an engine heard: " + exhaust + ", " + thump + ", "
                    + breath + ", " + over);
        }
    }

    /** One with what streams out steadily left in. */
    public Voicing(final double exhaust, final double thump, final double breath) {
        this(exhaust, thump, breath, 0);
    }

    /** As the twin was first heard. */
    public Voicing() {
        this(0.9, 0.5, 0.7);
    }
}
