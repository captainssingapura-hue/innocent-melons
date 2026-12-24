package melons.innocent.extended.running;

/**
 * A vehicle's works being taken through a step, a short stretch of it at a time: a copy of how they were, changed as it
 * goes, and given back at the end. Made afresh for each step and never shared.
 *
 * <p>While its converter is locked, the engine turns as the wheels and the gears have it, and is as much a part of what
 * is to be moved; else the converter passes on what it does. As a gear is changed, the ratio goes over from the one to
 * the other, the engine's fuel held back changing up.
 */
final class Stepping {

    private static final double MINUTE = 60 / (2 * Math.PI);
    /** How fast the throttle follows the pedal, a share a second. */
    private static final double FOLLOWS = 6;
    /** How hard the engine is held at its idle, in newton metres for each turn a minute it is short of it. */
    private static final double IDLES = 3;
    private static final double AT_MOST = 0.4;
    /**
     * The starter: how hard it turns the engine, and how fast that must turn to run by itself, and to go on running.
     */
    private static final double STARTER = 140;
    private static final double CATCHES = 260;
    private static final double STALLS = 180;
    /** How long the limiter keeps the fuel off; how much of it is left changing up. */
    private static final double CUT = 0.05;
    private static final double EASED = 0.35;
    /** The converter's clutch closes this far over idle and opens this far; closed, once it slips less than this. */
    private static final double LOCKS = 450;
    private static final double OPENS = 200;
    private static final double SLIPS = 25;

    private final Works works;
    private final Road road;
    private final Going.Box box;
    private double revs;
    private boolean fires;
    private double open;
    private double cut;
    private double fuel;
    private double share;
    private double speed;
    private double pushes;
    private double left;
    private double turned;
    private boolean locked;

    /** From {@code going}, with {@code road} to move. */
    Stepping(final Works works, final Going going, final Road road) {
        this.works = works;
        this.road = road;
        this.box = going.box();
        this.revs = going.engine().revs();
        this.fires = going.engine().fires();
        this.open = going.engine().open();
        this.cut = going.engine().cut();
        this.speed = going.speed();
        this.left = box.left();
        this.turned = box.turned();
        this.locked = box.locked();
    }

    /** {@code seconds} on. */
    void on(final Driver driver, final double seconds) {
        left = Math.max(0, left - seconds);
        cut = Math.max(0, cut - seconds);
        open += Math.clamp(driver.throttle() - open, -FOLLOWS * seconds, FOLLOWS * seconds);
        final double pull = pull(driver);
        final double all = ratio() * works.gearing().behind(box.axles());
        turned = all == 0 ? revs : speed / works.wheel() * all * MINUTE;
        clutch(all);
        final double passed;
        final double by = all / works.wheel();
        double moves = road.mass() + works.converter().heavy() * by * by;
        if (all == 0) {
            passed = 0;
            spun(pull, 0, works.motor().heavy() + works.converter().heavy(), seconds);
        } else if (locked) {
            passed = pull;
            moves += works.motor().heavy() * by * by;
        } else {
            final Converter.Passed oil = works.converter().passed(revs, turned);
            final double closing = closing() ? Math.signum(revs - turned) * works.converter().grip() : 0;
            passed = oil.given() + closing;
            spun(pull, oil.taken() + closing, works.motor().heavy(), seconds);
        }
        pushes = Math.clamp(passed * by * works.gearing().passes(), -road.holds(), road.holds());
        moved(driver, moves, seconds);
        if (locked) {
            revs = Math.max(0, speed * by * MINUTE);
        }
        share = Math.clamp(Math.abs(pushes) * works.wheel() / Math.max(1e-9, Math.abs(all))
                / works.motor().pulling().pull(revs) * (pushes * all > 0 ? 1 : 0), 0, 1);
    }

    /** What the engine turns its own crank with, in newton metres, held at its idle, cut off at its limit. */
    private double pull(final Driver driver) {
        final Motor motor = works.motor();
        fires = driver.on() && (fires ? revs > STALLS : revs > CATCHES);
        if (!fires) {
            fuel = 0;
            final double starter = driver.on() && box.lever().out() ? STARTER : 0;
            return starter - (revs > 0 ? motor.drag(revs) : Math.min(starter, motor.drag(0)));
        }
        if (revs >= motor.limit()) {
            cut = CUT;
        }
        fuel = cut > 0 ? 0 : Math.clamp(works.fastest() - speed, 0, 1) * motor.fuel(open)
                * (left > 0 && box.next() > box.gear() ? EASED : 1);
        final double idling = motor.drag(revs) + IDLES * (motor.idle() - revs);
        return motor.made(fuel, revs) + motor.held(fuel, revs) / motor.drag(revs)
                * Math.clamp(idling, 0, AT_MOST * motor.pulling().most());
    }

    /** The gearbox's own ratio, on its way from one gear's to the next's while it changes. */
    private double ratio() {
        final double to = works.gearing().ratio(box.next());
        if (left <= 0) {
            return to;
        }
        final double done = 1 - left / works.gearing().takes();
        return works.gearing().ratio(box.gear()) + (to - works.gearing().ratio(box.gear())) * done * done
                * (3 - 2 * done);
    }

    /** The converter's clutch, opened or closed. */
    private void clutch(final double all) {
        if (all == 0 || !fires || turned < works.motor().idle() + OPENS) {
            locked = false;
        } else if (!locked && closing() && Math.abs(revs - turned) < SLIPS) {
            locked = true;
        }
    }

    private boolean closing() {
        return fires && box.lever().ahead() && turned > works.motor().idle() + LOCKS;
    }

    /** The engine alone, {@code pull} turning it and {@code taken} holding it back. */
    private void spun(final double pull, final double taken, final double heavy, final double seconds) {
        revs = Math.max(0, revs + (pull - taken) / heavy * MINUTE * seconds);
    }

    /** What is to be moved, by what pushes it, against the air; and slowed by what only ever slows it. */
    private void moved(final Driver driver, final double moves, final double seconds) {
        final double freely = speed + (pushes - road.air(speed)) / moves * seconds;
        final double slows = (road.rolls() + driver.brake() * works.brakes()) / moves * seconds;
        final boolean held = box.lever() == Lever.P || Math.abs(freely) <= slows;
        speed = held ? 0 : freely - Math.signum(freely) * slows;
    }

    /** As it is now. */
    Going going() {
        return new Going(new Going.Engine(revs, fires, open, cut, fuel, share), new Going.Box(box.lever(), box.gear(),
                box.next(), left > 0 ? left : 0, box.since(), locked, turned, box.axles()), speed, pushes);
    }
}
