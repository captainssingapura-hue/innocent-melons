package melons.innocent.earth.regions;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Study;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * A study with its borders where the land has them: those that follow a river or the foot of mountains brought to it,
 * and the rest as they are drawn but for their ends, which go with the borders they meet or all but reach.
 *
 * @param ground the land round it
 */
record Fitted(Ground ground) {

    /** A line is evened out over so many cells either way, and is no further off than this many kilometres then. */
    private static final int EVENED = 2;
    private static final double OFF = 0.8;
    /** An end drawn no further than this many kilometres from another border is meant to be on it. */
    private static final double REACHES = 10;
    /** Nor is the sea further than this many from where such an end is now. */
    private static final double FAR = 60;

    /** {@code study} so. */
    Study of(final Study study) {
        if (study.borders().isEmpty()) {
            return study;
        }
        final Following following = new Following(ground);
        final Joints joints = new Joints(ground, following, study.borders());
        final List<Border> rivers = brought(study.borders().stream().filter(border -> border.follows() == Follows.RIVER)
                .toList(), following, joints, Set.of());
        final Set<Integer> under = rivers.stream().flatMap(river -> new Drawn(river.line()).over(ground).boxed())
                .flatMap(cell -> IntStream.range(0, 9).mapToObj(one -> ground.beside(cell, one / 3 - 1, one % 3 - 1)))
                .collect(Collectors.toSet());
        final List<Border> others = new ArrayList<>(brought(study.borders().stream().filter(border -> border.follows()
                != Follows.RIVER).toList(), following, joints, under));
        final List<Border> left = new ArrayList<>(rivers);
        final List<Border> borders = study.borders().stream().map(border -> (border.follows() == Follows.RIVER ? left
                : others).removeFirst()).toList();
        final List<Border> tied = IntStream.range(0, borders.size()).mapToObj(one -> tied(one, study.borders(), borders,
                joints)).toList();
        return new Study(study.name(), study.said(), study.middle(), study.wide(), tied, study.regions(), study
                .places(), study.read());
    }

    /** Borders brought to where they go, each by itself and all at once, for none asks where another of them goes. */
    private List<Border> brought(final List<Border> borders, final Following following, final Joints joints,
                                 final Set<Integer> rivers) {
        return borders.parallelStream().map(border -> new Border(border.name(), border.follows(), border.over(), line(
                border, following, joints, rivers))).toList();
    }

    /** A border, each end of it that meets no other brought on to the one it was drawn to all but reach, or the sea. */
    private Border tied(final int one, final List<Border> drawn, final List<Border> fitted, final Joints joints) {
        final Border was = drawn.get(one);
        final List<Spot> line = new ArrayList<>(fitted.get(one).line());
        onto(was.line().getFirst(), line.getFirst(), one, drawn, fitted, joints).ifPresent(line::addFirst);
        onto(was.line().getLast(), line.getLast(), one, drawn, fitted, joints).ifPresent(line::addLast);
        return new Border(was.name(), was.follows(), was.over(), line);
    }

    private Optional<Spot> onto(final Spot end, final Spot now, final int one, final List<Border> drawn,
                                final List<Border> fitted, final Joints joints) {
        if (joints.shared(end) || ground.sea(ground.cell(end))) {
            return Optional.empty();
        }
        return IntStream.range(0, drawn.size()).filter(other -> other != one).filter(other -> new Drawn(drawn.get(other)
                .line()).off(end) < REACHES).boxed().min(Comparator.comparingDouble(other -> new Drawn(drawn.get(other)
                .line()).off(end))).map(other -> new Drawn(fitted.get(other).line()).nearest(now)).or(() -> ground.sea(
                end, REACHES).flatMap(sea -> ground.sea(now, FAR)));
    }

    private List<Spot> line(final Border border, final Following following, final Joints joints,
                            final Set<Integer> rivers) {
        final List<Spot> drawn = border.line();
        if (!following.found(border)) {
            return drawn.stream().map(joints::now).toList();
        }
        final List<Spot> line = new ArrayList<>(List.of(joints.now(drawn.getFirst())));
        int from = 0;
        for (int to = 1; to < drawn.size(); to++) {
            if (joints.joint(drawn.get(to))) {
                final Spot begins = joints.now(drawn.get(from));
                final Spot ends = joints.now(drawn.get(to));
                final List<Integer> way = new Course(ground, following, border, new Drawn(drawn.subList(from,
                        to + 1)).legs(), rivers).way(ground.cell(begins), ground.cell(ends));
                final List<Spot> even = simple(evened(way, begins, ends));
                line.addAll(even.subList(1, even.size()));
                from = to;
            }
        }
        return line;
    }

    private List<Spot> evened(final List<Integer> way, final Spot begins, final Spot ends) {
        final List<Spot> cells = way.stream().map(ground::spot).toList();
        final List<Spot> even = new ArrayList<>(List.of(begins));
        for (int one = 1; one < cells.size() - 1; one++) {
            final int round = Math.min(EVENED, Math.min(one, cells.size() - 1 - one));
            final List<Spot> some = cells.subList(one - round, one + round + 1);
            even.add(new Spot(some.stream().mapToDouble(Spot::north).average().orElseThrow(), some.stream().mapToDouble(
                    Spot::east).average().orElseThrow()));
        }
        even.add(ends);
        return even;
    }

    /** The same line with no more corners than it needs. */
    private List<Spot> simple(final List<Spot> line) {
        final Leg whole = new Leg(line.getFirst(), line.getLast());
        final int most = IntStream.range(1, Math.max(1, line.size() - 1)).boxed().max((one, other) -> Double.compare(
                whole.off(line.get(one)), whole.off(line.get(other)))).orElse(0);
        if (most == 0 || whole.off(line.get(most)) < OFF) {
            return List.of(line.getFirst(), line.getLast());
        }
        final List<Spot> all = new ArrayList<>(simple(line.subList(0, most + 1)));
        final List<Spot> rest = simple(line.subList(most, line.size()));
        all.addAll(rest.subList(1, rest.size()));
        return all;
    }
}
