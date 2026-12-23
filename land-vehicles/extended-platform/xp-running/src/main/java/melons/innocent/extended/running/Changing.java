package melons.innocent.extended.running;

/**
 * When an automatic gearbox changes and into what. The further the pedal is down, the faster it lets the engine turn
 * before it changes up; it changes down where the engine turns under some half as fast as that, past a gear or more if
 * need be, so putting the pedal down does; and it takes no higher gear that could not go on without changing down
 * again. In {@link Lever#M} it waits to be told, but changes down rather than stall. The lever is heeded into reverse,
 * out of it, into park and between the transfer case's gears only near a stop.
 *
 * @param works what it is in
 */
record Changing(Works works) {

    /** How far over its idle the engine is let turn with the pedal hardly down, and how near its limit all the way. */
    private static final double EASY = 850;
    private static final double HARD = 0.96;
    private static final double BENDS = 1.2;
    /**
     * It changes down under this share of that, and this much more with the pedal all the way; and never into more than
     * this share.
     */
    private static final double DOWN = 0.5;
    private static final double SOONER = 0.12;
    private static final double OVER = 0.92;
    /** How little over its idle it lets the engine turn, in gear. */
    private static final double LUGS = 300;
    /** How long it stays in a gear at least, in seconds; the pedal under which it does not ask if a gear will hold. */
    private static final double STAYS = 0.6;
    private static final double SHUT = 0.05;
    /** As slow as this is near a stop, in metres a second. */
    private static final double CREEPING = 1.5;

    /** {@code going}, {@code seconds} on in what its gearbox does. */
    Going changed(final Going going, final Driver driver, final Road road, final double seconds) {
        final Going.Box was = lever(going, driver);
        final Going.Box box;
        if (was.changing()) {
            box = was;
        } else if (was.next() != was.gear()) {
            box = new Going.Box(was.lever(), was.next(), was.next(), 0, 0, was.locked(), was.turned(), was.axles());
        } else {
            final int wanted = was.lever().ahead() ? wanted(going, was, driver, road) : was.gear();
            box = new Going.Box(was.lever(), was.gear(), wanted, wanted == was.gear() ? 0 : works.gearing().takes(),
                    was.since() + seconds, was.locked(), was.turned(), was.axles());
        }
        return new Going(going.engine(), box, going.speed(), going.pushes());
    }

    /** The gearbox as the lever and the transfer case's switch have it, where they can be heeded. */
    private Going.Box lever(final Going going, final Driver driver) {
        final Going.Box box = going.box();
        final boolean slow = Math.abs(going.speed()) < CREEPING;
        final Axles axles = slow || driver.axles() != Axles.LOW && box.axles() != Axles.LOW ? driver.axles()
                : box.axles();
        final Lever to = driver.lever();
        final Going.Box had = new Going.Box(box.lever(), box.gear(), box.next(), box.left(), box.since(),
                box.locked(), box.turned(), axles);
        if (to == box.lever()) {
            return had;
        }
        if (to.ahead() && box.lever().ahead()) {
            return new Going.Box(to, box.gear(), box.next(), box.left(), box.since(), box.locked(), box.turned(),
                    axles);
        }
        if (!slow && to != Lever.N && !(to.ahead() && going.speed() > 0)) {
            return had;
        }
        final int gear = to.out() ? 0 : to == Lever.R ? -1 : fitting(going, driver, axles);
        return new Going.Box(to, gear, gear, 0, 0, false, box.turned(), axles);
    }

    /** The gear for the speed it goes at already: the highest that keeps the engine fast enough. */
    private int fitting(final Going going, final Driver driver, final Axles axles) {
        int gear = works.gearing().top();
        while (gear > 1 && turned(going, gear, axles) < down(driver.throttle())) {
            gear--;
        }
        return gear;
    }

    private int wanted(final Going going, final Going.Box box, final Driver driver, final Road road) {
        final int gear = box.gear();
        final double revs = turned(going, gear, box.axles());
        final double least = works.motor().idle() + LUGS;
        if (box.lever() == Lever.M) {
            final int to = Math.clamp(gear + driver.asked(), 1, works.gearing().top());
            return to > gear ? to : to < gear && turned(going, to, box.axles()) < works.motor().limit() ? to
                    : gear > 1 && revs < least ? gear - 1 : gear;
        }
        if (box.since() < STAYS) {
            return gear;
        }
        final double pedal = going.engine().open();
        final double up = up(pedal);
        if (gear < works.gearing().top() && revs > up && (pedal < SHUT || goes(box.axles(), gear + 1, pedal, road))) {
            return gear + 1;
        }
        int down = gear;
        while (down > 1 && turned(going, down, box.axles()) < Math.max(least, down(pedal))
                && turned(going, down - 1, box.axles()) < OVER * up) {
            down--;
        }
        return down;
    }

    /** How fast it lets the engine turn, the pedal {@code down}. */
    private double up(final double down) {
        final double easy = works.motor().idle() + EASY;
        return easy + (HARD * works.motor().limit() - easy) * Math.pow(down, BENDS);
    }

    /** Under how fast it changes down, the pedal {@code down}. */
    private double down(final double down) {
        return up(down) * (DOWN + SOONER * down * down);
    }

    /** Whether {@code gear}, the pedal as it is, would still gather speed where it would be given up. */
    private boolean goes(final Axles axles, final int gear, final double pedal, final Road road) {
        final double all = works.gearing().ratio(gear) * works.gearing().behind(axles);
        final double revs = down(pedal);
        final Motor motor = works.motor();
        final double speed = revs / 60 * 2 * Math.PI / all * works.wheel();
        return motor.made(motor.fuel(pedal), revs) * all * works.gearing().passes() / works.wheel()
                > road.against(speed);
    }

    private double turned(final Going going, final int gear, final Axles axles) {
        return works.turbine(going.speed(), works.gearing().ratio(gear), axles);
    }
}
