package melons.innocent.grounds.real;

import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;

/**
 * A square of the Earth's heights taken once from the elevation files, as a land's shape: a point every so far each
 * way, in centimetres over a base level a whole number of kilometres over the sea, so the land's lowest is a little
 * over nothing. Between points it is the four round a spot weighed by how near each is. What covers it is its
 * place's to say, by how high over the sea and how steep.
 */
public final class Sampled implements Heights {

    private final int columns;
    private final int rows;
    private final double apart;
    private final double wide;
    private final double deep;
    private final double base;
    private final float[] high;
    private final double most;
    private final Covering covering;

    /** The heights of {@code place}, a point every {@code apart} centimetres, read from {@code elevation} now. */
    public Sampled(final Place place, final double apart, final Elevation elevation) {
        this.apart = apart;
        this.covering = place.covering();
        this.wide = place.wide() * 100;
        this.deep = place.deep() * 100;
        this.columns = (int) Math.round(wide / apart) + 1;
        this.rows = (int) Math.round(deep / apart) + 1;
        final float[] metres = new float[columns * rows];
        double least = Double.MAX_VALUE;
        double top = -Double.MAX_VALUE;
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                final double one = elevation.metres(place.north((row * apart - deep / 2) / 100), place.east(
                        (column * apart - wide / 2) / 100));
                metres[row * columns + column] = (float) one;
                least = Math.min(least, one);
                top = Math.max(top, one);
            }
        }
        this.base = 1_000 * Math.floor(least / 1_000);
        this.most = top;
        this.high = new float[metres.length];
        for (int point = 0; point < metres.length; point++) {
            high[point] = (float) ((metres[point] - base) * 100);
        }
    }

    /** How high over the sea its base level is, in metres. */
    public double base() {
        return base;
    }

    /** How high over the sea its highest point is, in metres. */
    public double most() {
        return most;
    }

    /** Where its highest point is, across and along, and how high over its base, in centimetres. */
    public double[] summit() {
        int best = 0;
        for (int point = 1; point < high.length; point++) {
            best = high[point] > high[best] ? point : best;
        }
        return new double[] {(best % columns) * apart - wide / 2, high[best], (best / columns) * apart - deep / 2};
    }

    @Override
    public double high(final double across, final double along) {
        final double x = Math.clamp((across + wide / 2) / apart, 0, columns - 1);
        final double z = Math.clamp((along + deep / 2) / apart, 0, rows - 1);
        final int column = Math.min((int) x, columns - 2);
        final int row = Math.min((int) z, rows - 2);
        final double fx = x - column;
        final double fz = z - row;
        final int at = row * columns + column;
        return (1 - fz) * ((1 - fx) * high[at] + fx * high[at + 1])
                + fz * ((1 - fx) * high[at + columns] + fx * high[at + columns + 1]);
    }

    @Override
    public Ground cover(final double over, final double upward) {
        return covering.cover(base + over / 100, upward);
    }
}
