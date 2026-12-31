package melons.innocent.core.flying;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import melons.innocent.core.free.Body;
import melons.innocent.core.free.Near;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.touch.Hold;
import melons.innocent.core.vehicles.Folds;
import melons.innocent.core.vehicles.Leg;

/**
 * An aircraft's legs while a tick of it is worked out. What is under each is found once, and is as good as flat for as
 * far as it rolls in a tick; there the leg pushes the aircraft up by how far it is pressed in, its wheel holds it from
 * going aside, and its brake holds it back. By one thread.
 */
final class OnLegs {

    /** What faces up at least so far is rolled on; and how far beyond a wheel it is looked for, in metres. */
    private static final double UP = 0.5;
    private static final double LOOKS = 1;
    /** How hard a tyre holds, of what bears on it, on what holds as dry asphalt does. */
    private static final double HOLDS = 0.8;
    /** How far across the way it goes a wheel points for that; and slower than what it is reckoned so, a second. */
    private static final double ASIDE = 0.12;
    private static final double SLOW = 0.5;
    /** How far the pedals turn a wheel they steer, in radians, going slowly; and how fast it goes for half of that. */
    private static final double STEERS = 0.6;
    private static final double HALF = 7;
    /** One that counters does so from this much of the pedals on, going no faster than that, and less from so much
     * slower. */
    private static final double SHARP = 0.3;
    private static final double SWIFT = 9;
    private static final double SLOWER = 3;
    /** Rolling no faster than this, a wheel is held back by its brake as much as it goes. */
    private static final double HARDLY = 0.03;
    /** How quickly one that trails comes round to where it is drawn, for each of its radii it goes. */
    private static final double TRAILS = 3;

    /** Let down less than this, one that folds bears nothing. */
    private static final double DOWN = 0.99;

    private final List<Sprung> legs;
    private final List<Optional<Under>> under;
    private Controls controls;
    private final boolean trails;
    private List<Rolls> rolls;

    /** What a wheel is over: which way that faces, how far up that way it is, and how a tyre holds on it. */
    private record Under(Spot out, double plane, Hold hold) {
    }

    /** Those of {@code before}. */
    OnLegs(final Flight before) {
        this.legs = before.craft().legs();
        this.controls = before.controls();
        // with no pedals to steer it by, what is not held straight goes wherever it is drawn
        this.trails = !(before.craft().by() instanceof MovedBy.Winged);
        this.rolls = before.rolls();
        this.under = legs.stream().map(leg -> under(before, leg.leg())).toList();
    }

    private Optional<Under> under(final Flight before, final Leg leg) {
        final Spot at = before.moves().at().plus(before.moves().turned().turned(leg.at()));
        return before.round().near(at, leg.radius() + leg.stands() + LOOKS).stream().filter(near -> near.out().up()
                > UP).min(Comparator.comparingDouble(Near::far)).map(near -> new Under(near.out(), at.dot(near.out())
                        - near.far(), before.round().tyre(at.minus(near.out().times(near.far())))));
    }

    /** Whether any of them bears anything. */
    boolean bears() {
        return rolls.stream().anyMatch(one -> one.in() > 0);
    }

    /** {@code body} pushed by all of them for a step of {@code seconds}, braked as {@code controls} have it. */
    void pushed(final Body body, final Controls controls, final double seconds) {
        this.controls = controls;
        final List<Rolls> next = new ArrayList<>();
        for (int k = 0; k < legs.size(); k++) {
            final Rolls was = rolls.get(k);
            final Sprung leg = legs.get(k);
            next.add(under.get(k).filter(on -> leg.leg().folds().isEmpty() || controls.legs() >= DOWN).map(on ->
                    pushed(body, leg, on, was, seconds)).orElseGet(() -> loose(was, seconds)));
        }
        rolls = next;
    }

    /** Off the ground, its wheel runs down. */
    private Rolls loose(final Rolls was, final double seconds) {
        return new Rolls(0, was.round() + was.turns() * seconds, was.turns() * (1 - 0.5 * seconds), 0);
    }

    /** How large a plate holds the aircraft back as much as those do that are out only for a landing, so far down. */
    double holds(final double down) {
        return down * legs.stream().flatMap(one -> one.leg().folds().stream()).mapToDouble(Folds::drag).sum();
    }

    private Rolls pushed(final Body body, final Sprung sprung, final Under on, final Rolls was, final double seconds) {
        final Leg leg = sprung.leg();
        final Spot up = body.way(new Spot(0, 1, 0));
        // its wheel hangs lower than it stands by as much as it is pressed in then
        final Spot hangs = body.out(leg.at()).minus(up.times(leg.stands()));
        final double in = (leg.radius() - hangs.dot(on.out()) + on.plane()) / Math.max(UP, up.dot(on.out()));
        if (in <= 0) {
            return loose(was, seconds);
        }
        final Spot foot = hangs.plus(up.times(in)).minus(on.out().times(leg.radius()));
        final Spot goes = body.goes(foot);
        final double bears = sprung.pushes(in, -goes.dot(on.out()));
        final double steers = trails ? trails(leg, body, goes, was.steered(), seconds) : steers(leg, goes);
        final Spot ahead = ahead(body, on, steers);
        final Spot aside = on.out().cross(ahead);
        final double rolls = goes.dot(ahead);
        final double slides = goes.dot(aside);
        final double most = HOLDS * on.hold().grip() * bears;
        final double brakes = leg.brakes() ? braked(leg) * most : 0;
        final double back = -(on.hold().rolling() * bears + brakes) * Math.clamp(rolls / HARDLY, -1, 1);
        // one that trails is drawn round before it holds
        final double holds = trails && leg.steers() ? Math.min(1, goes.length() / SLOW) : 1;
        final double across = -holds * most * Math.clamp(slides / Math.max(SLOW, Math.abs(rolls)) / ASIDE, -1, 1);
        final double all = Math.max(1, Math.hypot(back, across) / Math.max(1e-6, most));
        body.pushed(on.out().times(bears).plus(ahead.times(back / all)).plus(aside.times(across / all)), foot);
        return new Rolls(in, was.round() + rolls / leg.radius() * seconds, rolls / leg.radius(), steers);
    }

    /** How hard it is braked: a pedal pushed lets go the brake on the other side, so that it is turned by them too. */
    private double braked(final Leg leg) {
        return controls.brakes() * Math.clamp(1 + Math.signum(leg.at().across()) * controls.yaw(), 0, 1);
    }

    /** How far it is steered to the right, going so fast: what is steered behind is turned the other way. */
    private double steers(final Leg leg, final Spot goes) {
        return leg.steers() ? Math.signum(leg.at().along()) * controls.yaw() * STEERS / (1 + Math.pow(goes.length()
                / HALF, 2)) : leg.counters() > 0 ? -counters(goes) * leg.counters() * STEERS : 0;
    }

    /** How much one that counters is turned, of all it can be. */
    private double counters(final Spot goes) {
        return Math.signum(controls.yaw()) * Math.max(0, Math.abs(controls.yaw()) - SHARP) / (1 - SHARP) * Math.clamp((
                SWIFT - goes.length()) / SLOWER, 0, 1);
    }

    /** How far to the right one that trails points, that pointed so far: soon where it is drawn, or straight back. */
    private double trails(final Leg leg, final Body body, final Spot goes, final double was, final double seconds) {
        if (!leg.steers()) {
            return 0;
        }
        final double ahead = goes.dot(body.way(new Spot(0, 0, 1)));
        final double aside = goes.dot(body.way(new Spot(1, 0, 0)));
        final double fast = Math.hypot(ahead, aside);
        // drawn back, it is as good as pointing the other way
        final double to = fast < SLOW / 10 ? was : Math.atan(aside / Math.copySign(Math.max(1e-3, Math.abs(ahead)),
                ahead));
        return was + Math.IEEEremainder(to - was, Math.PI) * Math.min(1, TRAILS * fast / leg.radius() * seconds);
    }

    /** Which way its wheel rolls, on what is under it: as the aircraft points, or as it is steered. */
    private Spot ahead(final Body body, final Under on, final double steers) {
        final Spot own = new Turn(new Spot(0, 1, 0), steers).turned(new Spot(0, 0, 1));
        final Spot way = body.way(own);
        return way.minus(on.out().times(way.dot(on.out()))).unit();
    }

    /** How each is now. */
    List<Rolls> rolls() {
        return List.copyOf(rolls);
    }
}
