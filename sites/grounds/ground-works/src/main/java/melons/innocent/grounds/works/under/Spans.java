package melons.innocent.grounds.works.under;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.DoubleUnaryOperator;

/**
 * How a proposed bridge is divided: the higher it goes over the land, the longer its spans, since a high pier costs
 * more than a long girder; and the longer a span, the deeper the girder, most of all over the piers. Round numbers of
 * what is usual for concrete, and nobody's reckoning of what would stand. In metres.
 *
 * @param length how long the bridge is
 * @param high   how high over the land its surface is, so far along it
 */
record Spans(double length, DoubleUnaryOperator high) {

    /** A span against how high it is over the land, and the shortest and the longest. */
    private static final double TO_HIGH = 0.8;
    private static final double SHORT = 30;
    private static final double LONG = 120;
    /** How many times as long as its girder is deep over a pier a span is, and midway; and the least that is deep. */
    private static final double OVER = 20;
    private static final double MIDWAY = 40;
    private static final double SHALLOW = 1.5;
    /** And as many times as a pier is thick at its head; and the least that is. */
    private static final double PIERED = 25;
    private static final double THIN = 1.5;
    /** Higher than this over the land, an end has a pier of its own: there is nothing there for it to lie on. */
    static final double HANGS = 8;
    private static final double TENTH = 10;
    /** How far a pier is moved at a time; and the longest a span may be with one let go. */
    private static final double MOVED = 0.5;
    private static final double LONGEST = 140;

    /** A pier to be: how far along, how thick at its head, and how long the longer span beside it is. */
    record Place(double along, double thick, double span) {
    }

    /** Where its piers are, each where it {@code may} be, so far along and so thick: moved as little as that takes. */
    List<Place> places(final BiPredicate<Double, Double> may) {
        return places(moved(along(), may));
    }

    /**
     * Those that may not be where they are moved along to where they may, not so far that either span beside is half as
     * long again; and one with nowhere to go let go, where the one span that leaves is none too long.
     */
    private List<Double> moved(final List<Double> along, final BiPredicate<Double, Double> may) {
        final List<Double> moved = new ArrayList<>();
        for (int k = 0; k < along.size(); k++) {
            final double here = along.get(k);
            final double before = moved.isEmpty() ? 0 : moved.getLast();
            final double after = k + 1 < along.size() ? along.get(k + 1) : length;
            final double thick = Math.max(THIN, Math.max(here - before, after - here) / PIERED) + 1;
            double best = Double.NaN;
            for (double off = 0; off <= Math.min(here - before, after - here) / 2 && Double.isNaN(best); off += MOVED) {
                best = may.test(here + off, thick) ? here + off : may.test(here - off, thick) ? here - off : best;
            }
            if (!Double.isNaN(best)) {
                moved.add(tenth(best));
            } else if (after - before > LONGEST) {
                throw new IllegalStateException(String.format("nowhere for a pier from %.0f to %.0f m", before, after));
            }
        }
        return moved;
    }

    private List<Place> places(final List<Double> along) {
        final boolean first = high.applyAsDouble(0) > HANGS;
        final boolean last = high.applyAsDouble(length) > HANGS;
        final List<Double> stops = new ArrayList<>(List.of(0.0));
        stops.addAll(along);
        stops.add(length);
        final List<Place> places = new ArrayList<>();
        for (int k = 0; k < stops.size(); k++) {
            final double before = k == 0 ? 0 : stops.get(k) - stops.get(k - 1);
            final double after = k + 1 == stops.size() ? 0 : stops.get(k + 1) - stops.get(k);
            final double span = Math.max(before, after);
            final double thick = Math.max(THIN, Math.ceil(span / PIERED * TENTH) / TENTH);
            if (k > 0 && k + 1 < stops.size()) {
                places.add(new Place(stops.get(k), thick, span));
            } else if (k == 0 && first) {
                places.add(new Place(tenth(thick / 2 + 1 / TENTH), thick, span));
            } else if (k > 0 && last) {
                places.add(new Place(tenth(length - thick / 2 - 1 / TENTH), thick, span));
            }
        }
        return places;
    }

    /** Where its piers are but for those at its ends: each span counts for as much as it is long where it is. */
    private List<Double> along() {
        final List<Double> counted = new ArrayList<>(List.of(0.0));
        for (double s = 0; s < length; s++) {
            final double step = Math.min(1, length - s);
            counted.add(counted.getLast() + step / Math.clamp(TO_HIGH * high.applyAsDouble(s + step / 2), SHORT, LONG));
        }
        final int spans = (int) Math.max(1, Math.ceil(counted.getLast() - 1e-9));
        final List<Double> along = new ArrayList<>();
        int at = 1;
        for (int k = 1; k < spans; k++) {
            final double wanted = counted.getLast() * k / spans;
            while (counted.get(at) < wanted) {
                at++;
            }
            along.add(tenth(at - 1 + (wanted - counted.get(at - 1)) / (counted.get(at) - counted.get(at - 1))));
        }
        return along;
    }

    private double tenth(final double said) {
        return Math.rint(said * TENTH) / TENTH;
    }

    /** How deep its girder is: as deep all over each pier, and least midway between two. */
    List<Bridge.Deep> deeps(final List<Place> places) {
        final List<Bridge.Deep> deeps = new ArrayList<>();
        double from = 0;
        boolean began = false;
        for (final Place place : places) {
            final boolean end = place.along() < place.thick() || place.along() > length - place.thick();
            final double near = place.along() - place.thick() / 2;
            final double deep = end ? midway(place.span()) : deep(place.span() / OVER);
            if (!began) {
                deeps.add(new Bridge.Deep(0, midway(place.span())));
            } else {
                deeps.add(new Bridge.Deep((from + near) / 2, midway(near - from)));
            }
            if (near > deeps.getLast().along()) {
                deeps.add(new Bridge.Deep(near, deep));
            }
            from = place.along() + place.thick() / 2;
            deeps.add(new Bridge.Deep(from, deep));
            began = true;
        }
        if (length - from > 1) {
            deeps.add(new Bridge.Deep(length, midway(length - from)));
        }
        return told(deeps);
    }

    /** As few of them as say the same: none between two that are as deep as it is. */
    private List<Bridge.Deep> told(final List<Bridge.Deep> deeps) {
        final List<Bridge.Deep> told = new ArrayList<>();
        for (int k = 0; k < deeps.size(); k++) {
            final double deep = deeps.get(k).deep();
            final boolean before = k == 0 || deeps.get(k - 1).deep() == deep;
            final boolean after = k + 1 == deeps.size() || deeps.get(k + 1).deep() == deep;
            if (k == 0 || !(before && after)) {
                told.add(new Bridge.Deep(Math.rint(deeps.get(k).along() * 100) / 100, deep));
            }
        }
        return told;
    }

    private double midway(final double span) {
        return deep(span / MIDWAY);
    }

    private double deep(final double wanted) {
        return Math.max(SHALLOW, Math.ceil(wanted * TENTH - 1e-9) / TENTH);
    }
}
