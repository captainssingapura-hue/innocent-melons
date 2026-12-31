package melons.innocent.road.sections;

import melons.innocent.road.spec.Pose;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * What is wrong where the sections of a map are near each other: ground that two of them share, and an edge of one that
 * stands across a lane of another.
 */
public final class Together {

    /** How far apart places are at which sections are looked at for ground they share, in centimetres. */
    private static final double APART = 73;
    /** How far one is to be over another that passes over it: room for a lorry, and a deck. */
    private static final double OVER = 650;
    private static final double LINES = 300;
    private static final double HAIR = 0.01;

    private final MapWorks map;
    private final Tiles tiles;

    Together(final MapWorks map) {
        this.map = map;
        this.tiles = new Tiles(map);
    }

    /** Sections that are at one place and not one well over the other; and those that go over themselves too near. */
    public List<String> sharing() {
        final List<String> found = new ArrayList<>();
        tiles.shared().forEach((pair, shared) -> {
            final double room = room(map.works().get(pair.one()), map.works().get(pair.other()), shared);
            if (room < OVER) {
                found.add(String.format(Locale.ROOT, "%s and %s are at one place, %.2f m apart in height", pair.one(),
                        pair.other(), room / 100));
            }
        });
        map.works().forEach((name, works) -> {
            final double room = works instanceof PlainWorks plain && plain.round() ? room(plain) : OVER;
            if (room < OVER) {
                found.add(String.format(Locale.ROOT, "%s goes over itself, %.2f m apart in height", name, room / 100));
            }
        });
        return found;
    }

    /**
     * How far a section is over itself at the least: looked for along its lanes and its edges, since wherever it has
     * any ground twice one of those is there.
     */
    private double room(final PlainWorks works) {
        final List<List<Pose>> lines = new ArrayList<>(works.sides(APART));
        works.ways().forEach(way -> lines.add(works.path(way, APART)));
        double room = Double.POSITIVE_INFINITY;
        for (final Pose at : lines.stream().flatMap(List::stream).filter(at -> !closing(works, at)).toList()) {
            final List<Double> heights = works.heights(at.x(), at.z()).stream().sorted().toList();
            for (int k = 1; k < heights.size(); k++) {
                room = Math.min(room, heights.get(k) - heights.get(k - 1));
            }
        }
        return room;
    }

    /** Whether a place is where a section that comes round to where it began goes on into itself. */
    private boolean closing(final PlainWorks works, final Pose at) {
        final Pose begins = works.in(Way.MAIN).at();
        final double way = StrictMath.toRadians(begins.heading());
        return far(begins, works.out(Way.MAIN).at()) < HAIR && far(begins, at) <= works.in(Way.MAIN).lanes().width()
                + HAIR && Math.abs((at.x() - begins.x()) * StrictMath.sin(way) + (at.z() - begins.z()) * StrictMath.cos(
                        way)) < HAIR;
    }

    /** How far one section is over another at the least, wherever they are both; more than any, where nowhere. */
    private double room(final Works first, final Works second, final List<Tiles.Tile> shared) {
        double room = Double.POSITIVE_INFINITY;
        for (final Tiles.Tile tile : shared) {
            for (double x = first(tile.left()); x < tile.left() + tile.wide(); x += APART) {
                for (double z = first(tile.low()); z < tile.low() + tile.wide(); z += APART) {
                    double over = Double.POSITIVE_INFINITY;
                    for (final double up : first.heights(x, z)) {
                        for (final double other : second.heights(x, z)) {
                            over = Math.min(over, Math.abs(other - up));
                        }
                    }
                    if (over < room && within(first, x, z) && within(second, x, z)) {
                        room = over;
                    }
                }
            }
        }
        return room;
    }

    /** Whether a place is on a section and not only at its edge, where another goes on from it. */
    private boolean within(final Works works, final double x, final double z) {
        return works.height(x - HAIR, z).isPresent() && works.height(x + HAIR, z).isPresent() && works.height(x, z
                - HAIR).isPresent() && works.height(x, z + HAIR).isPresent();
    }

    /** The first place to look at from {@code from} on, of places evenly over all the map. */
    private double first(final double from) {
        return Math.ceil(from / APART - 1.0 / 3) * APART + APART / 3;
    }

    /** Edges that cross the middle of a lane as high as it is, as a barrier along one would stand across it. */
    public List<String> across() {
        final List<String> found = new ArrayList<>();
        tiles.shared().keySet().forEach(pair -> {
            stands(pair.one(), pair.other(), found);
            stands(pair.other(), pair.one(), found);
        });
        map.works().keySet().forEach(name -> stands(name, name, found));
        return found;
    }

    private void stands(final String edged, final String name, final List<String> found) {
        final Works works = map.works().get(name);
        final List<List<Pose>> sides = map.works().get(edged).sides(LINES);
        for (final Way way : works.ways()) {
            final List<Pose> lane = works.path(way, LINES);
            if (sides.stream().anyMatch(side -> crossed(side, lane))) {
                found.add("an edge of " + edged + " is across a lane of " + name);
            }
        }
    }

    private boolean crossed(final List<Pose> side, final List<Pose> lane) {
        final double apart = apart(lane);
        final double reach = apart(side) + apart;
        for (int i = 1; i < side.size(); i++) {
            for (int j = 1; j < lane.size(); j += passed(side.get(i - 1), lane.get(j - 1), reach, apart)) {
                final Pose a = side.get(i - 1);
                final Pose b = side.get(i);
                final Pose c = lane.get(j - 1);
                final Pose d = lane.get(j);
                if (Math.abs(a.up() - c.up()) < OVER && turns(a, b, c) * turns(a, b, d) < 0 && turns(c, d, a) * turns(c,
                        d, b) < 0) {
                    return true;
                }
            }
        }
        return false;
    }

    /** How far apart two places on a line are at the most. */
    private double apart(final List<Pose> line) {
        double apart = HAIR;
        for (int k = 1; k < line.size(); k++) {
            apart = Math.max(apart, far(line.get(k - 1), line.get(k)));
        }
        return apart;
    }

    /** How many places on to look next, when one is so far off that none before that can come within {@code reach}. */
    private int passed(final Pose one, final Pose other, final double reach, final double apart) {
        return (int) Math.max(1, Math.floor((far(one, other) - reach) / apart));
    }

    private double far(final Pose one, final Pose other) {
        final double dx = one.x() - other.x();
        final double dz = one.z() - other.z();
        return Math.sqrt(dx * dx + dz * dz);
    }

    private double turns(final Pose a, final Pose b, final Pose c) {
        return (b.x() - a.x()) * (c.z() - a.z()) - (b.z() - a.z()) * (c.x() - a.x());
    }
}
