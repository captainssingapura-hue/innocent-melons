package melons.innocent.core.visibility;

import melons.innocent.core.motion.Spot;

import java.util.Arrays;
import java.util.List;

/**
 * Rays fired all round from one spot, up and down as well, each through everything nearer than so far and on until it
 * is in solid land. The land is taken smaller than it is, by a column all round and as far down as the eye may move, so
 * that what the rays find holds for every eye near the spot, and between one ray and the next as well as along them.
 *
 * @param eye    where they are fired from
 * @param from   how far off the nearest land is that stops one, centimetres
 * @param ground the land, in pieces beside each other
 */
record Scan(Spot eye, double from, List<Columns> ground) {

    /**
     * How far the rays go, centimetres. Half a column, the half the eye's moving leaves, is what the land taken smaller
     * allows between a ray and what lies midway to the next: further off than this they are wider apart.
     */
    static final double FAR = (Columns.WIDE - Rays.REACH) / (Math.PI / Rays.ROUND);
    /** How much lower than it is the land is taken to be, so that a piece drawn anew a little lower changes nothing. */
    private static final double SPARE = 1_000;

    Rays rays() {
        final int half = (int) Math.ceil(FAR / Columns.WIDE) + 2;
        final int middle = column(eye.across());
        final int centre = column(eye.along());
        final Field tops = tops(new Field(middle - half, centre - half, 2 * half + 1));
        final Field solid = solid(tops.lowestRound());
        final float[] stops = new float[Rays.ROUND * Rays.RISES];
        Arrays.fill(stops, Float.POSITIVE_INFINITY);
        for (int round = 0; round < Rays.ROUND; round++) {
            fired(round, solid, stops);
        }
        return new Rays(eye, tops, solid.highestRound(), stops);
    }

    private int column(final double at) {
        return (int) Math.floor(at / Columns.WIDE);
    }

    /** How high each column is, all the pieces of land put together. */
    private Field tops(final Field tops) {
        final Field shares = new Field(tops.first(), tops.row(), tops.side());
        for (final Columns piece : ground) {
            final int last = Math.min(piece.first() + piece.wide(), tops.first() + tops.side());
            final int end = Math.min(piece.row() + piece.deep(), tops.row() + tops.side());
            for (int j = Math.max(piece.row(), tops.row()); j < end; j++) {
                for (int i = Math.max(piece.first(), tops.first()); i < last; i++) {
                    final boolean any = shares.at(i, j) > 0;
                    tops.put(i, j, any ? Math.min(tops.at(i, j), piece.top(i, j)) : piece.top(i, j));
                    shares.put(i, j, (float) ((any ? shares.at(i, j) : 0) + piece.share(i, j)));
                }
            }
        }
        for (int j = tops.row(); j < tops.row() + tops.side(); j++) {
            for (int i = tops.first(); i < tops.first() + tops.side(); i++) {
                if (shares.at(i, j) < Columns.WHOLE) {
                    tops.put(i, j, Field.NONE);
                }
            }
        }
        return tops;
    }

    /** The land as it stops rays: lower, and none of it where all of a column is nearer than any that stops one. */
    private Field solid(final Field lowest) {
        for (int j = lowest.row(); j < lowest.row() + lowest.side(); j++) {
            for (int i = lowest.first(); i < lowest.first() + lowest.side(); i++) {
                final double across = Math.abs((i + 0.5) * Columns.WIDE - eye.across()) + Columns.WIDE / 2;
                final double along = Math.abs((j + 0.5) * Columns.WIDE - eye.along()) + Columns.WIDE / 2;
                lowest.put(i, j, across * across + along * along < from * from ? Field.NONE
                        : (float) (lowest.at(i, j) - SPARE - Rays.REACH));
            }
        }
        return lowest;
    }

    /**
     * The rays of one way round fired together, column by column. The land goes on down without end, so what stops one
     * stops every one under it, and the lowest still going is the next to stop.
     */
    private void fired(final int round, final Field solid, final float[] stops) {
        final double turn = 2 * Math.PI * round / Rays.ROUND;
        final Going across = new Going(eye.across(), Math.sin(turn), from);
        final Going along = new Going(eye.along(), Math.cos(turn), from);
        double in = from;
        int going = 0;
        while (in < FAR && going < Rays.RISES) {
            final double out = Math.min(Math.min(across.next, along.next), FAR);
            final double up = solid.at(across.column, along.column) - eye.up();
            // under its top as it comes into the column, or as it goes out
            final double rise = Math.max(up / in, up / out);
            while (going < Rays.RISES && Rays.LEAST + going * Rays.STEP < rise) {
                stops[going * Rays.ROUND + round] = (float) out;
                going++;
            }
            in = out;
            (across.next < along.next ? across : along).on();
        }
    }

    /** How a ray goes over the columns one way: which it is in, and how far along the ray that one ends. */
    private static final class Going {

        private final int step;
        private final double apart;
        private int column;
        private double next;

        private Going(final double eye, final double way, final double from) {
            this.column = (int) Math.floor((eye + way * from) / Columns.WIDE);
            this.step = way > 0 ? 1 : -1;
            this.apart = Columns.WIDE / Math.abs(way);
            this.next = ((column + (way > 0 ? 1 : 0)) * Columns.WIDE - eye) / way;
            if (way == 0) {
                this.next = Double.POSITIVE_INFINITY;
            }
        }

        private void on() {
            column += step;
            next += apart;
        }
    }
}
