package melons.innocent.road.tiles;

import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Area;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Parting;
import melons.innocent.road.design.Passage;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * The signs along roads that tell the way with arrows, each where its road says: before a road leaves another, twice,
 * on the side it leaves on, an arrow straight on and one off; where the two have parted, in the ground between them,
 * one off; and before a road comes to a junction, an arrow each way through it. Green on fast roads, blue on others.
 * Made once, and then only read.
 */
final class Signs {

    /** How far before a fork the signs for it stand, in centimetres. */
    private static final double[] BEFORE = {30_000, 10_000};
    /** How far apart the edges of two roads that part are where the sign between them stands. */
    private static final double GORE = 400;
    /** How far before a junction its sign stands, and how long a road is, at least, to have one. */
    private static final double COMING = 6_000;
    private static final double LONGEST = 12_000;
    /** How far out past a road's edge a sign beside it stands. */
    private static final double OUT = 150;
    /** How fast a fast road is made for, at least, in km/h. */
    private static final double FAST = 80;
    /** How far round an arrow points, at most, either way, in degrees; how off a way off is pointed. */
    private static final double ROUND = 135;
    private static final double OFF = 45;

    private final Layout layout;
    private final Map<Key, List<Sign>> tiles = new HashMap<>();

    Signs(final Layout layout) {
        this.layout = layout;
        final List<Sign> all = new ArrayList<>();
        for (final Fork fork : layout.network().forks()) {
            layout.forked(fork).filter(forked -> forked.leaving() && layout.lines().containsKey(fork.road()))
                    .ifPresent(forked -> forked(fork, layout.lines().get(forked.branch().road().name()), all));
        }
        layout.network().junctions().forEach(junction -> junction(junction, all));
        all.forEach(sign -> tiles.computeIfAbsent(new Key(sign.x(), sign.z()), key -> new ArrayList<>()).add(sign));
    }

    /** Only those for which {@code room} is. */
    void kept(final Predicate<Sign> room) {
        tiles.values().forEach(signs -> signs.removeIf(room.negate()));
    }

    /** Those whose feet are in {@code tile}. */
    List<Sign> in(final Key tile) {
        return tiles.getOrDefault(tile, List.of());
    }

    /** Those within {@code reach} of a place. */
    List<Sign> near(final double x, final double z, final double reach) {
        return tiles.values().stream().flatMap(List::stream).filter(sign -> Math.hypot(sign.x() - x, sign.z() - z)
                <= reach).toList();
    }

    /** The signs for a road leaving at {@code fork}, whose line is {@code branch}. */
    private void forked(final Fork fork, final Alignment branch, final List<Sign> all) {
        final Alignment through = layout.lines().get(fork.road());
        final double length = through.road().length();
        final boolean round = through.road().road().finish() instanceof End.Round;
        final double way = fork.side() == Side.RIGHT ? 1 : -1;
        final boolean fast = fast(through.road().road());
        for (final double before : BEFORE) {
            final double s = fork.at() - before >= 0 ? fork.at() - before : round ? fork.at() - before + length : -1;
            if (s >= 0 && clear(fork, s)) {
                all.add(beside(through, s, fork.side(), fast, 360, 200, List.of(new Sign.Arrow(-way * 80, 30, 0, 140),
                        new Sign.Arrow(way * 60, 30, way * OFF, 150))));
            }
        }
        final List<Parting.Beside> parting = new Parting(layout.forked(fork).orElseThrow(), branch).until(GORE);
        final Parting.Beside last = parting.getLast();
        if (last.apart() >= GORE) {
            final Pose at = through.at(last.along());
            final double out = way * (through.road().edge(fork.side(), last.along()) + last.apart() / 2);
            all.add(sign(at, out, fast, 120, 120, List.of(new Sign.Arrow(-way * 25, 20, way * OFF, 90))));
        }
    }

    /** Whether no other road leaves {@code fork}'s between {@code s} along it and the fork. */
    private boolean clear(final Fork fork, final double s) {
        return layout.network().forks().stream().filter(other -> other != fork && other.road().equals(fork.road()))
                .noneMatch(other -> other.at() > s && other.at() < fork.at());
    }

    /** The sign before each road that comes to {@code junction}, long enough: an arrow each way it may go on. */
    private void junction(final Junction junction, final List<Sign> all) {
        final Map<String, Map<String, Passage>> ways = new LinkedHashMap<>();
        new Area(layout, junction).passages().forEach(passage -> ways.computeIfAbsent(passage.from().road(), road ->
                new LinkedHashMap<>()).putIfAbsent(passage.to().road(), passage));
        ways.forEach((in, outs) -> {
            final Alignment line = layout.lines().get(in);
            if (line == null || line.road().length() < LONGEST) {
                return;
            }
            final double heading = line.end().heading();
            final List<Sign.Arrow> arrows = new ArrayList<>();
            outs.keySet().stream().map(layout.lines()::get).filter(out -> out != null).mapToDouble(out -> Math.clamp(
                    Math.IEEEremainder(out.start().heading() - heading, 360), -ROUND, ROUND)).distinct().sorted()
                    .forEach(turned -> arrows.add(new Sign.Arrow(0, 40, turned, 110)));
            if (!arrows.isEmpty()) {
                final Road road = line.road().road();
                final Side outer = road.strips().lined() == Side.LEFT ? Side.RIGHT : Side.LEFT;
                all.add(beside(line, line.road().length() - COMING, outer, fast(road), 300, 220, arrows));
            }
        });
    }

    /** A sign beside {@code line}, {@code s} along it, on {@code side}. */
    private Sign beside(final Alignment line, final double s, final Side side, final boolean fast, final double wide,
                        final double high, final List<Sign.Arrow> arrows) {
        final double out = (side == Side.RIGHT ? 1 : -1) * (line.road().edge(side, s) + OUT + wide / 2);
        return sign(line.at(s), out, fast, wide, high, arrows);
    }

    /** A sign {@code out} to the right of where a road is at {@code at}, facing its traffic. */
    private Sign sign(final Pose at, final double out, final boolean fast, final double wide, final double high,
                      final List<Sign.Arrow> arrows) {
        final double way = Math.toRadians(at.heading());
        return new Sign(at.x() + out * StrictMath.cos(way), at.z() - out * StrictMath.sin(way), at.up(), at.heading(),
                fast, wide, high, arrows);
    }

    private boolean fast(final Road road) {
        return layout.standards().rules(road.asked(), layout.network().over(road)).orElseThrow().motion().speed()
                >= FAST;
    }
}
