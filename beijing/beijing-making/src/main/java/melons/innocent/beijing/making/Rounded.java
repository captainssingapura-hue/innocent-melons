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
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * A roundabout over the ring put into the roads a map gave, in place of what those were there: the roads that come to
 * it cut where it begins and brought to it, and those that were made of it taken out. A road that goes right through
 * it is cut in two, each piece coming to it on its own side.
 *
 * @param over    it
 * @param comes   the roads that come to it
 * @param gone    those that were made of it
 * @param under   those that go on under it
 * @param leaves  which roads near it begin from which, that the map has beginning of themselves
 * @param joins   which come out on which, that the map has ending by themselves
 * @param room    how much headroom those that go on under it have, by name, in metres, as signs there say
 * @param missing roads no map road was made of
 * @param also    other roads round it, as they are, to be made with it when it is made by itself
 */
record Rounded(RoundOver over, List<Come> comes, List<String> gone, List<String> under, List<Leave> leaves,
               List<Join> joins, Map<String, Double> room, List<Road> missing, List<String> also) implements Scalar {

    private static final double METRE = 100;
    private static final double EVERY = 50;

    /**
     * A road that comes to it, or goes out from it, as a piece of its own.
     *
     * @param side  on which side of the ring
     * @param arm   the arm it is of there
     * @param road  it
     * @param in    whether it comes in
     * @param x     about where it is cut, in metres
     * @param z     and along the map
     * @param piece what the piece is called: the road's own name, unless it goes on through on the other side
     */
    record Come(Side side, String arm, String road, boolean in, double x, double z, String piece) implements Scalar {
    }

    /** A road that begins from another, so much further {@code on} along that than it seems to, in metres. */
    record Leave(String road, String off, double on) implements Scalar {
    }

    /** A road that comes out on another. */
    record Join(String road, String onto) implements Scalar {
    }

    /** What is left of a road, from how far along it to how far, called so. */
    private record Cut(Road road, double from, double to) {
    }

    /** A place on what is left of a road. */
    private record Left(String road, double s) {
    }

    /** {@code was}, with what no map road was made of, with it in place. */
    Network network(final Network was) {
        final Set<String> named = was.roads().stream().map(Road::name).collect(Collectors.toSet());
        final Network all = new Network(was.governed(), Stream.concat(was.roads().stream(), missing.stream().filter(
                road -> !named.contains(road.name()))).toList(), was.junctions(), was.forks(), was.separations(),
                was.landmarks());
        final Layout layout = new Layout(all, new BeijingDefaults().standards());
        final Map<String, List<Cut>> cuts = comes.stream().collect(Collectors.groupingBy(Come::road, Collectors
                .mapping(come -> cut(layout.lines().get(come.road()), come), Collectors.toList())));
        final List<Road> roads = Stream.concat(all.roads().stream().filter(road -> !gone.contains(road.name()))
                .flatMap(road -> cuts.containsKey(road.name()) ? cuts.get(road.name()).stream().map(Cut::road)
                        : Stream.of(road)).map(road -> room.containsKey(road.name()) ? road.clear(room.get(road
                                .name()) * METRE) : road), over.bridges().stream()).toList();
        final List<Junction> junctions = Stream.concat(all.junctions().stream(), Stream.of(Side.LEFT, Side.RIGHT)
                .map(side -> over.junction(side, coming(layout, side)))).toList();
        final List<Fork> forks = all.forks().stream().filter(fork -> !gone.contains(fork.road())).flatMap(fork ->
                at(cuts, fork.road(), fork.at()).map(left -> new Fork(fork.name(), left.road(), left.s(), fork.side(),
                        fork.nose())).stream()).filter(fork -> roads.stream().anyMatch(road -> road.start().equals(fork
                                .gate()) || road.finish().equals(fork.gate()))).toList();
        final List<Separation> separations = new ArrayList<>(all.separations().stream().filter(one -> !gone.contains(
                one.upper()) && !gone.contains(one.lower())).flatMap(one -> at(cuts, one.upper(), one.near().or(0.0))
                        .flatMap(upper -> lower(cuts, layout, one).map(lower -> new Separation(one.name(), upper.road(),
                                lower, new Given.Stated<>(upper.s()), one.bridge()))).stream()).toList());
        over.bridges().forEach(bridge -> under.forEach(road -> separations.add(new Separation(bridge.name() + " over "
                + road, bridge.name(), road, new Given.Stated<>(crossed(layout.lines().get(road), bridge)), new Given
                        .Derived<>()))));
        return new Redrawing(new Layout(new Network(all.governed(), roads, junctions, forks, separations, all
                .landmarks()), new BeijingDefaults().standards()), (road, s) -> 0).network();
    }

    private List<RoundOver.Coming> coming(final Layout layout, final Side side) {
        return comes.stream().filter(come -> come.side() == side).map(come -> {
            final Alignment line = layout.lines().get(come.road());
            final Pose at = line.at(nearest(line, come.x() * METRE, come.z() * METRE));
            return new RoundOver.Coming(come.arm(), come.piece(), new Pose(at.x(), at.z(), 0, come.in() ? at
                    .heading() + 180 : at.heading()));
        }).toList();
    }

    /** What is left of a road cut where it comes to this. */
    private Cut cut(final Alignment line, final Come come) {
        final Road road = line.road().road();
        final double there = nearest(line, come.x() * METRE, come.z() * METRE);
        final double from = come.in() ? 0 : there;
        final double to = come.in() ? there : line.road().length();
        final Road part = new Camber().unsaid(new Part(line, from, to).road());
        final End gate = over.gate(come.side(), come.piece());
        return new Cut(new Road(come.piece(), road.asked(), road.governed(), road.headroom(), road.strips(), come.in()
                ? road.start() : gate, come.in() ? gate : road.finish(), part.sections(), List.of(), List.of()), from,
                to);
    }

    /** Where on what is left of {@code road} the place is that was {@code s} along it, if it is left. */
    private Optional<Left> at(final Map<String, List<Cut>> cuts, final String road, final double s) {
        return !cuts.containsKey(road) ? Optional.of(new Left(road, s)) : cuts.get(road).stream().filter(cut -> s
                >= cut.from() && s <= cut.to()).findFirst().map(cut -> new Left(cut.road().name(), s - cut.from()));
    }

    /** What is left of the road {@code over} goes over, there. */
    private Optional<String> lower(final Map<String, List<Cut>> cuts, final Layout layout, final Separation over) {
        if (!cuts.containsKey(over.lower())) {
            return Optional.of(over.lower());
        }
        final Pose there = layout.lines().get(over.upper()).at(over.near().or(0.0));
        return at(cuts, over.lower(), nearest(layout.lines().get(over.lower()), there.x(), there.z())).map(Left::road);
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
