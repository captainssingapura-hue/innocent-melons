package melons.innocent.workspace.view;

import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.Tab;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import melons.innocent.workspace.model.Framed;
import melons.innocent.workspace.model.Layout;
import melons.innocent.workspace.model.Stand;
import melons.innocent.workspace.model.Where;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Widgets in tabs, in panes that can be resized, in one window or several: a {@link Layout} shown. The main window is
 * whoever makes it's, who puts it where it goes and says what closing it does; any other is made here, as a tab is
 * torn off, and closing it puts its tabs back in the main one.
 *
 * <p>What can be done with a tab is on its menu, had by the right button: moved to another pane, its pane split, given
 * a window of its own, put back. Tabs are put in another order in their pane by dragging, and the bar between two
 * panes shares their room. All of it on JavaFX's thread.
 */
public final class Workspace {

    /** How big a window torn off is, and how far from the main one's corner. */
    private static final int WIDTH = 420;
    private static final int HEIGHT = 520;
    private static final int OFF = 48;

    private final String title;
    private final List<String> names;
    private final Layout usual;
    private final Map<String, Tab> tabs = new LinkedHashMap<>();
    private final Stage main;
    /** Each window open, the main one first, in the layout's order. */
    private final List<Opened> opened = new ArrayList<>();
    private Layout layout;
    /** Whether the windows are being made to show the layout: what they then tell of themselves is not the user's. */
    private boolean showing;

    /**
     * {@code widgets} laid out as {@code kept} says, or as is {@code usual} where nothing is kept, in {@code within},
     * which is the middle of {@code main}, not yet shown. A window torn off is called by its tabs, then {@code title}.
     */
    public Workspace(final String title, final Stage main, final BorderPane within, final List<Widget> widgets,
                     final Layout usual, final Optional<Layout> kept) {
        this.title = title;
        this.main = main;
        this.usual = usual;
        this.names = widgets.stream().map(Widget::name).toList();
        for (final Widget widget : widgets) {
            final Tab tab = new Tab(widget.name(), widget.node());
            tab.setTooltip(new Tooltip("Right-click to move it, split its pane or give it a window"));
            tabs.put(widget.name(), tab);
        }
        opened.add(new Opened(main, within));
        this.layout = kept.orElse(usual).fitted(names, usual);
        shown();
    }

    /** It as it now is, each window torn off standing where it now does. */
    public Layout layout() {
        Layout now = layout;
        for (int window = 1; window < opened.size(); window++) {
            now = now.stood(window, opened.get(window).stand());
        }
        return now;
    }

    /** Laid out the usual way again. */
    public void usual() {
        changed(usual.fitted(names, usual));
    }

    /** {@code tab} shown, in front of whatever else is in its pane. */
    public void showing(final String tab) {
        changed(layout().showing(tab));
    }

    /** Laid out as {@code next}, which is made of {@link #layout}. */
    public void changed(final Layout next) {
        layout = next;
        shown();
    }

    /** Every window torn off closed, for good: when the main one is. */
    public void closed() {
        opened.stream().skip(1).forEach(Opened::close);
        opened.subList(1, opened.size()).clear();
    }

    /** The windows made to show the layout: one whose room is as it was left alone. */
    private void shown() {
        showing = true;
        try {
            final List<Opened> before = new ArrayList<>(opened.subList(1, opened.size()));
            final List<Opened> now = new ArrayList<>(List.of(opened.getFirst()));
            for (final Framed window : layout.windows().subList(1, layout.windows().size())) {
                // no two stand at quite the same place, so one that is open already is known by where it stands
                final Optional<Opened> as = before.stream().filter(open -> window.stand().equals(Optional.of(open
                        .stand()))).findFirst();
                as.ifPresent(before::remove);
                now.add(as.orElseGet(() -> new Opened(main, title, window.stand().orElseGet(this::free))));
            }
            opened.clear();
            opened.addAll(now);
            // a tab is taken from where it was before it is put where it is to be: it cannot be in two at once
            for (int window = 0; window < now.size(); window++) {
                now.get(window).emptied(layout.windows().get(window).room());
            }
            before.forEach(Opened::close);
            for (int window = 0; window < now.size(); window++) {
                now.get(window).filled(layout.windows().get(window).room(), tabs::get, told(now.get(window)));
            }
            for (final Opened window : now.subList(1, now.size())) {
                window.closing(() -> changed(layout().closed(opened.indexOf(window))));
            }
        } finally {
            showing = false;
        }
        tabs.forEach((name, tab) -> tab.setContextMenu(menu(name)));
    }

    /** What is done at the mouse in {@code window}, which shows it already, taken into the layout. */
    private Drawn.Told told(final Opened window) {
        return new Drawn.Told() {
            @Override
            public void shared(final int split, final double share) {
                taken(layout.shared(opened.indexOf(window), split, share));
            }

            @Override
            public void chosen(final String tab) {
                if (!showing) {
                    taken(layout.showing(tab));
                }
            }

            @Override
            public void ordered(final int pane, final List<String> order) {
                final Where where = new Where(opened.indexOf(window), pane);
                // told in the middle of a dragging too, when a tab may be out of the row
                if (!showing && order.size() == layout.pane(where).tabs().size()) {
                    taken(layout.ordered(where, order));
                    tabs.forEach((name, tab) -> tab.setContextMenu(menu(name)));
                }
            }

            private void taken(final Layout next) {
                if (!showing) {
                    layout = next;
                    window.shows(layout.windows().get(opened.indexOf(window)).room());
                }
            }
        };
    }

    /** What can be done with {@code tab} as things are laid out now. */
    private ContextMenu menu(final String tab) {
        final Where at = layout.where(tab).orElseThrow();
        final ContextMenu menu = new ContextMenu();
        for (final Where to : layout.panes()) {
            if (!to.equals(at) && !layout.pane(to).tabs().isEmpty()) {
                menu.getItems().add(item("Move beside " + String.join(", ", layout.pane(to).tabs()), () -> changed(
                        layout().moved(tab, to))));
            }
        }
        final List<MenuItem> more = new ArrayList<>();
        final boolean alone = layout.pane(at).tabs().size() == 1;
        if (!alone) {
            more.add(item("Split its pane: to the right", () -> changed(layout().split(tab, true))));
            more.add(item("Split its pane: below", () -> changed(layout().split(tab, false))));
        }
        if (at.window() == 0 || !alone || layout.windows().get(at.window()).room().panes().size() > 1) {
            more.add(item("A window of its own", () -> changed(layout().apart(tab, free()))));
        }
        if (at.window() > 0) {
            more.add(item("Back to the main window", () -> changed(layout().moved(tab, new Where(0, 0)))));
        }
        if (!menu.getItems().isEmpty() && !more.isEmpty()) {
            menu.getItems().add(new SeparatorMenuItem());
        }
        menu.getItems().addAll(more);
        return menu;
    }

    private MenuItem item(final String said, final Runnable done) {
        final MenuItem item = new MenuItem(said);
        item.setOnAction(chosen -> done.run());
        return item;
    }

    /** Where a window torn off is put: a little in from the main one's corner, and from any other put there before. */
    private Stand free() {
        int off = OFF;
        while (true) {
            final Stand stand = new Stand((int) main.getX() + off, (int) main.getY() + off, WIDTH, HEIGHT);
            if (opened.stream().skip(1).noneMatch(open -> open.stand().x() == stand.x() && open.stand().y() == stand
                    .y())) {
                return stand;
            }
            off += OFF;
        }
    }
}
