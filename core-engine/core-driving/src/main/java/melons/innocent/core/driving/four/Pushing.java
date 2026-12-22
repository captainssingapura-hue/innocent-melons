package melons.innocent.core.driving.four;

import melons.innocent.core.driving.Told;

/**
 * How hard a car's tyres are asked to push it along for a tick, front and back, in newtons, and what holds it back
 * otherwise: its drivetrain's pull through the driven wheels, shared as they are; its brakes, shared as they are set,
 * and its handbrake on the back wheels; and what its drivetrain loses to the air and its rolling, a second each second,
 * which no tyre is asked for.
 *
 * @param front  how hard the front tyres are asked to push it along: below nought to hold it back
 * @param rear   and the back ones
 * @param resist how hard the air and its rolling hold it back, a second each second: nought or below
 */
record Pushing(double front, double rear, double resist) {

    /** How much of its brakes' stopping the handbrake gives, on the back wheels alone. */
    private static final double HAND = 0.5;

    /** {@code car} told {@code told}, its drivetrain pulling {@code pull}: its brakes hold it where it stands, too. */
    Pushing(final Car car, final double pull, final Told told) {
        final double drive = car.mass() * Math.max(0, pull);
        final double driven = drive * car.driven().front(car.front());
        final double brake = told.brake() * car.stops() * car.mass();
        final double hand = told.handbrake() * car.stops() * car.mass() * HAND;
        this(driven - brake * car.bias(), drive - driven - brake * (1 - car.bias()) - hand, Math.min(0, pull));
    }
}
