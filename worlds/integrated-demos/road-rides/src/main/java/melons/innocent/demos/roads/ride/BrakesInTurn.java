package melons.innocent.demos.roads.ride;

import melons.innocent.core.driving.four.Car;

/**
 * How hard a car's brakes may be on beside a turn, as its anti-lock brakes would have it: its tyres turn it as it is
 * steered first, and its brakes have what of their grip that leaves; so braking it turns as tightly as it would not
 * braking, tighter as it slows, and takes longer to stop. Not steered, its brakes are its driver's altogether, and
 * the less it is steered the more so.
 *
 * <p>Each axle holds a share of what it carries, turning and braking together within one circle, as the car's engine
 * has it; and the more it brakes the less its back axle carries, which is what comes to its end first.
 *
 * @param car  the car
 * @param pull how hard the world pulls, a second each second
 */
record BrakesInTurn(Car car, double pull) {

    /** How much of a tyre's grip is counted on: its weight moving to its outer wheels costs it a little. */
    private static final double COUNTED = 0.93;
    private static final int HALVINGS = 12;
    /** Pulled across by this share of the world's pull or more, its turn comes wholly first; by less, in part. */
    private static final double WHOLLY = 0.25;

    /** How far on they go with the pedal {@code asked} down, it pulled {@code across} so, a second each second. */
    double on(final double asked, final double across) {
        if (across == 0 || leaves(asked, across)) {
            return asked;
        }
        double less = 0;
        double more = asked;
        for (int k = 0; k < HALVINGS; k++) {
            final double middle = (less + more) / 2;
            if (leaves(middle, across)) {
                less = middle;
            } else {
                more = middle;
            }
        }
        return asked + (less - asked) * Math.min(1, across / (WHOLLY * pull));
    }

    /** Whether both axles hold it turning so with its brakes so far {@code on}. */
    private boolean leaves(final double on, final double across) {
        final double slows = on * car.stops();
        final double moved = slows * car.high() / car.wheelbase();
        return holds(car.front() * pull + moved, slows * car.bias(), across * car.front())
                && holds((1 - car.front()) * pull - moved, slows * (1 - car.bias()), across * (1 - car.front()));
    }

    private boolean holds(final double carried, final double along, final double across) {
        return Math.hypot(along, across) <= COUNTED * car.grip() * Math.max(0, carried);
    }
}
