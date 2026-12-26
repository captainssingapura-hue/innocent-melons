package melons.innocent.core.driving.four;

/**
 * What a car's tyres and its weight allow it at a moment: what presses it on the road, and so what each wheel carries;
 * how hard its tyres pull across to make a turning, and the turning a pull across makes; and the most it may pull
 * across to either side, found with its weight moved as that pull would move it, since weight moved costs grip. In
 * newtons, metres, seconds and radians.
 *
 * @param car  the car
 * @param pull how hard the world pulls, a second each second
 */
record Limits(Car car, double pull) {

    /** Under this speed it is taken as going this fast, in metres a second, so a turning is never over nothing. */
    private static final double SLOWEST = 0.5;
    /** How many times the most it may pull across is worked out again with the weight it moves. */
    private static final int ROUNDS = 3;

    Transfer transfer() {
        return new Transfer(car);
    }

    Tyres tyres() {
        return new Tyres(car, car.mass() * pull / 4);
    }

    /**
     * What presses it on the road going {@code speed} and turning {@code yaw} on {@code slope}: the world's pull square
     * to the road, the bend's where the road falls into it, and more in a dip and less over a crest; never below
     * nothing.
     */
    double pressed(final Slope slope, final double speed, final double yaw) {
        return car.mass() * Math.max(0, speed * yaw * Math.sin(slope.bank()) + slope.pressing(pull)
                + speed * speed * slope.crest());
    }

    /** How hard its tyres pull it across to the right, to turn {@code yaw} going {@code speed} on {@code slope}. */
    double across(final Slope slope, final double speed, final double yaw) {
        return car.mass() * (speed * yaw * Math.cos(slope.bank()) - slope.down(pull));
    }

    /** The turning its tyres make pulling across with {@code across} going {@code speed} on {@code slope}. */
    double turning(final Slope slope, final double speed, final double across) {
        return (across / car.mass() + slope.down(pull)) / (Math.cos(slope.bank()) * Math.max(speed, SLOWEST));
    }

    /** What each wheel carries going {@code speed}, turning {@code yaw}, its tyres pushing it along {@code pushed}. */
    Loads loads(final Slope slope, final double speed, final double yaw, final double pushed) {
        return transfer().of(pressed(slope, speed, yaw), car.mass() * pushed, across(slope, speed, yaw));
    }

    /** How hard its axles together may pull across, each pulling its share of a steady turn, carrying {@code loads}. */
    double axles(final Loads loads) {
        final Tyres tyres = tyres();
        return Math.min(tyres.front(loads) * car.wheelbase() / car.behind(), tyres.rear(loads) * car.wheelbase()
                / car.ahead());
    }

    /**
     * How hard its tyres may pull across to the {@code right}, or the left, at most, going {@code speed} and turning
     * {@code yaw}, pushed {@code pushed}: what its axles hold with its weight moved as that pull would move it, and no
     * more than would lift its inner wheels.
     */
    double held(final Slope slope, final double speed, final double yaw, final double pushed, final boolean right) {
        final double pressed = pressed(slope, speed, yaw);
        double held = Math.abs(across(slope, speed, yaw));
        for (int round = 0; round < ROUNDS; round++) {
            final Loads loads = transfer().of(pressed, car.mass() * pushed, right ? held : -held);
            held = Math.min(axles(loads), pressed * car.overturns());
        }
        return held;
    }

    /**
     * The most it may turn to the {@code right}, or the left, going {@code speed} as {@code own} has it: as a pull
     * toward the middle of the turn, a second each second; a road that falls into the turn giving more, one that falls
     * away less; no more than its lock allows.
     */
    double most(final Slope slope, final double speed, final Held own, final boolean right) {
        final double held = held(slope, speed, own.yaw(), own.pushed(), right) / car.mass();
        final double most = (held + (right ? 1 : -1) * slope.down(pull)) / Math.cos(slope.bank());
        return Math.clamp(most, 0, speed * car.locked(speed));
    }
}
