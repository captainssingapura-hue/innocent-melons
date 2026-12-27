package melons.innocent.workspace.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

/**
 * A row of tabs, each named by its widget, one of them shown.
 *
 * @param tabs  the widgets' names, in their order, none twice
 * @param shown the number of the one shown; nothing, where there is none
 */
public record Pane(List<String> tabs, int shown) implements Room {

    public Pane {
        tabs = List.copyOf(tabs);
        if (Set.copyOf(tabs).size() != tabs.size()) {
            throw new IllegalArgumentException("a pane has each tab once: " + tabs);
        }
        if (shown < 0 || shown > 0 && shown >= tabs.size()) {
            throw new IllegalArgumentException("a pane shows one of its " + tabs.size() + " tabs, not " + shown);
        }
    }

    /** A pane of {@code tabs}, the first of them shown. */
    public Pane(final String... tabs) {
        this(List.of(tabs), 0);
    }

    /** The name of the tab shown; none, where it has no tabs. */
    public Optional<String> showing() {
        return tabs.isEmpty() ? Optional.empty() : Optional.of(tabs.get(shown));
    }

    /** It with {@code tab}, one of its own, shown. */
    public Pane showing(final String tab) {
        return new Pane(tabs, tabs.indexOf(tab));
    }

    /** It with {@code tab} after its others, and shown. */
    public Pane with(final String tab) {
        final List<String> more = new ArrayList<>(tabs);
        more.add(tab);
        return new Pane(more, tabs.size());
    }

    /** It with no {@code tab}: the one shown still shown, or if it was that one, the one that comes into its place. */
    public Pane without(final String tab) {
        final int at = tabs.indexOf(tab);
        if (at < 0) {
            return this;
        }
        final List<String> fewer = new ArrayList<>(tabs);
        fewer.remove(at);
        return new Pane(fewer, Math.clamp(at < shown ? shown - 1 : shown, 0, Math.max(0, fewer.size() - 1)));
    }

    /** Its tabs in another order, the same one shown. */
    public Pane ordered(final List<String> order) {
        if (order.size() != tabs.size() || !Set.copyOf(order).equals(Set.copyOf(tabs))) {
            throw new IllegalArgumentException("the same tabs in another order: " + tabs + ", " + order);
        }
        return new Pane(order, showing().map(order::indexOf).orElse(0));
    }

    @Override
    public List<Pane> panes() {
        return List.of(this);
    }

    @Override
    public int splits() {
        return 0;
    }

    @Override
    public Room with(final int pane, final Function<Pane, Room> made) {
        if (pane != 0) {
            throw new IllegalArgumentException("a pane by itself is numbered nothing, not " + pane);
        }
        return made.apply(this);
    }

    @Override
    public Room shared(final int split, final double share) {
        throw new IllegalArgumentException("a pane has no split in it, so none numbered " + split);
    }

    @Override
    public Optional<Room> tidied() {
        return tabs.isEmpty() ? Optional.empty() : Optional.of(this);
    }
}
