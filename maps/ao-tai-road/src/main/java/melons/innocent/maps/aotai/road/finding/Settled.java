package melons.innocent.maps.aotai.road.finding;

import melons.innocent.maps.aotai.road.finding.Curved.Place;
import melons.innocent.maps.aotai.road.finding.Decks.Height;
import melons.innocent.maps.aotai.road.finding.Decks.Meets;
import melons.innocent.maps.aotai.road.finding.Decks.Under;

import melons.innocent.maps.land.Plan;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.Predicate;

/**
 * A line that was found by steps, settled: as few corners as tell it, each moved to where the road costs least with the
 * heights that are best for it, and none too sharp to be gone round as widely as is asked.
 *
 * @param country the land
 * @param plan    how high the road is to be by the crest
 * @param decks   how its heights are chosen
 * @param side    which side of the crest it keeps to
 * @param tightest how far round a bend is at the least, in metres
 * @param eases    how long one is eased, times how far round it goes
 * @param beside   the other carriageway, if it comes over to that
 */
record Settled(Country country, Plan plan, Decks decks, int side, double tightest, double eases,
               Optional<Beside> beside) {

    private static final double STRAIGHT = 15;
    private static final double CLEAR = 4;
    private static final double[] MOVES = {40, 20, 10, 5, 2.5};
    /**
     * What a metre too near the crest costs, a metre a bend lacks of room, and a whole half turn; in metres of road.
     */
    private static final double TRESPASS = 5;
    private static final double TIGHT = 80;
    private static final double TURN = 400;
    /** How far back from its end its last corner is, at the least: it comes there straight. */
    private static final double RUN = 130;
    private static final Worth WORTH = new Worth();

    /** What a line comes to with its heights. */
    record Line(List<Place> places, List<Height> heights, double cost) {
    }

    /**
     * What its ends ask: what it meets at each; which way it leaves its first, if that is not its own to choose; and
     * which way it comes to its last, in radians from along the map.
     */
    record Ends(Meets first, Meets last, OptionalDouble leaves, double comes) {
    }

    Line from(final List<Search.Spot> spots, final Ends ends) {
        final List<Place> all = new ArrayList<>(spots.stream().map(spot -> new Place(spot.x(), spot.z())).toList());
        final List<Place> places = new ArrayList<>(few(all));
        final Place end = places.getLast();
        places.add(places.size() - 1, back(end, ends.comes(), 2 * RUN));
        ends.leaves().ifPresent(way -> places.add(1, back(places.getFirst(), way, -2 * RUN)));
        return from(places, ends, place -> true);
    }

    /** A line settled from its own corners, its ends among them: those that are free to be moved or left out, alone. */
    Line from(final List<Place> places, final Ends ends, final Predicate<Place> free) {
        Line best = told(places, ends);
        for (final double move : MOVES) {
            for (int again = 0; again < 4; again++) {
                final Line moved = moved(best, ends, move, free);
                if (moved.cost() > best.cost() - 1) {
                    best = moved.cost() < best.cost() ? moved : best;
                    break;
                }
                best = moved;
            }
        }
        return best;
    }

    private Place back(final Place end, final double way, final double metres) {
        return new Place(end.x() - metres * Math.sin(way), end.z() - metres * Math.cos(way));
    }

    /** The corner next to an end, now {@code at}, moved along the line the road leaves that by or comes to it by. */
    private Place along(final List<Place> places, final int k, final Place at, final Ends ends, final double move) {
        final boolean first = k == 1 && ends.leaves().isPresent();
        final Place end = first ? places.getFirst() : places.getLast();
        final double far = Math.max(RUN, at.far(end) + move);
        return first ? back(end, ends.leaves().orElseThrow(), -far) : back(end, ends.comes(), far);
    }

    /** Those of {@code all} that tell the line, the others lying near enough straight between them. */
    private List<Place> few(final List<Place> all) {
        if (all.size() < 3) {
            return all;
        }
        final Place a = all.getFirst();
        final Place b = all.getLast();
        int farthest = 0;
        double most = 0;
        for (int k = 1; k < all.size() - 1; k++) {
            final double off = Math.abs((b.x() - a.x()) * (all.get(k).z() - a.z()) - (b.z() - a.z()) * (all.get(k).x()
                    - a.x())) / Math.max(1, a.far(b));
            if (off > most) {
                most = off;
                farthest = k;
            }
        }
        if (most < STRAIGHT) {
            return List.of(a, b);
        }
        final List<Place> few = new ArrayList<>(few(all.subList(0, farthest + 1)));
        few.removeLast();
        few.addAll(few(all.subList(farthest, all.size())));
        return few;
    }

    /** Each corner in turn that is free left out, or moved so far any way, if the line is the better for it. */
    private Line moved(final Line line, final Ends ends, final double move, final Predicate<Place> free) {
        final List<Place> places = new ArrayList<>(line.places());
        double cost = cost(places, line.heights(), ends);
        for (int k = 1; k < places.size() - 1; k++) {
            if (!free.test(places.get(k))) {
                continue;
            }
            final boolean held = k == places.size() - 2 || k == 1 && ends.leaves().isPresent();
            final Place at = places.get(k);
            Place best = at;
            for (int way = 0; way < 8; way++) {
                final Place tried = held ? along(places, k, at, ends, way % 2 == 0 ? move : -move) : new Place(at.x() +
                                move * Math.cos(way * Math.PI / 4), at.z() + move * Math.sin(way * Math.PI / 4));
                places.set(k, tried);
                final double now = cost(places, line.heights(), ends);
                if (now < cost) {
                    cost = now;
                    best = tried;
                }
            }
            places.set(k, best);
            if (!held && places.size() > 4) {
                places.remove(k);
                final double now = cost(places, line.heights(), ends);
                if (now < cost) {
                    cost = now;
                    k--;
                } else {
                    places.add(k, best);
                }
            }
        }
        return told(places, ends);
    }

    /** What is asked of the land under a place so far along, for a deck over it. */
    Under under(final double along, final Place at) {
        final double ground = country.ground(at.x(), at.z());
        return new Under(along, ground, plan.metres(country.near(at.x(), at.z()).along()).orElse(ground));
    }

    private Line told(final List<Place> places, final Ends ends) {
        final List<Under> under = new Curved(places, eases).gone().stream().map(gone -> under(gone.along(),
                gone.at())).toList();
        final List<Height> heights = decks.cheapest(under, ends.first(), ends.last());
        return new Line(List.copyOf(places), heights, cost(places, heights, ends));
    }

    /** How high a line is over the land where that is least; less than nothing, in it. */
    double lowest(final Line line) {
        final List<Curved.Gone> gone = new Curved(line.places(), eases).gone();
        final double share = line.heights().getLast().along() / gone.getLast().along();
        return gone.stream().mapToDouble(one -> decks.at(line.heights(), one.along() * share) - country.ground(one.at()
                .x(), one.at().z())).min().orElseThrow();
    }

    /** What a line costs with {@code heights}, taken as far along it in share as they were along theirs. */
    private double cost(final List<Place> places, final List<Height> heights, final Ends ends) {
        final Curved line = new Curved(places, eases);
        final List<Curved.Gone> gone = line.gone();
        final double share = heights.getLast().along() / gone.getLast().along();
        double cost = 0;
        for (int k = 1; k < gone.size(); k++) {
            final Place at = gone.get(k).at();
            final Country.Near near = country.near(at.x(), at.z());
            final double off = side * near.off();
            final double up = decks.at(heights, gone.get(k).along() * share);
            final double over = up - country.ground(at.x(), at.z());
            final double each = WORTH.over(over) + WORTH.planned(up - plan.metres(near.along()).orElse(up)) + WORTH.off(
                    off) + TRESPASS * Math.max(0, CLEAR - off) + beside.map(other -> other.cost(at) + other.deep(over))
                            .orElse(0.0);
            cost += each * (gone.get(k).along() - gone.get(k - 1).along());
        }
        for (int k = 1; k < places.size() - 1; k++) {
            cost += beside.map(Beside::tight).orElse(TIGHT) * line.lacks(k, tightest) + TURN * line.turned(k) / Math.PI;
        }
        return cost;
    }
}
