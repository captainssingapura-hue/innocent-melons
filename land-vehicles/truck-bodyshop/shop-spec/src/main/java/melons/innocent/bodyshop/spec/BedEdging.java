package melons.innocent.bodyshop.spec;

import java.util.List;

/**
 * What is round a deck's edge: pockets on the outside of its rails, open at their tops, and a band outside those.
 *
 * @param deep  how far out a pocket goes
 * @param wide  how wide it is along the edge
 * @param over  how far over the rail's underside its foot is
 * @param tail  how far out those behind are
 * @param under how far under the rail's top the band's top is
 * @param band  how high the band is
 */
public record BedEdging(double deep, double wide, double over, List<Double> tail, double under, double band) {

    public BedEdging {
        tail = List.copyOf(tail);
    }

    /** For posts as big as a piece of two by four. */
    BedEdging() {
        this(4.4, 10.4, 2, List.of(30.5, 91.4), 1.4, 7.6);
    }
}
