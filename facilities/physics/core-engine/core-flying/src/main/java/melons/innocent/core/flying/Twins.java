package melons.innocent.core.flying;

import java.util.List;

import melons.innocent.core.free.Body;
import melons.innocent.core.motion.Spot;

/** Two large rotors turned as one by one gearbox, opposite ways round, while a tick is worked out. By one thread. */
final class Twins {

    private final LargeRotor one;
    private final LargeRotor other;
    private final double kept;
    private double wrings;
    private boolean stood;

    /** Both kept turning so fast. */
    Twins(final LargeRotor one, final LargeRotor other, final double kept) {
        this.one = one;
        this.other = other;
        this.kept = kept;
    }

    Governed governed() {
        return new Governed(one.spin().turns(), kept, one.fan().heavy() + other.fan().heavy(), one.lift().wrung()
                + other.lift().wrung());
    }

    /** How hard both lift. */
    double lifts() {
        return one.spin().lifts() + other.spin().lifts();
    }

    private double set() {
        return one.spin().set() + other.spin().set();
    }

    /** As hard as both are {@code wanted} to lift, or as near that as they come in {@code seconds}, of a weight. */
    double comes(final double wanted, final double weighs, final double seconds) {
        final double comes = weighs * seconds / LargeRotor.COMES;
        return Math.max(0, Math.clamp(wanted, set() - comes, set() + comes));
    }

    List<Spin> spins() {
        return List.of(one.spin(), other.spin());
    }

    /** How the aircraft is to be let lean, going as it does. */
    Lifting.Leans leans(final Craft craft, final Supply supply) {
        return governed().leans(craft, supply, one.goes().plus(other.goes()).times(0.5), one.fan().reach());
    }

    /** How what turns {@code rotor} against the air turns the aircraft the other way. */
    Spot turns(final LargeRotor rotor) {
        return rotor.fan().faces().times(rotor.fan().way() * rotor.lift().wrung());
    }

    /** How many watts it takes to keep them at their speed, the aircraft going on or standing. */
    double takes(final boolean stands) {
        stood = stands;
        wrings = governed().wrings(one.fan().wrings() + other.fan().wrings());
        return wrings * one.spin().turns();
    }

    /** {@code body} pushed and turned by both, given that {@code share} of what they take. */
    void turned(final Body body, final double share, final double seconds) {
        final double turns = governed().on(wrings * share, stood, seconds);
        final double quickens = (turns - one.spin().turns()) / seconds;
        for (final LargeRotor rotor : List.of(one, other)) {
            rotor.push(body);
            // each has of what is given as much as the air holds it with, and the aircraft is turned the other way
            final double its = rotor.fan().heavy() * quickens - rotor.lift().wrung();
            body.wrung(body.way(rotor.fan().faces().times(-rotor.fan().way() * its)));
            rotor.turned(turns, seconds);
        }
    }
}
