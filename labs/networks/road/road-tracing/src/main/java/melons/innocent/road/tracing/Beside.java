package melons.innocent.road.tracing;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.ArrayList;
import java.util.List;

/**
 * A trace that comes round to where it began, told anew along a line beside it: a map has a road's middle, and a road
 * is specified along its edge. It begins in the middle of what goes from its first place to its second.
 *
 * @param trace what is beside it; its last place goes on to its first
 */
public record Beside(Trace trace) implements Scalar {

    /** What turns by more than this at one place goes back on itself there, in radians: a map's ways, badly joined. */
    private static final double BACK = 2;

    /** The line {@code far} to the left of it, in centimetres. */
    public Trace left(final double far) {
        final List<Trace.Place> places = onward();
        final int n = places.size();
        final List<Trace.Place> beside = new ArrayList<>();
        for (int k = 0; k < n; k++) {
            final Trace.Place at = places.get(k);
            final double comes = heading(places.get((k + n - 1) % n), at);
            final double half = Math.IEEEremainder(heading(at, places.get((k + 1) % n)) - comes, 2 * Math.PI) / 2;
            final double out = far / Math.cos(half);
            beside.add(new Trace.Place(at.x() - out * Math.cos(comes + half), at.z() + out * Math.sin(comes + half)));
        }
        final Trace.Place first = beside.getFirst();
        final Trace.Place second = beside.get(1);
        final List<Trace.Place> begun = new ArrayList<>(List.of(new Trace.Place((first.x() + second.x()) / 2, (first.z()
                + second.z()) / 2)));
        begun.addAll(beside.subList(1, n));
        begun.add(first);
        return new Trace(begun);
    }

    /** Its places without those where it goes back. */
    private List<Trace.Place> onward() {
        final List<Trace.Place> places = new ArrayList<>(trace.places());
        for (int k = 0; k < places.size();) {
            final int n = places.size();
            final Trace.Place at = places.get(k);
            final double turns = Math.IEEEremainder(heading(at, places.get((k + 1) % n)) - heading(places.get((k + n
                    - 1) % n), at), 2 * Math.PI);
            if (Math.abs(turns) > BACK && n > 3) {
                places.remove(k);
                k = Math.max(0, k - 1);
            } else {
                k++;
            }
        }
        return places;
    }

    private double heading(final Trace.Place from, final Trace.Place to) {
        return Math.atan2(to.x() - from.x(), to.z() - from.z());
    }
}
