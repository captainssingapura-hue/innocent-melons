package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.Walk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import java.io.IOException;
import java.util.Optional;
import java.util.Set;
import melons.innocent.core.driving.balance.Balanced;
import melons.innocent.driving.guidance.Fix;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.Composed;
import melons.innocent.grounds.works.Outing;
import melons.innocent.grounds.works.WorksPlace;

/**
 * A way over a base's roads ridden on the GLM motorcycle, over the base as its walk has it, a robot riding it unless
 * {@code -Dride.bare=true} ({@link Aboard}), its cover set in the walk's window ({@link Cover}); the roads' map in a
 * window beside it, unless it is filmed or {@code -Dmap=false}. Its engine is heard from the speakers, unless
 * {@code -Dride.sound=false}, and a film of it has its sound; {@code -Dsound.tuning=cinematic} mixes it as a film
 * would.
 *
 * <p>Its camera is the walks' own, following the rider: the arrows look round it, C puts the camera behind again,
 * the mouse tilts it and the wheel brings it nearer or further; V is the view from the rider's own eyes.
 *
 * @param base  the base
 * @param road  the way over its roads
 * @param title what the map's window is called
 */
public record RoadRide(Base base, Ridable road, String title) {

    public void ridden() throws IOException {
        outing().run();
    }

    /** It made ready to go. */
    public Outing outing() {
        final MapBeside map = new MapBeside(road, title);
        final Composed composed = new Composed(base);
        final InScene setting = new InScene(composed.scene(), false);
        final Set<String> bears = composed.bears();
        final Cover cover = new Cover();
        final Rides rides = new Rides(new Riding(road), new Aboard(cover), now -> map.at(fix(now)),
                base.over().apply(new Underneath(setting, -30_000)), new InItsWay(setting::scene, name -> !bears.contains(name)));
        final Walk walk = new Walk(base.title() + ", ridden", (card, look) -> new Dialled(new WorksPlace(card, look,
                composed, setting, Optional.empty(), Optional.of(base.said()), base.called()), cover.dials()), rides);
        return new Outing(walk, map.beside());
    }

    private Fix fix(final Balanced now) {
        return new Fix(now.going().at().across(), now.going().at().along(), now.going().at().up() + road.datum(), now
                .going().heading());
    }
}
