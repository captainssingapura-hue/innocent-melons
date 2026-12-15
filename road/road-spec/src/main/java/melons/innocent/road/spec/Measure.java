package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;

/** What a specification's numbers are held to as it is written. */
record Measure() implements StatelessFunctionalObject {

    static final Measure INSTANCE = new Measure();

    /** {@code value}, held to be some number. */
    void some(final double value, final String what) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException(what + " is some number, not " + value);
        }
    }

    /** {@code value}, held above nothing. */
    void above(final double value, final String what) {
        if (!(value > 0) || !Double.isFinite(value)) {
            throw new IllegalArgumentException(what + " is above nothing, not " + value);
        }
    }

    /** {@code value}, held to nothing or more. */
    void least(final double value, final String what) {
        if (!(value >= 0) || !Double.isFinite(value)) {
            throw new IllegalArgumentException(what + " is nothing or more, not " + value);
        }
    }

    /** {@code value}, if it is stated, held above nothing. */
    void above(final Given<Double> value, final String what) {
        value.stated().ifPresent(v -> above(v, what));
    }

    /** {@code value}, if it is stated, held to nothing or more. */
    void least(final Given<Double> value, final String what) {
        value.stated().ifPresent(v -> least(v, what));
    }

    /** {@code name}, held to be one. */
    void named(final String name, final String what) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(what + " has a name");
        }
    }
}
