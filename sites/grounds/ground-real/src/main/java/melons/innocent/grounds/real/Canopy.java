package melons.innocent.grounds.real;

import melons.innocent.grounds.leaves.Points;
import melons.innocent.grounds.leaves.TreeTops;

import java.util.Optional;

/**
 * How high the trees of a place are at any spot: between the points where it is known, the four round a spot weighed
 * by how near each is, so a wood's edge comes down over one of them.
 *
 * @param tops how high they are at the points
 * @param rule the rule that was had by, where nobody has measured them
 */
record Canopy(TreeTops tops, Optional<Tallness> rule) {

    /** Of trees that were measured. */
    Canopy(final TreeTops tops) {
        this(tops, Optional.empty());
    }

    /** How high over the ground the trees reach about a spot, in centimetres. */
    double over(final double across, final double along) {
        final Points points = tops.points();
        final int columns = points.columns();
        final double x = Math.clamp((across - points.west()) / points.apart(), 0, columns - 1);
        final double z = Math.clamp((along - points.south()) / points.apart(), 0, points.rows() - 1);
        final int column = Math.min((int) x, columns - 2);
        final int row = Math.min((int) z, points.rows() - 2);
        final double fx = x - column;
        final double fz = z - row;
        final int at = row * columns + column;
        return (1 - fz) * ((1 - fx) * tops.over().at(at) + fx * tops.over().at(at + 1)) + fz * ((1 - fx) * tops.over()
                .at(at + columns) + fx * tops.over().at(at + columns + 1));
    }

    /**
     * How high a tree is that stands at a spot, in centimetres: as the wood is that was measured there; or, by a rule,
     * as tall as that has a tree so high up, though it stand alone or at a wood's edge.
     */
    double tree(final double across, final double along) {
        return rule.map(tall -> 100 * tall.metres(across / 100, along / 100).orElse(0)).orElseGet(() -> over(across,
                along));
    }
}
