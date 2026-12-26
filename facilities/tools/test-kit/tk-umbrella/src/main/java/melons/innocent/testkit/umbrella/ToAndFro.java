package melons.innocent.testkit.umbrella;

import melons.innocent.core.mechanism.Along;
import melons.innocent.core.mechanism.Confined;
import melons.innocent.core.moving.Felt;
import melons.innocent.core.moving.Mover;
import melons.innocent.core.moving.Pose;
import melons.innocent.core.moving.Posing;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Moves one part to and fro by itself, stopping a while at each of its stops: only who says where to go next is this;
 * how it goes there is its engine's.
 *
 * @param part   the part it moves
 * @param engine what moves it
 * @param stops  how far along each stop is, in the order they come
 * @param waits  how long it stands at each, in seconds
 */
public record ToAndFro(String part, Confined engine, List<Double> stops, double waits) implements Mover {

    public ToAndFro {
        stops = List.copyOf(stops);
    }

    /**
     * As it is.
     *
     * @param part   the part that is moved
     * @param along  where it is and how fast it goes
     * @param at     which stop it stands at, or goes to
     * @param back   whether it goes back through its stops
     * @param waited how long it has stood there, in ticks
     */
    record Run(String part, Along along, int at, boolean back, long waited) implements Posing {

        @Override
        public Pose pose() {
            return new Pose(Map.of(part, along.far()));
        }
    }

    @Override
    public Posing ticked(final Optional<Posing> before, final Felt felt, final double seconds) {
        final Run now = before.map(Run.class::cast).orElse(new Run(part, new Along(stops.getFirst(), 0), 0, false, 0));
        final double to = stops.get(now.at());
        if (now.along().equals(new Along(to, 0))) {
            if (now.waited() * seconds < waits) {
                return new Run(part, now.along(), now.at(), now.back(), now.waited() + 1);
            }
            final boolean back = now.at() == stops.size() - 1 || now.back() && now.at() > 0;
            return new Run(part, now.along(), now.at() + (back ? -1 : 1), back, 0);
        }
        return new Run(part, engine.stepped(now.along(), to, felt.load(part), felt.barred().contains(part), seconds),
                now.at(), now.back(), 0);
    }
}
