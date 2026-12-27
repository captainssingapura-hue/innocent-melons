package melons.innocent.workspace.view;

import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.SplitPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import melons.innocent.workspace.model.Pane;
import melons.innocent.workspace.model.Room;
import melons.innocent.workspace.model.Split;

import java.util.List;
import java.util.function.Function;

/**
 * A window's room as JavaFX shows it: a split as two parts with a bar between them, a pane as a row of tabs that may be
 * dragged into another order. What is done to it at the mouse is told to {@code told}, by the number of the split or of
 * the pane it is done to.
 */
final class Drawn {

    /** Told what is done to a room at the mouse, which shows it already. */
    interface Told {

        /** The bar of the split numbered {@code split} moved, its first part now having {@code share} of it. */
        void shared(int split, double share);

        /** {@code tab} chosen to be shown in its pane. */
        void chosen(String tab);

        /** The tabs of the pane numbered {@code pane} now in this {@code order}. */
        void ordered(int pane, List<String> order);
    }

    private final Function<String, Tab> tabs;
    private final Told told;
    private int splits;
    private int panes;

    /** One that takes the tab of a name from {@code tabs}. */
    Drawn(final Function<String, Tab> tabs, final Told told) {
        this.tabs = tabs;
        this.told = told;
    }

    /** {@code room}, shown. To be asked once of each. */
    Node node(final Room room) {
        return switch (room) {
            case Split split -> split(split);
            case Pane pane -> pane(pane);
        };
    }

    private Node split(final Split split) {
        final int number = splits++;
        final SplitPane shown = new SplitPane(node(split.first()), node(split.second()));
        shown.setOrientation(split.across() ? Orientation.HORIZONTAL : Orientation.VERTICAL);
        shown.setDividerPositions(split.share());
        shown.getDividers().getFirst().positionProperty().addListener((bar, was, now) -> told.shared(number, now
                .doubleValue()));
        return shown;
    }

    private Node pane(final Pane pane) {
        final int number = panes++;
        final TabPane shown = new TabPane();
        // no part of a split keeps the bar from being moved as far as it likes
        shown.setMinSize(0, 0);
        shown.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        shown.setTabDragPolicy(TabPane.TabDragPolicy.REORDER);
        pane.tabs().forEach(tab -> shown.getTabs().add(tabs.apply(tab)));
        shown.getSelectionModel().select(pane.shown());
        shown.getSelectionModel().selectedItemProperty().addListener((chosen, was, now) -> {
            if (now != null) {
                told.chosen(now.getText());
            }
        });
        shown.getTabs().addListener((javafx.collections.ListChangeListener<Tab>) change -> told.ordered(number, shown
                .getTabs().stream().map(Tab::getText).toList()));
        return shown;
    }
}
