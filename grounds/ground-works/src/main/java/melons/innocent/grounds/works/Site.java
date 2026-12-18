package melons.innocent.grounds.works;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * Where a building stands on a land, in the land's frame: the middle of its footprint across and along, and how high
 * its foot is. The foot is level whatever the land does under it; what lies between the two is the groundwork's.
 */
public record Site(double across, double along, double foot) implements Scalar {
}
