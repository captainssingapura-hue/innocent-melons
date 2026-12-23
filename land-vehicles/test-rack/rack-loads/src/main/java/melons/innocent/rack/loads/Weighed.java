package melons.innocent.rack.loads;

import java.util.List;

/**
 * A vehicle as its weight goes by it: its axles, each as heavy as it stands empty and level, from which how heavy its
 * body is and where its middle of mass is along it follow; how high that is; and what is loaded on it.
 *
 * @param axles from the front
 * @param high  how high the body's middle of mass is over the ground, in centimetres
 * @param cargo what is loaded on it
 */
public record Weighed(List<Axle> axles, double high, Cargo cargo) {

    /**
     * Something loaded on a vehicle, on its middle line.
     *
     * @param kilograms how heavy
     * @param along     where, ahead of the front axle; behind it, less than nought
     * @param high      how high its middle is over the ground
     */
    public record Cargo(double kilograms, double along, double high) {
    }

    public Weighed {
        axles = List.copyOf(axles);
        if (axles.size() < 2 || !(high > 0) || cargo.kilograms() < 0) {
            throw new IllegalArgumentException("a vehicle on two axles at least, of some height");
        }
    }

    /** Empty. */
    public Weighed(final List<Axle> axles, final double high) {
        this(axles, high, new Cargo(0, 0, 0));
    }

    /** The same, {@code other} loaded on it. */
    public Weighed with(final Cargo other) {
        return new Weighed(axles, high, other);
    }

    /** How heavy all of it is, its cargo too, in kilograms. */
    public double kilograms() {
        return cargo.kilograms() + axles.stream().mapToDouble(a -> 2 * a.carries()).sum();
    }

    /** How heavy its body is, empty. */
    double body() {
        return axles.stream().mapToDouble(a -> 2 * a.sprung()).sum();
    }

    /** Where the body's middle of mass is along it. */
    double middle() {
        return axles.stream().mapToDouble(a -> 2 * a.sprung() * a.along()).sum() / body();
    }
}
