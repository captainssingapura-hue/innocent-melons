package melons.innocent.powertrain.gearing;

import melons.innocent.powertrain.running.Motor;

/**
 * Which gear a gearbox takes, by itself or as whoever drives changes it. It changes up once the engine turns so fast,
 * and down once so slowly, as it is set to ({@link Shifting}). Several gears are passed over at once where the engine
 * can still pull in the one it takes, or, on a climb, where so much speed is lost while it changes that the next
 * would not do. Holding back by the engine's own brake, it keeps the engine turning fast, where that holds hardest.
 * Told a gear, it takes that, so far as the engine can bear it: none that would turn it over its limit, nor so slowly
 * that it would stall.
 *
 * <p>All its figures are Claude's estimates of how such a gearbox is set.
 *
 * @param stand the engine, the gearbox and what they haul
 */
record Choosing(HaulStand stand) {

    /** How far over changing down it must come out, going down, the pedal up. */
    private static final double OVER = 1.2;
    /** Holding back: it goes down under how much of its limit, over how much, and the most, down a hill or changing. */
    private static final double HOLDS = 0.67;
    private static final double HELD = 0.85;
    private static final double MOST = 0.96;
    private static final double RUNS_AWAY = 1.06;
    /** How slowly it may turn in a gear it is told, by its idle. */
    private static final double BEARS = 1.15;
    /** How long it stays in a gear, at least, unless the engine is at its limit, in seconds. */
    private static final double STAYS = 1;
    /** How long its clutch may slip, the pedal down, before it tries a lower gear, in seconds. */
    private static final double SLIPS = 4;
    /** How many gears up it goes at once at most, the pedal less than so far down; how far over changing down again. */
    private static final int AT_ONCE = 3;
    private static final double LIGHTLY = 0.5;
    private static final double ROOM = 40;
    /** Standing, in metres a second; and how fast it may go by when its clutch is closed, moving off. */
    private static final double STANDS = 0.3;
    private static final double WALKS = 1.3;

    /** The gear it should be in, it being as {@code was} and driven as {@code asked}. */
    int gear(final Hauled was, final HaulAsked asked) {
        final Hauled.Box box = was.box();
        if (box.changing()) {
            return box.next();
        }
        if (was.speed() < STANDS) {
            return first();
        }
        final double revs = revs(box.gear(), was.speed());
        if (box.since() < (settles(box, asked) ? STAYS : SLIPS) && revs < MOST * stand.motor().limit()) {
            return box.gear();
        }
        if (asked.gear() > 0) {
            return told(asked.gear(), box.gear(), was.speed());
        }
        final double after = after(was.speed());
        return asked.throttle() > 0 ? pulling(box.gear(), was.speed(), after, asked)
                : holding(box.gear(), revs, after, asked);
    }

    /** Whether nothing in it slips that should not for long: oil may. */
    private boolean settles(final Hauled.Box box, final HaulAsked asked) {
        return box.locked() || asked.throttle() <= 0 || stand.gears() instanceof Gears.Automatic;
    }

    /** The gear {@code asked} for, or the nearest to it that the engine can bear at {@code speed}, {@code in} one. */
    private int told(final int asked, final int in, final double speed) {
        int gear = Math.min(asked, stand.gears().ladder().top());
        while (gear < stand.gears().ladder().top() && revs(gear, speed)
                > stand.motor().limit() * (gear == in ? RUNS_AWAY : 1)) {
            gear++;
        }
        while (gear > 1 && revs(gear, speed) < BEARS * stand.motor().idle()) {
            gear--;
        }
        return gear;
    }

    /** With the pedal down, from {@code gear}. */
    private int pulling(final int gear, final double speed, final double after, final HaulAsked asked) {
        final double revs = revs(gear, speed);
        final double pedal = asked.throttle();
        if (revs > stand.shifting().up(pedal)) {
            return higher(gear, after, pedal);
        }
        final double down = stand.shifting().down(pedal);
        return gear <= first() && pulls(gear, speed, pedal) ? gear
                : lower(gear, revs, after, down, OVER * down);
    }

    /** With the pedal up, from {@code gear}, the engine at {@code revs}. */
    private int holding(final int gear, final double revs, final double after, final HaulAsked asked) {
        final double limit = stand.motor().limit();
        if (revs > RUNS_AWAY * limit) {
            return Math.min(gear + 1, stand.gears().ladder().top());
        }
        if (asked.braking() > 0 && stand.brake().isPresent()) {
            return lower(gear, revs, after, HOLDS * limit, HELD * limit);
        }
        final double down = stand.shifting().down(0);
        return Math.max(lower(gear, revs, after, down, OVER * down), Math.min(gear, first()));
    }

    /** The one it moves off in: the highest that goes no faster than a walk with the engine idling. */
    private int first() {
        int gear = 1;
        while (gear < stand.gears().ladder().top() && revs(gear + 1, WALKS) >= stand.motor().idle()) {
            gear++;
        }
        return gear;
    }

    /** The highest over {@code gear} that the engine still pulls in, so far down as {@code pedal}; else the same. */
    private int higher(final int gear, final double speed, final double pedal) {
        final int most = pedal < LIGHTLY ? AT_ONCE : stand.shifting().over();
        for (int to = Math.min(stand.gears().ladder().top(), gear + most); to > gear; to--) {
            if (revs(to, speed) > stand.shifting().down(pedal) + ROOM
                    && (pulls(to, speed, pedal) || keeps(to, pedal))) {
                return to;
            }
        }
        return gear;
    }

    /** Whether what it hauls would gather speed in {@code gear}, going {@code speed} already. */
    private boolean pulls(final int gear, final double speed, final double pedal) {
        final Motor motor = stand.motor();
        final double pull = motor.made(motor.fuel(pedal), revs(gear, speed));
        return stand.load().pushes(pull, stand.gears().ladder().ratio(gear)) > stand.load().against(speed);
    }

    /** Whether {@code gear}, losing speed at first, would come to go on steadily before it is given up again. */
    private boolean keeps(final int gear, final double pedal) {
        return pulls(gear, (stand.shifting().down(pedal) + ROOM) / revs(gear, 1), pedal);
    }

    /** The highest under {@code gear} that turns the engine at {@code over} or more, where it turns under that. */
    private int lower(final int gear, final double revs, final double speed, final double under, final double over) {
        int to = gear;
        if (revs < under) {
            while (to > 1 && revs(to, speed) < over && revs(to - 1, speed) < MOST * stand.motor().limit()) {
                to--;
            }
        }
        return to;
    }

    /** How fast it will go once it has changed, nothing having pulled meanwhile. */
    private double after(final double speed) {
        return Math.max(0, speed - stand.load().against(speed) / stand.load().heavy() * stand.gears().loses());
    }

    private double revs(final int gear, final double speed) {
        return stand.load().turned(speed, stand.gears().ladder().ratio(gear));
    }
}
