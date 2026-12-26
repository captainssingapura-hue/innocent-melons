package melons.innocent.grounds.core;

import melons.innocent.core.motion.Spot;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;

/** Many spots in order of how far across they are, so that whoever wants those in between looks at no other. */
final class Sorted {

    private final List<Spot> spots;

    Sorted(final Collection<Spot> spots) {
        this.spots = spots.stream().sorted(Comparator.comparingDouble(Spot::across)).toList();
    }

    /** Those from so far across to so far. */
    List<Spot> across(final double from, final double to) {
        return spots.subList(first(from, false), first(to, true));
    }

    /** How many are before {@code across}, or no further than it. */
    private int first(final double across, final boolean with) {
        int low = 0;
        int high = spots.size();
        while (low < high) {
            final int middle = (low + high) / 2;
            final double there = spots.get(middle).across();
            if (there < across || with && there == across) {
                low = middle + 1;
            } else {
                high = middle;
            }
        }
        return low;
    }
}
