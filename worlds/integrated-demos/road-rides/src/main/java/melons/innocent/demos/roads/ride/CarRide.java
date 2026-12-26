package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.Walk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import java.io.IOException;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import javafx.application.Platform;
import melons.innocent.core.driving.four.Gripped;
import melons.innocent.driving.guidance.Fix;
import melons.innocent.driving.map.MapWindow;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.Composed;
import melons.innocent.grounds.works.WorksPlace;

/**
 * A way over a base's roads driven in the GLM car, moved by the car's engine (the core's balance of forces), over the
 * base as its walk has it; the roads' map in a window beside it, unless it is filmed or {@code -Dmap=false}. It is
 * heard, its engine and its turbocharger where it has one ({@link CarDriven}). The car keeps to the road's line from
 * end to end, within its edges: it takes no fork of its own.
 *
 * @param base  the base
 * @param road  the way over its roads
 * @param title what the map's window is called
 */
public record CarRide(Base base, Ridable road, String title) {

    public void driven() throws IOException {
        final AtomicReference<Optional<Fix>> last = new AtomicReference<>(Optional.empty());
        final Composed composed = new Composed(base);
        final InScene setting = new InScene(composed.scene(), false);
        final Cars cars = new Cars(new CarRiding(road), now -> last.set(Optional.of(fix(now))), base.over().apply(
                new Underneath(setting, -30_000)));
        final Walk walk = new Walk(base.title() + ", driven", (card, look) -> new WorksPlace(card, look, composed,
                setting, Optional.empty(), Optional.of(base.said()), base.called()), cars);
        if (!System.getProperty("bench.film", "").isBlank() || "false".equals(System.getProperty("map"))) {
            walk.run();
            return;
        }
        final MapWindow map = new MapWindow(road.map(), title, last::get);
        Platform.setImplicitExit(false);
        Platform.startup(map::shown);
        try {
            walk.beside().run();
        } finally {
            Platform.runLater(() -> {
                map.hidden();
                Platform.exit();
            });
        }
    }

    private Fix fix(final Gripped now) {
        return new Fix(now.going().at().across(), now.going().at().along(), now.going().at().up() + road.datum(), now
                .going().heading());
    }
}
