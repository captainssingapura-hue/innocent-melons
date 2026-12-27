package melons.innocent.earth.regions;

import java.util.stream.IntStream;

/**
 * How much a mountain each part of the ground is: more the rougher it is, and a little more the higher.
 *
 * @param ground the ground
 */
record Rise(Ground ground) {

    /** How many cells round one its roughness is read in, and how many the whole is evened out over. */
    private static final int ROUGH = 1;
    private static final int EVENED = 3;
    /** Ground that rises less than this many metres is much the same as flat. */
    private static final double FLAT = 25;
    /** So many metres higher is as much as being e times as rough. */
    private static final double HIGHER = 1_200;

    /** It for each cell. The sea is as flat as can be. */
    float[] mountain() {
        final float[] top = widest(ground.metres(), 1);
        final float[] low = widest(ground.metres(), -1);
        final float[] rise = new float[ground.cells()];
        for (int cell = 0; cell < rise.length; cell++) {
            rise[cell] = (float) (Math.log(FLAT + Math.max(0, top[cell]) - Math.max(0, low[cell])) + Math.max(0, ground
                    .metres()[cell]) / HIGHER);
        }
        return evened(evened(rise));
    }

    /** The highest round each cell, or the lowest where {@code way} is less than nothing. */
    private float[] widest(final float[] metres, final int way) {
        final float[] across = new float[metres.length];
        final float[] both = new float[metres.length];
        for (final boolean down : new boolean[]{false, true}) {
            final float[] from = down ? across : metres;
            final float[] to = down ? both : across;
            IntStream.range(0, ground.rows()).parallel().forEach(row -> {
                for (int column = 0; column < ground.columns(); column++) {
                    final int cell = row * ground.columns() + column;
                    float most = from[cell];
                    for (int off = -ROUGH; off <= ROUGH; off++) {
                        final int beside = ground.beside(cell, down ? off : 0, down ? 0 : off);
                        if (beside >= 0 && way * from[beside] > way * most) {
                            most = from[beside];
                        }
                    }
                    to[cell] = most;
                }
            });
        }
        return both;
    }

    private float[] evened(final float[] values) {
        final float[] across = new float[values.length];
        final float[] both = new float[values.length];
        for (final boolean down : new boolean[]{false, true}) {
            final float[] from = down ? across : values;
            final float[] to = down ? both : across;
            IntStream.range(0, ground.rows()).parallel().forEach(row -> {
                for (int column = 0; column < ground.columns(); column++) {
                    final int cell = row * ground.columns() + column;
                    float sum = 0;
                    int many = 0;
                    for (int off = -EVENED; off <= EVENED; off++) {
                        final int beside = ground.beside(cell, down ? off : 0, down ? 0 : off);
                        if (beside >= 0) {
                            sum += from[beside];
                            many++;
                        }
                    }
                    to[cell] = sum / many;
                }
            });
        }
        return both;
    }
}
