package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.vulkan.render.Lighting;
import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.Slider;
import javafx.scene.layout.HBox;
import javafx.util.StringConverter;

import java.util.List;
import java.util.Locale;

/**
 * What sets how bright the card draws, as a part of the light's board: a box to tick for true brightness, the light
 * in candelas a square metre and brought to the screen as a photograph is; and, with it, by how many stops the
 * meter's exposure is opened up or stopped down, whether the exposure follows what is in view, and how much glow
 * is laid round what is bright; and how lights said by things light what is near them ({@link Lighting}). Each is
 * asked of {@link Asked}; nothing is built again for any of them.
 */
final class Brightened {

    private static final double STOPS = 4;
    private static final double GAP = 10;
    /** The most glow there is to ask for, as a share. */
    private static final double MOST = 0.2;
    private static final double PERCENT = 100;

    private final Asked asked;

    Brightened(final Asked asked) {
        this.asked = asked;
    }

    /** The box, the two sliders and what they say, made. To be called on JavaFX's thread. */
    List<Node> shown() {
        final Asked.Brightness now = asked.brightness();
        final CheckBox truly = new CheckBox("True brightness");
        truly.setSelected(now.truly());
        final CheckBox follows = new CheckBox("Exposure follows the view");
        follows.setSelected(now.follows());
        final Slider stops = new Slider(-STOPS, STOPS, now.stops());
        final Slider glow = new Slider(0, MOST * PERCENT, now.glow() * PERCENT);
        final Label exposure = new Label();
        final Label glowing = new Label();
        final Runnable told = () -> {
            asked.brightness(new Asked.Brightness(true, truly.isSelected(), stops.getValue(),
                    glow.getValue() / PERCENT, follows.isSelected()));
            exposure.setText(String.format(Locale.ENGLISH, "Exposure, stops: %+.1f", stops.getValue()));
            glowing.setText(String.format(Locale.ENGLISH, "Glow: %.0f%%", glow.getValue()));
        };
        told.run();
        truly.setOnAction(ticked -> told.run());
        follows.setOnAction(ticked -> told.run());
        stops.valueProperty().addListener((moved, was, is) -> told.run());
        glow.valueProperty().addListener((moved, was, is) -> told.run());
        final ChoiceBox<Lighting> lights = lights();
        for (final Node idle : List.of(follows, stops, glow, exposure, glowing, lights)) {
            idle.disableProperty().bind(truly.selectedProperty().not());
        }
        final CheckBox spread = new CheckBox("Skin's light spread under it");
        spread.setSelected(asked.spread());
        spread.setOnAction(ticked -> asked.spread(spread.isSelected()));
        return List.of(truly, follows, spread, exposure, stops, glowing, glow,
                new HBox(GAP, new Label("Lights"), lights),
                new Separator());
    }

    /** The choice of how lights light what is near them: the way last asked for. */
    private ChoiceBox<Lighting> lights() {
        final ChoiceBox<Lighting> by = new ChoiceBox<>(FXCollections.observableArrayList(Lighting.values()));
        by.setConverter(new StringConverter<>() {
            @Override
            public String toString(final Lighting way) {
                return way == null ? "" : way.said();
            }

            @Override
            public Lighting fromString(final String said) {
                return java.util.Arrays.stream(Lighting.values()).filter(way -> way.said().equals(said)).findFirst()
                        .orElse(null);
            }
        });
        by.setValue(asked.lighting());
        by.setOnAction(chosen -> asked.lighting(by.getValue()));
        return by;
    }
}
