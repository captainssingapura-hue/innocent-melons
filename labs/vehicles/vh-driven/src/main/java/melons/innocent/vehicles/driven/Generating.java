package melons.innocent.vehicles.driven;

import melons.innocent.core.flying.Supply;
import melons.innocent.core.flying.Switched;
import melons.innocent.core.vehicles.Electric;
import melons.innocent.powertrain.running.EngineNow;
import melons.innocent.powertrain.running.EngineStand;
import melons.innocent.powertrain.running.Motor;
import melons.innocent.powertrain.running.StandAsked;
import melons.innocent.powertrain.running.StandLoad;
import melons.innocent.powertrain.running.Stood;

import java.util.Optional;

/**
 * An engine turning a generator, and a battery, at a moment: what an aircraft's motors are fed by. An engine is far too
 * slow for what keeps an aircraft upright, so the battery gives whatever is asked for quicker than that, and the engine
 * comes up behind it and fills it again. Stopped, by whoever flies it or for want of fuel, it leaves all to the
 * battery.
 *
 * @param motor  the engine
 * @param by     the generator, the battery and the motors
 * @param on     whether the engine is to run
 * @param stood  how it is
 * @param charge how much is in the battery, in joules
 * @param fuel   how much fuel there is, in kilograms
 * @param gives  what the generator gives, in watts
 * @param draws  what the motors draw
 * @param lately and what they have drawn of late, one moment with another
 */
public record Generating(Motor motor, Electric by, boolean on, Stood stood, double charge, double fuel, double gives,
                         double draws, double lately) implements Supply {

    private static final double RADIANS = 2 * Math.PI / 60;
    /** How soon the engine is made to follow what is drawn, a second. */
    private static final double FOLLOWS = 1.2;
    /** How much of all it can do it is let, and how much of what it could as it turns, that it can speed up. */
    private static final double MOST = 0.95;
    private static final double SPARE = 0.85;
    /** How hard its throttle is opened for being slow, and how hard it is let off for that. */
    private static final double OPENS = 5;
    private static final double EASES = 3;
    private static final double LEAST = 0.2;
    /** How finely the speed it is to turn at is looked for, in turns a minute. */
    private static final double FINE = 100;
    /** Under this share of all it holds the battery gives less and less; so near to full it is charged slower. */
    private static final double SAGS = 0.06;
    private static final double FULL = 0.03;
    /** How much of what it is charged with stays in it. */
    private static final double KEEPS = 0.96;
    /** How much of the fuel's own heat the engine turns into work, and how much of that is in a kilogram, in joules. */
    private static final double USES = 0.29;
    private static final double HEAT = 43e6;

    /** Its engine idling, its battery and its tank full. */
    public Generating(final Motor motor, final Electric by) {
        this(motor, by, true, new Stood(new EngineNow(motor.idle(), true, 0, 0, 0, 0), 0, 0, 0, 0), by.holds(), by
                .fuel(), 0, 0, 0);
    }

    @Override
    public Generating switched(final Switched told) {
        final boolean to = told.on();
        return to == on ? this : new Generating(motor, by, to, stood, charge, fuel, gives, draws, lately);
    }

    /** The same with so much in its battery, in joules, and so much fuel. */
    public Generating with(final double inBattery, final double inTank) {
        return new Generating(motor, by, on, stood, inBattery, inTank, gives, draws, lately);
    }

    @Override
    public double most() {
        return by.turns() * (gives + by.bursts() * sags());
    }

    /** With its engine running, what that comes to; else what the battery gives. */
    @Override
    public double steady() {
        return by.turns() * Math.max(by.gives() * sags(), runs() ? works() * by.generates() : 0);
    }

    @Override
    public boolean runs(final int k) {
        return runs();
    }

    /** Whether its engine runs. */
    public boolean runs() {
        return on && fuel > 0 && stood.engine().fires();
    }

    /** How fast its engine turns, in turns a minute. */
    public double rpm() {
        return stood.engine().revs();
    }

    /** How full its battery is, of one. */
    public double share() {
        return charge / by.holds();
    }

    /** For how long the battery lasts as things go now, in seconds; without end, where it is not emptied. */
    public double lasts() {
        return lately > gives ? charge / (lately - gives) : Double.POSITIVE_INFINITY;
    }

    /** How much of what the battery gives is left to it, nearly empty. */
    private double sags() {
        return Math.min(1, share() / SAGS);
    }

    /** What the engine works with at the most, in watts, for as long as it has to. */
    private double works() {
        double most = 0;
        for (double revs = motor.idle(); revs < motor.limit(); revs += FINE) {
            most = Math.max(most, revs * RADIANS * motor.pulling().pull(revs));
        }
        return MOST * most;
    }

    @Override
    public Generating given(final double watts, final double seconds) {
        final double drawn = watts / by.turns();
        final double late = lately + (drawn - lately) * Math.min(1, FOLLOWS * seconds);
        final double charging = by.takes() * Math.clamp((1 - share()) / FULL, 0, 1);
        final Stood next = turned(Math.min(works(), (late + charging) / by.generates()), seconds);
        final double works = next.engine().fires() ? next.taken() * next.engine().revs() * RADIANS : 0;
        final double given = Math.max(0, works) * by.generates();
        final double over = given - drawn;
        return new Generating(motor, by, on, next, Math.clamp(charge + (over > 0 ? KEEPS * over : over) * seconds, 0, by
                .holds()), Math.max(0, fuel - burns(next) * seconds), given, drawn, late);
    }

    /** Its engine a step on, to work with so many {@code watts}. */
    private Stood turned(final double watts, final double seconds) {
        final double revs = stood.engine().revs();
        final double to = revs(watts);
        final double slow = (to - revs) / to;
        final double pull = motor.pulling().pull(revs);
        final double asked = Math.min(watts / Math.max(1, revs * RADIANS), MOST * pull) * Math.clamp(1 - EASES * slow,
                LEAST, 1);
        // the throttle for that much, and more for as long as it turns too slowly
        final double throttle = 1 - Math.pow(1 - Math.min(1, asked / pull), 2.0 / 3) + OPENS * slow;
        final double spun = revs / motor.limit();
        final StandLoad load = stood.engine().fires() ? new StandLoad(StandLoad.Way.WATER, asked / (spun * spun))
                : new StandLoad();
        return new EngineStand(motor, Optional.empty()).stepped(stood, new StandAsked(on && fuel > 0, Math.clamp(
                throttle, 0, 1), 0, load), seconds);
    }

    /** How slowly it can turn and do that much with some to spare. */
    private double revs(final double watts) {
        double revs = motor.idle();
        while (revs < MOST * motor.limit() && SPARE * motor.pulling().pull(revs) * revs * RADIANS < watts) {
            revs += FINE;
        }
        return revs;
    }

    /** How much fuel it burns a second: for its work, and to turn itself. */
    private double burns(final Stood now) {
        final double revs = now.engine().revs();
        return now.engine().fires() ? Math.max(0, now.makes() + motor.drag(revs)) * revs * RADIANS / (USES * HEAT) : 0;
    }
}
