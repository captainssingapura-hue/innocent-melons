package melons.innocent.driving.town;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Forked;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Parting;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
import melons.innocent.road.standard.Standards;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Where a road leaving another or joining it runs as one with it, from the gate out to the nose, nothing said of how
 * high it is: there it is as high as the other, which is for its laying out to tell. A place it passes over another, or
 * under, is never there, so nothing that asks for height is lost.
 *
 * @param standards what its roads are built to, and how far apart two roads' edges are at a nose
 */
record Noses(Standards standards) implements Scalar {

    /** {@code network}, nothing said of how high a road is between a gate it leaves or joins at and its nose. */
    Network cleared(final Network network) {
        final Layout layout = new Layout(network, standards);
        final Map<String, List<double[]>> runs = new HashMap<>();
        for (final Fork fork : network.forks()) {
            layout.forked(fork).ifPresent(forked -> run(forked, layout).ifPresent(run -> runs.computeIfAbsent(forked
                    .branch().road().name(), name -> new ArrayList<>()).add(run)));
        }
        return new Network(network.governed(), network.roads().stream().map(road -> runs.containsKey(road.name())
                ? cleared(road, runs.get(road.name())) : road).toList(), network.junctions(), network.forks(),
                network.separations(), network.landmarks());
    }

    /** Where along the branch at {@code forked} it runs as one with the other road: from where, to where. */
    private Optional<double[]> run(final Forked forked, final Layout layout) {
        final String name = forked.branch().road().name();
        final Road through = layout.network().road(forked.fork().road()).orElseThrow();
        final double nose = forked.fork().nose().or(standards.rules(through.asked(), layout.network().over(through))
                .orElseThrow().room().nose());
        final double length = layout.lines().get(name).road().length();
        return new Parting(forked, layout.lines().get(name)).nose(nose).map(at -> forked.leaving()
                ? new double[] {0, at.out()} : new double[] {length - at.out(), length});
    }

    /** {@code road}, nothing said of how high it is where its sections meet within any of {@code runs}. */
    private Road cleared(final Road road, final List<double[]> runs) {
        final List<Section> sections = new ArrayList<>();
        double s = 0;
        for (final Section section : road.sections()) {
            final double end = s + section.length().or(0.0);
            Section kept = section;
            if (within(s, runs) && s > 0) {
                kept = unsaid(kept, true);
            }
            if (within(end, runs) && end < road.length().orElseThrow()) {
                kept = unsaid(kept, false);
            }
            sections.add(kept);
            s = end;
        }
        return road.laid(sections);
    }

    private boolean within(final double s, final List<double[]> runs) {
        return runs.stream().anyMatch(run -> s > run[0] && s < run[1]);
    }

    /** {@code section}, how high it begins, or ends, not said. */
    private Section unsaid(final Section section, final boolean start) {
        return new Section(section.length(), section.slope(), section.bend(), section.laid(), section.limits(),
                start ? new Given.Derived<>() : section.start(), start ? section.end() : new Given.Derived<>());
    }
}
