package com.example.fxsuite.vulkan.bench;

import javafx.application.Platform;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.Slider;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Locale;

/**
 * A place's dials as a part of any JavaFX window: a slider for each, or a list of its steps.
 *
 * @param dials the dials
 */
public record DialBoard(List<Dial> dials) {

    private static final double GAP = 5;

    public DialBoard {
        dials = List.copyOf(dials);
    }

    /**
     * A slider for each dial, under its name and what it now is, setting the dial as it is moved; or, for a dial
     * with named steps, a list of them to choose from. To be called on JavaFX's thread.
     */
    public VBox shown() {
        final VBox sliders = new VBox(GAP);
        for (final Dial dial : dials) {
            if (!dial.steps().isEmpty()) {
                sliders.getChildren().addAll(new Label(dial.name()), stepped(dial));
                continue;
            }
            final Label said = new Label(String.format(Locale.ENGLISH, "%s: %.0f", dial.name(), dial.value()));
            final Slider slider = new Slider(dial.least(), dial.most(), dial.value());
            slider.valueProperty().addListener((moved, was, now) -> {
                dial.set(now.doubleValue());
                said.setText(String.format(Locale.ENGLISH, "%s: %.0f", dial.name(), dial.value()));
            });
            sliders.getChildren().addAll(said, slider);
        }
        return sliders;
    }

    /**
     * A list of a dial's named steps to choose one from, setting the dial to the one chosen. Where the dial asks,
     * each choosing is told to it as an asking and the list then goes back to saying nothing, so the same one can be
     * chosen again.
     */
    private ComboBox<String> stepped(final Dial dial) {
        final ComboBox<String> chosen = new ComboBox<>();
        chosen.getItems().addAll(dial.steps());
        chosen.setMaxWidth(Double.MAX_VALUE);
        if (!dial.asking()) {
            chosen.getSelectionModel().select(dial.step());
            chosen.setOnAction(set -> dial.set(chosen.getSelectionModel().getSelectedIndex()));
            return chosen;
        }
        chosen.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(final String item, final boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "choose one" : item);
            }
        });
        chosen.setOnAction(set -> {
            final int step = chosen.getSelectionModel().getSelectedIndex();
            if (step >= 0) {
                dial.chosen(step);
                Platform.runLater(() -> chosen.getSelectionModel().clearSelection());
            }
        });
        return chosen;
    }
}
