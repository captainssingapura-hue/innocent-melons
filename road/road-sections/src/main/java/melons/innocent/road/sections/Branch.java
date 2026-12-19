package melons.innocent.road.sections;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * How a branch peels away from the road it is of: where across from that road's far edge, at each place along it, the
 * one's edge is, and the other's. The branch's lanes begin as the outermost of those that come in, heading as they do
 * and bending as they do, and bend away ever more, evenly, as a road eased into a curve does.
 *
 * @param in     the lanes where the roads are one, from the far edge inward
 * @param main   those of the road that leads, at the nose
 * @param branch those of the branch there, from its near edge on
 * @param nose   how far apart the two are there
 * @param length how far along the road the nose is
 */
record Branch(Lanes in, Lanes main, Lanes branch, double nose, double length) implements Scalar {

    /** From nothing to one, gently at both ends. */
    double eased(final double s) {
        final double t = Math.clamp(s / length, 0, 1);
        return t * t * (3 - 2 * t);
    }

    /** How fast that changes there. */
    private double easing(final double s) {
        final double t = s / length;
        return t < 0 || t > 1 ? 0 : 6 * t * (1 - t) / length;
    }

    private double quickening(final double s) {
        return 6 * (1 - 2 * s / length) / (length * length);
    }

    /** Where the edge of the road that leads is. */
    double edge(final double s) {
        return in.line(main.count()) + gone() * eased(s);
    }

    /** Where the branch's near edge is; how fast that goes out; and how fast it comes to go faster. */
    double near(final double s) {
        final double t = s / length;
        return first() + peeled() * t * t * t - branch.left() * eased(s);
    }

    double leaving(final double s) {
        return 3 * peeled() * s * s / (length * length * length) - branch.left() * easing(s);
    }

    double bending(final double s) {
        return 6 * peeled() * s / (length * length * length) - branch.left() * quickening(s);
    }

    /** The line the branch hangs from, half way between the two edges; and how fast that goes out. */
    double hinge(final double s) {
        return (edge(s) + near(s)) / 2;
    }

    double swinging(final double s) {
        return (gone() * easing(s) + leaving(s)) / 2;
    }

    /** How wide the branch is there, straight across it. */
    double wide(final double s) {
        return line(s, branch.count()) + in.right() + (branch.right() - in.right()) * eased(s);
    }

    /** How far from the branch's near edge the line past its {@code k}th lane is. */
    double line(final double s, final int k) {
        final double first = in.line(apart() + k) - first();
        return first + (branch.line(k) - first) * eased(s);
    }

    /** How far from the far edge the line past the {@code k}th lane of the road that leads is. */
    double mainLine(final double s, final int k) {
        return in.line(k) + (main.line(k) - in.line(k)) * eased(s);
    }

    /** How many lanes that come in are not the branch's. */
    int apart() {
        return in.count() - branch.count();
    }

    private double gone() {
        return main.width() - in.line(main.count());
    }

    private double first() {
        return in.line(apart());
    }

    /** How far out the branch's first lane has gone at the nose. */
    private double peeled() {
        return main.width() + nose + branch.left() - first();
    }
}
