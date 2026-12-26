package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.Scalar;

/** How large the core in a tower's middle is, where its lifts and stairs go. */
public record CoreSize(double wide, double deep) implements Scalar {
}
