package melons.innocent.core.flying;

import melons.innocent.core.air.Disc;
import melons.innocent.core.free.Body;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Fan;

/** One rotor and its motor while a tick is worked out. By one thread. */
final class Turning {

    /** How quickly its motor brings it to the speed wanted, a second; and lets it stop, in newton metres. */
    private static final double QUICK = 30;
    private static final double STOPS = 60;
    private static final double SLOW = 20;
    /** Slower than this its blades' tips are not told by, in metres a second; and how fast they go hovering, about. */
    private static final double TOLD = 60;
    private static final double HOVERS = 170;
    /** How much faster or slower it is wanted at once than it turns, as a share. */
    private static final double MORE = 2;
    /** How much of its lift it loses coming down as fast as its own wash, and from what share of that on till what. */
    private static final double LOSES = 0.45;
    private static final double FROM = 0.5;
    private static final double TILL = 1.6;

    private final Fan fan;
    private final Disc disc;
    private Spin spin;
    private Disc.Lift lift = new Disc.Lift(0, 0, 0);
    private Spot hub;
    private Spot faces;
    private Spot goes;
    private double wrings;

    Turning(final Fan fan, final Disc disc, final Spin spin) {
        this.fan = fan;
        this.disc = disc;
        this.spin = spin;
    }

    Spin spin() {
        return spin;
    }

    /** What the air does to it as {@code body} goes, and how hard its motor is to turn it to lift as {@code wanted}. */
    void begun(final Body body, final double wanted) {
        hub = body.out(fan.at());
        faces = body.way(fan.faces());
        goes = body.goes(hub);
        lift = washed(disc.lift(goes, faces, spin.turns()));
        if (wanted <= 0 && spin.turns() < SLOW) {
            // let be, it is stopped, and does not turn slower and slower for ever
            wrings = -STOPS;
            return;
        }
        final double tip = spin.turns() * fan.reach();
        final double hover = HOVERS / fan.reach();
        final double to = wanted <= 0 ? 0 : tip > TOLD && lift.lifts() > 1 ? spin.turns() * Math.clamp(Math.sqrt(wanted
                / lift.lifts()), 1 / MORE, MORE) : hover * Math.sqrt(wanted / disc.lift(new Spot(0, 0, 0), faces, hover)
                        .lifts());
        wrings = Math.clamp(fan.heavy() * QUICK * (to - spin.turns()) - lift.wrung(), -STOPS, fan.wrings());
    }

    /** What it takes of the power there is, in watts: nothing, slowed down. */
    double takes() {
        return Math.max(0, wrings) * spin.turns();
    }

    /** {@code body} pushed by it, its motor given that {@code share} of what it takes; and it turned on. */
    void turned(final Body body, final double share, final double seconds) {
        final double by = wrings > 0 ? wrings * share : wrings;
        final Spot across = goes.minus(faces.times(goes.dot(faces)));
        final Spot holds = across.length() < 0.1 ? new Spot(0, 0, 0) : across.unit().times(-lift.holds());
        body.pushed(faces.times(lift.lifts()).plus(holds), hub);
        final double turns = Math.max(0, spin.turns() + (by + lift.wrung()) / fan.heavy() * seconds);
        // stopped, it is held by what turns it, and that by nothing
        final double held = spin.turns() == 0 && turns == 0 ? 0 : by;
        body.wrung(faces.times(-fan.way() * held));
        spin = new Spin(turns, spin.round() + turns * seconds, lift.lifts());
    }

    /**
     * What is left of what it lifts with, coming down into what it has blown down itself: the air goes round and round
     * through its tips there, and out of it again going fast enough, or aside.
     */
    private Disc.Lift washed(final Disc.Lift clear) {
        final double blows = Math.sqrt(Math.max(1, clear.lifts()) / (2 * Craft.AIR * Math.PI * fan.reach() * fan
                .reach()));
        final double sinks = -goes.dot(faces) / blows;
        if (sinks <= FROM || sinks >= TILL) {
            return clear;
        }
        final double aside = goes.minus(faces.times(goes.dot(faces))).length() / blows;
        final double in = Math.sin(Math.PI * (sinks - FROM) / (TILL - FROM));
        final double left = 1 - LOSES * in * Math.max(0, 1 - aside);
        return new Disc.Lift(clear.lifts() * left, clear.holds(), clear.wrung());
    }
}
