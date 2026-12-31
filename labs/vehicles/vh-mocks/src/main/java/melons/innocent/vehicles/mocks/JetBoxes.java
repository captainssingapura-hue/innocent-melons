package melons.innocent.vehicles.mocks;

import java.util.List;
import java.util.stream.Stream;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Folds;
import melons.innocent.core.vehicles.Leg;

/** What the sheets of the large airliners have alike: their boxes to either side, and their legs. In metres. */
record JetBoxes() {

    /** An engine's cowl under either wing, so far out and so high, so far to every side of that; {@code which} of them,
     * where there are more. {@code sort} says whether what the body weighs is spread as wide as they are apart. */
    List<Block> engines(final Block.Sort sort, final String which, final double out, final double high, final double
                        half, final double back, final double front) {
        return Stream.of(-1, 1).map(side -> new Block(sort, which + (side < 0 ? "left engine"
                : "right engine"),
                new Spot(side * out - half, high - half, back), new Spot(side * out + half, high + half, front)))
                .toList();
    }

    /** One of the boxes a swept wing is in, from so far out to so far out. */
    Block wing(final int side, final String called, final double in, final double out, final double low,
               final double back, final double front) {
        return new Block(Block.Sort.WING, (side < 0 ? "left" : "right") + " wing, " + called, new Spot(side < 0 ? -out
                : in, low, back), new Spot(side < 0 ? -in : out, low + 0.8, front));
    }

    /** What the wheels of a leg are in, from its first axle to its last. */
    Block wheels(final String called, final Leg leg, final double half) {
        final Spot at = leg.at();
        return new Block(Block.Sort.UNDER, called, new Spot(at.across() - half, 0, at.along() + leg.axles().getFirst()
                - leg.radius()), new Spot(at.across() + half, 2 * leg.radius(), at.along() + leg.axles().getLast()
                        + leg.radius()));
    }

    /** A leg that swings in under the body, from a hinge so high over it. */
    Leg main(final Spot at, final double hinge, final double drag) {
        return new Leg(at, at.up(), 0.3, 0.45, false, true).folding(new Folds(new Spot(at.across(), hinge, at.along()),
                new Spot(0, 0, -Math.signum(at.across())), Math.toRadians(88), drag));
    }

    /** One under the body that swings on into it. */
    Leg under(final Spot at, final double hinge, final double drag) {
        return new Leg(at, at.up(), 0.3, 0.45, false, true).folding(new Folds(new Spot(at.across(), hinge, at.along()),
                new Spot(-1, 0, 0), Math.toRadians(90), drag));
    }

    /** One that swings on into the nose. */
    Leg nose(final Spot at, final double hinge) {
        return new Leg(at, at.up(), 0.15, 0.3, true, false).folding(new Folds(new Spot(0, hinge, at.along()), new Spot(
                -1, 0, 0), Math.toRadians(96), 0.9));
    }
}
