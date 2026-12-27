package melons.innocent.workspace.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

/**
 * A workspace laid out: its windows, the main one first. Whatever is done to it makes another, and these hold in every
 * one: a tab is in one pane; no pane is empty, but the main window's last; no window but the main one is left with
 * nothing in it.
 *
 * @param windows its windows, the main one first
 */
public record Layout(List<Framed> windows) {

    private static final double HALF = 0.5;

    public Layout {
        windows = List.copyOf(windows);
        if (windows.isEmpty()) {
            throw new IllegalArgumentException("a workspace has its main window at least");
        }
        final Set<String> met = new HashSet<>();
        for (final Framed window : windows) {
            window.room().panes().forEach(pane -> pane.tabs().forEach(tab -> {
                if (!met.add(tab)) {
                    throw new IllegalArgumentException("a tab is in one pane, and " + tab + " is in two");
                }
            }));
        }
    }

    /** One window of {@code room}. */
    public Layout(final Room room) {
        this(List.of(new Framed(room)));
    }

    /** The pane at {@code where}. */
    public Pane pane(final Where where) {
        return windows.get(where.window()).room().panes().get(where.pane());
    }

    /** Every pane, the main window's first. */
    public List<Where> panes() {
        final List<Where> all = new ArrayList<>();
        for (int window = 0; window < windows.size(); window++) {
            for (int pane = 0; pane < windows.get(window).room().panes().size(); pane++) {
                all.add(new Where(window, pane));
            }
        }
        return all;
    }

    /** Every tab there is. */
    public List<String> tabs() {
        return panes().stream().flatMap(where -> pane(where).tabs().stream()).toList();
    }

    /** Where {@code tab} is; nothing, where there is none of that name. */
    public Optional<Where> where(final String tab) {
        return panes().stream().filter(where -> pane(where).tabs().contains(tab)).findFirst();
    }

    /** {@code tab} moved to the pane at {@code to}, after its tabs, and shown there. */
    public Layout moved(final String tab, final Where to) {
        final Where from = held(tab);
        return from.equals(to) ? showing(tab) : with(from, pane -> pane.without(tab)).with(to, pane -> pane.with(tab))
                .tidied();
    }

    /**
     * {@code tab}'s pane split, the tab by itself in the new half: to the right where {@code across}, else below.
     * The same, where the tab is its pane's only one.
     */
    public Layout split(final String tab, final boolean across) {
        return with(held(tab), pane -> new Split(across, HALF, pane.without(tab), new Pane(tab))).tidied();
    }

    /** {@code tab} in a window of its own, standing at {@code stand}; the same, where it has one to itself. */
    public Layout apart(final String tab, final Stand stand) {
        final Where from = held(tab);
        if (from.window() > 0 && windows.get(from.window()).room().equals(new Pane(tab))) {
            return this;
        }
        final List<Framed> more = new ArrayList<>(with(from, pane -> pane.without(tab)).windows);
        more.add(new Framed(new Pane(tab), Optional.of(stand)));
        return new Layout(more).tidied();
    }

    /** The window numbered {@code window}, not the main one, closed: its tabs after those of the main's first pane. */
    public Layout closed(final int window) {
        if (window == 0) {
            throw new IllegalArgumentException("the main window is not closed and the workspace left");
        }
        final List<String> back = windows.get(window).room().panes().stream().flatMap(pane -> pane.tabs().stream())
                .toList();
        final List<Framed> fewer = new ArrayList<>(windows);
        fewer.remove(window);
        final Pane first = fewer.getFirst().room().panes().getFirst();
        final List<String> tabs = new ArrayList<>(first.tabs());
        tabs.addAll(back);
        return new Layout(fewer).with(new Where(0, 0), pane -> new Pane(tabs, pane.shown()));
    }

    /** {@code tab} shown in its pane. */
    public Layout showing(final String tab) {
        return with(held(tab), pane -> pane.showing(tab));
    }

    /** The tabs of the pane at {@code where} in another {@code order}. */
    public Layout ordered(final Where where, final List<String> order) {
        return with(where, pane -> pane.ordered(order));
    }

    /** The first part of a window's split numbered {@code split} given {@code share} of it. */
    public Layout shared(final int window, final int split, final double share) {
        return with(window, windows.get(window).of(windows.get(window).room().shared(split, share)));
    }

    /** The window numbered {@code window} standing at {@code stand}. */
    public Layout stood(final int window, final Stand stand) {
        return with(window, new Framed(windows.get(window).room(), Optional.of(stand)));
    }

    /**
     * It with just the tabs {@code offered}: any other left out; and one it lacks put beside those it is with in
     * {@code usual}, or in the main window's first pane where none of them is here.
     */
    public Layout fitted(final Collection<String> offered, final Layout usual) {
        Layout fitted = this;
        for (final String tab : tabs()) {
            if (!offered.contains(tab)) {
                fitted = fitted.with(fitted.held(tab), pane -> pane.without(tab)).tidied();
            }
        }
        for (final String tab : offered) {
            if (fitted.where(tab).isEmpty()) {
                final Layout so = fitted;
                final Where to = usual.where(tab).stream().flatMap(where -> usual.pane(where).tabs().stream())
                        .flatMap(beside -> so.where(beside).stream()).findFirst().orElse(new Where(0, 0));
                // put in behind what is shown there, which is what whoever laid it out left on top
                fitted = fitted.with(to, pane -> new Pane(pane.with(tab).tabs(), pane.shown()));
            }
        }
        return fitted;
    }

    private Where held(final String tab) {
        return where(tab).orElseThrow(() -> new IllegalArgumentException("no tab is called " + tab));
    }

    private Layout with(final Where where, final Function<Pane, Room> made) {
        final Framed window = windows.get(where.window());
        return with(where.window(), window.of(window.room().with(where.pane(), made)));
    }

    private Layout with(final int window, final Framed other) {
        final List<Framed> all = new ArrayList<>(windows);
        all.set(window, other);
        return new Layout(all);
    }

    private Layout tidied() {
        final List<Framed> left = new ArrayList<>();
        for (int window = 0; window < windows.size(); window++) {
            final Framed as = windows.get(window);
            final Optional<Room> room = as.room().tidied();
            if (room.isPresent() || window == 0) {
                left.add(as.of(room.orElseGet(Pane::new)));
            }
        }
        return new Layout(left);
    }
}
