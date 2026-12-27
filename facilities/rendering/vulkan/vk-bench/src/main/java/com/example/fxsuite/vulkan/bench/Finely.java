package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.vulkan.device.Pixels;
import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.HBox;
import javafx.util.StringConverter;

import java.util.Arrays;
import java.util.List;

/**
 * What sets on how many pixels the card's window is drawn, as a part of the light's board: a choice, asked of {@link
 * Asked} and answered from the next frame on.
 */
final class Finely {

    private static final double GAP = 10;

    private final Asked asked;

    Finely(final Asked asked) {
        this.asked = asked;
    }

    /** The choice, made. To be called on JavaFX's thread. */
    List<Node> shown(final Pixels now) {
        final ChoiceBox<Pixels> most = new ChoiceBox<>(FXCollections.observableArrayList(Pixels.values()));
        most.setConverter(new StringConverter<>() {
            @Override
            public String toString(final Pixels one) {
                return one == null ? "" : one == Pixels.WHOLE ? "every pixel of the window" : one.word();
            }

            @Override
            public Pixels fromString(final String said) {
                return Arrays.stream(Pixels.values()).filter(one -> toString(one).equals(said)).findFirst()
                        .orElse(null);
            }
        });
        most.setValue(now);
        most.setOnAction(chosen -> asked.pixels(most.getValue()));
        return List.of(new HBox(GAP, new Label("Drawn at"), most), new Separator());
    }
}
