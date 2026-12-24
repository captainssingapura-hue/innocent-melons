package melons.innocent.frame.driveline;

import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * What goes tightest round some places in a plane, as a string drawn round them would.
 *
 * @param spots the places
 */
record Around(List<Spot> spots) {

    /** It, round to the left. */
    List<Spot> outline() {
        final List<Spot> sorted = spots.stream().sorted(Comparator.comparingDouble(Spot::u)
                .thenComparingDouble(Spot::v)).toList();
        final List<Spot> all = new ArrayList<>(half(sorted));
        all.addAll(half(sorted.reversed()));
        return all;
    }

    /** One half of it, all but its last place. */
    private List<Spot> half(final List<Spot> sorted) {
        final List<Spot> made = new ArrayList<>();
        for (final Spot next : sorted) {
            while (made.size() > 1 && !left(made.get(made.size() - 2), made.getLast(), next)) {
                made.removeLast();
            }
            made.add(next);
        }
        made.removeLast();
        return made;
    }

    private boolean left(final Spot a, final Spot b, final Spot c) {
        return (b.u() - a.u()) * (c.v() - a.v()) - (b.v() - a.v()) * (c.u() - a.u()) > 1e-9;
    }
}
