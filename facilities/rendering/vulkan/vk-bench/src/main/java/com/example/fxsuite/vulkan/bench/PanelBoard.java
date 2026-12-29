package com.example.fxsuite.vulkan.bench;

import java.util.List;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

/**
 * A panel as a part of any JavaFX window: what is read, over a button for each thing that can be asked for, over what
 * can be set. On JavaFX's thread.
 */
public final class PanelBoard {

    private static final double GAP = 8;

    private final Panel panel;
    private final Label reads = new Label();

    /** Of {@code panel}. */
    public PanelBoard(final Panel panel) {
        this.panel = panel;
        reads.setWrapText(true);
        reads.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-size: 14px;");
        told();
    }

    /** What is seen of it. */
    public Node node() {
        final VBox all = new VBox(GAP, reads);
        panel.dials().stream().filter(Dial::asking).forEach(dial -> all.getChildren().add(buttons(dial)));
        all.getChildren().add(new DialBoard(panel.dials().stream().filter(dial -> !dial.asking()).toList()).shown());
        return all;
    }

    private FlowPane buttons(final Dial dial) {
        final FlowPane row = new FlowPane(GAP, GAP);
        final List<String> steps = dial.steps();
        for (int step = 0; step < steps.size(); step++) {
            final int asked = step;
            final Button button = new Button(steps.get(step));
            // the keys drive in the card's window, and are to be no button's here
            button.setFocusTraversable(false);
            button.setOnAction(pressed -> dial.chosen(asked));
            row.getChildren().add(button);
        }
        return row;
    }

    /** What is read shown as it is now. */
    public void told() {
        reads.setText(String.join("\n", panel.reads().get()));
    }
}
