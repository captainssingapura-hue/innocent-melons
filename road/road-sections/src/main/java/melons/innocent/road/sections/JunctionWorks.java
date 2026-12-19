package melons.innocent.road.sections;

import melons.innocent.road.design.Outline;
import melons.innocent.road.design.Sweep;
import melons.innocent.road.spec.Pose;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

/** What can be told of a junction from its specification alone. */
public final class JunctionWorks implements Works {

    /** How far outside its edge a place is still taken as on it, in centimetres. */
    private static final double HAIR = 1e-2;
    /** How far round a way through goes, the widest first; what is wider has the whole of the room there is. */
    private static final List<Double> ROUND = List.of(1e9, 6_000.0, 4_000.0, 3_000.0, 2_000.0, 1_500.0, 1_200.0,
            1_000.0, 800.0, 600.0, 400.0);
    /** How far from the edge of the ground the middle of a way is to be, for a car to go by: but at its ends. */
    static final double CLEAR = 120;

    private final JunctionSection spec;
    private final JunctionSurface surface;
    private final List<Sweep> edges = new ArrayList<>();
    private final Outline outline;
    private final Map<Way, Sweep> paths = new HashMap<>();

    public JunctionWorks(final JunctionSection spec) {
        this.spec = spec;
        this.surface = new JunctionSurface(spec);
        final List<Mouth> mouths = spec.mouths();
        final List<Sweep.Spot> round = new ArrayList<>();
        for (int k = 0; k < mouths.size(); k++) {
            final Mouth one = mouths.get(k);
            final Mouth next = mouths.get((k + 1) % mouths.size());
            final Sweep edge = new Sweep(one.right(), one.inward(), next.left(), next.out(), one.corner() > 0
                    ? one.corner() : Double.POSITIVE_INFINITY);
            edges.add(edge);
            round.add(one.left());
            round.addAll(edge.points().subList(0, edge.points().size() - 1));
        }
        this.outline = new Outline(round);
    }

    @Override
    public JunctionSection spec() {
        return spec;
    }

    /** The edge round its ground. */
    Outline ground() {
        return outline;
    }

    @Override
    public List<Gate> comes() {
        return spec.mouths().stream().filter(Mouth::in).map(mouth -> new Gate(mouth.name(), mouth.end())).toList();
    }

    @Override
    public List<Gate> goes() {
        return spec.mouths().stream().filter(mouth -> !mouth.in()).map(mouth -> new Gate(mouth.name(), mouth.end()))
                .toList();
    }

    /** As far as the shortest way is from the one to the other. */
    @Override
    public double length(final String comes, final String goes) {
        return ways().stream().filter(way -> way.comes().equals(comes) && way.goes().equals(goes)).mapToDouble(way ->
                path(way).length()).min().orElseThrow();
    }

    @Override
    public OptionalDouble height(final double x, final double z) {
        return outline.within(x, z) < -HAIR ? OptionalDouble.empty() : OptionalDouble.of(surface.high(x, z));
    }

    @Override
    public List<Pose> outline(final double apart) {
        return standing(outline.points(), apart);
    }

    @Override
    public List<List<Pose>> sides(final double apart) {
        return edges.stream().map(edge -> standing(edge.points(), apart)).toList();
    }

    @Override
    public List<Way> ways() {
        return spec.ways().or(every());
    }

    private List<Way> every() {
        final List<Way> ways = new ArrayList<>();
        for (final Mouth in : spec.mouths().stream().filter(Mouth::in).toList()) {
            for (final Mouth out : spec.mouths().stream().filter(mouth -> !mouth.in()).toList()) {
                for (int k = 1; k <= (in.street().equals(out.street()) ? 0 : in.end().lanes().count()); k++) {
                    for (int j = 1; j <= out.end().lanes().count(); j++) {
                        ways.add(new Way(in.name(), k, out.name(), j));
                    }
                }
            }
        }
        return List.copyOf(ways);
    }

    @Override
    public List<Pose> path(final Way way, final double apart) {
        return standing(path(way).points(), apart);
    }

    /** The widest way round from the one lane to the other that keeps clear of the edges; or else the clearest. */
    Sweep path(final Way way) {
        return paths.computeIfAbsent(way, one -> {
            final Mouth in = spec.mouth(one.comes());
            final Mouth out = spec.mouth(one.goes());
            Sweep best = null;
            double clearest = Double.NEGATIVE_INFINITY;
            for (final double round : ROUND) {
                final Sweep sweep = new Sweep(in.lane(one.in()), in.inward(), out.lane(one.out()), out.out(), round);
                final double clear = clear(sweep);
                if (clear > clearest + 1) {
                    clearest = clear;
                    best = sweep;
                }
                if (clear >= CLEAR) {
                    return sweep;
                }
            }
            return best;
        });
    }

    /** How clear of the edge {@code sweep} keeps, at the least: as far from its ends as it is to be clear, and on. */
    double clear(final Sweep sweep) {
        final Sweep.Spot start = sweep.points().getFirst();
        final Sweep.Spot end = sweep.points().getLast();
        return sweep.points().stream().filter(spot -> far(spot, start) > CLEAR && far(spot, end) > CLEAR).mapToDouble(
                spot -> outline.within(spot.x(), spot.z())).min().orElse(CLEAR);
    }

    /** {@code places} and others between, so that none is further than {@code apart} from the next, each as high. */
    private List<Pose> standing(final List<Sweep.Spot> places, final double apart) {
        final List<Pose> standing = new ArrayList<>();
        for (int k = 0; k < places.size(); k++) {
            final Sweep.Spot at = places.get(k);
            if (k > 0) {
                final Sweep.Spot before = places.get(k - 1);
                final int steps = (int) Math.ceil(far(before, at) / apart);
                for (int j = 1; j < steps; j++) {
                    final double on = (double) j / steps;
                    standing.add(standing(before.x() + on * (at.x() - before.x()), before.z() + on * (at.z()
                            - before.z())));
                }
            }
            standing.add(standing(at.x(), at.z()));
        }
        return standing;
    }

    private Pose standing(final double x, final double z) {
        return new Pose(x, z, surface.high(x, z), 0);
    }

    private double far(final Sweep.Spot one, final Sweep.Spot other) {
        return StrictMath.hypot(one.x() - other.x(), one.z() - other.z());
    }
}
