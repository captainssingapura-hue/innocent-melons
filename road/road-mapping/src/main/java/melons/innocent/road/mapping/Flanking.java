package melons.innocent.road.mapping;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.tracing.Trace;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Which of the streets on a map are made: those that run beside the roads that are, near enough and as good as along
 * them, whichever way; and where one such goes on as another by a short way that does not, round a corner or under a
 * bridge, that too; and the main streets of what the roads that are made go round, and of a little way outside it. Any
 * other street is left out, and so is one that cannot be come to from those roads by what is
 * made.
 *
 * @param within how near, in centimetres
 * @param out    how far outside of what they go round main streets are made; below nothing, none is
 */
public record Flanking(double within, double out) implements StatelessFunctionalObject {

    /** How far apart a street is looked at, and how much of it has to run so. */
    private static final double LOOK = 1_000;
    private static final double MOST = 0.6;
    /** How nearly along the road it runs: the cosine of how far it turns from it. */
    private static final double ALONG = 0.85;
    /** How long a way from one such street to another is, at most; and how little it turns at either end: a cosine. */
    private static final double SHORT = 40_000;
    private static final double ON = 0.64;

    /** Those beside the roads that are made and no others. */
    public Flanking(final double within) {
        this(within, -1);
    }

    /** A place on a road that is made, and which way that heads there. */
    private record Spot(Trace.Place place, double heading) {
    }

    /** {@code ways} without the streets that are not made. */
    List<Way> kept(final List<Way> ways) {
        final Map<List<Long>, List<Spot>> spots = new HashMap<>();
        ways.stream().filter(Way::main).flatMap(way -> spots(way).stream()).forEach(spot -> spots.computeIfAbsent(
                square(spot.place(), 0, 0), square -> new ArrayList<>()).add(spot));
        final Set<Way> kept = new HashSet<>();
        final List<Trace.Place> round = out < 0 ? List.of() : new Enclosure(ways).round();
        ways.stream().filter(way -> !way.street() || beside(way, spots) || way.chief() && within(way, spots, round))
                .forEach(kept::add);
        ways.stream().filter(way -> !kept.contains(way) && way.length() < SHORT && joins(way, kept)).toList()
                .forEach(kept::add);
        final Set<Way> reached = reached(ways.stream().filter(kept::contains).toList());
        return ways.stream().filter(way -> kept.contains(way) && (!way.street() || reached.contains(way))).toList();
    }

    /** Those of {@code ways} that the roads that are made lead to, one by another, whichever way each goes. */
    private Set<Way> reached(final List<Way> ways) {
        final Map<String, List<Way>> there = new HashMap<>();
        ways.forEach(way -> way.nodes().forEach(node -> there.computeIfAbsent(node, n -> new ArrayList<>()).add(way)));
        final Set<Way> reached = new HashSet<>();
        final Deque<Way> next = new ArrayDeque<>(ways.stream().filter(Way::main).toList());
        while (!next.isEmpty()) {
            final Way way = next.pop();
            if (reached.add(way)) {
                way.nodes().forEach(node -> next.addAll(there.get(node)));
            }
        }
        return reached;
    }

    private boolean beside(final Way way, final Map<List<Long>, List<Spot>> spots) {
        final List<Spot> all = spots(way);
        return all.stream().filter(spot -> near(spot, spots)).count() >= MOST * all.size();
    }

    /** Whether most of a main street is inside of {@code round}, or no further outside than that. */
    private boolean within(final Way way, final Map<List<Long>, List<Spot>> spots, final List<Trace.Place> round) {
        final List<Spot> all = spots(way);
        final Enclosure enclosure = new Enclosure(List.of());
        return all.stream().filter(spot -> enclosure.holds(round, spot.place()) || out(spot, spots)).count()
                >= MOST * all.size();
    }

    private boolean out(final Spot spot, final Map<List<Long>, List<Spot>> spots) {
        final int far = (int) Math.ceil(out / within);
        for (int across = -far; across <= far; across++) {
            for (int along = -far; along <= far; along++) {
                if (spots.getOrDefault(square(spot.place(), across, along), List.of()).stream().anyMatch(other ->
                        spot.place().from(other.place()) < out)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean near(final Spot spot, final Map<List<Long>, List<Spot>> spots) {
        for (int k = 0; k < 9; k++) {
            for (final Spot other : spots.getOrDefault(square(spot.place(), k / 3 - 1, k % 3 - 1), List.of())) {
                if (spot.place().from(other.place()) < within
                        && Math.abs(Math.cos(spot.heading() - other.heading())) > ALONG) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Whether one street that is made goes on into {@code way}, and that into another. */
    private boolean joins(final Way way, final Set<Way> kept) {
        return kept.stream().anyMatch(before -> before.street() && goes(before, way))
                && kept.stream().anyMatch(after -> after.street() && goes(way, after));
    }

    private boolean goes(final Way from, final Way to) {
        return from.nodes().getLast().equals(to.nodes().getFirst())
                && Math.cos(from.heading(false) - to.heading(true)) > ON;
    }

    private List<Spot> spots(final Way way) {
        final List<Spot> spots = new ArrayList<>();
        for (int k = 1; k < way.places().size(); k++) {
            final Trace.Place from = way.places().get(k - 1);
            final Trace.Place to = way.places().get(k);
            final int steps = (int) Math.max(1, Math.ceil(to.from(from) / LOOK));
            final double heading = Math.atan2(to.x() - from.x(), to.z() - from.z());
            for (int step = 0; step < steps; step++) {
                final double on = (step + 0.5) / steps;
                spots.add(new Spot(new Trace.Place(from.x() + on * (to.x() - from.x()), from.z() + on * (to.z()
                        - from.z())), heading));
            }
        }
        return spots;
    }

    private List<Long> square(final Trace.Place place, final int across, final int along) {
        return List.of((long) Math.floor(place.x() / within) + across, (long) Math.floor(place.z() / within) + along);
    }
}
