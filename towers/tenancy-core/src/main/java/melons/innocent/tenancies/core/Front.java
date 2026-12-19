package melons.innocent.tenancies.core;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * A tenancy's front, which is the face of its room toward the least along: glazed on every level, with a way in on
 * its lowest so wide, its middle so far across, under a fascia that begins so high over that floor. The way in is an
 * open gap so far; a door that opens of itself is to come.
 *
 * @param door how wide the way in is, in centimetres
 * @param at   how far across its middle is
 * @param head how high over the lowest floor the glass ends and the fascia begins
 */
public record Front(double door, double at, double head) implements Scalar {
}
