package melons.innocent.driving.navigator;

import melons.innocent.road.tiles.Roads;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

/**
 * A window with a map of the roads a car is driven on, and the car on it: the roads as they are driven, the one it is
 * on in its own colour, going by under it; and in words, which road that is, how far along it, in which lane and how
 * high. The wheel brings the map nearer and takes it further off, dragging it looks elsewhere, and clicking it twice
 * goes back to the car. It turns as the car does, or keeps north up. In a corner, all of the roads, and where on them.
 * Clicking a road with the right button leads the car there: the way drawn over the roads, and over the map what to
 * do next, how far ahead, and how far and how long there is still to go; a new way, if the car leaves it.
 *
 * <p>It may be made on any thread, before JavaFX has begun.
 */
public final class Navigator {

    private final Roads roads;
    private final Supplier<Optional<Fix>> car;
    private final String place;
    private final Optional<Place> to;
    private final AtomicReference<MapWindow> window = new AtomicReference<>();
    private final Led led;

    /**
     * A map of {@code roads}, told where the car is by {@code car}, which is asked on JavaFX's thread; {@code place}
     * the name a run calls their place by, to be told to start where the car is; led {@code to} a place from the start,
     * if one is said.
     */
    public Navigator(final Roads roads, final Supplier<Optional<Fix>> car, final String place,
                     final Optional<Place> to) {
        this.roads = roads;
        this.car = car;
        this.place = place;
        this.to = to;
        this.led = new Led(roads);
    }

    /** The line the car is led along over the ground, if it is led anywhere. From any thread. */
    public Optional<Lead> lead() {
        return led.lead();
    }

    /** It opened. To be called on JavaFX's thread. */
    public void shown() {
        hidden();
        final MapWindow opened = new MapWindow(roads, car, new Called(roads.layout(), place), new Seated(),
                led, to);
        window.set(opened);
        opened.shown();
    }

    /** It closed, if it is open. To be called on JavaFX's thread. */
    public void hidden() {
        Optional.ofNullable(window.getAndSet(null)).ifPresent(MapWindow::hidden);
        led.along(Optional.empty(), 0);
    }
}
