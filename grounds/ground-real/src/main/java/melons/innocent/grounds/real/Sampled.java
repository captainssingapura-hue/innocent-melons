package melons.innocent.grounds.real;

import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;

/**
 * A square of the Earth's heights taken once from the elevation files, as a land's shape: a point every so far each
 * way, in centimetres over a base level a whole number of kilometres over the sea, so the land's lowest is a little
 * over nothing. Between points it is the four round a spot weighed by how near each is. What covers it goes by how
 * high over the sea and how steep: snow high up wherever it can lie, scree below the snow, grass lower still, and bare
 * rock wherever it is too steep for any of them.
 */
public final class Sampled implements Heights {

    /** Over the sea, in metres: where snow lies all year, and under which there is grass. Rough figures. */
    private static final double SNOW_LINE = 5_600;
    private static final double GRASS_LINE = 4_900;
    /** How much upward a slope must face for snow to lie on it, and for scree or grass. */
    private static final double SNOW_LIES = 0.62;
    private static final double GENTLE = 0.78;

    private final int points;
    private final double apart;
    private final double side;
    private final double base;
    private final float[] high;
    private final double most;

    /** The heights of {@code place}, a point every {@code apart} centimetres, read from {@code elevation} now. */
    public Sampled(final Place place, final double apart, final Elevation elevation) {
        this.apart = apart;
        this.side = place.side() * 100;
        this.points = (int) Math.round(side / apart) + 1;
        final float[] metres = new float[points * points];
        double least = Double.MAX_VALUE;
        double top = -Double.MAX_VALUE;
        for (int row = 0; row < points; row++) {
            for (int column = 0; column < points; column++) {
                final double one = elevation.metres(place.north((row * apart - side / 2) / 100), place.east(
                        (column * apart - side / 2) / 100));
                metres[row * points + column] = (float) one;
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
        return new double[] {(best % points) * apart - side / 2, high[best], (best / points) * apart - side / 2};
    }

    @Override
    public double high(final double across, final double along) {
        final double x = Math.clamp((across + side / 2) / apart, 0, points - 1);
        final double z = Math.clamp((along + side / 2) / apart, 0, points - 1);
        final int column = Math.min((int) x, points - 2);
        final int row = Math.min((int) z, points - 2);
        final double fx = x - column;
        final double fz = z - row;
        final int at = row * points + column;
        return (1 - fz) * ((1 - fx) * high[at] + fx * high[at + 1])
                + fz * ((1 - fx) * high[at + points] + fx * high[at + points + 1]);
    }

    @Override
    public Ground cover(final double over, final double upward) {
        final double sea = base + over / 100;
        if (sea >= SNOW_LINE && upward >= SNOW_LIES) {
            return Ground.SNOW;
        }
        if (upward < GENTLE) {
            return Ground.ROCK;
        }
        return sea >= GRASS_LINE ? Ground.SCREE : Ground.GRASS;
    }
}
