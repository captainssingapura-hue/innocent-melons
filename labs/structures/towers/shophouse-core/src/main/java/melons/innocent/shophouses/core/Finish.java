package melons.innocent.shophouses.core;

import hue.captains.singapura.tao.ontology.Scalar;

/** What a row's outer walls are finished in: bare brick, or render painted a colour, so much red, green and blue. */
public sealed interface Finish extends Scalar {

    record Brick() implements Finish {
    }

    record Painted(double red, double green, double blue) implements Finish {
    }
}
