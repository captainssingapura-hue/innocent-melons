package melons.innocent.core.flying;

import java.util.List;

import melons.innocent.core.air.Blades;
import melons.innocent.core.air.Disc;
import melons.innocent.core.air.Turned;
import melons.innocent.core.free.Body;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Fan;
import melons.innocent.core.vehicles.Feathered;

/**
 * A large rotor and a small one at the tail, turned together at one speed. The large one's blades are turned up as far
 * as it is to lift, and its disc tilted as far as the aircraft is to be turned by it; the tail's push against the way
 * the large one turns the aircraft round.
 */
final class MainAndTail implements Lifting {

    /** How soon it lifts with as much as it weighs, from nothing, and back, in seconds. */
    private static final double COMES = 0.8;
    /** How quickly what turns them brings them back to their speed, a second. */
    private static final double QUICK = 2;
    /** From what share of that speed on they can be counted on to lift at all, and from what share on fully. */
    private static final double SLOW = 0.9;
    private static final double RIGHT = 0.99;
    /** Below what share of it the aircraft is let lean less and less to go faster, and till what. */
    private static final double TIRES = 0.995;
    private static final double TIRED = 0.96;
    /** And to go slower, which drives them, from what share on, and till what; and how far ahead that is seen. */
    private static final double FAST = 1.005;
    private static final double RUNS = 1.06;
    private static final double SEEN = 0.8;
    /**
     * How fast the air may come up through it, as a share of its tips' speed, for the aircraft leaning back: more than
     * that lifts harder than it weighs, however far its blades are let down.
     */
    private static final double THROUGH = 0.045;
    /** With no power, how much of what it weighs it lifts more or less for how fast it turns, and gains on that. */
    private static final double SAVES = 2.5;
    private static final double AHEAD = 10;
    /** Lower than this it no longer saves itself, in metres. */
    private static final double LOW = 6;
    /** How much more air is blown down than need be, unevenly as it is. */
    private static final double UNEVEN = 0.15;
    /** How much sooner the air leaves the blade that goes back, for each share of the tips' speed it goes along. */
    private static final double SOONER = 0.85;
    /** Standing, how quickly it is kept from tipping, a second. */
    private static final double STEADIES = 3;
    /** Slower than this, a second, nothing turning them, they are braked, this hard, in newton metres. */
    private static final double BRAKED = 8;
    private static final double BRAKES = 6_000;

    private final Craft craft;
    private final MovedBy.Tilting by;
    private final Planes planes;
    private final double pull;
    private final double high;
    private final double geared;
    private Spin main;
    private Spin tail;
    private Spot tilts = new Spot(0, 0, 0);
    private Spot faces = new Spot(0, 1, 0);
    private Spot goes = new Spot(0, 0, 0);
    private Disc.Lift lift = new Disc.Lift(0, 0, 0);
    private Disc.Lift tails = new Disc.Lift(0, 0, 0);
    private double wrings;
    private boolean stood;

    /** As {@code spins} have them, so {@code high} over what is under it, the world pulling so. */
    MainAndTail(final Craft craft, final MovedBy.Tilting by, final List<Spin> spins, final double high,
                final double pull) {
        this.craft = craft;
        this.by = by;
        this.planes = new Planes(by.fins());
        this.pull = pull;
        this.high = high;
        this.geared = by.tail().turns() / by.main().turns();
        this.main = spins.getFirst();
        this.tail = spins.getLast();
    }

    /** The same, knowing what the air does to it as {@code body} goes, lifting as it did. */
    MainAndTail going(final Body body) {
        goes = body.goes(body.out(by.main().fan().at()));
        faces = body.way(by.main().fan().faces());
        lift = new Wash(by.main().fan().reach()).left(turned(by.main(), goes.plus(faces.times(more(main.lifts()))),
                faces, main.turns()).lift(main.lifts()), goes, faces);
        tails = turned(by.tail(), body.goes(body.out(by.tail().fan().at())), body.way(by.tail().fan().faces()), tail
                .turns()).lift(Math.abs(tail.lifts()));
        return this;
    }

    @Override
    public Leans leans() {
        final double share = main.turns() / by.main().turns();
        final double soon = share + SEEN * Math.max(0, drags()) / by.main().fan().heavy() / by.main().turns();
        return new Leans(Math.clamp((share - TIRED) / (TIRES - TIRED), 0, 1), Math.min(backs(), Math.clamp((RUNS - soon)
                / (RUNS - FAST), 0, 1)));
    }

    /** How much of how far it may lean it may lean back, going as fast as it does. */
    private double backs() {
        final double past = new Spot(goes.across(), 0, goes.along()).length();
        final double through = THROUGH * by.main().turns() * by.main().fan().reach() + goes.up();
        final double leans = Math.asin(Math.clamp(through / Math.max(1, past), 0, 1));
        return Math.min(1, Math.tan(Math.min(leans, craft.flown().leans())) / Math.tan(craft.flown().leans()));
    }

    @Override
    public List<Spin> spins() {
        return List.of(main, tail);
    }

    /** As far as it is tilted to hold against the tail's pull and the fins', and against hanging off its middle. */
    @Override
    public Spot balanced(final Body body) {
        return main.lifts() < pull * craft.mass() / 4 ? new Spot(0, 1, 0) : tilted(tilt(new Spot(0, 0, 0), body, main
                .lifts()));
    }

    @Override
    public Spot aside(final Body body) {
        return body.way(by.tail().fan().faces().times(tail.lifts())).plus(planes.pushes(body));
    }

    /**
     * Its blades are let down as it turns too slowly, however much power there is. With none, they are let down as far
     * as keeps the air coming up through it turning it, till it is low: what it turns with is spent on coming down
     * softly.
     */
    @Override
    public double most(final Body body, final Supply supply) {
        final double share = main.turns() / by.main().turns();
        if (supply.steady() > 0 || high < LOW) {
            return Math.clamp((share - SLOW) / (RIGHT - SLOW), high < LOW ? 0.8 : 0, 1) * stalls(body);
        }
        final double quickens = drags() / by.main().fan().heavy() / by.main().turns();
        return Math.clamp(1 + SAVES * (share - 1) + AHEAD * quickens, 0.2, 1.6) * pull * craft.mass();
    }

    /** How hard it lifts at the most before the air leaves the blade that goes back. */
    private double stalls(final Body body) {
        final double fast = body.goes().length() / Math.max(1, main.turns() * by.main().fan().reach());
        return turned(by.main(), goes, faces, main.turns()).most() * Math.max(0.1, 1 - SOONER * fast);
    }

    private Turned turned(final Feathered rotor, final Spot through, final Spot out, final double turns) {
        return new Turned(new Blades(rotor.fan().reach(), rotor.fan().blade(), 0), Craft.AIR, through, out, turns);
    }

    /** Which way of the aircraft's own it lifts, its disc tilted so. */
    private Spot tilted(final Spot tilt) {
        final Spot shaft = by.main().fan().faces();
        return shaft.plus(tilt.cross(shaft)).unit();
    }

    /** How far its disc is to be tilted to turn the aircraft with {@code turns}, lifting so. */
    private Spot tilt(final Spot turns, final Body body, final double lifts) {
        final Fan fan = by.main().fan();
        final Fan small = by.tail().fan();
        final Spot others = fan.at().cross(fan.faces().times(lifts)).plus(small.at().cross(small.faces().times(tail
                .lifts()))).plus(planes.turns(body)).plus(fan.faces().times(fan.way() * lift.wrung()));
        final Spot left = turns.minus(others).times(1 / (lifts * fan.at().up() + by.hub().stiff()));
        return new Spot(left.across(), 0, left.along());
    }

    /** How far it is blown back and hangs back by itself. */
    private Spot hangs(final Body body, final Spot at) {
        final Spot right = body.way(new Spot(1, 0, 0));
        final Spot nose = body.way(new Spot(0, 0, 1));
        final double back = by.hub().blows() / Math.max(1, main.turns() * by.main().fan().reach());
        final Spot spins = body.spins();
        return new Spot(-back * at.dot(nose) - by.hub().lags() * spins.dot(right), 0, back * at.dot(right) - by.hub()
                .lags() * spins.dot(nose));
    }

    @Override
    public double begun(final Body body, final Computer.Wants wants, final boolean stands, final double seconds) {
        final Fan fan = by.main().fan();
        final double comes = pull * craft.mass() * seconds / COMES;
        final double lifts = Math.max(0, Math.clamp(stands ? 0 : wants.lifts(), main.lifts() - comes, main.lifts()
                + comes));
        final Spot turns = stands ? steadied(body) : wants.turns();
        stood = stands;
        goes = body.goes(body.out(fan.at()));
        final Spot hangs = hangs(body, goes);
        final Spot asked = tilt(turns, body, lifts).minus(hangs);
        tilts = hangs.plus(asked.length() > by.hub().tilts() ? asked.unit().times(by.hub().tilts()) : asked);
        faces = body.way(tilted(tilts));
        final Turned at = turned(by.main(), goes.plus(faces.times(more(lifts))), faces, main.turns());
        lift = new Wash(fan.reach()).left(at.lift(Math.min(stalls(body), at.lifts(lifts, fan.pitch(), by.main()
                .most()))), goes, faces);
        tails = tailed(body, turns.up() - fan.way() * lift.wrung() * fan.faces().up() - planes.turns(body).up());
        wrings = Math.clamp(fan.heavy() * QUICK * (by.main().turns() - main.turns()) - drags(), 0, fan.wrings());
        return wrings * main.turns();
    }

    /** What stops it turning any way. */
    private Spot steadied(final Body body) {
        final Spot spins = body.spins();
        return new Spot(-STEADIES * craft.turning().across() * spins.dot(body.way(new Spot(1, 0, 0))), 0, -STEADIES
                * craft.turning().along() * spins.dot(body.way(new Spot(0, 0, 1))));
    }

    /** How much faster than evenly it blows the air down, lifting so; near the ground, slower, which holds it up. */
    private double more(final double lifts) {
        final double reach = by.main().fan().reach();
        final double blows = new Wash(reach).blows(lifts);
        final double past = goes.minus(faces.times(goes.dot(faces))).length();
        final double through = Math.sqrt(Math.sqrt(Math.pow(past, 4) / 4 + Math.pow(blows, 4)) - past * past / 2);
        final double over = Math.max(reach / 3, high + craft.middle().up() + by.main().fan().at().up());
        return through * (UNEVEN - Math.pow(reach / 4 / over, 2) / (1 + Math.pow(past / blows, 2)));
    }

    /** What the tail's does, to turn the aircraft so hard about its way up: it pushes either way. */
    private Disc.Lift tailed(final Body body, final double turns) {
        final Fan fan = by.tail().fan();
        final double wanted = turns / fan.at().cross(fan.faces()).up();
        final double side = Math.signum(wanted);
        final Spot out = body.way(fan.faces().times(side == 0 ? 1 : side));
        final Spot at = body.goes(body.out(fan.at()));
        final Turned there = turned(by.tail(), at, out, main.turns() * geared);
        final Disc.Lift does = there.lift(there.lifts(Math.abs(wanted), fan.pitch(), by.tail().most()));
        return new Disc.Lift(side * does.lifts(), does.holds(), does.wrung());
    }

    /** How hard the air turns both on, at the large one's shaft: less than nothing, holds them back. */
    private double drags() {
        return lift.wrung() + tails.wrung() * geared;
    }

    @Override
    public void turned(final Body body, final double share, final double seconds) {
        final Fan fan = by.main().fan();
        final double given = wrings * share;
        final Spot past = goes.minus(faces.times(goes.dot(faces)));
        final Spot holds = past.length() < 0.1 ? new Spot(0, 0, 0) : past.unit().times(-lift.holds());
        body.pushed(faces.times(lift.lifts()).plus(holds), body.out(fan.at()));
        body.wrung(body.way(tilts.times(by.hub().stiff())));
        // what is given to the large one turns the aircraft the other way; what the tail's takes does not
        body.wrung(body.way(fan.faces().times(-fan.way() * (given + tails.wrung() * geared))));
        final Fan small = by.tail().fan();
        body.pushed(body.way(small.faces().times(tails.lifts())), body.out(small.at()));
        planes.push(body);
        final double brakes = stood && given == 0 && main.turns() < BRAKED ? BRAKES : 0;
        final double turns = Math.max(0, main.turns() + (given + drags() - brakes) / fan.heavy() * seconds);
        main = new Spin(turns, main.round() + turns * seconds, lift.lifts());
        tail = new Spin(turns * geared, tail.round() + turns * geared * seconds, tails.lifts());
    }
}
