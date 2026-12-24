package melons.innocent.rack.spec;

/**
 * A belt that runs under a tyre, as figures, in centimetres: an endless band of thin steel round two drums, flat
 * between them.
 *
 * @param wide    how wide it is
 * @param thick   how thick
 * @param drum    how far round each drum is, from its middle
 * @param between how far apart the drums' middles are
 */
public record Belt(double wide, double thick, double drum, double between) {

    /** How far it is over its pan. */
    public static final double OVER = 1;
    /** Each side of its frame: how far from the belt, and how thick. */
    public static final double BESIDE = 1.2;
    public static final double SIDE = 1.6;

    public Belt {
        if (!(wide > 0 && thick > 0 && drum > thick && between > 2 * drum)) {
            throw new IllegalArgumentException("a belt round two drums clear of each other: " + drum + ", " + between);
        }
    }

    /** How high its top is over its pan. */
    public double high() {
        return OVER + 2 * (drum + thick);
    }

    /** How long it is, from one end to the other. */
    public double length() {
        return between + 2 * (drum + thick);
    }

    /** How wide its frame is. */
    public double frame() {
        return wide + 2 * (BESIDE + SIDE);
    }
}
