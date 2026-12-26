package melons.innocent.lifts.scene;

import melons.innocent.core.moving.Felt;
import melons.innocent.core.moving.Mover;
import melons.innocent.core.moving.Posing;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * What the core moves a bank of lifts by: each by its own mover, told only of what is at its own parts.
 *
 * @param movers each lift's, from the left
 */
public record BankMover(List<LiftMover> movers) implements Mover {

    public BankMover {
        movers = List.copyOf(movers);
    }

    /** None of them has ever been asked anything. */
    @Override
    public boolean idle(final Optional<Posing> before) {
        return before.isEmpty();
    }

    @Override
    public Posing ticked(final Optional<Posing> before, final Felt felt, final double seconds) {
        final BankState now = before.map(BankState.class::cast).orElseGet(this::still);
        final List<LiftState> next = new ArrayList<>();
        for (int at = 0; at < movers.size(); at++) {
            next.add((LiftState) movers.get(at).ticked(Optional.of(now.lifts().get(at)),
                    felt(felt, new Numbered(at).called() + "/"), seconds));
        }
        return new BankState(next);
    }

    /** What is at the parts of the one whose parts' names begin with {@code lift}, as it has them itself. */
    private Felt felt(final Felt felt, final String lift) {
        final Set<String> barred = felt.barred().stream().filter(part -> part.startsWith(lift))
                .map(part -> part.substring(lift.length())).collect(Collectors.toSet());
        final Map<String, Double> loads = new TreeMap<>();
        felt.loads().forEach((part, load) -> {
            if (part.startsWith(lift)) {
                loads.put(part.substring(lift.length()), load);
            }
        });
        return new Felt(barred, loads);
    }

    /** As they are built. */
    BankState still() {
        return new BankState(movers.stream().map(LiftMover::still).toList());
    }
}
