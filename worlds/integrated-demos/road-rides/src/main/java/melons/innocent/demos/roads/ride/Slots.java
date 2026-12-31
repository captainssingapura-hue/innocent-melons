package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.play.Step;
import melons.innocent.core.motion.Spot;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

/**
 * One machine of each type standing by ({@link Slot}), each to be changed for any other of its type as the run goes.
 * All
 * there are to choose from are made beside the run, so that none is waited for when it is chosen, unless it is at once.
 */
final class Slots {

    /** What a step is told for another machine in one of them: its place in their order, and the machine's number. */
    private static final String TOLD = "SLOT-";

    /** They in the order they stand in: where aeroplanes have a strip one of them stands on it, and so is the first. */
    private final List<Slot> order;
    private final Map<Slot, Machine> begins = new EnumMap<>(Slot.class);
    private final Map<Machine, CompletableFuture<Fleet.Called>> made = new EnumMap<>(Machine.class);

    /** None. */
    Slots() {
        this.order = List.of();
    }

    /** One of each, those {@code asked} for to begin with, where there are those {@code strips}. */
    Slots(final Set<Machine> asked, final Strips strips) {
        for (final Slot slot : Slot.values()) {
            begins.put(slot, slot.first(asked));
            slot.all().forEach(one -> made.put(one, CompletableFuture.supplyAsync(() -> new Called(one, strips)
                    .made())));
        }
        this.order = Stream.of(Slot.values()).sorted(Comparator.comparing(slot -> begins(slot).car().lines(new Spot(0,
                0, 0)).isEmpty())).toList();
    }

    /**
     * A machine as it stands by, to be got into.
     *
     * @param machine which
     * @param strips  what there is there for aeroplanes
     */
    record Called(Machine machine, Strips strips) {

        Fleet.Called made() {
            final Driveable made = new CarAsked().offRoad(machine.asked().orElseThrow());
            final String title = machine.called().substring(machine.called().indexOf(' ') + 1);
            return new Fleet.Called("THE " + (title.indexOf(',') < 0 ? title : title.substring(0, title.indexOf(',')))
                    .toUpperCase(Locale.ROOT), made instanceof Aircraft craft ? craft.among(strips).standing() : made);
        }
    }

    private Fleet.Called begins(final Slot slot) {
        return made.get(begins.get(slot)).join();
    }

    /** What stands in them to begin with, in their order. */
    List<Fleet.Called> cars() {
        return order.stream().map(this::begins).toList();
    }

    /** What each is changed by, as it is to begin with. */
    SlotDials dials() {
        return new SlotDials(TOLD, order, begins);
    }

    /** What {@code step} has stand in them from now on, each by its place in their order. */
    Map<Integer, Fleet.Called> told(final Step step) {
        final Map<Integer, Fleet.Called> told = new TreeMap<>();
        for (final String one : step.pressed()) {
            if (one.startsWith(TOLD)) {
                final int gap = one.lastIndexOf('-');
                told.put(Integer.parseInt(one.substring(TOLD.length(), gap)),
                        made.get(Machine.values()[Integer.parseInt( one.substring(gap + 1))]).join());
            }
        }
        return told;
    }
}
