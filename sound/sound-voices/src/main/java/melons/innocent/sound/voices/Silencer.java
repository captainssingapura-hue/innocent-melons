package melons.innocent.sound.voices;

/**
 * A silencer as a chamber: so much room, and a neck the gas leaves it by, so long and so wide. The gas in the neck
 * bounces on the room's springiness, so the chamber passes what is under its own note and holds back what is over it,
 * Helmholtz's resonator. In cubic metres, square metres, metres and metres a second.
 *
 * @param volume how much room it has
 * @param neck   how wide the way out of it is, its area
 * @param length how long the way out is
 * @param speed  how fast sound goes in the gas in it
 * @param q      how sharply it rings at its note
 * @param dulls  over how many hertz its packing soaks up what gets past the chamber: packed with none, endless
 */
public record Silencer(double volume, double neck, double length, double speed, double q, double dulls) {

    public Silencer {
        if (!(volume > 0 && neck > 0 && length > 0 && speed > 0 && q > 0 && dulls > 0)) {
            throw new IllegalArgumentException("a chamber with some room and a way out: " + volume + ", " + neck);
        }
    }

    /** One with nothing packed in it. */
    public Silencer(final double volume, final double neck, final double length, final double speed, final double q) {
        this(volume, neck, length, speed, q, Double.POSITIVE_INFINITY);
    }

    /** Whether anything is packed in it. */
    public boolean packed() {
        return dulls < Double.POSITIVE_INFINITY;
    }

    /**
     * The note it rings at, in hertz: the speed of sound over two pi, times the root of the neck's area over the room
     * times the neck's length, the neck taken longer by 0.85 of its radius at each end, as an open end acts.
     */
    public double note() {
        final double radius = Math.sqrt(neck / StrictMath.PI);
        final double acting = length + 1.7 * radius;
        return speed / (2 * StrictMath.PI) * Math.sqrt(neck / (volume * acting));
    }
}
