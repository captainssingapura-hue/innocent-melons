package melons.innocent.maps.land;

import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Relief;

import java.util.stream.IntStream;

/**
 * A land as a window shows it: how high it is at each of the window's pixels, asked of the land itself as whatever
 * walks over it asks, and from those how steep it is there and what covers it. A little beyond the window is asked
 * too, so that how steep it is is known up to its edges.
 */
final class Seen {

    private static final double METRE = 100;

    private final Relief land;
    private final double datum;
    private final Looking at;
    private final int wide;
    private final int tall;
    private final double fine;
    /** How many pixels either side of one the land is looked at to say how steep it is there. */
    private final int reach;
    private final int row;
    private final double[] high;

    /**
     * A land as seen, its height nothing {@code datum} centimetres over the sea, looked at so in a window of so many
     * pixels, {@code fine} of them to each of its points.
     */
    Seen(final Relief land, final double datum, final Looking at, final int wide, final int tall, final double fine) {
        this.land = land;
        this.datum = datum;
        this.at = at;
        this.wide = wide;
        this.tall = tall;
        this.fine = fine;
        // half as far as the land's own points are apart: nearer, only the flat pieces between them would be seen
        this.reach = Math.max(1, (int) Math.round(land.apart() / METRE / 2 * at.scale() * fine));
        this.row = wide + 2 * reach;
        this.high = new double[row * (tall + 2 * reach)];
        IntStream.range(0, tall + 2 * reach).parallel().forEach(this::asked);
    }

    private void asked(final int line) {
        final double north = METRE * at.north((line - reach + 0.5) / fine, tall / fine);
        for (int k = 0; k < row; k++) {
            high[line * row + k] = land.high(METRE * at.east((k - reach + 0.5) / fine, wide / fine), north);
        }
    }

    int wide() {
        return wide;
    }

    int tall() {
        return tall;
    }

    /** How many metres of the ground a pixel is. */
    double pixel() {
        return 1 / (at.scale() * fine);
    }

    /** Whether the map reaches to a pixel: over its edge there is no land. */
    boolean on(final int across, final int down) {
        return Math.abs(at.east((across + 0.5) / fine, wide / fine)) <= land.side() / METRE / 2
                && Math.abs(at.north((down + 0.5) / fine, tall / fine)) <= land.deep() / METRE / 2;
    }

    private double high(final int across, final int down) {
        return high[(down + reach) * row + across + reach];
    }

    /** How high over the sea the land is at a pixel, in metres. */
    double metres(final int across, final int down) {
        return (high(across, down) + datum) / METRE;
    }

    /** How much the land rises toward the east at a pixel, for each metre. */
    double eastward(final int across, final int down) {
        return (high(across + reach, down) - high(across - reach, down)) / (2 * reach * pixel() * METRE);
    }

    /** How much it rises toward the north there, for each metre. */
    double northward(final int across, final int down) {
        return (high(across, down - reach) - high(across, down + reach)) / (2 * reach * pixel() * METRE);
    }

    /** What covers it there. */
    Ground cover(final int across, final int down) {
        final double east = eastward(across, down);
        final double north = northward(across, down);
        return land.cover(high(across, down), 1 / Math.sqrt(1 + east * east + north * north));
    }
}
