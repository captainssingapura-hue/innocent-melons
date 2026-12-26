package melons.innocent.road.sections;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.Objects;

/**
 * That a section is one road for both ways: from its left edge what is driven the other way, then so much that nobody
 * drives on, and then what is driven the way the section is told. Where the two part again each goes on as a road for
 * one way, with the very lanes that are its own here.
 *
 * @param against what lies across the carriageway on the left, told the way its own traffic goes
 * @param apart   how far it is from that to the other, in centimetres
 * @param ahead   what lies across the carriageway on the right
 */
public record BothWays(Lanes against, double apart, Lanes ahead) implements Scalar {

    public BothWays {
        Objects.requireNonNull(against, "against");
        Objects.requireNonNull(ahead, "ahead");
        if (!(apart >= 0) || !Double.isFinite(apart)) {
            throw new IllegalArgumentException("two carriageways are some way apart, or none, and not " + apart);
        }
    }

    /** How wide it all is. */
    public double width() {
        return beyond() + ahead.width();
    }

    /** How far from the left edge the carriageway on the right begins. */
    private double beyond() {
        return against.width() + apart;
    }

    /** Of an end of the section, told the way that is, the part that is driven that way. */
    End ahead(final End whole) {
        final End right = whole.along(beyond());
        return new End(right.at(), right.slope(), right.fall(), right.bend(), ahead);
    }

    /** And the part that is driven the other way, told as its traffic comes to it. */
    End against(final End whole) {
        return new End(whole.at(), whole.slope(), whole.fall(), whole.bend(), against.reversed()).reversed();
    }

    /** How far from the left edge the middle of a lane is, those of either carriageway counted from its own left. */
    double middle(final boolean back, final int lane) {
        return back ? against.width() - against.middle(lane) : beyond() + ahead.middle(lane);
    }
}
