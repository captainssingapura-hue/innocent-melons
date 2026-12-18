package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.Scalar;

/** The opening a panel fills, and what it is filled with: so wide, so high, in such an envelope. */
public record Cell(double wide, double high, Envelope envelope) implements Scalar {
}
