package melons.innocent.demos.roads.ride;

import java.util.ArrayList;
import java.util.List;

/**
 * The places gone through, section after section, as one line that can be ridden. Where a section is gone out of by
 * another lane than the next is come into by, the line goes over from the one to the other along what follows, as far
 * as the road goes on along one way. And where there are forks or junctions, and the road is narrower ahead, it narrows
 * toward that little by little, so whoever is at its edge is brought in and not thrown there.
 *
 * @param sections the places in each
 */
record Eased(List<Gone> sections) {

    /** How far a lane's change takes at least, and for each metre aside; how much it narrows for a metre along. */
    private static final double LEAST = 30;
    private static final double EACH = 18;
    private static final double NARROWS = 0.2;
    /** How far aside is no change of lane. */
    private static final double NONE = 0.02;

    /**
     * A section's places; whether it goes along one way: lanes are changed on such, and not in a junction; and whether
     * its edges are what it states.
     */
    record Gone(List<Place> places, boolean lengthwise, boolean edged) {
    }

    /** The places of each section, eased. */
    List<List<Place>> places() {
        final List<List<Place>> eased = new ArrayList<>();
        sections.forEach(section -> eased.add(new ArrayList<>(section.places())));
        for (int k = 1; k < eased.size(); k++) {
            final double off = eased.get(k).getFirst().aside(eased.get(k - 1).getLast());
            if (Math.abs(off) > NONE) {
                over(eased, k, off);
            }
        }
        if (!sections.stream().allMatch(Gone::edged)) {
            narrowed(eased);
        }
        return eased;
    }

    /** The line brought over from {@code off} to the right of it where the {@code first} section begins. */
    private void over(final List<List<Place>> eased, final int first, final double off) {
        double room = 0;
        int last = first;
        while (last < eased.size() && (last == first || sections.get(last).lengthwise())) {
            room += length(eased.get(last));
            last++;
        }
        final double takes = Math.min(room, Math.max(LEAST, EACH * Math.abs(off)));
        double gone = 0;
        for (int k = first; k < last; k++) {
            final List<Place> places = eased.get(k);
            Place before = places.getFirst();
            for (int i = 0; i < places.size(); i++) {
                final Place here = places.get(i);
                gone += here.off(before);
                before = here;
                final double t = Math.min(1, gone / takes);
                places.set(i, here.moved(off * (1 - t * t * t * (10 - 15 * t + 6 * t * t))));
            }
        }
    }

    private double length(final List<Place> places) {
        double length = 0;
        for (int i = 1; i < places.size(); i++) {
            length += places.get(i).off(places.get(i - 1));
        }
        return length;
    }

    private void narrowed(final List<List<Place>> eased) {
        Place next = eased.getLast().getLast();
        for (final List<Place> places : eased.reversed()) {
            for (int i = places.size() - 1; i >= 0; i--) {
                final double more = NARROWS * places.get(i).off(next);
                next = places.get(i).within(next.left() + more, next.right() + more);
                places.set(i, next);
            }
        }
    }
}
