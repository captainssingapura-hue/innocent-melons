package melons.innocent.driving.navigator;

import melons.innocent.road.tiles.Roads;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

/**
 * The line a car is led along, for whoever asks, on any thread: worked out on a thread of its own each time the route
 * is another; nothing meanwhile, and nothing where there is no route.
 */
final class Led {

    private final Roads roads;
    private final AtomicReference<Optional<Lead>> lead = new AtomicReference<>(Optional.empty());
    private volatile Optional<Route> route = Optional.empty();
    private Leads leads;

    Led(final Roads roads) {
        this.roads = roads;
    }

    /** It is to be along {@code along}, set out on in {@code lane}. To be called by one thread, as often as it likes.
     */
    void along(final Optional<Route> along, final int lane) {
        if (!along.equals(route)) {
            route = along;
            lead.set(Optional.empty());
            along.ifPresent(one -> Thread.ofPlatform().daemon().name("navigator line").start(() -> worked(one, lane)));
        }
    }

    /** The line, if there is one yet. */
    Optional<Lead> lead() {
        return lead.get();
    }

    /** {@code along} worked out, and told, if it is still what is asked for. */
    private synchronized void worked(final Route along, final int lane) {
        if (leads == null) {
            leads = new Leads(roads);
        }
        final Lead made = leads.of(along, lane);
        if (route.filter(along::equals).isPresent()) {
            lead.set(Optional.of(made));
        }
    }
}
