package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.Scalar;

/** What holds a fixture of made ground, if anything does. */
public sealed interface Holding extends Scalar {

    /** Nothing: it is to be set into something that holds it. */
    record Bare() implements Holding {
    }

    /**
     * An enclosure: a floor under it so thick, walls round it so thick, and the walls so far over where its ground's
     * height is nothing.
     */
    record Enclosed(double floor, double wall, double rim) implements Holding {

        public Enclosed {
            if (!(floor > 0 && wall > 0 && rim >= 0)) {
                throw new IllegalArgumentException("an enclosure has a floor and walls of some thickness");
            }
        }
    }
}
