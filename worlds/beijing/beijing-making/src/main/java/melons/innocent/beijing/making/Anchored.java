package melons.innocent.beijing.making;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Road;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.survey.Part;
import melons.innocent.road.survey.Redrawing;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Roads drawn again along the lines they had before something was done to them: a long one that begins from another
 * goes the way that one has it go there, and the least change in that, or in how it eases into its bends, takes it
 * further and further off its line. Here every one is held to its line all along, not only at its ends.
 *
 * @param before the roads as they lay before
 */
record Anchored(Layout before) implements Scalar {

    /**
     * {@code now}, each of {@code held} lying along the line of what it was before, from so far along that to so far:
     * by its name.
     */
    Network network(final Network now, final Standards standards, final Map<String, double[]> held) {
        final List<Road> parts = held.entrySet().stream().filter(one -> before.lines().containsKey(one.getKey())
                && now.road(one.getKey()).isPresent()).map(one -> {
                    final Alignment was = before.lines().get(one.getKey());
                    final Road part = new Part(was, one.getValue()[0], Math.min(one.getValue()[1], was.road()
                            .length())).road();
                    return new Road(one.getKey(), part.asked(), part.governed(), part.headroom(), part.strips(),
                            part.start(), part.finish(), part.sections(), List.of(), List.of());
                }).toList();
        final Map<String, Alignment> lines = new HashMap<>(new Layout(now, standards).lines());
        lines.putAll(new Layout(new Network(now.governed(), parts, List.of(), List.of(), List.of()), standards)
                .lines());
        return new Redrawing(new Layout(now, standards, lines), (road, s) -> 0).network();
    }
}
