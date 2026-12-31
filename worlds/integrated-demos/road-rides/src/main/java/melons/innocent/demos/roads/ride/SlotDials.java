package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.Dial;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

/** What the machine in each slot is chosen by in the console, and what a step is told when another is. */
final class SlotDials {

    private final String word;
    private final List<Chosen> all;

    /** Of a slot, at its place in their order; {@code told} so far by which of its machines. */
    private static final class Chosen {

        private final int place;
        private final Slot slot;
        private final Dial dial;
        private int told;

        Chosen(final int place, final Slot slot, final Machine begins) {
            this.place = place;
            this.slot = slot;
            this.told = slot.all().indexOf(begins);
            this.dial = new Dial(slot.called(), slot.all().stream().map(Machine::called).toList(), told);
        }
    }

    /** Those of {@code order}, each with what {@code begins} in it, their changes told in words that so begin. */
    SlotDials(final String word, final List<Slot> order, final Map<Slot, Machine> begins) {
        this.word = word;
        this.all = IntStream.range(0, order.size()).mapToObj(place -> new Chosen(place, order.get(place),
                begins.get(order .get(place)))).sorted(Comparator.comparing(one -> one.slot)).toList();
    }

    List<Dial> dials() {
        return all.stream().map(one -> one.dial).toList();
    }

    /** Whether another has been chosen anywhere, and is not told yet. */
    boolean waits() {
        return all.stream().anyMatch(one -> one.dial.step() != one.told);
    }

    /** What a step is told for each that has been changed since the last. */
    List<String> told() {
        final List<String> words = new ArrayList<>();
        for (final Chosen one : all) {
            final int now = one.dial.step();
            if (now != one.told) {
                one.told = now;
                words.add(word + one.place + "-" + one.slot.all().get(now).ordinal());
            }
        }
        return words;
    }
}
