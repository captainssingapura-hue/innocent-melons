package melons.innocent.demos.aotai.ride;

import com.example.fxsuite.vulkan.bench.Walk;
import java.io.IOException;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import javafx.application.Platform;
import melons.innocent.demos.aotai.road.AoTaiRoadBase;
import melons.innocent.driving.guidance.Fix;
import melons.innocent.driving.map.MapWindow;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.Composed;
import melons.innocent.grounds.works.WorksPlace;
import melons.innocent.maps.aotai.road.RidgeRoads;
import melons.innocent.road.sections.MapWorks;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.Underneath;

/**
 * The Ao-Tai road ridden on the GLM motorcycle, over the road's own base as its walk has it, a robot riding it unless
 * {@code -Dride.bare=true} ({@link Aboard}), its cover set in the walk's window ({@link Cover}); the road's map in a
 * window beside it, unless it is filmed or {@code -Dmap=false}. Its engine is heard from the speakers, unless
 * {@code -Dride.sound=false}, and a film of it has its sound; {@code -Dsound.tuning=cinematic} mixes it as a film
 * would. The walk and the flight of the map are its own main's, left as they are.
 *
 * <p>Its camera is the walks' own, following the rider: the arrows look round it, C puts the camera behind again,
 * the mouse tilts it and the wheel brings it nearer or further; V is the view from the rider's own eyes. The ride's
 * keys are as they were, so a kept ride plays back as it was ridden.
 */
public final class AoTaiRide {

    private AoTaiRide() {
    }

    public static void main(final String[] args) throws IOException {
        final Base base = new AoTaiRoadBase().base();
        final double datum = base.called().datum();
        final AtomicReference<Optional<Fix>> last = new AtomicReference<>(Optional.empty());
        final Composed composed = new Composed(base);
        final InScene setting = new InScene(composed.scene(), false);
        final Cover cover = new Cover();
        final Aboard aboard = new Aboard(cover);
        final Rides rides = new Rides(new Riding(datum), aboard, now -> last.set(Optional.of(new Fix(now.going().at()
                .across(), now.going().at().along(), now.going().at().up() + datum, now.going().heading()))),
                base.over().apply(new Underneath(setting, -30_000)));
        final Walk walk = new Walk(base.title() + ", ridden", (card, look) -> new Dialled(new WorksPlace(card, look,
                composed, setting, Optional.empty(), Optional.of(base.said()), base.called()), cover.dials()), rides);
        if (!System.getProperty("bench.film", "").isBlank() || "false".equals(System.getProperty("map"))) {
            walk.run();
            return;
        }
        final MapWindow map = new MapWindow(new MapWorks(new RidgeRoads().map()), "The Ao-Tai road", last::get);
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
}
