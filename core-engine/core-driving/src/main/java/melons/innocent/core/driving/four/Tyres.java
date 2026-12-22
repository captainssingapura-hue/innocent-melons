package melons.innocent.core.driving.four;

/**
 * How much a car's tyres hold, sideways and along together, by what each carries: so much of its load, the less the
 * more it carries, so that weight moved from one wheel to its fellow costs grip; nothing for a wheel that carries
 * nothing.
 *
 * @param car   the car
 * @param usual what a wheel carries standing on the level, at which a tyre holds its grip of its load, in newtons
 */
record Tyres(Car car, double usual) {

    /** How much a tyre carrying {@code load} holds, in newtons. */
    double holds(final double load) {
        return car.grip() * load * Math.max(0, 1 - car.sensitivity() * (load / usual - 1));
    }

    /** How much the front two hold, carrying {@code loads}. */
    double front(final Loads loads) {
        return holds(loads.frontLeft()) + holds(loads.frontRight());
    }

    /** And the back two. */
    double rear(final Loads loads) {
        return holds(loads.rearLeft()) + holds(loads.rearRight());
    }
}
