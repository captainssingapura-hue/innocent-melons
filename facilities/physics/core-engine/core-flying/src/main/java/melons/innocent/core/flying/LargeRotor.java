package melons.innocent.core.flying;

import melons.innocent.core.air.Blades;
import melons.innocent.core.air.Disc;
import melons.innocent.core.air.Turned;
import melons.innocent.core.free.Body;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Fan;
import melons.innocent.core.vehicles.Feathered;
import melons.innocent.core.vehicles.Hub;

/**
 * One large rotor of a helicopter while a tick is worked out: its blades turned up as far as it is to lift, its disc
 * tilted as far as the aircraft is to be turned by it. By one thread.
 */
final class LargeRotor {

    /** How soon it lifts with as much as the aircraft weighs, from nothing, and back, in seconds. */
    static final double COMES = 0.8;
    /** How much more air is blown down than need be, unevenly as it is. */
    private static final double UNEVEN = 0.15;
    /** How much sooner the air leaves the blade that goes back, for each share of the tips' speed it goes along. */
    private static final double SOONER = 0.85;

    private final Feathered rotor;
    private final Hub hub;
    private final double over;
    private final double thick;
    private Spin spin;
    private Spot tilts = new Spot(0, 0, 0);
    private Spot faces = new Spot(0, 1, 0);
    private Spot goes = new Spot(0, 0, 0);
    private Disc.Lift lift = new Disc.Lift(0, 0, 0);
    private double comesDown;
    private double set;

    /** Held by {@code hub}, turning as {@code spin} has it, so far {@code over} what is under it, in air so {@code
     * thick}. */
    LargeRotor(final Feathered rotor, final Hub hub, final Spin spin, final double over,
               final double thick) {
        this.rotor = rotor;
        this.hub = hub;
        this.spin = spin;
        this.set = spin.set();
        this.over = over;
        this.thick = thick;
    }

    Fan fan() {
        return rotor.fan();
    }

    Spin spin() {
        return spin;
    }

    /** What the air does to it. */
    Disc.Lift lift() {
        return lift;
    }

    /** How its hub goes. */
    Spot goes() {
        return goes;
    }

    /**
     * What the air does to it known, as {@code body} goes and it lifts as it did, so much more air coming down through
     * it from {@code others}.
     */
    void going(final Body body, final double others) {
        goes = body.goes(body.out(fan().at()));
        faces = body.way(fan().faces());
        comesDown = more(spin.set()) + others;
        lift = new Wash(fan().reach(), thick).left(turned(goes.plus(faces.times(comesDown))).lift(spin.set()), goes,
                faces);
    }

    /** As hard as it is {@code wanted} to lift, or as near that as it comes in {@code seconds}, of a weight. */
    double comes(final double wanted, final double weighs, final double seconds) {
        final double comes = weighs * seconds / COMES;
        return Math.max(0, Math.clamp(wanted, spin.set() - comes, spin.set() + comes));
    }

    /** Told to lift so, its disc tilted by {@code tilt}, as far as it goes; more air coming down on it. */
    void told(final Body body, final double lifts, final Spot tilt, final double others) {
        goes = body.goes(body.out(fan().at()));
        final Spot hangs = hangs(body);
        final Spot asked = tilt.minus(hangs);
        tilts = hangs.plus(asked.length() > hub.tilts() ? asked.unit().times(hub.tilts()) : asked);
        faces = body.way(tilted(tilts));
        comesDown = more(lifts) + others;
        final Turned at = turned(goes.plus(faces.times(comesDown)));
        set = Math.min(stalls(body), at.lifts(lifts, fan().pitch(), rotor.most()));
        lift = new Wash(fan().reach(), thick).left(at.lift(set), goes, faces);
    }

    /**
     * How much harder the air turns it for each newton more that it lifts: less than nothing, so much harder it holds
     * it back, as it does but where the air comes up through it.
     */
    double dearer() {
        final Turned at = turned(goes.plus(faces.times(comesDown)));
        final double little = 0.01 * at.most() + 1;
        return (at.lift(set + little).wrung() - at.lift(set).wrung()) / little;
    }

    /** Which way of the aircraft's own it lifts, its disc tilted so. */
    Spot tilted(final Spot tilt) {
        final Spot shaft = fan().faces();
        return shaft.plus(tilt.cross(shaft)).unit();
    }

    /** How hard it lifts at the most before the air leaves the blade that goes back. */
    double stalls(final Body body) {
        final double fast = body.goes().length() / Math.max(1, spin.turns() * fan().reach());
        return turned(goes).most() * Math.max(0.1, 1 - SOONER * fast);
    }

    private Turned turned(final Spot through) {
        return new Turned(new Blades(fan().reach(), fan().blade(), 0), thick, through, faces, spin.turns());
    }

    /** How far it is blown back and hangs back by itself. */
    private Spot hangs(final Body body) {
        final Spot right = body.way(new Spot(1, 0, 0));
        final Spot nose = body.way(new Spot(0, 0, 1));
        final double back = hub.blows() / Math.max(1, spin.turns() * fan().reach());
        final Spot spins = body.spins();
        return new Spot(-back * goes.dot(nose) - hub.lags() * spins.dot(right), 0, back * goes.dot(right) - hub.lags()
                * spins.dot(nose));
    }

    /** How fast it blows the air down as it goes, lifting so. */
    double down(final double lifts) {
        final double blows = new Wash(fan().reach(), thick).blows(lifts);
        final double past = past();
        return Math.sqrt(Math.sqrt(Math.pow(past, 4) / 4 + Math.pow(blows, 4)) - past * past / 2);
    }

    private double past() {
        return goes.minus(faces.times(goes.dot(faces))).length();
    }

    /** How much faster than evenly it blows the air down, lifting so; near the ground, slower, which holds it up. */
    private double more(final double lifts) {
        final double reach = fan().reach();
        final double blows = new Wash(reach, thick).blows(lifts);
        return down(lifts) * (UNEVEN - Math.pow(reach / 4 / Math.max(reach / 3, over), 2) / (1 + Math.pow(past()
                / blows, 2)));
    }

    /** {@code body} lifted by it, held back by it, and turned after its disc. */
    void push(final Body body) {
        final Spot past = goes.minus(faces.times(goes.dot(faces)));
        final Spot holds = past.length() < 0.1 ? new Spot(0, 0, 0) : past.unit().times(-lift.holds());
        body.pushed(faces.times(lift.lifts()).plus(holds), body.out(fan().at()));
        body.wrung(body.way(tilts.times(hub.stiff())));
    }

    /** It turning so fast from now on, {@code seconds} on. */
    void turned(final double turns, final double seconds) {
        spin = new Spin(turns, spin.round() + turns * seconds, lift.lifts(), set);
    }
}
