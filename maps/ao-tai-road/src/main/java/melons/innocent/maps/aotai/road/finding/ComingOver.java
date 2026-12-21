package melons.innocent.maps.aotai.road.finding;

import melons.innocent.maps.aotai.road.Carriageway;
import melons.innocent.maps.aotai.road.Landing;
import melons.innocent.maps.aotai.road.Joining;
import melons.innocent.maps.aotai.road.RidgeRoads;
import melons.innocent.maps.aotai.road.finding.Curved.Place;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.making.Trace;
import melons.innocent.road.spec.Pose;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

/**
 * The westbound carriageway of a stretch, coming over to the eastbound at a ramp that both go round as one road. It
 * goes as it is written but for its corners near that, which are sought again: it comes to the ramp beside the
 * eastbound.
 *
 * @param stretch the stretch
 * @param west    how it comes over at its west end, if it does there
 * @param east    and at its east end
 */
record ComingOver(Stretch stretch, Over west, Over east) {

    /**
     * How it comes over at an end.
     *
     * @param out    how many of its corners next to the ramp are left out
     * @param beyond how long it goes beside the eastbound before a bend of that by the ramp, in metres
     */
    record Over(int out, double beyond) {
    }


    private static final double METRE = 100;
    private static final double SAMPLED = 1_000;
    /** How far from where it comes to the eastbound its corners may be others than they are, in metres. */
    private static final double AGAIN = 1_100;
    /** How long it goes straight beside the eastbound at the ramp, if that does: as its own bend needs. */
    private static final double STRAIGHT = 240;
    /** Where the eastbound goes straight no further than this the two bend at one place, and neither is cut off. */
    private static final double LONG = 400;
    /** How far aside from the eastbound it is where it comes to that. */
    private static final double ASIDE = 4;
    /** How far from one of its corners it comes to it at the least. */
    private static final double SHORTEST = 100;

    private boolean first() {
        return stretch.west().filter(Joining::together).isPresent();
    }

    private boolean last() {
        return stretch.east() instanceof Joining joining && joining.together();
    }

    /** Every way it may come over: at either end by itself, where it does, and as it is at the other. */
    List<ComingOver> every(final int most, final List<Double> besides) {
        final List<ComingOver> every = new ArrayList<>();
        for (final Over one : ways(first(), true, most, besides)) {
            for (final Over other : ways(last(), false, most, besides)) {
                every.add(new ComingOver(stretch, one, other));
            }
        }
        return every;
    }

    private List<Over> ways(final boolean comes, final boolean first, final int most, final List<Double> besides) {
        final List<Place> corners = new RidgeRoads().stretch(stretch.number(), true).corners().stream().map(this::place)
                .toList();
        final long free = (first ? corners : corners.reversed()).stream().takeWhile(place -> meets().stream()
                .anyMatch(ramp -> ramp.far(place) < AGAIN + besides.getLast())).count();
        return comes ? IntStream.rangeClosed(0, (int) Math.min(most, free)).boxed().flatMap(out -> besides.stream().map(
                beyond -> new Over(out, beyond))).toList() : List.of(new Over(0, 0));
    }

    /** Where it goes as it is written now, its ends among its corners, but for those by a ramp that are left out. */
    List<Place> places() {
        final Carriageway is = new RidgeRoads().stretch(stretch.number(), true);
        final List<Place> places = new ArrayList<>(is.corners().stream().map(this::place).toList());
        for (int k = 0; k < west.out() && !places.isEmpty(); k++) {
            places.removeFirst();
        }
        for (int k = 0; k < east.out() && !places.isEmpty(); k++) {
            places.removeLast();
        }
        stretch.west().ifPresentOrElse(ramp -> {
            final Place end = place(ramp.eastward(true));
            if (first()) {
                beside(end, true).forEach(places::addFirst);
            } else {
                places.addFirst(on(end, ramp.way(), is.after()));
            }
            places.addFirst(end);
        }, () -> places.addFirst(place(is.begins().orElseThrow())));
        final Place end = place(stretch.east().westward(true));
        if (last()) {
            places.addAll(beside(end, false));
        } else {
            places.add(on(end, stretch.east().way(), -is.before()));
        }
        places.add(end);
        return places;
    }

    /**
     * The corners by which it comes to the ramp, from afar: one wherever the eastbound has one, as far as it goes
     * beside that, and one where it comes to it; or where the eastbound goes off to the south at once, out of its way,
     * only the last.
     */
    private List<Place> beside(final Place end, final boolean first) {
        final Carriageway other = new RidgeRoads().stretch(stretch.number(), false);
        final List<Place> corners = (first ? other.corners() : other.corners().reversed()).stream().map(this::place)
                .toList();
        final Landing ramp = first ? stretch.west().orElseThrow() : stretch.east();
        final int way = first ? 1 : -1;
        final double straight = first ? other.after() : other.before();
        final Place last = on(end, ramp.way(), way * straight);
        final double aslant = Math.toRadians(ramp.way());
        final Place next = corners.getFirst();
        final boolean south = (next.x() - last.x()) * Math.cos(aslant) - (next.z() - last.z()) * Math.sin(aslant) > 0;
        if (south && straight >= STRAIGHT) {
            return List.of(on(end, ramp.way(), way * (straight < LONG ? straight : STRAIGHT)));
        }
        final List<Place> beside = new ArrayList<>(List.of(last));
        Place from = last;
        double more = first ? west.beyond() : east.beyond();
        for (final Place corner : corners) {
            final double far = from.far(corner);
            if (far > more - SHORTEST) {
                beside.add(aside(from, from.toward(corner, more), way));
                break;
            }
            beside.add(aside(from, corner, way));
            from = corner;
            more -= far;
        }
        return beside.reversed();
    }

    /** A little to the north of a place, for whoever comes there from another. */
    private Place aside(final Place from, final Place at, final int way) {
        final double share = -way * ASIDE / from.far(at);
        return new Place(at.x() + share * (at.z() - from.z()), at.z() - share * (at.x() - from.x()));
    }

    /** Whether a corner may be another than it is: near a ramp, but not where it goes beside the eastbound. */
    boolean free(final Place place) {
        return first() && free(place, stretch.west().orElseThrow().eastward(true), west)
                || last() && free(place, stretch.east().westward(true), east);
    }

    private boolean free(final Place place, final End ramp, final Over over) {
        final double far = place(ramp).far(place);
        return far > STRAIGHT + over.beyond() && far < AGAIN + over.beyond();
    }

    /** The eastbound as it is to keep clear of that. */
    Beside beside() {
        final Trace other = new RidgeRoads().stretch(stretch.number(), false).flat(stretch.west(), stretch.east());
        final List<Place> line = new ArrayList<>();
        for (double s = 0; s < other.length(); s += SAMPLED) {
            line.add(place(other.at(s)));
        }
        return new Beside(line, meets());
    }

    /** Where it comes to a ramp with the eastbound. */
    private List<Place> meets() {
        final List<Place> meets = new ArrayList<>();
        stretch.west().filter(Joining::together).ifPresent(ramp -> meets.add(place(ramp.eastward(true))));
        if (last()) {
            meets.add(place(stretch.east().westward(true)));
        }
        return meets;
    }

    private Place on(final Place at, final double heads, final double metres) {
        final double way = Math.toRadians(heads);
        return new Place(at.x() + metres * Math.sin(way), at.z() + metres * Math.cos(way));
    }

    private Place place(final Carriageway.Place at) {
        return new Place(at.x(), at.z());
    }

    private Place place(final End end) {
        final Pose at = end.at();
        return new Place(at.x() / METRE, at.z() / METRE);
    }
}
