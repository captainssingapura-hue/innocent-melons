package melons.innocent.beijing.making;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Layout;
import melons.innocent.road.mapping.Mapped;
import melons.innocent.road.mapping.MappedRoads;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.survey.Crossroads;
import melons.innocent.road.survey.Knitting;
import melons.innocent.road.tracing.Trace;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * The ring's roundabouts over it, put among the roads a map gave, and then among the city's as those are cut at their
 * junctions, which may call the roads round them by other names: each of those is known by the piece of the road it
 * was that is nearest the roundabout.
 *
 * @param all them
 */
record Roundabouts(List<Rounded> all) implements Scalar {

    private static final double EVERY = 2_000;
    /** How far apart two parts of a road round two of them are, at least, to be parts of their own. */
    private static final double GAP = 20_000;

    /** {@code was}, each of them in place. */
    MappedRoads in(final MappedRoads was, final Standards standards) {
        Network network = was.network();
        for (final Rounded rounded : all) {
            network = rounded.network(network);
        }
        network = new Trimmed(all).network(network, standards);
        final Layout layout = new Layout(network, standards);
        final Map<String, Mapped> before = was.roads().stream().collect(Collectors.toMap(mapped -> mapped.road()
                .name(), mapped -> mapped));
        return new MappedRoads(was.governed(), network.roads().stream().map(road -> new Mapped(road, Optional
                .ofNullable(before.get(road.name())).filter(mapped -> mapped.road().equals(road)).map(Mapped::real)
                .orElseGet(() -> real(layout.lines().get(road.name()))))).toList(), network.forks(), network
                        .separations(), network.junctions(), was.names());
    }

    /**
     * As much of each road round them as is near, put to {@code knitting}, those it has already as they are: the roads
     * as {@code before} has them, as they are called once {@code cut}.
     */
    void knitted(final Knitting knitting, final Network before, final Layout cut,
                 final List<Crossroads.Piece> pieces) {
        final Map<String, List<double[]>> parts = parts(before, cut, pieces);
        parts.forEach((road, some) -> {
            final boolean apart = some.size() > 1;
            for (int k = 0; k < some.size() && (apart || !knitting.has(road)); k++) {
                final double[] part = some.get(k);
                if (apart) {
                    knitting.with(road, part[0], part[1], road + " part at " + (k + 1));
                } else {
                    knitting.with(road, part[0], part[1]);
                }
            }
        });
        for (final Rounded rounded : all) {
            rounded.leaves().forEach(one -> knitting.leaving(part(one.road(), cut, pieces, rounded, parts),
                    part(one.off(), cut, pieces, rounded, parts), one.on() * 100));
            rounded.joins().forEach(one -> knitting.joining(part(one.road(), cut, pieces, rounded, parts),
                    part(one.onto(), cut, pieces, rounded, parts)));
        }
    }

    /**
     * As much of each road round them as is near, by the name it has once {@code cut}: where it is round more than one
     * and goes far round from the one to the other, a part at each.
     */
    private Map<String, List<double[]>> parts(final Network before, final Layout cut,
                                              final List<Crossroads.Piece> pieces) {
        final Map<String, List<double[]>> parts = new TreeMap<>();
        for (final Rounded rounded : all) {
            final Around around = new Around(rounded);
            for (final String road : around.wanted(before)) {
                final String now = named(road, cut, pieces, rounded);
                final double[] part = around.near(cut.lines().get(now));
                if (around.some(part)) {
                    parts.computeIfAbsent(now, key -> new ArrayList<>()).add(part);
                }
            }
        }
        parts.replaceAll((road, some) -> merged(some));
        return parts;
    }

    /** Those of {@code some} that overlap or nearly, made one. */
    private List<double[]> merged(final List<double[]> some) {
        final List<double[]> merged = new ArrayList<>();
        some.stream().sorted(Comparator.comparingDouble(part -> part[0])).forEach(part -> {
            if (!merged.isEmpty() && part[0] <= merged.getLast()[1] + GAP) {
                merged.getLast()[1] = Math.max(merged.getLast()[1], part[1]);
            } else {
                merged.add(part.clone());
            }
        });
        return merged;
    }

    /** What {@code road} is called now near {@code rounded}: the part of it round that, if it has parts. */
    private String part(final String road, final Layout cut, final List<Crossroads.Piece> pieces,
                        final Rounded rounded, final Map<String, List<double[]>> parts) {
        final String now = named(road, cut, pieces, rounded);
        final List<double[]> some = parts.getOrDefault(now, List.of());
        if (some.size() < 2) {
            return now;
        }
        final Around around = new Around(rounded);
        final double[] near = around.near(cut.lines().get(now));
        for (int k = 0; k < some.size(); k++) {
            if (some.get(k)[0] <= near[1] && some.get(k)[1] >= near[0]) {
                return now + " part at " + (k + 1);
            }
        }
        return now;
    }

    /** The roads that go on under them, by the names they have now. */
    Set<String> under(final Network before, final Layout cut, final List<Crossroads.Piece> pieces) {
        final Map<String, List<double[]>> parts = parts(before, cut, pieces);
        return all.stream().flatMap(rounded -> rounded.under().stream().map(road -> part(road, cut, pieces, rounded,
                parts))).collect(Collectors.toCollection(TreeSet::new));
    }

    /** What {@code road} is called now near {@code rounded}: the piece of it nearest that, if it was cut. */
    private String named(final String road, final Layout cut, final List<Crossroads.Piece> pieces,
                         final Rounded rounded) {
        final Pose middle = rounded.over().middle();
        return pieces.stream().filter(piece -> piece.was().equals(road)).map(piece -> piece.road().name())
                .filter(cut.lines()::containsKey).min(Comparator.comparingDouble(name -> far(cut.lines().get(name),
                        middle))).orElse(road);
    }

    private double far(final Alignment line, final Pose middle) {
        double near = Double.POSITIVE_INFINITY;
        for (double s = 0; s <= line.road().length(); s += EVERY / 4) {
            near = Math.min(near, Math.hypot(line.at(s).x() - middle.x(), line.at(s).z() - middle.z()));
        }
        return near;
    }

    /** The places a road's line goes by, as the real line of one no map road was made of. */
    private Trace real(final Alignment line) {
        final List<Trace.Place> places = new ArrayList<>();
        final int steps = (int) Math.max(1, Math.ceil(line.road().length() / EVERY));
        for (int k = 0; k <= steps; k++) {
            final Pose at = line.at(line.road().length() * k / steps);
            places.add(new Trace.Place(at.x(), at.z()));
        }
        return new Trace(places);
    }
}
