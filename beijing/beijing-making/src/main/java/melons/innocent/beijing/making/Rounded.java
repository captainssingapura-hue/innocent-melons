package melons.innocent.beijing.making;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.beijing.roads.BeijingDefaults;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Separation;
import melons.innocent.road.spec.Side;
import melons.innocent.road.survey.Part;
import melons.innocent.road.survey.Redrawing;
import melons.innocent.road.survey.RoundOver;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * A roundabout over the ring put into the roads a map gave, in place of what those were there: the roads that come to
 * it cut where it begins and brought to it, and those that were made of it taken out.
 *
 * @param over   it
 * @param comes  the roads that come to it
 * @param gone   those that were made of it
 * @param under  those that go on under it
 * @param leaves which roads near it begin from which, that the map has beginning of themselves
 * @param room   how much headroom those that go on under it have, by name, in metres, as signs there say
 */
record Rounded(RoundOver over, List<Come> comes, List<String> gone, List<String> under,
               List<Leave> leaves, Map<String, Double> room) implements Scalar {

    private static final double METRE = 100;
    private static final double EVERY = 50;

    /**
     * A road that comes to it, or goes out from it.
     *
     * @param side on which side of the ring
     * @param arm  the arm it is of there
     * @param road it
     * @param in   whether it comes in
     * @param x    about where it is cut, in metres
     * @param z    and along the map
     */
    record Come(Side side, String arm, String road, boolean in, double x, double z) implements Scalar {
    }

    /** A road that begins from another, so much further {@code on} along that than it seems to, in metres. */
    record Leave(String road, String off, double on) implements Scalar {
    }

    /** What is left of a road, from how far along it. */
    private record Cut(Road road, double from, double to) {
    }

    /** {@code was} with it in place. */
    Network network(final Network was) {
        final Layout layout = new Layout(was, new BeijingDefaults().standards());
        final Map<String, Cut> cuts = new HashMap<>();
        comes.forEach(come -> cuts.put(come.road(), cut(layout.lines().get(come.road()), come)));
        final List<Road> roads = Stream.concat(was.roads().stream().filter(road -> !gone.contains(road.name())).map(
                road -> cuts.containsKey(road.name()) ? cuts.get(road.name()).road() : road).map(road -> room
                        .containsKey(road.name()) ? road.clear(room.get(road.name()) * METRE) : road), over.bridges()
                                .stream()).toList();
        final List<Junction> junctions = Stream.concat(was.junctions().stream(), Stream.of(Side.LEFT, Side.RIGHT).map(
                side -> over.junction(side, coming(layout, side)))).toList();
        final List<Fork> forks = was.forks().stream().filter(fork -> !gone.contains(fork.road())).flatMap(fork ->
                at(cuts, fork.road(), fork.at()).map(s -> new Fork(fork.name(), fork.road(), s, fork.side(), fork
                        .nose())).stream()).filter(fork -> roads.stream().anyMatch(road -> road.start().equals(fork
                                .gate()) || road.finish().equals(fork.gate()))).toList();
        final List<Separation> separations = new ArrayList<>(was.separations().stream().filter(one -> !gone.contains(
                one.upper()) && !gone.contains(one.lower())).flatMap(one -> at(cuts, one.upper(), one.near().or(0.0))
                        .map(s -> new Separation(one.name(), one.upper(), one.lower(), new Given.Stated<>(s), one
                                .bridge())).stream()).toList());
        over.bridges().forEach(bridge -> under.forEach(road -> separations.add(new Separation(bridge.name() + " over "
                + road, bridge.name(), road, new Given.Stated<>(crossed(layout.lines().get(road), bridge)), new Given
                        .Derived<>()))));
        return new Redrawing(new Layout(new Network(was.governed(), roads, junctions, forks, separations, was
                .landmarks()), new BeijingDefaults().standards()), (road, s) -> 0).network();
    }

    private List<RoundOver.Coming> coming(final Layout layout, final Side side) {
        return comes.stream().filter(come -> come.side() == side).map(come -> {
            final Alignment line = layout.lines().get(come.road());
            final Pose at = line.at(nearest(line, come.x() * METRE, come.z() * METRE));
            return new RoundOver.Coming(come.arm(), come.road(), new Pose(at.x(), at.z(), 0, come.in() ? at.heading()
                    + 180 : at.heading()));
        }).toList();
    }

    /** What is left of a road cut where it comes to this. */
    private Cut cut(final Alignment line, final Come come) {
        final Road road = line.road().road();
        final double there = nearest(line, come.x() * METRE, come.z() * METRE);
        final double from = come.in() ? 0 : there;
        final double to = come.in() ? there : line.road().length();
        final Road part = new Camber().unsaid(new Part(line, from, to).road());
        final End gate = over.gate(come.side(), come.road());
        return new Cut(new Road(road.name(), road.asked(), road.governed(), road.headroom(), road.strips(), come.in()
                ? road.start() : gate, come.in() ? gate : road.finish(), part.sections(), List.of(), List.of()), from,
                to);
    }

    /** How far along what is left of {@code road} the place is that was {@code s} along it, if it is left. */
    private Optional<Double> at(final Map<String, Cut> cuts, final String road, final double s) {
        final Cut cut = cuts.get(road);
        return cut == null ? Optional.of(s) : s < cut.from() || s > cut.to() ? Optional.empty() : Optional.of(s - cut
                .from());
    }

    /** How far along {@code bridge} it goes over a road. */
    private double crossed(final Alignment line, final Road bridge) {
        double best = 0;
        double near = Double.POSITIVE_INFINITY;
        for (double s = 0; s <= line.road().length(); s += EVERY) {
            final Pose at = line.at(s);
            final double far = over.off(bridge, at.x(), at.z());
            if (Math.hypot(at.x() - over.middle().x(), at.z() - over.middle().z()) < over.apart() && far < near) {
                near = far;
                best = over.along(bridge, at.x(), at.z());
            }
        }
        return best;
    }

    private double nearest(final Alignment line, final double x, final double z) {
        double best = 0;
        double near = Double.POSITIVE_INFINITY;
        for (double s = 0; s <= line.road().length(); s += EVERY) {
            final Pose at = line.at(s);
            final double far = Math.hypot(at.x() - x, at.z() - z);
            if (far < near) {
                near = far;
                best = s;
            }
        }
        return best;
    }
}
