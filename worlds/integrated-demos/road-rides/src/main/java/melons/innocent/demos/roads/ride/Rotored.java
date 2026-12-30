package melons.innocent.demos.roads.ride;

import java.util.List;
import java.util.stream.IntStream;

import melons.innocent.core.driving.Drive;
import melons.innocent.core.driving.Pulled;
import melons.innocent.core.driving.Told;
import melons.innocent.core.flying.Flight;
import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.sound.voices.RotorFacts;

/**
 * What turns the rotors of something that flies, as it is read and heard: the flying engine moves it on, and not
 * this.
 */
interface Rotored extends Drive {

    /** What its rotors say of themselves to their voices, each in its place. */
    List<RotorFacts> rotors();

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

        List<RotorFacts> facts() {
            return IntStream.range(0, now.spins().size()).mapToObj(k -> new RotorFacts(now.spins().get(k).rpm(), Math
                    .abs(now.spins().get(k).lifts()), now.moves().goes().length(), now.slaps(k))).toList();
        }
    }
}
