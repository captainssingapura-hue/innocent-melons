package melons.innocent.grounds.works;

import melons.innocent.core.motion.Spot;

import java.util.List;
import java.util.SplittableRandom;

/**
 * Rays sent out from an eye among blocks, as a lidar's: each ray begins at full strength, is returned by the first
 * block it meets, goes on with as much of its strength as that block passes, is returned by the next with what is
 * left, and so on until it is spent. A block is asked only its box and how much it passes. What a sweep gives is, for
 * each block, the strongest return it gave; a block that gave none was in nobody's sight.
 */
public final class Lidar {

    private final List<Passing> blocks;
    private final double[] least;
    private final double[] most;
    private final double[] passes;

    public Lidar(final List<Passing> blocks) {
        this.blocks = List.copyOf(blocks);
        this.least = new double[3 * blocks.size()];
        this.most = new double[3 * blocks.size()];
        this.passes = new double[blocks.size()];
        for (int block = 0; block < blocks.size(); block++) {
            final Passing one = blocks.get(block);
            least[3 * block] = one.box().least().across();
            least[3 * block + 1] = one.box().least().up();
            least[3 * block + 2] = one.box().least().along();
            most[3 * block] = one.box().most().across();
            most[3 * block + 1] = one.box().most().up();
            most[3 * block + 2] = one.box().most().along();
            passes[block] = one.passes();
        }
    }

    public List<Passing> blocks() {
        return blocks;
    }

    /**
     * A fan of rays: so many across and up, filling a view so many times as wide as high; a ray weaker than
     * {@code spent} is taken as gone. Each ray is as wide as {@code spread} of the way to the next where it is
     * returned, so with a spread of one nothing in the fan falls between two rays, however small or far; with none
     * they are thin. What weakens a ray is always what the thin ray meets.
     */
    public record Fan(int across, int up, double aspect, double spent, double spread) {

        public Fan(final int across, final int up, final double aspect, final double spent) {
            this(across, up, aspect, spent, 0);
        }
    }

    /** How strongly each block returned, in the order the blocks were given; nothing for one that returned none. */
    public record Returned(double[] strength, long rays, long met) {

        /** How many blocks returned a ray. */
        public int count() {
            int count = 0;
            for (final double one : strength) {
                count += one > 0 ? 1 : 0;
            }
            return count;
        }
    }

    /**
     * One sweep from an eye that looks {@code ahead}, {@code right} and {@code up} being its own, its view so many
     * degrees from top to bottom. Each ray is set a little off its place in the fan by chance, another way each
     * {@code turn}, so what falls between two rays one turn is met another.
     */
    public Returned swept(final Spot eye, final Spot right, final Spot up, final Spot ahead, final double degrees,
                          final Fan fan, final long turn) {
        final double[] strength = new double[passes.length];
        final double[] far = new double[passes.length];
        final int[] which = new int[passes.length];
        final SplittableRandom chance = new SplittableRandom(turn);
        final double high = Math.tan(Math.toRadians(degrees) / 2);
        // how much wider each block is taken, to return a ray that passes within a ray's width of it
        final double widens = fan.spread() * 2 * high * Math.max(1.0 / fan.up(), fan.aspect() / fan.across());
        final double[] wider = new double[passes.length];
        for (int block = 0; block < passes.length; block++) {
            wider[block] = widens * Math.sqrt(square(eye.across(), block, 0) + square(eye.up(), block, 1)
                    + square(eye.along(), block, 2));
        }
        long met = 0;
        for (int row = 0; row < fan.up(); row++) {
            for (int column = 0; column < fan.across(); column++) {
                final double u = ((column + chance.nextDouble()) / fan.across() * 2 - 1) * high * fan.aspect();
                final double v = ((row + chance.nextDouble()) / fan.up() * 2 - 1) * high;
                final Spot way = ahead.plus(right.times(u)).plus(up.times(v));
                met += cast(new double[] {eye.across(), eye.up(), eye.along()}, new double[] {way.across(), way.up(),
                        way.along()}, fan.spent(), strength, far, which, wider);
            }
        }
        return new Returned(strength, (long) fan.across() * fan.up(), met);
    }

    /** How far an eye is from a block's middle along one axis, squared. */
    private double square(final double eye, final int block, final int axis) {
        final double off = (least[3 * block + axis] + most[3 * block + axis]) / 2 - eye;
        return off * off;
    }

    /** One ray: every block on its way, nearest first, each returned by what strength is left; how many returned. */
    private int cast(final double[] eye, final double[] way, final double spent, final double[] strength,
                     final double[] far, final int[] which, final double[] wider) {
        int found = 0;
        for (int block = 0; block < passes.length; block++) {
            final double enters = enters(eye, way, block, wider[block]);
            if (enters >= 0) {
                // kept in order of how far off, the few there are
                int at = found++;
                while (at > 0 && far[at - 1] > enters) {
                    far[at] = far[at - 1];
                    which[at] = which[at - 1];
                    at--;
                }
                far[at] = enters;
                which[at] = block;
            }
        }
        double left = 1;
        int returned = 0;
        for (int hit = 0; hit < found && left >= spent; hit++) {
            strength[which[hit]] = Math.max(strength[which[hit]], left);
            // only what the thin ray itself meets weakens it
            left *= wider[which[hit]] == 0 || enters(eye, way, which[hit], 0) >= 0 ? passes[which[hit]] : 1;
            returned++;
        }
        return returned;
    }

    /** How far along a ray it enters a block's box made so much wider, nothing for one it begins in; else -1. */
    private double enters(final double[] eye, final double[] way, final int block, final double wider) {
        double from = 0;
        double to = Double.MAX_VALUE;
        for (int axis = 0; axis < 3; axis++) {
            final double low = least[3 * block + axis] - wider;
            final double top = most[3 * block + axis] + wider;
            if (way[axis] == 0) {
                if (eye[axis] < low || eye[axis] > top) {
                    return -1;
                }
            } else {
                final double one = (low - eye[axis]) / way[axis];
                final double other = (top - eye[axis]) / way[axis];
                from = Math.max(from, Math.min(one, other));
                to = Math.min(to, Math.max(one, other));
                if (from > to) {
                    return -1;
                }
            }
        }
        return from;
    }
}
