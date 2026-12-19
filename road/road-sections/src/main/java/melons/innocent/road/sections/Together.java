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

    private final MapWorks map;

    Together(final MapWorks map) {
        this.map = map;
    }

    /** Sections that are at one place and not one well over the other. */
    public List<String> sharing() {
        final List<String> found = new ArrayList<>();
        final List<String> names = List.copyOf(map.works().keySet());
        final List<Box> boxes = names.stream().map(name -> new Box(map.works().get(name))).toList();
        for (int i = 0; i < names.size(); i++) {
            for (int j = i + 1; j < names.size(); j++) {
                final double room = room(names.get(i), names.get(j), boxes.get(i).with(boxes.get(j)));
                if (room < OVER) {
                    found.add(String.format(Locale.ROOT, "%s and %s are at one place, %.2f m apart in height", names
                            .get(i), names.get(j), room / 100));
                }
            }
        }
        return found;
    }

    /** How far one section is over another at the least, wherever they are both; more than any, where nowhere. */
    private double room(final String one, final String other, final Box both) {
        final Works first = map.works().get(one);
        final Works second = map.works().get(other);
        double room = Double.POSITIVE_INFINITY;
        for (double x = both.x0() + APART / 3; x < both.x1(); x += APART) {
            for (double z = both.z0() + APART / 3; z < both.z1(); z += APART) {
                final double up = first.height(x, z).orElse(Double.NaN);
                if (!Double.isNaN(up)) {
                    room = Math.min(room, Math.abs(second.height(x, z).orElse(Double.POSITIVE_INFINITY) - up));
                }
            }
        }
        return room;
    }

    /** What is round a section on the map. */
    private record Box(double x0, double z0, double x1, double z1) {

        Box(final Works works) {
            this(works.outline(LINES));
        }

        private Box(final List<Pose> round) {
            this(round.stream().mapToDouble(Pose::x).min().orElseThrow(), round.stream().mapToDouble(Pose::z).min()
                    .orElseThrow(), round.stream().mapToDouble(Pose::x).max().orElseThrow(), round.stream()
                            .mapToDouble(Pose::z).max().orElseThrow());
        }

        Box with(final Box other) {
            return new Box(Math.max(x0, other.x0), Math.max(z0, other.z0), Math.min(x1, other.x1), Math.min(z1,
                    other.z1));
        }
    }

    /** Edges that cross the middle of a lane as high as it is, as a barrier along one would stand across it. */
    public List<String> across() {
        final List<String> found = new ArrayList<>();
        map.works().forEach((edged, one) -> map.works().forEach((name, works) -> {
            final Box both = new Box(one).with(new Box(works));
            if (both.x0() <= both.x1() && both.z0() <= both.z1()) {
                for (final Way way : works.ways()) {
                    final List<Pose> lane = works.path(way, LINES);
                    if (one.sides(LINES).stream().anyMatch(side -> crossed(side, lane))) {
                        found.add("an edge of " + edged + " is across a lane of " + name);
                    }
                }
            }
        }));
        return found;
    }

    private boolean crossed(final List<Pose> side, final List<Pose> lane) {
        for (int i = 1; i < side.size(); i++) {
            for (int j = 1; j < lane.size(); j++) {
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

    private double turns(final Pose a, final Pose b, final Pose c) {
        return (b.x() - a.x()) * (c.z() - a.z()) - (b.z() - a.z()) * (c.x() - a.x());
    }
}
