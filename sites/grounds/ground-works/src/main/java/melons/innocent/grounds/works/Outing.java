package melons.innocent.grounds.works;

import com.example.fxsuite.vulkan.bench.Walk;
import javafx.application.Platform;

import java.io.IOException;
import java.util.Optional;

/**
 * A walk or a ride made ready to go, and what is open beside it while it does: for a program of its own to run, or for
 * whoever has a console open already to have told there.
 *
 * @param walk   it, not yet begun
 * @param beside a map of it, say, in a window of its own; none, where it has none
 */
public record Outing(Walk walk, Optional<Window> beside) {

    /** One with nothing beside it. */
    public Outing(final Walk walk) {
        this(walk, Optional.empty());
    }

    /** It run as a program of its own, until it ends: with a window beside, JavaFX begun for that and ended after. */
    public void run() throws IOException {
        if (beside.isEmpty()) {
            walk.run();
            return;
        }
        final Window window = beside.get();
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
}
