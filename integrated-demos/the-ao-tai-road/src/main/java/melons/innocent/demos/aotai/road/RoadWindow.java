package melons.innocent.demos.aotai.road;

import melons.innocent.core.motion.Spot;
import melons.innocent.driving.guidance.Fix;
import melons.innocent.driving.map.MapWindow;
import melons.innocent.grounds.works.Window;
import melons.innocent.maps.aotai.road.RidgeRoads;
import melons.innocent.road.sections.MapWorks;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

/** The road's own map in a window, with whoever walks or flies over the ridge on it, and led along the road. */
final class RoadWindow implements Window {

    private final double datum;
    private final AtomicReference<Optional<Fix>> last = new AtomicReference<>(Optional.empty());
    private final MapWindow map = new MapWindow(new MapWorks(new RidgeRoads().map()), "The Ao-Tai road", last::get);

    /** On a land whose height of nothing is so many centimetres over the sea, from which the road's are told. */
    RoadWindow(final double datum) {
        this.datum = datum;
    }

    @Override
    public void shown() {
        map.shown();
    }

    @Override
    public void hidden() {
        map.hidden();
    }

    @Override
    public void told(final Spot feet, final double on, final double yaw) {
        last.set(Optional.of(new Fix(feet.across(), feet.along(), on + datum, yaw)));
    }
}
