package melons.innocent.core.flying;

import java.util.List;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Leg;

/**
 * An aircraft's legs, each with what it bears: those before its middle of mass alike, and those behind it.
 *
 * @param legs   them, as its sheet has them
 * @param weight how heavy it is, in newtons
 * @param middle where its middle of mass is
 */
record LegsFromSheet(List<Leg> legs, double weight, Spot middle) {

    List<Sprung> sprung() {
        final double front = far(true);
        final double hind = far(false);
        return legs.stream().map(leg -> {
            final boolean before = leg.at().along() > middle.along();
            final long beside = legs.stream().filter(one -> one.at().along() > middle.along() == before).count();
            return new Sprung(new Leg(leg.at().minus(middle), leg.radius(), leg.stands(), leg.gives(), leg.steers(), leg
                    .brakes()), weight * (before ? hind : front) / (front + hind) / beside);
        }).toList();
    }

    /** How far before its middle those before it are, or how far behind it the rest. */
    private double far(final boolean before) {
        return legs.stream().mapToDouble(leg -> leg.at().along() - middle.along()).filter(along -> along > 0 == before)
                .map(Math::abs).average().orElseThrow(() -> new IllegalArgumentException("it tips over on its legs"));
    }
}
