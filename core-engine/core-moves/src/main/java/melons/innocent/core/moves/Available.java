package melons.innocent.core.moves;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Every move a section makes available to a figure, in the order it comes to them. It picks none of them.
 *
 * @param limits what the figure manages
 */
public record Available(Limits limits) {

    /** The moves of {@code section}, as far as the first place that nothing, or nothing but leaving, gets past. */
    public List<Move> of(final Section section) {
        final List<Move> moves = new ArrayList<>();
        for (final Stretch stretch : section.stretches()) {
            final Optional<Move> move = move(stretch);
            move.ifPresent(moves::add);
            if (move.isEmpty() || move.get() instanceof Move.Leave) {
                return moves;
            }
        }
        return moves;
    }

    private Optional<Move> move(final Stretch stretch) {
        return switch (stretch) {
            case Stretch.Curve curve -> Optional.of(new Move.Follow(curve.from(), curve.to()));
            case Stretch.Riser riser -> Optional.of(new Move.Step(riser.from(), riser.by()));
            case Stretch.Gap gap -> over(gap);
            case Stretch.End end -> end.why() == Stretch.Why.DROP ? Optional.of(new Move.Leave(end.from()))
                    : Optional.empty();
        };
    }

    private Optional<Move> over(final Stretch.Gap gap) {
        final boolean level = Math.abs(gap.up()) <= limits.steps();
        if (level && !gap.barred() && gap.wide() <= limits.gap()) {
            return Optional.of(new Move.Stride(gap.from(), gap.to(), gap.onto()));
        }
        if (!level && gap.rises() && gap.wide() <= limits.gap()) {
            return Optional.of(new Move.Climb(gap.from(), gap.to(), gap.onto()));
        }
        return gap.why() == Stretch.Why.DROP ? Optional.of(new Move.Leave(gap.from())) : Optional.empty();
    }
}
