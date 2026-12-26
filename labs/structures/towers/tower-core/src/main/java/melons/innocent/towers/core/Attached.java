package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.attributes.Kind;

/**
 * Something attached to a tower, as the tower says it: of what kind it is, what it is called on the tower, which with
 * the tower's own address is who it is, and where it lies.
 */
public record Attached(Kind kind, String name, Seat seat) implements Scalar {
}
