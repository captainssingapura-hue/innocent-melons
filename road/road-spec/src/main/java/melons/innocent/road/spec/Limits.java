package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * How far a section of road may stand off the ground before something other than the ground must carry it, and how much
 * land it may take. Unless stated, its standard's. In centimetres.
 *
 * @param bank    how high over the ground it may be banked up, at most; nothing, never
 * @param cutting how deep into it it may be cut, at most; nothing, never
 * @param land    how wide the land is it may take, its banks and cuttings among it
 */
public record Limits(Given<Double> bank, Given<Double> cutting, Given<Double> land) implements Scalar {

    public Limits {
        Measure.INSTANCE.least(bank, "the highest bank");
        Measure.INSTANCE.least(cutting, "the deepest cutting");
        Measure.INSTANCE.above(land, "the land taken");
    }

    /** Its standard's, each. */
    public Limits() {
        this(new Given.Derived<>(), new Given.Derived<>(), new Given.Derived<>());
    }
}
