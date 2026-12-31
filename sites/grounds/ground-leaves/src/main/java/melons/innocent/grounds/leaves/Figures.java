package melons.innocent.grounds.leaves;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.Arrays;

/** Many figures in their order, one to each point of a grid. They never change once they are here. */
public final class Figures implements Scalar {

    private final float[] all;

    /** Those: each has to be a number. */
    public Figures(final float... all) {
        this.all = all.clone();
        for (final float one : this.all) {
            if (!Float.isFinite(one)) {
                throw new IllegalArgumentException("a figure is a number, and not " + one);
            }
        }
    }

    public int count() {
        return all.length;
    }

    public float at(final int which) {
        return all[which];
    }

    @Override
    public boolean equals(final Object other) {
        return other instanceof Figures figures && Arrays.equals(all, figures.all);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(all);
    }

    @Override
    public String toString() {
        return all.length + " figures";
    }
}
