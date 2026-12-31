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
        lift = new Wash(fan.reach(), disc.air()).left(disc.lift(goes, faces, spin.turns()), goes, faces);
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
}
