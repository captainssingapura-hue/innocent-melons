package melons.innocent.grounds.leaves;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.Arrays;

/** Many small numbers in their order, each from 0 to 255. They never change once they are here. */
public final class Numbers implements Scalar {

    private final byte[] all;

    public Numbers(final byte... all) {
        this.all = all.clone();
    }

    public int count() {
        return all.length;
    }

    public int at(final int which) {
        return all[which] & 0xff;
    }

    @Override
    public boolean equals(final Object other) {
        return other instanceof Numbers numbers && Arrays.equals(all, numbers.all);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(all);
    }

    @Override
    public String toString() {
        return all.length + " numbers";
    }
}
