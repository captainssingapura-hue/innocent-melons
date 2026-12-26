package melons.innocent.grounds.roads;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.CarrierType;

/** What carries a part of a road: of what its specification says for each, which is asked for. */
public record Carried(CarrierType on) implements Scalar {
}
