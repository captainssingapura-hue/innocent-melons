package melons.innocent.shophouses.core;

import hue.captains.singapura.tao.ontology.Scalar;

/** How the flats over the shops front the street: a window to each, or a glazed door onto a balcony. */
public sealed interface Upper extends Scalar {

    record Windows() implements Upper {
    }

    record Balconies() implements Upper {
    }
}
