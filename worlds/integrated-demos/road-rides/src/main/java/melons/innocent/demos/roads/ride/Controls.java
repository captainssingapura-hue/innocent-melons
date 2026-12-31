package melons.innocent.demos.roads.ride;

import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.Queue;
import com.example.fxsuite.taxonomy.Node;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.Panel;
import com.example.fxsuite.vulkan.bench.play.Step;
import melons.innocent.physics.existences.Contacts;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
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
    /** What it holds for as long as the car is on other tyres than the first, their number after it. */
    private static final String TYRE = "TYRE-";

    private final List<Node> tyres = List.of(new Contacts.OffRoadTyre(), new Contacts.RoadTyre(),
            new Contacts.WinterTyre());
    private final Dial asks = new Dial("The car", List.of("Set it upright (R)",
            "To the nearest drivable spot (N)", "Back to the start (B)"));
    private final Dial views = new Dial("Seen (V for the next)", Stream.of(View.values()).map(View::said).toList());
    private final AirDials air;
    private final Dial tyre = new Dial("Its tyres", List.of("off-road", "road", "winter"), 0);
    private final AtomicReference<Optional<Reads>> now = new AtomicReference<>(Optional.empty());
    private final Garage garage;
    private final Optional<Dial> vehicle;
    private final Queue<String> worked = new ConcurrentLinkedQueue<>();
    private final SlotDials slots;
    private long done;
    private long viewed;
    private int driven;
    /** The tyres it is on, by the last step told. */
    private int on;
    private Stops stops = new Stops();

    /** How the car goes, how it last stopped, where it is seen from, and its laps. */
    private record Reads(Underway car, Stops stops, View view, Timed laps) {
    }

    /** Of the vehicle {@code garage} has driven to begin with, any other of its to be chosen. */
    Controls(final Garage garage) {
        this.garage = garage;
        this.air = new AirDials(garage.strips());
        this.slots = garage.slots().dials();
        this.vehicle = garage.dial();
        this.driven = vehicle.map(Dial::step).orElse(0);
    }

    /** The same vehicles to choose from and all as it is to begin with, for a run to be played again. */
    Controls anew() {
        return new Controls(garage);
    }

    /** It as a console shows it. */
    Panel panel() {
        return new Panel(Stream.of(vehicle.stream(), slots.dials().stream(), Stream.of(asks, views, tyre),
                air.dials().stream()).flatMap(some -> some).toList(), this::reads);
    }

    /** What tyres it is on now. */
    Node tyre() {
        return tyres.get(on);
    }

    /**
     * {@code step} as {@link #asked} has it, a controller's buttons pressing the keys they stand for; and held in it
     * how an aircraft is flown, and that its engine fails, for as long as it does.
     */
    Step with(final Step step) {
        final Step told = asked(step);
        final Set<String> held = new HashSet<>(told.held());
        held.addAll(air.held());
        if (tyre.step() > 0) {
            held.add(TYRE + tyre.step());
        }
        on = held.stream().filter(one -> one.startsWith(TYRE)).mapToInt(one -> Integer.parseInt(one.substring(TYRE
                .length()))).findFirst().orElse(0);
        return told.with(held, told.pressed().stream().map(this::key).toList());
    }

    /** The key that {@code pressed} stands for, where it is a controller's button that has one. */
    private String key(final String pressed) {
        return switch (pressed) {
            case "PAD-Y" -> "V";
            case "PAD-X" -> "R";
            case "PAD-B" -> "N";
            case "PAD-BACK" -> "B";
            case "PAD-RIGHT_STICK" -> "C";
            default -> pressed;
        };
    }

    /** What has been worked on a dashboard, for the next step to be told as if it were keys. */
    void worked(final List<String> told) {
        worked.addAll(told);
    }

    /** Whether something has been asked for in the console that no step has been told yet. */
    boolean waits() {
        return asks.asks() != done || views.asks() != viewed || vehicle.map(Dial::step).orElse(driven) != driven ||
                slots .waits();
    }

    /** What stands in the slots from {@code step} on, each by its place among them, where that tells of another. */
    Map<Integer, Fleet.Called> others(final Step step) {
        return garage.slots().told(step);
    }

    /** {@code step} with what has been asked for in the console since the last, as if its key were pressed. */
    private Step asked(final Step step) {
        final long asked = asks.asks();
        final long seen = views.asks();
        final int chosen = vehicle.map(Dial::step).orElse(driven);
        if (!waits() && worked.isEmpty()) {
            return step;
        }
        final List<String> pressed = new ArrayList<>(step.pressed());
        pressed.addAll(slots.told());
        if (chosen != driven) {
            pressed.add(VEHICLE + chosen);
        }
        if (asked != done) {
            pressed.add(String.valueOf(KEYS.charAt(asks.step())));
        }
        if (seen != viewed) {
            pressed.add(VIEW + views.step());
        }
        for (String one = worked.poll(); one != null; one = worked.poll()) {
            pressed.add(one);
        }
        driven = chosen;
        done = asked;
        viewed = seen;
        return step.with(step.held(), pressed);
    }

    /** The vehicle to be driven from {@code step} on, where it tells of another. */
    Optional<Driveable> other(final Step step) {
        final Optional<Driveable> other = step.pressed().stream().filter(key -> key.startsWith(VEHICLE)).map(key ->
                garage.of(Integer.parseInt(key.substring(VEHICLE.length())))).findFirst();
        // how one stopped is not told of another
        stops = other.isPresent() ? new Stops() : stops;
        return other;
    }

    /** Told how the car stands after a step, where it is seen from, and its laps round each course there is. */
    void told(final Underway car, final View view, final Timed laps) {
        stops = stops.stepped(car.it());
        now.set(Optional.of(new Reads(car, stops, view, laps)));
    }

    private List<String> reads() {
        return now.get().map(this::said).orElse(List.of("Not driven yet"));
    }

    private List<String> said(final Reads reads) {
        final List<String> lines = new ArrayList<>(reads.car().said());
        lines.add("Seen " + reads.view().said().toLowerCase(Locale.ROOT));
        if (reads.car().brakes()) {
            lines.add(reads.stops().said());
        }
        lines.addAll(reads.laps().said());
        return lines;
    }
}
