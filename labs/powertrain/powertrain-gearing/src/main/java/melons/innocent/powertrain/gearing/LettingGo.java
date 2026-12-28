package melons.innocent.powertrain.gearing;

import melons.innocent.powertrain.running.Fuelling;
import melons.innocent.powertrain.running.Motor;
import melons.innocent.powertrain.running.Stood;

/**
 * An engine hauling through a gearbox that lets go of it to change, being taken through a step: a copy of how it was,
 * changed as the step goes on and given back at the end. Made afresh for each step and never shared.
 *
 * <p>While its clutch holds, the engine turns as the wheels and the gears have it, and is as much a part of what is to
 * be moved; slipping, the clutch turns the gearbox as hard as it is pressed. The gearbox works the engine's fuel as it
 * changes, not the pedal: off, then just enough to bring it to the next gear's speed, helped down to it by the engine's
 * own brake. How long its light shafts take to be brought there is left out; and it is kept from rolling back.
 */
final class LettingGo {

    private static final double MINUTE = 60 / (2 * Math.PI);
    private static final double DEGREES = 6;
    /** How far the pedal goes for each turn a minute the engine is short of the next gear's, and at most. */
    private static final double BRINGS = 1.0 / 1_200;
    private static final double AT_MOST = 0.35;
    /** So near is near enough; further over, its own brake helps, in so many of its cylinders. */
    private static final double NEAR = 40;
    private static final double HELPED = 0.5;
    /** How fast the clutch closes at most as it moves off, a share a second. */
    private static final double AT_ONCE = 2;
    /** How far under its idle the engine may be dragged before the clutch opens. */
    private static final double OPENS = 30;

    private final HaulStand stand;
    private final Gears.OneClutch gears;
    private final Fuelling fuelling;
    private final int gear;

    private Hauled.Box box;
    private double revs;
    private double speed;
    private double pushes;
    private double braking;
    private double makes;
    private double taken;
    private double turned;

    /** From how it {@code was}, to be in {@code gear}, through {@code gears}. */
    LettingGo(final HaulStand stand, final Gears.OneClutch gears, final Hauled was, final int gear) {
        this.stand = stand;
        this.gears = gears;
        this.gear = gear;
        this.fuelling = new Fuelling(stand.motor(), was.stood().engine());
        this.revs = was.stood().engine().revs();
        this.turned = was.stood().turned();
        this.speed = was.speed();
        this.pushes = was.pushes();
        this.box = was.box();
    }

    /** {@code seconds} on. */
    void on(final HaulAsked asked, final double seconds) {
        staged(asked, seconds);
        fuelling.followed(pedal(asked), seconds);
        braking = braked(asked);
        final double at = revs;
        final double share = braking;
        makes = fuelling.pull(asked.on(), !box.locked(), revs, stand.load().lets(speed), 1)
                - stand.brake().map(b -> b.held(share, at)).orElse(0.0);
        final double ratio = gears.ladder().ratio(box.gear());
        driven(asked, ratio, seconds);
        joined(ratio, at);
        turned += (at + revs) / 2 * DEGREES * seconds;
        box = box.on(seconds);
    }

    /** The engine and what it hauls each on their way, joined or not, {@code ratio} in. */
    private void driven(final HaulAsked asked, final double ratio, final double seconds) {
        final double by = stand.load().by(ratio);
        final double heavy = stand.motor().heavy();
        double moves = stand.load().heavy();
        if (box.stage() == Hauled.Stage.MATCHING) {
            taken = 0;
            revs = spun(seconds);
        } else if (box.locked()) {
            moves += (heavy + gears.clutch().heavy()) * by * by;
            taken = makes;
        } else {
            moves += gears.clutch().heavy() * by * by;
            final double slips = revs - box.turned();
            taken = Math.signum(slips) * box.closed() * gears.clutch().grips();
            revs = spun(seconds);
        }
        final double turns = stand.load().pushes(taken, ratio);
        pushes = stand.load().gripped(turns);
        final double was = speed;
        speed = stand.load().moved(speed, turns, moves, seconds);
        if (box.locked()) {
            revs = stand.load().turned(speed, ratio);
            taken = makes - heavy * (speed - was) * by / seconds;
        }
    }

    /** The engine by itself, what the clutch takes holding it back. */
    private double spun(final double seconds) {
        return Math.max(0, revs + (makes - taken) / stand.motor().heavy() * MINUTE * seconds);
    }

    /** What the gearbox does next, where it is done with what it was doing; and how far its clutch is closed. */
    private void staged(final HaulAsked asked, final double seconds) {
        switch (box.stage()) {
            case IN -> {
                final double slips = slipping(asked, seconds);
                if (speed <= 0) {
                    to(Hauled.Stage.IN, gear, gear, false);
                    closed(slips);
                } else if (gear != box.gear()) {
                    to(Hauled.Stage.EASING, box.gear(), gear, box.locked());
                } else if (!box.locked()) {
                    closed(slips);
                }
            }
            case CROSSING, EASING -> {
                if (fuelling.shut()) {
                    to(Hauled.Stage.MATCHING, box.gear(), box.next(), false);
                }
            }
            case MATCHING -> {
                if (box.since() >= gears.moves() && (!gears.waits() || Math.abs(revs - wanted()) < NEAR)) {
                    to(Hauled.Stage.CLOSING, box.next(), box.next(), false);
                }
            }
            case CLOSING -> {
                closed(box.since() / gears.closes());
                if (box.locked() || box.turned() < stand.motor().idle() || box.since() >= 2 * gears.closes()) {
                    to(Hauled.Stage.IN, box.gear(), box.gear(), box.locked());
                }
            }
        }
    }

    /** How far its clutch is closed as it moves off: the more, the faster the engine turns over its idle. */
    private double slipping(final HaulAsked asked, final double seconds) {
        return asked.on() && fuelling.fires() ? Math.min(box.closed() + AT_ONCE * seconds,
                gears.clutch().slipping(revs, box.turned(), stand.motor().idle(), asked.throttle())) : 0;
    }

    private void to(final Hauled.Stage stage, final int in, final int next, final boolean locked) {
        box = new Hauled.Box(in, next, stage, 0, locked ? 1 : 0, locked, box.turned());
    }

    private void closed(final double share) {
        box = box.closed(box.locked() ? 1 : Math.clamp(share, 0, 1));
    }

    /** How fast the engine must turn for the next gear to go in: never under its idle. */
    private double wanted() {
        return Math.max(stand.motor().idle(), stand.load().turned(speed, gears.ladder().ratio(box.next())));
    }

    /** How far down the pedal is, as the gearbox lets the engine have it. */
    private double pedal(final HaulAsked asked) {
        return switch (box.stage()) {
            case IN -> box.locked() ? asked.throttle() : Math.min(gears.clutch().gently(), asked.throttle());
            case CLOSING -> asked.throttle();
            case CROSSING, EASING -> 0;
            case MATCHING -> {
                final Motor motor = stand.motor();
                final double keeps = motor.drag(wanted()) / motor.pulling().pull(wanted()) / 2;
                yield revs > wanted() + NEAR ? 0 : Math.clamp(keeps + (wanted() - revs) * BRINGS, 0, AT_MOST);
            }
        };
    }

    /** How much of the engine's own brake is on: what is asked, in gear; and to bring it down to a higher gear's. */
    private double braked(final HaulAsked asked) {
        if (!fuelling.fires() || !fuelling.shut() || stand.brake().filter(b -> revs >= b.from()).isEmpty()) {
            return 0;
        }
        return switch (box.stage()) {
            case IN -> box.locked() && asked.throttle() <= 0 ? asked.braking() : 0;
            case MATCHING -> revs > wanted() + NEAR ? HELPED : 0;
            case CROSSING, EASING, CLOSING -> 0;
        };
    }

    /** The clutch, holding once the engine and the gearbox turn alike; let go before the engine is stalled. */
    private void joined(final double ratio, final double was) {
        final double before = was - box.turned();
        final double shaft = stand.load().turned(speed, ratio);
        final double idle = stand.motor().idle();
        final boolean grips = box.stage() != Hauled.Stage.MATCHING && box.closed() > 0
                && shaft >= idle - OPENS;
        final boolean locked = grips && (box.locked() || before * (revs - shaft) <= 0);
        box = box.joined(locked, shaft);
        if (locked) {
            revs = shaft;
        }
    }

    /** As it is now. */
    Hauled now() {
        return new Hauled(new Stood(fuelling.now(revs, Math.clamp(taken / stand.motor().pulling().pull(revs), 0, 1)),
                braking, makes, taken, turned), box, speed, pushes);
    }
}
