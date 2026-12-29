package melons.innocent.grounds.climate;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;
import java.util.stream.IntStream;

/**
 * How thick ice is on still water at every height, by how deep the water is: a deep lake is open when a pond beside it
 * has long been frozen.
 *
 * @param thick in whole centimetres, on waters of one depth after another, the shallowest first
 */
public record Ice(List<ByHeight> thick) implements Scalar {

    /** The depths it is said for, in metres; between two of them it is between what it is on both. */
    private static final List<Double> DEPTHS = List.of(1.0, 3.0, 10.0, 30.0, 100.0);

    public Ice {
        thick = List.copyOf(thick);
        if (thick.size() != DEPTHS.size()) {
            throw new IllegalArgumentException("it is said for " + DEPTHS.size() + " depths, not " + thick.size());
        }
    }

    /** That of a month in such a year. */
    Ice(final IceYear year, final Month month) {
        this(DEPTHS.stream().map(deep -> new ByHeight(high -> year.thick(month, high, deep))).toList());
    }

    /** How thick it is so many metres over the sea on water so many metres deep on the whole, in centimetres. */
    public double at(final double high, final double deep) {
        final int last = DEPTHS.size() - 1;
        final int over = IntStream.range(1, last).filter(one -> DEPTHS.get(one) >= deep).findFirst().orElse(last);
        final double less = DEPTHS.get(over - 1);
        final double share = Math.clamp((deep - less) / (DEPTHS.get(over) - less), 0, 1);
        final double shallow = thick.get(over - 1).at(high);
        return shallow + share * (thick.get(over).at(high) - shallow);
    }
}
