package melons.innocent.workspace.view;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/**
 * The buttons that keep a workspace's layout, forget it, and go back to the usual one, and what came of the last one
 * pressed. On JavaFX's thread.
 */
public final class LayoutBar {

    private static final double GAP = 8;

    private final Label said = new Label();

    /** What is seen of it, its buttons doing these: each says what came of it ({@link #said}). */
    public Node node(final Runnable keep, final Runnable forget, final Runnable usual) {
        final Region between = new Region();
        HBox.setHgrow(between, Priority.ALWAYS);
        return new HBox(GAP, said, between, button("Keep this layout", keep), button("Forget it", forget), button(
                "Usual layout", usual));
    }

    /** What came of a button, said beside them. */
    public void said(final String what) {
        said.setText(what);
    }

    private Button button(final String called, final Runnable done) {
        final Button button = new Button(called);
        button.setOnAction(pressed -> done.run());
        button.setMinWidth(Region.USE_PREF_SIZE);
        return button;
    }
}
