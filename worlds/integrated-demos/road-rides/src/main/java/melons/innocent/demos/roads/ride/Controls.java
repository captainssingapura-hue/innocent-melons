package melons.innocent.demos.roads.ride;

import com.example.fxsuite.taxonomy.Node;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.Panel;
import com.example.fxsuite.vulkan.bench.play.Step;

import melons.innocent.core.driving.Drive;
import melons.innocent.core.offroad.Rough;
import melons.innocent.core.offroad.Wheel;
import melons.innocent.physics.existences.Contacts;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;

/**
 * A car's control panel, in the console: what the car reads now; what can be asked of it, each as its key asks it; and
 * the tyres it is on, changed as it goes. Set from the console's thread and read by the car's steps, which tell it how
 * the car stands.
 */
final class Controls {

    /** The keys that what is asked for is had by too, in the order it is offered. */
    private static final String KEYS = "RNB";
    /** What a step is told for another vehicle to be driven, its number after it. */
    private static final String VEHICLE = "VEHICLE-";
    /** And for it to be seen from elsewhere, that view's number after it. */
    private static final String VIEW = "VIEW-";

    private final List<Node> tyres = List.of(new Contacts.OffRoadTyre(), new Contacts.RoadTyre(),
            new Contacts.WinterTyre());
    private final Dial asks = new Dial("The car", List.of("Set it upright (R)",
            "To the nearest drivable spot (N)", "Back to the start (B)"));
    private final Dial views = new Dial("Seen (V for the next)", Stream.of(View.values()).map(View::said).toList());
    private final Dial tyre = new Dial("Its tyres", List.of("off-road", "road", "winter"), 0);
    private final AtomicReference<Optional<Reads>> now = new AtomicReference<>(Optional.empty());
    private final Garage garage;
    private final Optional<Dial> vehicle;
    private long done;
    private long viewed;
    private int driven;
    private Stops stops = new Stops();

    /** How the car stands, what its engine does, how it last stopped, where it is seen from, and its laps. */
    private record Reads(Rough car, Drive drive, Stops stops, View view, Optional<Laps> laps) {
    }

    /** Of the vehicle {@code garage} has driven to begin with, any other of its to be chosen. */
    Controls(final Garage garage) {
        this.garage = garage;
        this.vehicle = garage.dial();
        this.driven = vehicle.map(Dial::step).orElse(0);
    }

    /** It as a console shows it. */
    Panel panel() {
        return new Panel(Stream.concat(vehicle.stream(), Stream.of(asks, views, tyre)).toList(), this::reads);
    }

    /** What tyres it is on now. */
    Node tyre() {
        return tyres.get(tyre.step());
    }

    /** {@code step} with what has been asked for in the console since the last, as if its key were pressed. */
    Step with(final Step step) {
        final long asked = asks.asks();
        final long seen = views.asks();
        final int chosen = vehicle.map(Dial::step).orElse(driven);
        if (asked == done && seen == viewed && chosen == driven) {
            return step;
        }
        final List<String> pressed = new ArrayList<>(step.pressed());
        if (chosen != driven) {
            pressed.add(VEHICLE + chosen);
        }
        if (asked != done) {
            pressed.add(String.valueOf(KEYS.charAt(asks.step())));
        }
        if (seen != viewed) {
            pressed.add(VIEW + views.step());
        }
        driven = chosen;
        done = asked;
        viewed = seen;
        return new Step(step.held(), pressed, step.turn(), step.tilt(), step.flies(), step.circling(), step.scrolled(),
                step.behind());
    }

    /** The vehicle to be driven from {@code step} on, where it tells of another. */
    Optional<Driveable> other(final Step step) {
        final Optional<Driveable> other = step.pressed().stream().filter(key -> key.startsWith(VEHICLE)).map(key ->
                garage.of(Integer.parseInt(key.substring(VEHICLE.length())))).findFirst();
        // how one stopped is not told of another
        stops = other.isPresent() ? new Stops() : stops;
        return other;
    }

    /** Told how the car stands after a step, where it is seen from, and its laps where there is a course. */
    void told(final Rough car, final Drive drive, final View view, final Optional<Laps> laps) {
        stops = stops.stepped(car);
        now.set(Optional.of(new Reads(car, drive, stops, view, laps)));
    }

    private List<String> reads() {
        return now.get().map(this::said).orElse(List.of("Not driven yet"));
    }

    private List<String> said(final Reads reads) {
        final Rough car = reads.car();
        final List<Wheel> down = car.wheels().stream().filter(Wheel::stands).toList();
        final List<String> lines = new ArrayList<>(List.of(
                String.format(Locale.ROOT, "%.0f km/h, gear %s, %.0f rpm", car.moves().goes().length() * 3.6, car
                        .asked().drive() < 0 ? "R" : reads.drive().gear(), reads.drive().rpm()),
                String.format(Locale.ROOT, "%d of %d wheels down, %d sliding", down.size(), car.wheels().size(), down
                        .stream().filter(wheel -> wheel.slides() > 1).count()),
                String.format(Locale.ROOT, "Tyres hold %.0f%% of what they do on dry asphalt", 100 * down.stream()
                        .mapToDouble(wheel -> wheel.hold().grip()).average().orElse(0)),
                "Seen " + reads.view().said().toLowerCase(Locale.ROOT), reads.stops().said()));
        reads.laps().ifPresent(laps -> {
            lines.add("Round " + laps.course().name() + ": " + laps.now());
            lines.addAll(laps.gone());
        });
        return lines;
    }
}
