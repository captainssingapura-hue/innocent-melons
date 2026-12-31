package melons.innocent.road.sections.listed;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.core.Crossfall;
import melons.innocent.road.sections.BothWays;
import melons.innocent.road.sections.ForkSection;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.spec.Requirement;
import melons.innocent.road.spec.Side;

import java.util.Optional;

/**
 * What is the same of every section of a kind: all but where it lies and how it goes on. A section says its kind, and
 * needs to say none of this.
 */
public sealed interface Kind extends Scalar {

    /** What class of road it is. */
    Requirement asked();

    /**
     * Of a road, from one end to another.
     *
     * @param along the edge it is told along
     * @param in    what lies across it where it begins
     * @param out   and where it ends
     * @param both  the two ways on it, if it has two
     */
    record Plain(Requirement asked, Side along, Lanes in, Lanes out, Optional<BothWays> both) implements Kind {
    }

    /**
     * Where a road parts or is joined.
     *
     * @param parts  which of the two
     * @param in     what lies across the road where it begins
     * @param out    and where it ends
     * @param both   the two ways on it, if it has two
     * @param side   the side the branch is on
     * @param branch what lies across that
     * @param banked how it falls across at the nose
     * @param nose   how far apart the two are there
     */
    record Fork(Requirement asked, ForkSection.Kind parts, Lanes in, Lanes out, Optional<BothWays> both, Side side,
                Lanes branch, Crossfall banked, double nose) implements Kind {
    }

    /** Where roads meet: what there is of that is its mouths' to say. */
    record Junction(Requirement asked) implements Kind {
    }
}
