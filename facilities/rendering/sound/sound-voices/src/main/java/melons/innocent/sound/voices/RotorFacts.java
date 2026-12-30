package melons.innocent.sound.voices;

/**
 * What a rotor's voice is told of a moment, by whatever turns it: the very figures it flies by.
 *
 * @param revs   how fast it turns, in turns a minute
 * @param pushes how hard it pushes the air, in newtons, whichever way
 * @param past   how fast the air goes past it from the side, in metres a second
 * @param slaps  how much of what each blade leaves in the air the next one hits, nought to one
 */
public record RotorFacts(double revs, double pushes, double past, double slaps) {

    public RotorFacts {
        if (!(revs >= 0 && revs < 50_000 && pushes >= 0 && past >= 0 && slaps >= 0 && slaps <= 1)) {
            throw new IllegalArgumentException("a rotor turning, and what it pushes: " + revs + ", " + pushes + ", "
                    + past + ", " + slaps);
        }
    }

    /** Its blades clear of what each other leave. */
    public RotorFacts(final double revs, final double pushes, final double past) {
        this(revs, pushes, past, 0);
    }

    /** Standing. */
    public RotorFacts() {
        this(0, 0, 0);
    }
}
