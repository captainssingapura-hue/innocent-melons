package melons.innocent.demos.roads.ride;

import melons.innocent.core.motion.Spot;
import melons.innocent.driving.guidance.Fix;
import melons.innocent.driving.map.MapWindow;
import melons.innocent.grounds.works.Window;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

/**
 * A road's map in a window beside a ride of it, with the machine where it was last said to be. The machine tells it of
 * itself, so what a walk tells a window beside it, of its figure, it does not take.
 */
final class MapBeside implements Window {

    private final AtomicReference<Optional<Fix>> last = new AtomicReference<>(Optional.empty());
    private final MapWindow map;

    /** The map of {@code road}, its window called {@code title}. */
    MapBeside(final Ridable road, final String title) {
        this.map = new MapWindow(road.map(), title, last::get);
    }

    /** Told where the machine is. From any thread. */
    void at(final Fix now) {
        last.set(Optional.of(now));
    }

    /** This, to be open beside a ride: or nothing, where the ride is filmed or {@code -Dmap=false} says so. */
    Optional<Window> beside() {
        return System.getProperty("bench.film", "").isBlank() && !"false".equals(System.getProperty("map")) ? Optional
                .of(this) : Optional.empty();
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
        // it goes by the machine: see above
    }
}
