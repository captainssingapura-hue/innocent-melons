package melons.innocent.core.visibility;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

/**
 * How far the rays of a {@link Scan} got, and so what is behind the land: a box every ray towards which was stopped
 * short of it. It is so for every eye near where they were fired from, whichever way it looks, as long as the land is
 * drawn no lower than it was taken to be.
 */
public final class Rays {

    /** How far from where they were fired the eye may be, centimetres. */
    static final double REACH = Columns.WIDE / 2;
    /** How many there are round, and how many over each other in each way round. */
    static final int ROUND = 2048;
    static final int RISES = 400;
    /** How far the lowest rises for each centimetre it goes, falling; and how much more each over it does. */
    static final double LEAST = -0.8;
    static final double STEP = 0.004;

    private final Spot eye;
    private final Field tops;
    private final Field needed;
    private final float[] stops;

    /**
     * Fired from {@code eye}, the land as high as {@code tops} there, and {@code solid} the highest that stopped any
     * round each column; how far each got in {@code stops}, those alike in rise together, each round in order.
     */
    Rays(final Spot eye, final Field tops, final Field solid, final float[] stops) {
        this.eye = eye;
        this.tops = tops;
        this.needed = solid;
        this.stops = stops;
    }

    /** How far {@code now} is from where they were fired, centimetres. */
    double off(final Spot now) {
        return now.minus(eye).length();
    }

    /** Whether they hold for an eye {@code now}: near where they were fired, and not itself under the land. */
    boolean holds(final Spot now) {
        return off(now) <= REACH && now.up() >= tops.at((int) Math.floor(now.across() / Columns.WIDE),
                (int) Math.floor(now.along() / Columns.WIDE));
    }

    /** Whether they hold with {@code come} drawn where other land was: it is as high as any ray needed it. */
    boolean holds(final Columns come) {
        final int last = Math.min(come.first() + come.wide(), needed.first() + needed.side());
        final int end = Math.min(come.row() + come.deep(), needed.row() + needed.side());
        for (int j = Math.max(come.row(), needed.row()); j < end; j++) {
            for (int i = Math.max(come.first(), needed.first()); i < last; i++) {
                if (come.top(i, j) < needed.at(i, j) + REACH) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Whether nothing within {@code box} can be seen for the land before it. */
    public boolean behind(final Bounds box) {
        final double left = box.least().across() - eye.across();
        final double right = box.most().across() - eye.across();
        final double back = box.least().along() - eye.along();
        final double front = box.most().along() - eye.along();
        final double near = Math.hypot(Math.max(0, Math.max(left, -right)), Math.max(0, Math.max(back, -front)));
        if (near == 0) {
            return false;
        }
        final double far = Math.hypot(Math.max(-left, right), Math.max(-back, front));
        final double up = box.most().up() - eye.up();
        // the ray over the highest any of it can be seen at: those under it stop where it does, or sooner
        final double rise = Math.ceil(((up > 0 ? up / near : up / far) - LEAST) / STEP);
        if (rise >= RISES) {
            return false;
        }
        final double middle = Math.atan2(left + right, back + front);
        final double[] turns = {off(middle, left, back), off(middle, left, front), off(middle, right, back),
                off(middle, right, front)};
        double least = 0;
        double most = 0;
        for (final double turn : turns) {
            least = Math.min(least, turn);
            most = Math.max(most, turn);
        }
        return stopped((int) Math.max(0, rise), middle + least, middle + most, near);
    }

    /** How much further round a spot is than {@code middle}, the shorter way. */
    private double off(final double middle, final double across, final double along) {
        return Math.IEEEremainder(Math.atan2(across, along) - middle, 2 * Math.PI);
    }

    /** Whether every ray of one rise from {@code least} round to {@code most} was stopped nearer than {@code near}. */
    private boolean stopped(final int rise, final double least, final double most, final double near) {
        final int last = (int) Math.ceil(most / (2 * Math.PI) * ROUND);
        for (int round = (int) Math.floor(least / (2 * Math.PI) * ROUND); round <= last; round++) {
            if (stops[rise * ROUND + Math.floorMod(round, ROUND)] >= near) {
                return false;
            }
        }
        return true;
    }
}
