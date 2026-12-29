package melons.innocent.demos.roads.ride;

import com.example.fxsuite.taxonomy.Node;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.Panel;
import com.example.fxsuite.vulkan.bench.play.Step;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import melons.innocent.core.driving.Drive;
import melons.innocent.core.offroad.Rough;
import melons.innocent.core.offroad.Wheel;
import melons.innocent.physics.existences.Contacts;

/**
 * A car's control panel, in the console: what the car reads now; what can be asked of it, each as its key asks it; and
 * the tyres it is on, changed as it goes. Set from the console's thread and read by the car's steps, which tell it how
 * the car stands.
 */
final class Controls {

    /** The keys that what is asked for is had by too, in the order it is offered. */
    private static final String KEYS = "RBV";

    private final List<Node> tyres = List.of(new Contacts.OffRoadTyre(), new Contacts.RoadTyre(),
            new Contacts.WinterTyre());
    private final Dial asks = new Dial("The car", List.of("Set it upright (R)", "Back to the start (B)",
            "Change the view (V)"));
    private final Dial tyre = new Dial("Its tyres", List.of("off-road", "road", "winter"), 0);
    private final AtomicReference<Optional<Reads>> now = new AtomicReference<>(Optional.empty());
    private long done;
    private Stops stops = new Stops();

    /** How the car stands, what its engine does, and how it last stopped. */
    private record Reads(Rough car, Drive drive, Stops stops) {
    }

    /** It as a console shows it. */
    Panel panel() {
        return new Panel(List.of(asks, tyre), this::reads);
    }

    /** What tyres it is on now. */
    Node tyre() {
        return tyres.get(tyre.step());
    }

    /** {@code step} with what has been asked for in the console since the last, as if its key were pressed. */
    Step with(final Step step) {
        final long asked = asks.asks();
        if (asked == done) {
            return step;
        }
        done = asked;
        final List<String> pressed = new ArrayList<>(step.pressed());
        pressed.add(String.valueOf(KEYS.charAt(asks.step())));
        return new Step(step.held(), pressed, step.turn(), step.tilt(), step.flies(), step.circling(), step.scrolled(),
                step.behind());
    }

    /** Told how the car stands after a step. */
    void told(final Rough car, final Drive drive) {
        stops = stops.stepped(car);
        now.set(Optional.of(new Reads(car, drive, stops)));
    }

    private List<String> reads() {
        return now.get().map(this::said).orElse(List.of("Not driven yet"));
    }

    private List<String> said(final Reads reads) {
        final Rough car = reads.car();
        final List<Wheel> down = car.wheels().stream().filter(Wheel::stands).toList();
        return List.of(
                String.format(Locale.ROOT, "%.0f km/h, gear %s, %.0f rpm", car.moves().goes().length() * 3.6, car
                        .asked().drive() < 0 ? "R" : reads.drive().gear(), reads.drive().rpm()),
                String.format(Locale.ROOT, "%d of %d wheels down, %d sliding", down.size(), car.wheels().size(), down
                        .stream().filter(wheel -> wheel.slides() > 1).count()),
                String.format(Locale.ROOT, "Tyres hold %.0f%% of what they do on dry asphalt", 100 * down.stream()
                        .mapToDouble(wheel -> wheel.hold().grip()).average().orElse(0)),
                reads.stops().said());
    }
}
