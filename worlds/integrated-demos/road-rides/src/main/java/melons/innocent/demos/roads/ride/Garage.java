package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.Dial;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

/**
 * The vehicles there are to choose from in a drive off the road, one of them driven to begin with. What is slow to make
 * of the others is made beside the drive, so that none is waited for when it is chosen, unless it is at once.
 */
final class Garage {

    private final List<String> names = new ArrayList<>();
    private final List<CompletableFuture<Driveable>> made = new ArrayList<>();
    private final int first;
    private final Strips strips;
    private Slots slots = new Slots();

    /** With nothing to choose: {@code only} is driven. */
    Garage(final Driveable only) {
        names.add(only.kind().title());
        made.add(CompletableFuture.completedFuture(only));
        this.first = 0;
        this.strips = new Strips();
    }

    /** With none: whatever is there stands about, to be got into, where there are those {@code strips}. */
    Garage(final Strips strips) {
        this.first = 0;
        this.strips = strips;
    }

    /** With none to choose from for the one driven, but one of each type standing by, in {@code slots}. */
    Garage(final Strips strips, final Slots slots) {
        this(strips);
        this.slots = slots;
    }

    /** The slots there are for one of each type; none, unless said. */
    Slots slots() {
        return slots;
    }

    /** The same where there are no strips. */
    Garage(final CarAsked asks) {
        this(asks, new Strips());
    }

    /**
     * Every machine that may be driven off the road, and what the run asks for, if that is none of them, where there
     * are those {@code strips}.
     */
    Garage(final CarAsked asks, final Strips strips) {
        this.strips = strips;
        final String asked = System.getProperty("ride.car", "").toLowerCase(Locale.ROOT);
        final List<String> all = new ArrayList<>();
        for (final Machine machine : Machine.values()) {
            machine.asked().ifPresent(word -> {
                names.add(machine.called());
                all.add(word);
            });
        }
        if (!all.contains(asked)) {
            names.add("What the run asked for");
            all.add(asked);
        }
        this.first = all.indexOf(asked);
        final Driveable begins = among(asks.offRoad(asked));
        for (final String word : all) {
            made.add(word.equals(asked) ? CompletableFuture.completedFuture(begins) : CompletableFuture.supplyAsync(
                    () -> among(asks.offRoad(word))));
        }
    }

    private Driveable among(final Driveable one) {
        return one instanceof Aircraft craft ? craft.among(strips) : one;
    }

    /** What there is there for aeroplanes. */
    Strips strips() {
        return strips;
    }

    /** The one driven to begin with. */
    Driveable first() {
        return of(first);
    }

    /** The one numbered {@code which}, waited for where it is not made yet. */
    Driveable of(final int which) {
        return made.get(which).join();
    }

    /** What one is chosen by; nothing, where there is but one. */
    Optional<Dial> dial() {
        return Stream.of(names).filter(all -> all.size() > 1).map(all -> new Dial("Vehicle", all, first)).findFirst();
    }
}
