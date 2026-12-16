package melons.innocent.road.design;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Where two roads at a fork part, or come together: from the gate, where they run as one, out to the nose, where the
 * ground between them begins.
 *
 * @param forked the fork
 * @param branch the line of the road that leaves or joins
 */
public record Parting(Forked forked, Alignment branch) implements Scalar {

    /** How far along the branch it is looked for, how often, and how far off the other road it is thereabouts. */
    private static final double FURTHEST = 60_000;
    private static final double LOOK = 200;
    private static final double NEAR = 400;

    /**
     * A place along the branch beside the other road.
     *
     * @param out   how far along the branch from the fork
     * @param along how far along the other road it is beside
     * @param apart how far apart their edges are there: below nothing, they overlap
     */
    public record Beside(double out, double along, double apart) implements Scalar {
    }

    /** Places along the branch from the gate, until their edges are {@code nose} apart or the other road ends. */
    public List<Beside> until(final double nose) {
        final List<Beside> places = new ArrayList<>();
        final double length = branch.road().length();
        double along = forked.fork().at();
        for (double out = 0; out <= Math.min(length, FURTHEST); out += LOOK) {
            final double s = forked.leaving() ? out : length - out;
            final double[] inner = inner(s);
            final double before = along;
            along = nearest(inner, before);
            if (out > 0 && along == before && (along == 0 || along == forked.through().road().length())) {
                // the other road ends here, and the branch goes on beside nothing
                return places;
            }
            final Pose at = forked.through().at(along);
            final double heading = Math.toRadians(at.heading());
            final double across = (inner[0] - at.x()) * StrictMath.cos(heading)
                    - (inner[1] - at.z()) * StrictMath.sin(heading);
            final double edge = forked.through().road().edge(forked.fork().side(), along);
            places.add(new Beside(out, along, forked.fork().side().sign() * across - edge));
            if (places.getLast().apart() >= nose) {
                return places;
            }
        }
        return places;
    }

    /** Where the nose is, if the two ever part by {@code nose}. */
    public Optional<Beside> nose(final double nose) {
        final Beside last = until(nose).getLast();
        return last.apart() >= nose ? Optional.of(last) : Optional.empty();
    }

    /** The branch's edge nearer the other road, {@code s} along it: across the map and along it. */
    public double[] inner(final double s) {
        final Pose at = branch.at(s);
        final Side other = forked.fork().side() == Side.LEFT ? Side.RIGHT : Side.LEFT;
        final double across = other.sign() * branch.road().edge(other, s);
        final double heading = Math.toRadians(at.heading());
        return new double[] {at.x() + across * StrictMath.cos(heading), at.z() - across * StrictMath.sin(heading)};
    }

    /** How far along the other road it is nearest to a place, near where it was before. */
    private double nearest(final double[] place, final double before) {
        final double length = forked.through().road().length();
        double along = before;
        for (double step = NEAR; step >= 1; step /= 4) {
            boolean nearer = true;
            while (nearer) {
                nearer = false;
                for (final double to : new double[] {Math.max(0, along - step), Math.min(length, along + step)}) {
                    if (off(place, to) < off(place, along) - 1e-9) {
                        along = to;
                        nearer = true;
                    }
                }
            }
        }
        return along;
    }

    private double off(final double[] place, final double along) {
        final Pose at = forked.through().at(along);
        return StrictMath.hypot(at.x() - place[0], at.z() - place[1]);
    }
}
