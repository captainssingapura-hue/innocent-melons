package melons.innocent.core.flying;

import melons.innocent.core.air.Blades;
import melons.innocent.core.air.Disc;
import melons.innocent.core.free.Body;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.vehicles.Blown;
import melons.innocent.core.vehicles.Fan;

/**
 * A rotor that the air turns, while a tick is worked out: leant as the stick has it, it lifts by how fast it turns and
 * by how the air comes up through it, and that keeps it turning. Standing on its brakes with some power on, an engine
 * turns it till it is fast enough to be let roll; left standing with none, it is braked. By one thread.
 */
final class Blowing {

    /** How hard an engine turns it, and a brake stops it, in newton metres. */
    private static final double READIES = 1_000;
    private static final double STOPS = 250;
    /** Braked so much, of all the way, the aircraft is held; and slower than this it stands, in metres a second. */
    private static final double HELD = 0.5;
    private static final double STANDS = 2;
    /** How long its disc takes to follow what it is on, in seconds. */
    private static final double FOLLOWS = 0.05;

    private final Blown by;
    private final Disc disc;
    private final boolean down;
    private final boolean slow;
    private Spin spin;

    /** The one {@code by} which {@code before} flies, its hub from the middle of mass. */
    Blowing(final Blown by, final Flight before) {
        this.by = by;
        this.disc = new Disc(new Blades(by.fan().reach(), by.fan().blade(), by.fan().pitch()), before.air().thick());
        this.down = before.rolls().stream().anyMatch(one -> one.in() > 0);
        this.slow = before.moves().goes().length() < STANDS;
        this.spin = before.spins().getLast();
    }

    /**
     * {@code body} pushed by it for a step of {@code seconds}, leant as {@code controls} say, its engine good for so
     * much: how much of that turns it.
     */
    double pushed(final Body body, final Controls controls, final double most, final double seconds) {
        final Fan fan = by.fan();
        final Turn leant = by.leant(controls.pitch(), controls.roll());
        final Spot stands = body.way(leant.turned(new Spot(0, 1, 0)));
        // where that turns, its disc stays behind
        final Spot faces = stands.minus(body.spins().cross(stands).times(FOLLOWS)).unit();
        final Spot hub = body.out(fan.at());
        final Spot goes = body.goes(hub);
        final Disc.Lift lift = disc.lift(goes, faces, spin.turns());
        final Spot across = goes.minus(faces.times(goes.dot(faces)));
        body.pushed(faces.times(lift.lifts()).minus(across.times(lift.holds() / Math.max(1, across.length()))), hub);
        final boolean held = down && controls.brakes() > HELD;
        final double readies = held && most > 0 && controls.power() > 0 && spin.turns() < by.readied() ? Math.min(READIES, most
                / Math.max(1, spin.turns())) : 0;
        final double stops = held && controls.power() <= 0 && slow ? STOPS : 0;
        body.wrung(faces.times(-fan.way() * readies));
        final double turns = Math.max(0, spin.turns() + (lift.wrung() + readies - stops) / fan.heavy() * seconds);
        spin = new Spin(turns, spin.round() + fan.way() * turns * seconds, lift.lifts());
        return readies * turns;
    }

    Spin spin() {
        return spin;
    }
}
