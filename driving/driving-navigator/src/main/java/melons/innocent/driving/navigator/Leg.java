package melons.innocent.driving.navigator;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * A length of a road driven on a way from one place to another: along it from one place to a further one. In
 * centimetres.
 *
 * @param road which road, by name
 * @param from how far along it the leg begins
 * @param to   how far along it the leg ends: past the road's length, on a road that goes round, where the leg goes on
 *             past where the road begins, by as far as it goes on
 */
public record Leg(String road, double from, double to) implements Scalar {

    /** How long it is. */
    public double length() {
        return to - from;
    }
}
