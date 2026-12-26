package com.example.fxsuite.life.body.vulkan.soft;

import com.example.fxsuite.avatar.bench.kit.Bus;
import com.example.fxsuite.avatar.bench.kit.Shell;
import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.LightBoard;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * The soft bench's JavaFX window, beside the card's, laid out by the engine's bench kit: on its left, the light; in
 * its middle, the region's bounds on sliders, how much of a muscle must be in it to be taken in, how big the cubes of
 * the elements are; whether the taken muscles' surfaces, their elements, the muscles held round them and the bones are
 * shown; what it takes in, listed by how deep each lies, and how much of the region
 * two muscles or more fill. It draws nothing: what is asked goes out on the bench's bus ({@link SoftAsked}), and what
 * is found comes back on it ({@link Listed}).
 */
public final class SoftConsole {

    private static final double WIDE = 720;
    private static final double TALL = 900;
    private static final double LIGHT_WIDE = 330;
    private static final double GAP = 8;

    private final Bus bus;
    private final Asked asked;
    private final SoftAsked first;
    private final LightBoard light;

    /** What the region takes in, said in words: in a line, and listed. */
    public record Listed(String said, String list) {
    }

    /** The region's muscles asked to be solved at rest, if {@code go}; else the solve stopped. */
    public record Solve(boolean go) {
    }

    /** How the solve goes, in words. */
    public record Solving(String said) {
    }

    /** A console on {@code bus}, its light asking {@code asked}, {@code first} asked to begin with. */
    public SoftConsole(final Bus bus, final Asked asked, final SoftAsked first) {
        this.bus = bus;
        this.asked = asked;
        this.first = first;
        this.light = new LightBoard(asked);
    }

    /** Shown, its top left corner {@code x} across the screen and {@code y} down. To be called on JavaFX's thread. */
    public void shown(final double x, final double y) {
        final RegionKnobs knobs = new RegionKnobs(first, bus::publish);
        final Label said = new Label();
        said.setWrapText(true);
        final TextArea list = new TextArea();
        list.setEditable(false);
        list.setPrefRowCount(20);
        bus.subscribe(Listed.class, l -> {
            said.setText(l.said());
            list.setText(l.list());
        }, Bus.SCREEN);
        final Button solve = new Button("Solve it at rest");
        final Button stop = new Button("Stop");
        solve.setOnAction(e -> bus.publish(new Solve(true)));
        stop.setOnAction(e -> bus.publish(new Solve(false)));
        final Label solving = new Label("Drawn in to lines, grown back with each kept from the others and the bones,"
                + " then let settle.");
        solving.setWrapText(true);
        bus.subscribe(Solving.class, s -> solving.setText(s.said()), Bus.SCREEN);
        final Shell shell = new Shell("The soft bench", bus);
        final VBox lit = new VBox(GAP, new Label("The light"), light.shown());
        lit.setPadding(new Insets(GAP));
        lit.setPrefWidth(LIGHT_WIDE);
        final VBox middle = new VBox(GAP, new Label("The region simulated soft, the body's frame"), knobs.bounds(),
                knobs.surfaces(), knobs.elements(), knobs.held(), knobs.bones(), said, knobs.onePiece(),
                new javafx.scene.layout.HBox(GAP, solve, stop), knobs.solved(), knobs.fascia(), solving,
                new Label("Taken in: how deep, the muscle, how much of it in the region"), list,
                shell.working(), shell.figures(), shell.problems());
        middle.setPadding(new Insets(GAP));
        final Stage stage = new Stage();
        stage.setX(x);
        stage.setY(y);
        stage.setOnCloseRequest(closing -> asked.stop());
        shell.barless().left(new ScrollPane(lit)).middle(new ScrollPane(middle)).show(stage, WIDE, TALL);
        bus.publish(first);
    }

    /** Told the moment the sky's clock has come to and where the sun and the moon stand. From any thread. */
    public void sky(final String said) {
        light.sky(said);
    }
}
