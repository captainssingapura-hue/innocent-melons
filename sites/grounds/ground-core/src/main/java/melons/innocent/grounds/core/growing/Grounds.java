package melons.innocent.grounds.core.growing;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Flat;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Whose the ground is at any spot of a land: a groundwork's that takes it, or nobody's but the land's. Where several
 * take a spot, a bridge over a cutting, it is that one's which leaves the least to grow there, and what the others
 * leave is kept to as well. Groundworks know nothing of each other; this is where it is known. It never changes.
 */
public final class Grounds {

    /** How large the squares of the map are that each piece of a claim is known to be on, in centimetres. */
    private static final double SQUARE = 1_000;

    /**
     * Whose a spot is.
     *
     * @param of   the groundwork's name
     * @param left what is left there for something to grow in
     */
    public record Owned(String of, Left left) {
    }

    /** A piece of the ground that a groundwork takes, and from where to where it is: there are very many of them. */
    private record Claimed(String of, Part part, double west, double east, double south, double north) {

        private Claimed(final String of, final Part part, final Bounds round) {
            this(of, part, round.least().across(), round.most().across(), round.least().along(), round.most().along());
        }

        private boolean holds(final double across, final double along) {
            return across >= west && across <= east && along >= south && along <= north && part.flat().holds(across,
                    along);
        }
    }

    /** A square of the map, so many across and along. */
    private record Square(long across, long along) {
    }

    /** What is claimed of each square: a claim's pieces together and in their order. */
    private final Map<Square, List<Claimed>> on = new HashMap<>();
    /** The box round all that each takes, by its name; none of one that takes nothing. */
    private final Map<String, Bounds> rounds = new TreeMap<>();

    /** That of a land with no groundwork on it: all the ground is the land's own. */
    public Grounds() {
        this(Map.of());
    }

    /** That of some groundworks by their names, each with the ground it takes, in the land's frame. */
    public Grounds(final Map<String, Claim> claims) {
        claims.forEach((name, claim) -> claim.parts().forEach(part -> put(name, part)));
    }

    private void put(final String name, final Part part) {
        final Bounds round = part.flat().round();
        final Claimed claimed = new Claimed(name, part, round);
        rounds.merge(name, round, Bounds::and);
        squares(round).forEach(square -> on.computeIfAbsent(square, none -> new ArrayList<>()).add(claimed));
    }

    private List<Square> squares(final Bounds round) {
        final List<Square> squares = new ArrayList<>();
        for (long x = square(round.least().across()); x <= square(round.most().across()); x++) {
            for (long z = square(round.least().along()); z <= square(round.most().along()); z++) {
                squares.add(new Square(x, z));
            }
        }
        return squares;
    }

    private long square(final double at) {
        return (long) Math.floor(at / SQUARE);
    }

    /** Whose a spot is, where the land as nature left it lies so high; nothing, where it is the land's own. */
    public Optional<Owned> at(final double across, final double along, final double land) {
        final List<Owned> all = new ArrayList<>();
        final Set<String> told = new HashSet<>();
        for (final Claimed one : on.getOrDefault(new Square(square(across), square(along)), List.of())) {
            if (!told.contains(one.of()) && one.holds(across, along)) {
                one.part().left(across, along, land).ifPresent(left -> {
                    told.add(one.of());
                    all.add(new Owned(one.of(), left));
                });
            }
        }
        final Comparator<Left> least = Left.least(land);
        return all.stream().min((one, other) -> least.compare(one.left(), other.left())).map(first -> new Owned(
                first.of(), all.stream().map(Owned::left).reduce(first.left(), Left::and)));
    }

    /**
     * How high a tree may be at a spot, where the land as nature left it lies so high: of any height on the land's own
     * ground, and not at all where a groundwork leaves no earth for one.
     */
    public double room(final double across, final double along, final double land) {
        return at(across, along, land).map(owned -> owned.left().woods() ? owned.left().room() : 0).orElse(
                Double.POSITIVE_INFINITY);
    }

    /** The squares of the map that groundworks may have ground in, seen from over them: each once. */
    public List<Bounds> squares() {
        return on.keySet().stream().map(one -> new Bounds(new Spot(one.across() * SQUARE, 0, one.along() * SQUARE),
                new Spot((one.across() + 1) * SQUARE, 0, (one.along() + 1) * SQUARE))).toList();
    }

    /** The box round all that each groundwork takes, by its name, in order of name. */
    public Map<String, Bounds> rounds() {
        return Collections.unmodifiableMap(rounds);
    }

    /** The groundworks that may have ground in {@code box}, in order of name: too many perhaps, and none too few. */
    public Collection<String> near(final Bounds box) {
        final Set<String> near = new TreeSet<>();
        squares(box).forEach(square -> on.getOrDefault(square, List.of()).forEach(one -> near.add(one.of())));
        return near;
    }
}
