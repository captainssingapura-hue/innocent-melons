package melons.innocent.demos.roads;

import melons.innocent.core.motion.Spot;
import melons.innocent.driving.guidance.Fix;
import melons.innocent.driving.map.MapWindow;
import melons.innocent.grounds.works.Window;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.RoadMap;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

/** The roads' own map in a window, with whoever walks or flies over a base on it, and led along them. */
final class RoadWindow implements Window {

    private final double datum;
    private final AtomicReference<Optional<Fix>> last = new AtomicReference<>(Optional.empty());
    private final MapWindow map;

    /** On a land whose height of nothing is so many centimetres over what the roads' heights are told from. */
    RoadWindow(final RoadMap roads, final String title, final double datum) {
        this.datum = datum;
        this.map = new MapWindow(new MapWorks(roads), title, last::get);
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
