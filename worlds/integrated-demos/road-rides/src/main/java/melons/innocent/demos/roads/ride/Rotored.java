package melons.innocent.demos.roads.ride;

import java.util.List;
import java.util.stream.IntStream;

import melons.innocent.core.driving.Drive;
import melons.innocent.core.driving.Pulled;
import melons.innocent.core.driving.Told;
import melons.innocent.core.flying.Flight;
import melons.innocent.core.flying.Spin;
import melons.innocent.sound.voices.AirFacts;
import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.sound.voices.RotorFacts;

/**
 * What turns the rotors of something that flies, as it is read and heard: the flying engine moves it on, and not
 * this.
 */
interface Rotored extends Drive {

    /** What its rotors say of themselves to their voices, each in its place. */
    List<RotorFacts> rotors();

    /** What the air past it says to its voice, where that has one. */
    default AirFacts air() {
        return new AirFacts();
    }

    /** What its engine says of itself to its voice. */
    EngineFacts said();

    /** It pulls nothing. */
    @Override
    default Pulled pulled(final double speed, final Told told, final double seconds) {
        return new Pulled(this, 0);
    }

    /** It has none. */
    @Override
    default String gear() {
        return "-";
    }

    /** What the rotors of {@code now} say. */
    record Turning(Flight now) {

        /** How near stalling its reed is first blown; and of what is left till then, in how much it is blown full. */
        private static final double WARNS = 0.82;
        private static final double SOON = 3;

        List<RotorFacts> facts() {
            return IntStream.range(0, now.spins().size()).mapToObj(k -> facts(k, now.spins().get(k), now.moves()
                    .goes().dot(now.moves().turned().turned(now.craft().fans().get(k).faces())))).toList();
        }

        private RotorFacts facts(final int k, final Spin spin, final double along) {
            final double fast = now.moves().goes().length();
            return new RotorFacts(spin.rpm(), Math.abs(spin.lifts()), Math.sqrt(Math.max(0, fast * fast - along *
                    along)), now.slaps(k), Math.abs(along));
        }

        /** What the air past it says. */
        AirFacts air() {
            return new AirFacts(now.moves().goes().length(), Math.clamp((now.nears() - WARNS) / (1 - WARNS) * SOON, 0,
                    1));
        }
    }
}
