package melons.innocent.grounds.works;

import com.example.fxsuite.vulkan.bench.Roamer;
import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.bench.Walk;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.flight.Flying;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import javafx.application.Platform;
import melons.innocent.figures.walked.Picked;
import melons.innocent.testkit.Stepping;
import melons.innocent.testkit.umbrella.AtWork;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.function.UnaryOperator;

/**
 * The walk over a base: its land with whatever is composed on it, each building on its groundwork, as one scene
 * gone about on foot and on the wing; the land's edge and its peaks' signs in the walk's window. Every map is opened by
 * this and by nothing of its own. Its figure is the walks' bot unless {@code -Dfigure=shelled} or {@code framed}
 * says one of the Life unit's robots, walking by a simple gait whose feet are not planted.
 */
public record BaseWalk(Base base) {

    public void walked() throws IOException {
        walk(roamer -> roamer).run();
    }

    /** With {@code window} open beside it, told where the figure is; unless it is filmed, which has no windows. */
    public void walked(final Window window) throws IOException {
        if (!System.getProperty("bench.film", "").isBlank()) {
            walked();
            return;
        }
        final Walk walk = walk(roamer -> new Stepping(roamer, new Telling(window)::stepped));
        Platform.setImplicitExit(false);
        Platform.startup(window::shown);
        try {
            walk.beside().run();
        } finally {
            Platform.runLater(() -> {
                window.hidden();
                Platform.exit();
            });
        }
    }

    /** Tells a window where the figure is: each step, but how high what is under it is only every few. */
    private static final class Telling {

        /** How many steps go by from one look at what is under the figure to the next: a look takes a while. */
        private static final int EVERY = 12;

        private final Window window;
        private int steps;
        private double on;

        Telling(final Window window) {
            this.window = window;
        }

        void stepped(final Step step, final Roaming going) {
            if (steps++ % EVERY == 0) {
                on = going.foot(1).y();
            }
            going.motion().ifPresent(motion -> window.told(motion.at(), on, going.yaw(1)));
        }
    }

    private Walk walk(final UnaryOperator<Roamer> with) {
        final Composed composed = new Composed(base);
        final InScene setting = new InScene(composed.scene(), false);
        final Engines walking = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        final Roamer roamer = with.apply(new AtWork(setting, walking, scene -> { }).told(new Flying(base.over().apply(
                new Underneath(setting, -30_000)), base.start(), new KeptOut(setting), walking,
                new Picked(System.getProperty("figure", "bot")).flier())));
        return new Walk(base.title(), (card, look) -> new WorksPlace(card, look, composed, setting, Optional.of(
                walking), Optional.of(base.said()), base.called()), roamer);
    }
}
