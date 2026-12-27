package melons.innocent.workspace.model;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * Two rooms side by side, or one over the other, with a bar between them that shares the room out.
 *
 * @param across whether they are side by side
 * @param share  how much of it the first has, more than nothing and less than all
 * @param first  the one at the left, or on top
 * @param second the other
 */
public record Split(boolean across, double share, Room first, Room second) implements Room {

    /** The least of a split either part is left with, so that neither is lost behind the bar. */
    public static final double LEAST = 0.05;

    public Split {
        if (!(share > 0 && share < 1)) {
            throw new IllegalArgumentException("a split's first part has some of it and not all: " + share);
        }
    }

    @Override
    public List<Pane> panes() {
        return Stream.concat(first.panes().stream(), second.panes().stream()).toList();
    }

    @Override
    public int splits() {
        return 1 + first.splits() + second.splits();
    }

    @Override
    public Room with(final int pane, final Function<Pane, Room> made) {
        final int before = first.panes().size();
        return pane < before ? new Split(across, share, first.with(pane, made), second)
                : new Split(across, share, first, second.with(pane - before, made));
    }

    @Override
    public Room shared(final int split, final double wanted) {
        if (split == 0) {
            return new Split(across, Math.clamp(wanted, LEAST, 1 - LEAST), first, second);
        }
        final int before = 1 + first.splits();
        return split < before ? new Split(across, share, first.shared(split - 1, wanted), second)
                : new Split(across, share, first, second.shared(split - before, wanted));
    }

    @Override
    public Optional<Room> tidied() {
        final Optional<Room> one = first.tidied();
        final Optional<Room> other = second.tidied();
        return one.isPresent() && other.isPresent() ? Optional.of(new Split(across, share, one.get(), other.get()))
                : one.or(() -> other);
    }
}
