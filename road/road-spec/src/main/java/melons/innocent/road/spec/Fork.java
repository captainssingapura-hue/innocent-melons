package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.Objects;

/**
 * Where one road leaves another, or joins it, running alongside: an exit, a merge, an expressway parting in two. The
 * lanes of the road leaving or joining are there the outermost of the other's on that side, so where across it starts
 * and which way it heads follow from the lanes both already say they have, and are not said again: if the other keeps
 * as many fewer after it as leave, they are handed over; if it keeps some of them too, those part in two.
 *
 * <p>It has one gate, {@link #GATE}. A road that starts at it leaves there; one that ends at it joins.
 *
 * @param name what it is called, its own on its network
 * @param road the road it is on, which goes on past it; or ends at it, where it is at that road's far end
 * @param at   how far along that road, in centimetres
 * @param side on which side of it
 * @param nose how far apart the two roads' edges are where the ground between them begins, in centimetres; unless
 *             stated, the standard's
 */
public record Fork(String name, String road, double at, Side side, Given<Double> nose) implements Scalar {

    /** Its one gate. */
    public static final String GATE = "lanes";

    public Fork {
        Measure.INSTANCE.named(name, "a fork");
        Measure.INSTANCE.named(road, "the road a fork is on");
        Measure.INSTANCE.least(at, "how far along it a fork is");
        Objects.requireNonNull(side, "side");
        Measure.INSTANCE.least(nose, "a nose");
    }

    /** On a side of a road, so far along it, its nose its standard's. */
    public Fork(final String name, final String road, final double at, final Side side) {
        this(name, road, at, side, new Given.Derived<>());
    }

    /** The end of a road that leaves or joins here. */
    public End.Gate gate() {
        return new End.Gate(name, GATE);
    }
}
