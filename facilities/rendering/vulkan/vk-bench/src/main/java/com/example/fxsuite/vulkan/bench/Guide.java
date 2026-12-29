package com.example.fxsuite.vulkan.bench;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

/**
 * A JavaFX window beside the window the card draws to, saying what is being shown: which card is drawing, how long
 * a frame takes, how much memory is held on the card and what the place says of itself, and a few lines on what the
 * keys and the mouse do in the card's window. A tick box logs what it is told as it is told, a line each time, to the
 * run's own output and, where {@code -Dbench.log=} names a file, to the end of that file; {@code -Dbench.log=true}
 * begins with it ticked. Between them it sets the
 * light: shadows or none, and the sky by hand or by the almanac and the clock ({@link LightBoard}). Closing it asks
 * for everything to stop.
 */
public final class Guide {

    private static final double WIDTH = 340;
    private static final double GAP = 10;
    private static final double LINE = 22;
    /** How many lines' room what can be set here takes, over the lines it only says. */
    private static final int SET = 37;
    /** How many lines' room a dial takes. */
    private static final int DIALLED = 3;
    /** The tallest the window is made, and the room its scroll bar takes. */
    private static final double TALLEST = 860;
    private static final double SCROLLED = 24;

    private final Asked asked;
    private final String card;
    private final List<String> lines;
    private final List<Dial> dials;
    private final Panel panel;
    private final LightBoard light;
    /** What whoever moves reads, once the window is shown and where there is any. */
    private final AtomicReference<PanelBoard> board = new AtomicReference<>();
    /** Where a frame's time is shown, once the window is: nothing of JavaFX's is made before JavaFX has begun. */
    private final AtomicReference<Label> taken = new AtomicReference<>();
    /** Its window, while it is shown. */
    private final AtomicReference<Stage> window = new AtomicReference<>();

    /** A guide saying {@code lines}, for what is drawn on the card called {@code card}. */
    public Guide(final Asked asked, final String card, final List<String> lines) {
        this(asked, card, lines, List.of());
    }

    /** The same, with a slider for each of {@code dials}, the place's figures that may be set while walking. */
    public Guide(final Asked asked, final String card, final List<String> lines, final List<Dial> dials) {
        this(asked, card, lines, dials, new Panel());
    }

    /** One for a walk, with all there is to tell and to set of it. */
    Guide(final Console.Subject subject) {
        this(subject.asked(), subject.card(), subject.keys(), subject.dials(), subject.panel());
    }

    private Guide(final Asked asked, final String card, final List<String> lines, final List<Dial> dials,
                  final Panel panel) {
        this.dials = List.copyOf(dials);
        this.panel = panel;
        this.asked = asked;
        this.card = card;
        this.lines = List.copyOf(lines);
        this.light = new LightBoard(asked);
    }

    /** Shown, its top left corner {@code x} across the screen and {@code y} down. To be called on JavaFX's thread. */
    public void shown(final double x, final double y) {
        shown(Optional.empty(), x, y);
    }

    /** Shown where {@code arranged} puts a console, with its two buttons. To be called on JavaFX's thread. */
    public void shown(final Arranged arranged) {
        shown(Optional.of(arranged), 0, 0);
    }

    private void shown(final Optional<Arranged> arranged, final double x, final double y) {
        final Stage stage = new Stage();
        final Label time = new Label("A frame: not drawn yet");
        taken.set(time);
        final CheckBox logged = new CheckBox("Log these, a line each time they are told");
        logged.setSelected(asked.logged());
        logged.setOnAction(set -> asked.logged(logged.isSelected()));
        final CheckBox steady = new CheckBox("From its own eyes (V): a steady view, not moving as the head does");
        steady.setSelected(asked.steady());
        steady.setOnAction(set -> asked.steadied(steady.isSelected()));
        time.setWrapText(true);
        final VBox all = new VBox(GAP, new Label("Drawn on: " + card), time, logged, steady, new DialBoard(dials)
                .shown(), light.shown(), new Separator(), new Label(String.join("\n", lines)));
        all.setPadding(new Insets(GAP));
        if (!panel.empty()) {
            board.set(new PanelBoard(panel));
            all.getChildren().add(1, board.get().node());
        }
        arranged.ifPresent(spread -> all.getChildren().add(1, spread.bar()));
        stage.setTitle("The renderer's bench");
        // scrolled where it is taller than a screen has room for, as it is with several dials
        stage.setScene(new Scene(new ScrollPane(all), WIDTH + SCROLLED,
                Math.min(TALLEST, LINE * (lines.size() + SET + DIALLED * dials.size()))));
        stage.setX(x);
        stage.setY(y);
        arranged.ifPresent(spread -> spread.placed(stage));
        stage.setOnCloseRequest(closing -> asked.stop());
        stage.show();
        window.set(stage);
    }

    /** Taken away again, if it was shown. To be called on JavaFX's thread. */
    public void hidden() {
        Optional.ofNullable(window.getAndSet(null)).ifPresent(Stage::close);
    }

    /** Told the moment the sky's clock has come to and where the sun and the moon stand. From any thread. */
    public void sky(final String said) {
        light.sky(said);
    }

    /**
     * Told how long a frame takes, in thousandths of a second, and {@code more} of what is held, a line each: shown,
     * and logged where that is asked. From any thread.
     */
    public void told(final double millis, final List<String> more) {
        final List<String> lines = new ArrayList<>(List.of(
                String.format(Locale.ENGLISH, "A frame: %.1f ms (%.0f a second)", millis, 1000 / millis)));
        more.stream().filter(line -> !line.isBlank()).forEach(lines::add);
        final String said = String.join(System.lineSeparator(), lines);
        if (asked.logged()) {
            new Log().logged(lines);
        }
        Platform.runLater(() -> {
            Optional.ofNullable(taken.get()).ifPresent(time -> time.setText(said));
            Optional.ofNullable(board.get()).ifPresent(PanelBoard::told);
        });
    }
}
