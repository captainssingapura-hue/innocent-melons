package melons.innocent.sound.voices;

/**
 * What the voice of the air past something that flies is told of a moment.
 *
 * @param speed how fast that goes through it, in metres a second
 * @param warns how hard the air blows the reed in the edge of its wing, nought to one: none, but nearly stalled
 */
public record AirFacts(double speed, double warns) {

    public AirFacts {
        if (!(speed >= 0 && speed < 1_000 && warns >= 0 && warns <= 1)) {
            throw new IllegalArgumentException("air goes by, and blows a reed or not: " + speed + ", " + warns);
        }
    }

    /** Still. */
    public AirFacts() {
        this(0, 0);
    }
}
