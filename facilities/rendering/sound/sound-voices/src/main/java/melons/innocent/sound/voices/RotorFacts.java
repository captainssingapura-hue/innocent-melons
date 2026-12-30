package melons.innocent.sound.voices;

/**
 * What a rotor's voice is told of a moment, by whatever turns it: the very figures it flies by.
 *
 * @param revs   how fast it turns, in turns a minute
 * @param pushes how hard it pushes the air, in newtons, whichever way
 * @param past   how fast the air goes past it from the side, in metres a second
 */
public record RotorFacts(double revs, double pushes, double past) {

    public RotorFacts {
        if (!(revs >= 0 && revs < 50_000 && pushes >= 0 && past >= 0)) {
            throw new IllegalArgumentException("a rotor turning, and what it pushes: " + revs + ", " + pushes + ", "
                    + past);
        }
    }

    /** Standing. */
    public RotorFacts() {
        this(0, 0, 0);
    }
}
