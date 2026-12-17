package melons.innocent.road.survey;

import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Fault;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Meeting;
import melons.innocent.road.design.Soundness;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.SectionValues;
import melons.innocent.road.spec.Side;
import melons.innocent.road.standard.Standards;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Finds room between roads that a map has on top of each other, or with none between them, and draws them again that
 * far aside. Of two that go opposite ways each gives way to the side traffic keeps to, half of what is wanted.
 * Of two that go the same way the slower gives way, away from the other. Near where it leaves or joins a road no
 * faster than it, that road gives way with it, as it has to come out there. What of it is still wanting once they are
 * drawn is found again, and added, and they are drawn again from where they were, until nothing is. A road between
 * two no slower that both push it gives little way, and they make the room.
 */
public final class Spacing {

    /** How much room there is to be between two, with some to spare, in centimetres. */
    private static final double ROOM = 140;
    /** How far apart along a road it is told how far aside it is wanted. */
    private static final double EVERY = 1_000;
    /** How far from where it leaves or joins a road gives way freely. */
    private static final double HELD = 20_000;
    private static final double LEAST = 1e-3;
    /** How much more the slower gives way: so many times over as fast as the other is, so many times that. */
    private static final double STIFF = 4;
    /** How little a road gives way that is pushed both ways within so far of there. */
    private static final double HEMMED = 0.03;
    private static final double ABOUT = 5_000;
    private static final int ROUNDS = 16;
    /** How little at once of what it is to give way a road does at least. */
    private static final double SLOWEST = 0.3;

    private final Standards standards;
    private final Layout layout;
    private final Map<String, double[]> aside = new HashMap<>();
    /** How far each has been pushed to its left all along it, and to its right, by any that is no slower. */
    private final Map<String, double[]> left = new HashMap<>();
    private final Map<String, double[]> right = new HashMap<>();
    /** How much of what it is to give way each does at once; and how much was wanting between it and others last. */
    private final Map<String, Double> pace = new HashMap<>();
    private final Map<String, Double> wanting = new HashMap<>();
    private Redrawing drawn;
    private Redrawing best;

    public Spacing(final Network network, final Standards standards) {
        this(network, standards, new SectionValues<>(List.of()));
    }

    /** The same, some sections {@code stated} to be so far to their left to begin with. */
    public Spacing(final Network network, final Standards standards, final SectionValues<Double> stated) {
        this.standards = standards;
        this.layout = new Layout(network, standards);
        layout.lines().forEach((road, line) -> aside.put(road, new double[(int) Math.ceil(line.road().length() / EVERY)
                + 1]));
        stated.said().forEach(said -> {
            final double[] all = aside.get(said.section().road());
            for (int k = 0; k < all.length; k++) {
                all[k] = k * EVERY >= said.section().from() && k * EVERY <= said.section().to() ? said.value() : all[k];
            }
        });
        double least = Double.MAX_VALUE;
        for (int round = 0; round < ROUNDS && least > 0; round++) {
            drawn = drawn == null ? new Redrawing(layout, this::aside) : drawn.again(this::aside);
            final Layout now = new Layout(drawn.network(), standards);
            final List<Between> close = new Soundness(standards).close(now).stream().flatMap(meeting -> meeting.spots()
                    .stream().map(spot -> new Between(place(now, meeting.road(), spot.s()), place(now, meeting.other(),
                            spot.t()), ROOM, ROOM - spot.gap()))).toList();
            final double all = close.stream().mapToDouble(Between::wanting).sum();
            if (all < least) {
                best = drawn;
                least = all;
            }
            paced(close);
            given(close).forEach((road, by) -> {
                for (int k = 0; k < by.length; k++) {
                    aside.get(road)[k] += pace.get(road) * by[k];
                }
            });
        }
    }

    /** Each road goes half as far as it would have, from now on, that has come no nearer to having its room. */
    private void paced(final List<Between> close) {
        final Map<String, Double> now = new HashMap<>();
        for (final Between between : close) {
            now.merge(between.one().road(), between.wanting(), Double::sum);
            now.merge(between.other().road(), between.wanting(), Double::sum);
        }
        aside.keySet().forEach(road -> {
            final boolean nearer = !now.containsKey(road) || !wanting.containsKey(road) || now.get(road)
                    < wanting.get(road);
            pace.merge(road, 1.0, (was, same) -> nearer ? was : Math.max(SLOWEST, was / 2));
        });
        wanting.clear();
        wanting.putAll(now);
    }

    /** The network, its roads drawn with room between them, and no road said to be over one it does not go across. */
    public Network network() {
        final Network spaced = best.network();
        final Set<String> nowhere = new Soundness(standards).faults(spaced).stream().filter(fault -> fault.kind()
                == Fault.Kind.NOWHERE).map(fault -> fault.road() + "/" + fault.other() + "/" + fault.from())
                .collect(Collectors.toSet());
        return new Network(spaced.governed(), spaced.roads(), spaced.junctions(), spaced.forks(),
                spaced.separations().stream().filter(over -> !nowhere.contains(over.upper() + "/" + over.lower() + "/"
                        + over.near().or(0.0))).toList(), spaced.landmarks());
    }

    /** Each road that could not be brought to where it was to be, and how far off it came. */
    public List<String> unmet() {
        return best.unmet();
    }

    /** How far to its left {@code road} is wanted {@code s} along it as it was. */
    private double aside(final String road, final double s) {
        final double[] all = aside.get(road);
        return all[Math.clamp(Math.round(s / EVERY), 0, all.length - 1)];
    }

    private Place place(final Layout now, final String road, final double s) {
        final Alignment line = now.lines().get(road);
        return new Place(road, s, line.at(s), line.road().edge(Side.LEFT, s), line.road().edge(Side.RIGHT, s),
                now.network().over(line.road().road()).by().keeps());
    }

    /** How much further to its left each road is to go, all along it, each of any two given its share. */
    private Map<String, double[]> given(final List<Between> all) {
        final Map<String, double[]> more = new HashMap<>();
        left.clear();
        right.clear();
        for (final Between between : all) {
            final double speed = speed(between.one().road());
            final double otherSpeed = speed(between.other().road());
            if (otherSpeed >= speed) {
                pushed(between.one(), between.way(), between.wanting());
            }
            if (speed >= otherSpeed) {
                pushed(between.other(), between.otherWay(), between.wanting());
            }
        }
        for (final Between between : all) {
            final Place one = between.one();
            final Place other = between.other();
            final boolean alike = speed(one.road()) == speed(other.road());
            final double gives = (alike ? LEAST + free(one) : 1 / Math.pow(speed(one.road()), STIFF))
                    * (squeezed(one) ? HEMMED : 1);
            final double otherGives = (alike ? LEAST + free(other) : 1 / Math.pow(speed(other.road()), STIFF))
                    * (squeezed(other) ? HEMMED : 1);
            give(one, between.way() * between.wanting() * gives / (gives + otherGives), more);
            give(other, between.otherWay() * between.wanting() * otherGives / (gives + otherGives), more);
        }
        return more;
    }

    private void pushed(final Place place, final int way, final double by) {
        give(place.road(), drawn.was(place.road(), place.s()), by, way > 0 ? left : right);
    }

    /** Whether a road is pushed both ways thereabouts: it cannot give way to either, and they have to. */
    private boolean squeezed(final Place place) {
        return left.containsKey(place.road()) && right.containsKey(place.road())
                && about(place, left.get(place.road())) && about(place, right.get(place.road()));
    }

    private boolean about(final Place place, final double[] pushed) {
        final double s = drawn.was(place.road(), place.s());
        final int first = Math.clamp(Math.round((s - ABOUT) / EVERY), 0, pushed.length - 1);
        final int last = Math.clamp(Math.round((s + ABOUT) / EVERY), 0, pushed.length - 1);
        return IntStream.rangeClosed(first, last).anyMatch(k -> pushed[k] > 0);
    }

    private void give(final Place place, final double by, final Map<String, double[]> more) {
        final double s = drawn.was(place.road(), place.s());
        give(place.road(), s, by, more);
        final Road road = layout.network().road(place.road()).orElseThrow();
        final double length = layout.lines().get(road.name()).road().length();
        with(road, road.start(), by * (1 - Math.clamp(s / HELD, 0, 1)), more);
        with(road, road.finish(), by * (1 - Math.clamp((length - s) / HELD, 0, 1)), more);
    }

    private void give(final String road, final double s, final double by, final Map<String, double[]> more) {
        final double[] all = more.computeIfAbsent(road, name -> new double[aside.get(name).length]);
        final int k = Math.clamp(Math.round(s / EVERY), 0, all.length - 1);
        all[k] = Math.abs(by) > Math.abs(all[k]) ? by : all[k];
    }

    /** The road {@code road} is at with an {@code end} gives way with it there, if it is no faster. */
    private void with(final Road road, final End end, final double by, final Map<String, double[]> more) {
        if (by != 0 && end instanceof End.Gate gate) {
            layout.network().fork(gate.piece()).filter(fork -> speed(fork.road()) <= speed(road.name())).ifPresent(
                    fork -> give(fork.road(), fork.at(), by, more));
        }
    }

    private double speed(final String name) {
        final Road road = layout.network().road(name).orElseThrow();
        return standards.rules(road.asked(), layout.network().over(road)).orElseThrow().motion().speed();
    }

    /** How freely a road may give way at a place: not at all where it leaves or joins another. */
    private double free(final Place place) {
        final Road road = layout.network().road(place.road()).orElseThrow();
        final double s = drawn.was(place.road(), place.s());
        final double start = road.start() instanceof End.Gate ? s : HELD;
        final double finish = road.finish() instanceof End.Gate ? layout.lines().get(road.name()).road().length() - s
                : HELD;
        return Math.clamp(Math.min(start, finish) / HELD, 0, 1);
    }
}
