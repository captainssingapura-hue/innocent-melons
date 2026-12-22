package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.Walk;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import melons.innocent.figures.walked.Picked;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.Composed;
import melons.innocent.grounds.works.WorksPlace;

/**
 * A way over a base's roads with a figure, the GLM motorcycle, the large SUV and the retro saloon on it at once, in
 * one window and one run ({@link Everyone}): the figure walks up to a machine and takes it with T, and gets out of it
 * with T at a stand. Over the base as its walk has it, the figure gone about in its scene by the map's own walk
 * engines; the motorcycle's rider covered as the walk's window says ({@link Cover}). No map window beside it.
 *
 * @param base the base
 * @param road the way over its roads
 */
public record AllInOne(Base base, Ridable road) {

    /** The run, in a window, until it is closed or ends of itself. */
    public void run() throws IOException {
        final Composed composed = new Composed(base);
        final InScene setting = new InScene(composed.scene(), false);
        final Engines engines = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        final Cover cover = new Cover();
        final Everyone everyone = new Everyone(new Riding(road), new Aboard(cover), base.over().apply(new Underneath(
                setting, -30_000)), setting, engines, new Picked(System.getProperty("figure", "bot")).flier());
        new Walk(base.title() + ", a figure and three machines", (card, look) -> new Dialled(new WorksPlace(card, look,
                composed, setting, Optional.of(engines), Optional.of(base.said()), base.called()), cover.dials()),
                everyone).run();
    }
}
