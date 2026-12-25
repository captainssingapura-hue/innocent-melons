package melons.innocent.sound.voices;

/**
 * How a piston engine's voice mixes what it is made of: what leaves its tail, the thump of its firings through the
 * engine itself, and what its intake gives; and how strong a bang in its pipe is on the overrun, against how the twin
 * was first heard. Unless said, as the twin was first heard: 0.9, 0.5 and 0.7, figures set by eye on its spectrum and
 * by ear, Claude's, and its bangs as they were.
 *
 * @param exhaust how much of what leaves the tail is heard
 * @param thump   how much of the firings' thump through the engine
 * @param breath  how much of the intake
 * @param pops    how strong a bang in the pipe is, against the twin's
 * @param centred whether what of the exhaust only streams out steadily is taken off, for that is not heard: of many
 *                cylinders firing evenly it is much, and would drive the whole into its limit
 */
public record Voicing(double exhaust, double thump, double breath, double pops, boolean centred) {

    public Voicing {
        if (!(exhaust >= 0 && thump >= 0 && breath >= 0 && exhaust + thump + breath > 0 && pops >= 0)) {
            throw new IllegalArgumentException("something of an engine heard: " + exhaust + ", " + thump + ", "
                    + breath + ", " + pops);
        }
    }

    /** One with what streams out steadily left in. */
    public Voicing(final double exhaust, final double thump, final double breath, final double pops) {
        this(exhaust, thump, breath, pops, false);
    }

    /** As the twin was first heard. */
    public Voicing() {
        this(0.9, 0.5, 0.7, 1);
    }
}
