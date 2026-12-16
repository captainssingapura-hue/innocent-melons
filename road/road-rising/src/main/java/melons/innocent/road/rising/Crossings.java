package melons.innocent.road.rising;

import melons.innocent.road.design.Forking;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Separation;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * The crossings of a network while its heights are looked for, each time given up a little where they cannot all be:
 * one that comes out short of its room is given less; if it was only guessed which of its roads is over, it is turned
 * over; if it is not far short even so, it is a low one, as high as it can be; and if it is, it is left out, and its
 * roads made level there if they come out all but level.
 */
final class Crossings {

    /** How far short of it a crossing may be, in metres, and still be one. */
    private static final double SHORT = 0.1;
    /** How far short even of the least room one may be and be kept, a car still going under it, in metres. */
    private static final double LOW = 1.6;
    /** How far apart two that were to cross are, at most, to be made level instead, in metres. */
    private static final double WEAVING = 2.5;

    private final Map<String, Sampled> roads;
    private final Levels levels;
    private final Set<String> guessed;
    private final Map<String, Separation> all = new LinkedHashMap<>();
    private final Map<String, List<Wishes.Wish>> over = new LinkedHashMap<>();
    private final Set<Long> crossed = new HashSet<>();
    private final Set<String> tight = new HashSet<>();
    private final List<List<Wishes.Wish>> gone = new ArrayList<>();
    private final Set<String> low = new HashSet<>();
    private final List<String> left = new ArrayList<>();

    /**
     * Those {@code asked} for, no pair of places that run {@code together} crossing; which are only {@code guessed}.
     */
    Crossings(final Asked asked, final Set<Long> together, final Levels levels, final Set<String> guessed) {
        this.roads = asked.roads();
        this.levels = levels;
        this.guessed = new HashSet<>(guessed);
        final Forking forking = asked.forking();
        for (final Separation crossing : asked.layout().network().separations()) {
            final List<Wishes.Wish> room = asked.over(crossing, together, forking);
            if (room.isEmpty()) {
                left.add(said(crossing));
                crossed.addAll(asked.brushing(crossing, together, forking));
            } else {
                all.put(crossing.name(), crossing);
                over.put(crossing.name(), room);
                crossed.addAll(asked.pairs(room));
            }
        }
    }

    /** The pairs of places one over the other, to begin with. */
    Set<Long> crossed() {
        return crossed;
    }

    /** The room wished for now. */
    List<Wishes.Wish> wishes() {
        return over.values().stream().flatMap(List::stream).toList();
    }

    /** Each crossing left out, level, or kept low. */
    List<String> left() {
        return left;
    }

    /**
     * {@code network} with its crossings as they have come to be, some turned over, and without those that are none.
     */
    Network said(final Network network) {
        return new Network(network.governed(), network.roads(), network.junctions(), network.forks(),
                List.copyOf(all.values()), network.landmarks());
    }

    /** The one furthest short of its room at {@code heights}, if any is, given up a little; whether one was. */
    boolean yielded(final double[] heights) {
        final Optional<String> worst = worst(heights, SHORT);
        worst.ifPresent(name -> {
            if (tight.add(name) && levels.tight() < levels.clear()) {
                over.computeIfPresent(name, (same, room) -> room.stream().map(wish -> wish(wish, 1, levels.tight()))
                        .toList());
            } else if (guessed.remove(name)) {
                tight.remove(name);
                over.computeIfPresent(name, (same, room) -> room.stream().map(wish -> wish(wish, -1, levels.clear()))
                        .toList());
                all.computeIfPresent(name, (same, crossing) -> new Separation(name, crossing.lower(), crossing.upper(),
                        new Given.Stated<>(lower(crossing, over.get(name))), crossing.bridge()));
            } else if (worst(heights, LOW).filter(name::equals).isEmpty()) {
                low.add(name);
                left.add(said(all.get(name)) + " (low)");
            } else {
                gone.add(over.remove(name));
                left.add(said(all.get(name)));
            }
        });
        return worst.isPresent();
    }

    /** What is to be level now, of those left out, {@code heights} having come out near it; each said once. */
    List<Wishes.Wish> weaving(final double[] heights) {
        final List<Wishes.Wish> level = gone.stream().filter(room -> room.stream().allMatch(wish ->
                Math.abs(wish.missed(heights) + wish.amount()) < WEAVING)).flatMap(List::stream).map(wish ->
                        new Wishes.Wish(wish.places(), wish.times(), 0, wish.care(), false)).toList();
        gone.clear();
        return level;
    }

    private Wishes.Wish wish(final Wishes.Wish room, final int turned, final double clear) {
        return new Wishes.Wish(room.places(), new double[] {turned * room.times()[0], turned * room.times()[1]}, clear,
                room.care(), room.least());
    }

    /** How far along its lower road {@code crossing} is. */
    private double lower(final Separation crossing, final List<Wishes.Wish> room) {
        final Sampled road = roads.get(crossing.lower());
        return road.at(room.get(room.size() / 2).places()[1] - road.first());
    }

    private String said(final Separation crossing) {
        return crossing.upper() + " over " + crossing.lower();
    }

    /** The one furthest short of its room, if any is by more than {@code least}, but for those that are to be low. */
    private Optional<String> worst(final double[] heights, final double least) {
        Optional<String> worst = Optional.empty();
        double most = least;
        for (final Map.Entry<String, List<Wishes.Wish>> crossing : over.entrySet()) {
            for (final Wishes.Wish room : crossing.getValue()) {
                if (-room.missed(heights) > most && !low.contains(crossing.getKey())) {
                    most = -room.missed(heights);
                    worst = Optional.of(crossing.getKey());
                }
            }
        }
        return worst;
    }
}
