package melons.innocent.core.flying;

import java.util.List;

import melons.innocent.core.air.Blades;
import melons.innocent.core.air.Disc;
import melons.innocent.core.air.Turned;
import melons.innocent.core.free.Body;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Fan;

/**
 * A large rotor and a small one at the tail, turned together at one speed. The large one's blades are turned up as far
 * as it is to lift, and its disc tilted as far as the aircraft is to be turned by it; the tail's push against the way
 * the large one turns the aircraft round.
 */
final class MainAndTail implements Lifting {

    /** Standing, how quickly it is kept from tipping, a second. */
    private static final double STEADIES = 3;

    private final Craft craft;
    private final MovedBy.Tilting by;
    private final Planes planes;
    private final double pull;
    private final double high;
    private final double geared;
    private final LargeRotor main;
    private Spin tail;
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
        this.main = new LargeRotor(by.main(), by.hub(), spins.getFirst(), high + craft.middle().up() + by.main().fan()
                .at().up());
        this.tail = spins.getLast();
    }

    /** The same, knowing what the air does to it as {@code body} goes, lifting as it did. */
    MainAndTail going(final Body body) {
        main.going(body, 0);
        tails = turned(body.goes(body.out(by.tail().fan().at())), body.way(by.tail().fan().faces()), tail.turns())
                .lift(Math.abs(tail.lifts()));
        return this;
    }

    private Governed governed() {
        return new Governed(main.spin().turns(), by.main().turns(), by.main().fan().heavy(), main.lift().wrung() + tails
                .wrung() * geared);
    }

    @Override
    public Leans leans() {
        return governed().leans(craft, main.goes(), by.main().fan().reach());
    }

    @Override
    public List<Spin> spins() {
        return List.of(main.spin(), tail);
    }

    /** As far as it is tilted to hold against the tail's pull and the fins', and against hanging off its middle. */
    @Override
    public Spot balanced(final Body body) {
        final double lifts = main.spin().lifts();
        return lifts < pull * craft.mass() / 4 ? new Spot(0, 1, 0) : main.tilted(tilt(new Spot(0, 0, 0), body, lifts));
    }

    @Override
    public Spot aside(final Body body) {
        return body.way(by.tail().fan().faces().times(tail.lifts())).plus(planes.pushes(body));
    }

    @Override
    public double most(final Body body, final Supply supply) {
        return governed().most(supply, high, pull * craft.mass(), main.stalls(body));
    }

    private Turned turned(final Spot goes, final Spot out, final double turns) {
        final Fan fan = by.tail().fan();
        return new Turned(new Blades(fan.reach(), fan.blade(), 0), Craft.AIR, goes, out, turns);
    }

    /** How far its disc is to be tilted to turn the aircraft with {@code turns}, lifting so. */
    private Spot tilt(final Spot turns, final Body body, final double lifts) {
        final Fan fan = by.main().fan();
        final Fan small = by.tail().fan();
        final Spot others = fan.at().cross(fan.faces().times(lifts)).plus(small.at().cross(small.faces().times(tail
                .lifts()))).plus(planes.turns(body)).plus(fan.faces().times(fan.way() * main.lift().wrung()));
        final Spot left = turns.minus(others).times(1 / (lifts * fan.at().up() + by.hub().stiff()));
        return new Spot(left.across(), 0, left.along());
    }

    @Override
    public double begun(final Body body, final Computer.Wants wants, final boolean stands, final double seconds) {
        final Fan fan = by.main().fan();
        final double lifts = main.comes(stands ? 0 : wants.lifts(), pull * craft.mass(), seconds);
        final Spot turns = stands ? steadied(body) : wants.turns();
        stood = stands;
        main.told(body, lifts, tilt(turns, body, lifts), 0);
        tails = tailed(body, turns.up() - fan.way() * main.lift().wrung() * fan.faces().up() - planes.turns(body)
                .up());
        wrings = governed().wrings(fan.wrings());
        return wrings * main.spin().turns();
    }

    /** What stops it turning any way. */
    private Spot steadied(final Body body) {
        final Spot spins = body.spins();
        return new Spot(-STEADIES * craft.turning().across() * spins.dot(body.way(new Spot(1, 0, 0))), 0, -STEADIES
                * craft.turning().along() * spins.dot(body.way(new Spot(0, 0, 1))));
    }

    /** What the tail's does, to turn the aircraft so hard about its way up: it pushes either way. */
    private Disc.Lift tailed(final Body body, final double turns) {
        final Fan fan = by.tail().fan();
        final double wanted = turns / fan.at().cross(fan.faces()).up();
        final double side = Math.signum(wanted);
        final Turned there = turned(body.goes(body.out(fan.at())), body.way(fan.faces().times(side == 0 ? 1 : side)),
                main.spin().turns() * geared);
        final Disc.Lift does = there.lift(there.lifts(Math.abs(wanted), fan.pitch(), by.tail().most()));
        return new Disc.Lift(side * does.lifts(), does.holds(), does.wrung());
    }

    @Override
    public void turned(final Body body, final double share, final double seconds) {
        final Fan fan = by.main().fan();
        final double given = wrings * share;
        main.push(body);
        // what is given to the large one turns the aircraft the other way; what the tail's takes does not
        body.wrung(body.way(fan.faces().times(-fan.way() * (given + tails.wrung() * geared))));
        final Fan small = by.tail().fan();
        body.pushed(body.way(small.faces().times(tails.lifts())), body.out(small.at()));
        planes.push(body);
        final double turns = governed().on(given, stood, seconds);
        main.turned(turns, seconds);
        tail = new Spin(turns * geared, tail.round() + turns * geared * seconds, tails.lifts());
    }
}
