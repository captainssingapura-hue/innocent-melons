package melons.innocent.testkit.umbrella;

import melons.innocent.core.mechanism.Spun;
import melons.innocent.core.mechanism.Swung;
import melons.innocent.core.moving.Felt;
import melons.innocent.core.moving.Mover;
import melons.innocent.core.moving.Pose;
import melons.innocent.core.moving.Posing;

import java.util.Map;
import java.util.Optional;

/**
 * Turns one part round and round by itself.
 *
 * @param part   the part it turns
 * @param engine what turns it
 * @param wanted how fast it is to turn, in degrees a second
 */
public record RoundAndRound(String part, Spun engine, double wanted) implements Mover {

    /** As it is: the part, and how it stands and turns. */
    record Turning(String part, Swung swung) implements Posing {

        @Override
        public Pose pose() {
            return new Pose(Map.of(part, swung.degrees()));
        }
    }

    @Override
    public Posing ticked(final Optional<Posing> before, final Felt felt, final double seconds) {
        final Swung now = before.map(Turning.class::cast).map(Turning::swung).orElse(new Swung());
        return new Turning(part, engine.stepped(now, wanted, felt.load(part), felt.barred().contains(part), seconds));
    }
}
