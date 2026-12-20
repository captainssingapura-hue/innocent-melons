package melons.innocent.driving.map;

import melons.innocent.driving.map.Shape.At;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.PlainWorks;
import melons.innocent.road.sections.Way;
import melons.innocent.road.sections.Works;
import melons.innocent.road.spec.Pose;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

/** Every section of a map of roads as it is drawn, the lowest first: a long one in lengths, each lying one way. */
record Shapes(List<Shape> all) {

    /** How far apart places along a road are, in centimetres, and how many there are to a length of it. */
    private static final double APART = 600;
    private static final int MANY = 20;

    Shapes {
        all = List.copyOf(all);
    }

    /** Those of {@code map}: some work, to be done away from a window's thread. */
    Shapes(final MapWorks map) {
        this(map.works().entrySet().parallelStream().flatMap(one -> new Drawing(map.owned(one.getKey()), one.getValue())
                .shapes().stream()).sorted(Comparator.comparingDouble(Shape::up)).toList());
    }

    /** One section being drawn. */
    private record Drawing(Owned owned, Works works) {

        List<Shape> shapes() {
            return works instanceof PlainWorks plain ? lengths(plain) : List.of(shape(works.outline(APART), works.sides(
                    APART), List.of(), List.of(), through()));
        }

        /** The way straight through a fork; a junction has none of its own. */
        private List<Pose> through() {
            return works.ways().stream().filter(way -> way.comes().equals(Way.MAIN) && way.goes().equals(Way.MAIN))
                    .findFirst().map(way -> works.path(way, APART)).orElse(List.of());
        }

        private List<Shape> lengths(final PlainWorks plain) {
            final List<List<Pose>> sides = plain.sides(APART);
            final List<List<Pose>> lanes = new ArrayList<>();
            final List<List<Pose>> middles = new ArrayList<>();
            final List<Way> ways = plain.ways();
            for (int k = 1; k < ways.size(); k++) {
                final boolean both = !ways.get(k).comes().equals(ways.get(k - 1).comes());
                (both ? middles : lanes).add(between(path(plain, both ? ways.getFirst() : ways.get(k - 1)), path(plain,
                        ways.get(k))));
            }
            final List<Shape> shapes = new ArrayList<>();
            final int last = sides.getFirst().size() - 1;
            for (int from = 0; from < last; from += MANY) {
                final int first = from;
                final int end = Math.min(last, from + MANY) + 1;
                final List<List<Pose>> edges = sides.stream().map(side -> side.subList(first, end)).toList();
                final List<Pose> round = new ArrayList<>(edges.getFirst());
                round.addAll(edges.getLast().reversed());
                shapes.add(shape(round, edges, cut(lanes, first, end), cut(middles, first, end), between(edges
                        .getFirst(), edges.getLast())));
            }
            return shapes;
        }

        private List<List<Pose>> cut(final List<List<Pose>> lines, final int from, final int end) {
            return lines.stream().map(line -> line.subList(from, end)).toList();
        }

        /** A lane as the section is told, whichever way it is driven. */
        private List<Pose> path(final PlainWorks plain, final Way way) {
            final List<Pose> path = plain.path(way, APART);
            return way.comes().equals(Way.AGAINST) ? path.reversed() : path;
        }

        private List<Pose> between(final List<Pose> one, final List<Pose> other) {
            return IntStream.range(0, Math.min(one.size(), other.size())).mapToObj(k -> new Pose((one.get(k).x() + other
                    .get(k).x()) / 2, (one.get(k).z() + other.get(k).z()) / 2, (one.get(k).up() + other.get(k).up())
                            / 2, 0)).toList();
        }

        private Shape shape(final List<Pose> round, final List<List<Pose>> edges, final List<List<Pose>> lanes,
                            final List<List<Pose>> middles, final List<Pose> along) {
            return new Shape(owned.of().name(), owned.section().name(), owned.of() instanceof Owned.Owner.OfRoad, round
                    .stream().mapToDouble(Pose::up).average().orElseThrow(), at(round), edges.stream().map(this::at)
                            .toList(), lanes.stream().map(this::at).toList(), middles.stream().map(this::at).toList(),
                    at(along));
        }

        private List<At> at(final List<Pose> line) {
            return line.stream().map(pose -> new At(pose.x(), pose.z())).toList();
        }
    }
}
