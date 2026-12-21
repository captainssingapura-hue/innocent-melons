package melons.innocent.grounds.roads.finding;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.works.under.Part;
import melons.innocent.road.sections.JunctionWorks;
import melons.innocent.road.sections.Lengthwise;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.Works;
import melons.innocent.road.spec.Pose;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Every road there is as each of the others has to know of it, from where they are specified to be and nothing else:
 * how deep the land is dug where one lies in it, and whether one is at a spot. Over the sea, in centimetres.
 */
public final class Others {

    private static final double METRE = 100;
    private static final double TILE = 2_000;
    private static final double APART = 400;
    /** How far beside a road anything may have to do with it. */
    private static final double REACH = 1_600;
    /** A lane through a junction is as wide as this to either side. */
    private static final double LANE = 250;
    /** A road this much under another is dug first, and the other has what that leaves. */
    private static final double UNDER = 100;
    /** What is dug for a road: so far under it, so far beside it level, and from there as much up as out. */
    private static final double BED = 20;
    private static final double VERGE = 100;
    /** The earth on a box is so high over the road in it. */
    private static final double BOX = 710;
    /** How near the edge of a road earth may come, for what stands along it; and what is no height at all. */
    private static final double BESIDE = 60;
    private static final double HAIR = 5;

    /**
     * A short piece of a road: its middle, how far it goes to either side where it begins and where it ends, and
     * whether it is in a tunnel.
     */
    private record Piece(String of, Spot from, Spot to, double wide, double last, boolean boxed) {
    }

    private record Tile(long x, long z) {
    }

    /** A road near a spot: how high it is there, and how far beyond its edge the spot is; less than nothing, on it. */
    private record Near(String of, double up, double off, boolean boxed) {
    }

    private final Map<Tile, List<Piece>> tiles = new HashMap<>();
    private final Relief land;
    private final double datum;

    /** The roads of {@code map}, those parts of them being in tunnels that are {@code under} the land. */
    public Others(final MapWorks map, final List<Part> under, final Relief land, final double datum) {
        this.land = land;
        this.datum = datum;
        final Map<String, List<Part>> tunnels = new HashMap<>();
        under.forEach(part -> tunnels.computeIfAbsent(part.of(), none -> new ArrayList<>()).add(part));
        map.works().forEach((name, works) -> told(name, works, tunnels.getOrDefault(name, List.of())));
    }

    private void told(final String name, final Works works, final List<Part> under) {
        switch (works) {
            case Lengthwise along -> {
                final List<List<Pose>> lines = along.lines(APART, 0, along.length());
                told(name, lines.getFirst(), lines.getLast(), along.length(), under);
            }
            case JunctionWorks junction -> junction.ways().stream().filter(way -> way.in() == 1 && way.out() == 1)
                    .forEach(way -> {
                        final List<Pose> path = junction.path(way, APART);
                        for (int k = 1; k < path.size(); k++) {
                            laid(new Piece(name, spot(path.get(k - 1)), spot(path.get(k)), LANE, LANE, false));
                        }
                    });
        }
    }

    private void told(final String name, final List<Pose> left, final List<Pose> right, final double length,
                      final List<Part> under) {
        for (int k = 1; k < left.size(); k++) {
            final double middle = length * (k - 0.5) / (left.size() - 1) / METRE;
            final boolean boxed = under.stream().anyMatch(part -> middle >= part.from() && middle <= part.to());
            final Spot one = spot(left.get(k - 1));
            final Spot other = spot(right.get(k - 1));
            final Spot next = spot(left.get(k));
            final Spot last = spot(right.get(k));
            laid(new Piece(name, one.plus(other).times(0.5), next.plus(last).times(0.5), other.minus(one).length() / 2,
                    last.minus(next).length() / 2, boxed));
        }
    }

    private Spot spot(final Pose at) {
        return new Spot(at.x(), at.up(), at.z());
    }

    private void laid(final Piece piece) {
        final double reach = REACH + Math.max(piece.wide(), piece.last());
        final Spot from = piece.from();
        final Spot to = piece.to();
        for (long x = tile(Math.min(from.across(), to.across()) - reach); x <= tile(Math.max(from.across(), to.across())
                + reach); x++) {
            for (long z = tile(Math.min(from.along(), to.along()) - reach); z <= tile(Math.max(from.along(), to.along())
                    + reach); z++) {
                tiles.computeIfAbsent(new Tile(x, z), none -> new ArrayList<>()).add(piece);
            }
        }
    }

    private long tile(final double at) {
        return (long) Math.floor(at / TILE);
    }

    private List<Near> near(final double across, final double along) {
        final List<Near> near = new ArrayList<>();
        for (final Piece piece : tiles.getOrDefault(new Tile(tile(across), tile(along)), List.of())) {
            final Spot from = piece.from();
            final double dx = piece.to().across() - from.across();
            final double dz = piece.to().along() - from.along();
            final double long2 = dx * dx + dz * dz;
            final double share = long2 > 0 ? Math.clamp(((across - from.across()) * dx + (along - from.along()) * dz)
                    / long2, 0, 1) : 0;
            final double off = Math.hypot(across - from.across() - share * dx, along - from.along() - share * dz)
                    - piece.wide() - share * (piece.last() - piece.wide());
            if (off < REACH) {
                near.add(new Near(piece.of(), from.up() + share * (piece.to().up() - from.up()), off, piece
                        .boxed()));
            }
        }
        return near;
    }

    /** Some roads that are gone along together, or a junction, and all the others as these have to know of them. */
    public final class Of {

        private final Set<String> own;

        private Of(final Set<String> own) {
            this.own = own;
        }

        /** How high the land is at a place, in its own frame, as the roads that are under these leave it. */
        public double left(final double across, final double along) {
            final double natural = land.natural(across, along) + datum;
            final List<Near> near = near(across, along);
            final Optional<Near> here = near.stream().filter(one -> own.contains(one.of())).min(Comparator
                    .comparingDouble(Near::off));
            double left = natural;
            if (here.isPresent()) {
                for (final Near one : near) {
                    if (!own.contains(one.of()) && one.up() < here.get().up() - UNDER) {
                        left = Math.min(left, dug(one));
                    }
                }
            }
            return left - datum;
        }

        private double dug(final Near one) {
            return one.boxed() ? one.up() + BOX + Math.max(0, one.off()) : one.up() - BED + Math.max(0, one
                    .off() - VERGE);
        }

        /**
         * Whether another road is under a spot, so near that earth there would lie on it; but one in a box goes under
         * the land there. One beside it as high as it is, or higher, is in nobody's way.
         */
        public boolean at(final Spot spot) {
            return near(spot.across(), spot.along()).stream().anyMatch(one -> !own.contains(one.of()) && one.off()
                    < BESIDE && one.up() < spot.up() - HAIR && !(one.boxed() && spot.up() > one.up() + BOX
                            - BED));
        }
    }

    /** As the sections called so have to know of all the others. */
    public Of of(final List<String> sections) {
        return new Of(new HashSet<>(sections));
    }
}
