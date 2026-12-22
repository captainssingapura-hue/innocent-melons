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
 */
public record Voicing(double exhaust, double thump, double breath, double pops) {

    public Voicing {
        if (!(exhaust >= 0 && thump >= 0 && breath >= 0 && exhaust + thump + breath > 0 && pops >= 0)) {
            throw new IllegalArgumentException("something of an engine heard: " + exhaust + ", " + thump + ", "
                    + breath + ", " + pops);
        }
    }

    /** As the twin was first heard. */
    public Voicing() {
        this(0.9, 0.5, 0.7, 1);
    }
}
