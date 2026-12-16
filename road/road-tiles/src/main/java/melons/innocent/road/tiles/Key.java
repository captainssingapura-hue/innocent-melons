package melons.innocent.road.tiles;

import hue.captains.singapura.tao.ontology.Scalar;

/** A tile of the map: the so many-eth across and along from the middle. */
public record Key(int across, int along) implements Scalar {

    /** How long a tile is each way, in centimetres. */
    public static final double SIDE = 25_000;

    /** The tile a place is in. */
    public Key(final double x, final double z) {
        this((int) Math.floor(x / SIDE), (int) Math.floor(z / SIDE));
    }

    /** Where its near left corner is. */
    public double x() {
        return across * SIDE;
    }

    public double z() {
        return along * SIDE;
    }

    /** How far a place is from it: nothing, in it. */
    public double from(final double x, final double z) {
        return new Stretch.Box(x(), z(), x() + SIDE, z() + SIDE).from(x, z);
    }
}
