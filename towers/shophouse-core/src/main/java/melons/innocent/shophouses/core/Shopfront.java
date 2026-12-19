package melons.innocent.shophouses.core;

import hue.captains.singapura.tao.ontology.Scalar;

/** What a shop shows the street: a window of glass beside its way in, or a steel shutter drawn down over all of it. */
public sealed interface Shopfront extends Scalar {

    record Glazed() implements Shopfront {
    }

    record Shuttered() implements Shopfront {
    }
}
