package melons.innocent.core.offroad;

import java.util.List;
import java.util.Optional;

/**
 * What turns and brakes a vehicle's wheels: what its own engine and gears give, or, where it has none said, the power
 * its sheet says as plainly as that says it, which has no gears and no revs; shared among those it drives;
 * its differentials, which let one wheel turn faster than another till one slips; and what keeps a wheel from locking
 * and from spinning, where that helps ({@link Helped}).
 *
 * @param build   the vehicle
 * @param helped  what helps
 * @param through its engine and gears, if it has any said
 * @param drawn   what it draws, as they feel it
 */
record Driving(Build build, Helped helped, Optional<Drivetrain> through, Drags drawn) {

    /**
     * What is drawn, as whatever draws it feels it.
     *
     * @param mass  how heavy it is
     * @param rolls how hard it is to roll, in newtons
     */
    record Drags(double mass, double rolls) {
    }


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
    /** And how far it is let slide aside, one being as far as it holds most, of what is steadied. */
    private static final double SLIDES = 0.4;
    private static final double SLID = 1;

    /**
     * What turns its wheels for a step.
     *
     * @param each how hard each driven one is turned at its rim, ahead as it is more
     * @param back how hard each is held back besides, whichever way it turns
     * @param next its engine and gears, the step on
     */
    private record Shove(double each, double back, Optional<Drivetrain> next) {
    }

    /**
     * Its wheels turned and braked for a step of {@code seconds}, the vehicle going at {@code speed}, as {@code asked};
     * the world pulls it back by so much for what it {@code climbs}, a second each second. Its engine and gears then.
     */
    Optional<Drivetrain> turned(final List<Rolling> wheels, final Asked asked, final double speed,
                                final double climbs, final double seconds) {
        final double going = Math.abs(going(wheels));
        final double low = build.low() ? Math.clamp(1 - (going - SLOW) / FASTER, 0, 1) : 0;
        final Shove shove = through.map(by -> geared(by, wheels, asked, speed, climbs, seconds)).orElseGet(() ->
                plainly(asked, going, low, build.steadied() ? holds(wheels) : Double.POSITIVE_INFINITY));
        for (final Rolling wheel : wheels) {
            final Corner corner = wheel.corner();
            final double drive = !corner.driven() ? 0 : shove.each() * corner.radius() * (shove.each() * asked.drive()
                    > 0 ? let(wheel, asked) : clutched(wheel));
            wheel.turned(drive, brake(wheel, asked, speed) + (corner.driven() ? shove.back() * clutched(wheel) * corner
                    .radius() : 0), seconds);
        }
        joined(wheels, low, Math.abs(shove.each()), seconds);
        return shove.next();
    }

    /** How fast the rims of its driven wheels go, one with another. */
    private double going(final List<Rolling> wheels) {
        double fast = 0;
        for (final Rolling wheel : wheels) {
            fast += wheel.corner().driven() ? wheel.spins() * wheel.corner().radius() : 0;
        }
        return fast / Math.max(1, build.driven());
    }

    /** How hard a wheel is braked, in newton metres. */
    private double brake(final Rolling wheel, final Asked asked, final double speed) {
        return Math.max(asked.brake() * wheel.corner().braked() * eased(wheel, speed), asked.handbrake() *
                wheel.corner().held());
    }

    /** How hard what it drives by can hold, all told, in newtons. */
    private double holds(final List<Rolling> wheels) {
        return wheels.stream().filter(wheel -> wheel.corner().driven()).mapToDouble(Rolling::holds).sum();
    }

    /** By its power alone, its driven wheels {@code going} so fast, and let push no harder than {@code holds}. */
    private Shove plainly(final Asked asked, final double going, final double low, final double holds) {
        if (build.driven() == 0) {
            return new Shove(0, 0, Optional.empty());
        }
        final int driven = Math.max(1, build.driven());
        final double most = Math.min(build.power().most() * (1 + LOW * low) * build.mass(), build.power().watts() / Math
                .max(going, SLOWEST));
        // no engine turns its wheels faster than it could drive the vehicle, whether they are on the ground or not
        final double pulls = Math.min(holds, most * Math.clamp((build.top() - going) / (build.top() * FADES), 0, 1));
        return new Shove(asked.drive() * pulls / driven, (1 - Math.abs(asked.drive())) * HOLDS_BACK * build.power()
                .most() * build.mass() / driven, Optional.empty());
    }

    /** By {@code by}, its throttle eased as far as the wheel that holds best is let have, where that helps. */
    private Shove geared(final Drivetrain by, final List<Rolling> wheels, final Asked asked, final double speed,
                         final double climbs, final double seconds) {
        double heavy = 0;
        double held = 0;
        double slows = 0;
        double most = 0;
        for (final Rolling wheel : wheels) {
            final Corner corner = wheel.corner();
            if (corner.driven()) {
                heavy += corner.turning() / (corner.radius() * corner.radius());
                held += wheel.pulls();
                slows += (brake(wheel, asked, speed) + wheel.rolls()) / corner.radius();
                most = Math.max(most, let(wheel, asked));
            }
        }
        final double against = 0.5 * Build.AIR * build.power().drag() * speed * Math.abs(speed) + (build.mass() + drawn
                .mass()) * climbs + Math.signum(speed) * (drawn.rolls() + wheels.stream().mapToDouble(wheel -> wheel
                        .rolls() / wheel.corner().radius()).sum());
        final Drivetrain.Rims rims = new Drivetrain.Rims(going(wheels), heavy, held, slows, build.mass() + drawn
                .mass(), against);
        final double told = asked.drive() * most;
        final Drivetrain.Given given = by.turned(rims, told * kept(by, wheels, rims, told, seconds), seconds);
        return new Shove(given.pushes() / Math.max(1, build.driven()), 0, Optional.of(given.next()));
    }

    /** How much of what it is {@code told} its engine is let do, of what is steadied: what its tyres can hold. */
    private double kept(final Drivetrain by, final List<Rolling> wheels, final Drivetrain.Rims rims, final double told,
                        final double seconds) {
        if (!build.steadied() || told == 0) {
            return 1;
        }
        final double pushes = Math.abs(by.turned(rims, told, seconds).pushes());
        final double holds = holds(wheels);
        return pushes > holds ? holds / pushes : 1;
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
        final double drifts = build.steadied() ? Math.clamp((SLID - Math.abs(wheel.drift())) / (SLID - SLIDES), 0, 1)
                : 1;
        return helped.wheels() ? drifts * Math.clamp((SPUN - slips) / (SPUN - SPINS), LEFT, 1) : 1;
    }

    /**
     * What its differentials do: the driven wheels brought toward turning as one, as hard as they can; smaller ones as
     * much faster, geared for that.
     */
    private void joined(final List<Rolling> wheels, final double low, final double each, final double seconds) {
        double all = 0;
        for (final Rolling wheel : wheels) {
            all += wheel.corner().driven() ? wheel.spins() * wheel.corner().radius() : 0;
        }
        final double one = all / Math.max(1, build.driven());
        for (final Rolling wheel : wheels) {
            if (wheel.corner().driven()) {
                final double hard = (LOOSE + (1 - LOOSE) * low) * each * wheel.corner().radius() + ALWAYS;
                final double most = hard / wheel.corner().turning() * seconds;
                wheel.joined(Math.clamp(one / wheel.corner().radius() - wheel.spins(), -most, most));
            }
        }
    }
}
