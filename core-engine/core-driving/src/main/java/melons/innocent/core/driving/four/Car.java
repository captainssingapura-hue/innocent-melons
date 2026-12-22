package melons.innocent.core.driving.four;

import melons.innocent.core.driving.Steering;

/**
 * A car as the balance of the forces on it goes by it, in kilograms, metres, newtons, seconds and radians: how heavy
 * it is with its driver, how high its middle of mass is, how far apart its axles and its wheels are and how its weight
 * is shared between the axles standing; which wheels are driven; how well its tyres grip and how much less they grip
 * for each unit of load the more they carry; how its brakes are shared and how hard they stop it; its springs, at the
 * wheel, and its anti-roll bars, front and back, and how well its body is damped; how long its body is; its
 * steering's lock, the speeds between which it goes from being steered to being balanced, and how long its turning
 * takes to follow its steering; and how far it reaches either side of its middle. Everything its weight does is worked
 * out from these, never said: how much each wheel carries, how stiffly the body rolls and pitches, how heavy it is to
 * turn over.
 *
 * @param mass        how heavy it is, its driver aboard
 * @param high        how high its middle of mass is over the road
 * @param wheelbase   how far apart its axles are
 * @param track       how far apart its wheels are across, middle to middle
 * @param front       how much of its weight the front axle carries standing, as a share
 * @param driven      which wheels are driven
 * @param grip        how much its tyres hold, sideways or along, as a share of what each carries at its usual load
 * @param sensitivity how much less they hold per unit of load the more they carry: at twice the usual load, so
 *                    much less as a share
 * @param bias        how much of the braking the front wheels do, as a share
 * @param stops       how hard its brakes full on would stop it, given grip, a second each second
 * @param springFront how stiff a front wheel's spring is, at the wheel, newtons a metre
 * @param springRear  and a back wheel's
 * @param barFront    how stiff the front anti-roll bar is, newton metres a radian of roll
 * @param barRear     and the back one
 * @param damped      how well its body's rolling and pitching are damped, one being just enough never to overshoot
 * @param length      how long its body is
 * @param lock        how far its front wheels turn at most
 * @param balanced    the speed under which it is steered as its wheels point and not by its forces at all
 * @param steered     and the speed over which it goes by its forces and not as its wheels point at all
 * @param lag         how long its turning takes to follow its steering, the time it comes most of the way in
 * @param reach       how far it reaches either side of its middle
 */
public record Car(double mass, double high, double wheelbase, double track, double front, Wheels driven,
                  double grip, double sensitivity, double bias, double stops, double springFront, double springRear,
                  double barFront, double barRear, double damped, double length, double lock, double balanced,
                  double steered, double lag, double reach) {

    public Car {
        if (!(mass > 0 && high > 0 && wheelbase > 0 && track > 0 && front > 0 && front < 1 && driven != null
                && grip > 0 && sensitivity >= 0 && sensitivity < 1 && bias >= 0 && bias <= 1 && stops > 0
                && springFront > 0 && springRear > 0 && barFront >= 0 && barRear >= 0 && damped > 0 && length > 0
                && lock > 0 && lock < Math.PI / 2 && balanced >= 0 && steered > balanced && lag > 0 && reach > 0)) {
            throw new IllegalArgumentException("a car is some weight, some way high and wide, on springs, and grips: "
                    + mass + ", " + high + ", " + track + ", " + grip);
        }
    }

    /**
     * The GLM large SUV on its own figures: 2.99 m between its axles, its wheels 1.68 m apart, 2.1 tonnes as its test
     * drive has it; driven at the back; the rest estimates, listed in the ride's report: its middle of mass 72 cm up,
     * 53 in a hundred of its weight on the front, tyres holding 0.95 of their load and 12 in a hundred less at twice
     * it, brakes two thirds at the front stopping it at 9.5, wheel rates 38 and 42 kN a metre, anti-roll bars of 70
     * and 35 kN m a radian, damped to 0.6, a lock of 34 degrees, steered under 2 m/s and balanced over 6,
     * its turning following in 0.15 s; 5.05 m long and 1.96 m wide, as its body is.
     */
    public Car() {
        this(2_100, 0.72, 2.994, 1.679, 0.53, Wheels.REAR, 0.95, 0.12, 0.65, 9.5, 38_000, 42_000, 70_000, 35_000, 0.6,
                5.05, Math.toRadians(34), 2, 6, 0.15, 0.98);
    }

    /** The same, its wheels {@code driven}. */
    public Car driving(final Wheels wheels) {
        return new Car(mass, high, wheelbase, track, front, wheels, grip, sensitivity, bias, stops, springFront,
                springRear, barFront, barRear, damped, length, lock, balanced, steered, lag, reach);
    }

    /** The same, its axles {@code wheelbase} apart and its wheels {@code track} apart. */
    public Car framed(final double wheelbase, final double track) {
        return new Car(mass, high, wheelbase, track, front, driven, grip, sensitivity, bias, stops, springFront,
                springRear, barFront, barRear, damped, length, lock, balanced, steered, lag, reach);
    }

    /** The same, its body {@code length} long and reaching {@code reach} either side of its middle. */
    public Car sized(final double length, final double reach) {
        return new Car(mass, high, wheelbase, track, front, driven, grip, sensitivity, bias, stops, springFront,
                springRear, barFront, barRear, damped, length, lock, balanced, steered, lag, reach);
    }

    /** How far its middle of mass is behind the front axle. */
    public double ahead() {
        return wheelbase * (1 - front);
    }

    /** And how far ahead of the back axle. */
    public double behind() {
        return wheelbase * front;
    }

    /** How stiffly its front resists the body rolling: its springs across the track, and its bar. */
    public double rollFront() {
        return springFront * track * track / 2 + barFront;
    }

    /** And its back. */
    public double rollRear() {
        return springRear * track * track / 2 + barRear;
    }

    /** How stiffly the body resists rolling, newton metres a radian. */
    public double roll() {
        return rollFront() + rollRear();
    }

    /** How stiffly the body resists pitching, newton metres a radian: each axle's springs at its arm. */
    public double pitch() {
        return 2 * springFront * ahead() * ahead() + 2 * springRear * behind() * behind();
    }

    /**
     * How heavy its body is to roll, about the road under its middle: a box as wide as its track and twice as high as
     * its middle, about its middle, and its middle so high over the road.
     */
    public double rollingMass() {
        return mass * (track * track + 4 * high * high) / 12 + mass * high * high;
    }

    /** And to pitch: a box as long as its body. */
    public double pitchingMass() {
        return mass * (length * length + 4 * high * high) / 12 + mass * high * high;
    }

    /** How fast it may turn at most going {@code speed}, its front wheels on their lock. */
    public double locked(final double speed) {
        return speed * Math.tan(lock) / wheelbase;
    }

    /** How hard it may pull across before its inner wheels lift, as a share of what presses it on the road. */
    public double overturns() {
        return track / (2 * high);
    }

    /** What a car is steered by from two keys: gentler than a motorcycle at a crawl, a little quicker to turn in. */
    public Steering steering() {
        return new Steering(0.55, 0.5, 45, 0.35, 0.6, 2.5);
    }
}
