package melons.innocent.core.offroad;

import java.util.List;

/**
 * What turns and brakes a vehicle's wheels: its power shared among those it drives, as plainly as its sheet says it;
 * its differentials, which let one wheel turn faster than another till one slips; and what keeps a wheel from locking
 * and from spinning, where that helps ({@link Helped}). It has no gears and no revs of its own.
 *
 * @param build  the vehicle
 * @param helped what helps
 */
record Driving(Build build, Helped helped) {

    /** Under this speed it is in its low range, and out of it when so much faster, in metres a second. */
    private static final double SLOW = 5;
    private static final double FASTER = 5;
    /** How much harder it pulls in that. */
    private static final double LOW = 1.2;
    /** Under this speed its power is no more than at it. */
    private static final double SLOWEST = 1;
    /** Over how much of the speed its engine turns its wheels at most its pull comes down to none. */
    private static final double FADES = 1 / 11.0;
    /** How hard its engine holds it back with the throttle shut, as a share of the most it pulls. */
    private static final double HOLDS_BACK = 0.08;
    /** How much of what turns a wheel its differentials take to the others at speed, and what they always do. */
    private static final double LOOSE = 0.2;
    private static final double ALWAYS = 60;
    /** How fast it must go for its brakes to be eased, and from what slip on, of that at the most hold, to none. */
    private static final double ROLLS = 2;
    private static final double EASES = 1.1;
    private static final double EASED = 1.9;
    /** From what slip on a wheel driven is held back, to what, and how much is left it. */
    private static final double SPINS = 1.4;
    private static final double SPUN = 4;
    private static final double LEFT = 0.08;

    /** All of them turned for a step of {@code seconds}, the vehicle going at {@code speed}, as {@code asked}. */
    void turned(final List<Rolling> wheels, final Asked asked, final double speed, final double seconds) {
        double fast = 0;
        for (final Rolling wheel : wheels) {
            fast += wheel.corner().driven() ? wheel.spins() * wheel.corner().radius() : 0;
        }
        final int driven = Math.max(1, build.driven());
        final double going = Math.abs(fast / driven);
        final double low = build.low() ? Math.clamp(1 - (going - SLOW) / FASTER, 0, 1) : 0;
        final double most = Math.min(build.power().most() * (1 + LOW * low) * build.mass(), build.power().watts() / Math
                .max(going, SLOWEST));
        // no engine turns its wheels faster than it could drive the vehicle, whether they are on the ground or not
        final double pulls = most * Math.clamp((build.top() - going) / (build.top() * FADES), 0, 1);
        final double back = (1 - Math.abs(asked.drive())) * HOLDS_BACK * build.power().most() * build.mass() / driven;
        for (final Rolling wheel : wheels) {
            final Corner corner = wheel.corner();
            final double drive = corner.driven() ? asked.drive() * pulls / driven * corner.radius() * let(wheel, asked)
                    : 0;
            final double brake = Math.max(asked.brake() * corner.braked() * eased(wheel, speed), asked.handbrake()
                    * corner.held());
            wheel.turned(drive, brake + (corner.driven() ? back * clutched(wheel) * corner.radius() : 0),
                    seconds);
        }
        joined(wheels, low, Math.abs(asked.drive()) * pulls / driven, seconds);
    }

    /** How much of what its engine holds it back by comes to a wheel: of what is ridden, less as that holds less. */
    private double clutched(final Rolling wheel) {
        return build.leaning().isPresent() ? Math.min(1, wheel.wheel().hold().grip()) : 1;
    }

    /** How much of its brake a wheel keeps, slipping as it does: less, the nearer it is to locking. */
    private double eased(final Rolling wheel, final double speed) {
        final double slips = -wheel.slip() * Math.signum(speed);
        return helped.brakes() && Math.abs(speed) > ROLLS ? Math.clamp((EASED - slips) / (EASED - EASES), 0, 1) : 1;
    }

    /** How much of what drives it a wheel is let have: little, slipping much or on nothing. */
    private double let(final Rolling wheel, final Asked asked) {
        if (helped.wheels() && !wheel.wheel().stands()) {
            return LEFT;
        }
        final double slips = wheel.slip() * Math.signum(asked.drive());
        return helped.wheels() ? Math.clamp((SPUN - slips) / (SPUN - SPINS), LEFT, 1) : 1;
    }

    /** What its differentials do: the driven wheels brought toward turning as one, as hard as they can. */
    private void joined(final List<Rolling> wheels, final double low, final double each, final double seconds) {
        double all = 0;
        for (final Rolling wheel : wheels) {
            all += wheel.corner().driven() ? wheel.spins() : 0;
        }
        final double one = all / Math.max(1, build.driven());
        for (final Rolling wheel : wheels) {
            if (wheel.corner().driven()) {
                final double hard = (LOOSE + (1 - LOOSE) * low) * each * wheel.corner().radius() + ALWAYS;
                final double most = hard / wheel.corner().turning() * seconds;
                wheel.joined(Math.clamp(one - wheel.spins(), -most, most));
            }
        }
    }
}
