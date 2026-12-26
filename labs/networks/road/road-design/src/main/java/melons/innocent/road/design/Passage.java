package melons.innocent.road.design;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * A way through a junction: from the middle of a lane coming in to the middle of one going out.
 *
 * @param junction the junction, by name
 * @param from     where it comes in
 * @param lane     by which lane
 * @param to       where it goes out
 * @param onto     by which lane
 * @param sweep    where it goes between the two
 */
public record Passage(String junction, Opening from, Opening.Lane lane, Opening to, Opening.Lane onto, Sweep sweep)
        implements Scalar {

    /** Where it is {@code s} along it. */
    public Sweep.Spot at(final double s) {
        double left = s;
        for (int k = 1; k < sweep.points().size(); k++) {
            final Sweep.Spot one = sweep.points().get(k - 1);
            final Sweep.Spot other = sweep.points().get(k);
            final double far = one.from(other);
            if (left <= far || k == sweep.points().size() - 1) {
                final double on = far == 0 ? 0 : Math.clamp(left / far, 0, 1);
                return new Sweep.Spot(one.x() + on * (other.x() - one.x()), one.z() + on * (other.z() - one.z()));
            }
            left -= far;
        }
        return sweep.points().getFirst();
    }

    public double length() {
        return sweep.length();
    }
}
