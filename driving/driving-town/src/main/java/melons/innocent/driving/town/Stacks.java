package melons.innocent.driving.town;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Separation;
import melons.innocent.road.standard.Standards;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Stacks on a network, each where two of its expressways cross: their ways off and on laid out first, all at once, then
 * their flyovers off and on those, and which of their roads passes over which.
 *
 * @param stacks    them
 * @param standards what their roads are built to
 */
record Stacks(List<Stack> stacks, Standards standards) implements Scalar {

    Stacks {
        stacks = List.copyOf(stacks);
    }

    /**
     * What they make of the network that {@code drawing} draws with so many more slip roads: it with all their ways,
     * and which passes over which said; and which level each of their flyovers is on.
     *
     * @param network it
     * @param levels  which level each flyover is on, by its name
     */
    record Built(Network network, Map<String, Integer> levels) implements Scalar {
    }

    /** Their ways off, on and over, on the network {@code drawing} draws with them. */
    Built built(final Function<List<Slip>, Network> drawing) {
        final Layout flat = new Layout(drawing.apply(List.of()), standards);
        final List<Slip> rights = stacks.stream().flatMap(stack -> stack.rights(flat).stream()).toList();
        final Layout laid = new Layout(drawing.apply(rights), standards);
        final Map<Stack, List<Slip>> own = new LinkedHashMap<>();
        stacks.forEach(stack -> own.put(stack, stack.slips(laid, rights.stream().filter(right -> right.street()
                .name().startsWith(stack.name() + ", ")).toList())));
        final Network drawn = drawing.apply(own.values().stream().flatMap(List::stream).toList());
        final Layout layout = new Layout(drawn, standards);
        final List<Separation> over = new ArrayList<>(drawn.separations());
        final Map<String, Integer> levels = new LinkedHashMap<>();
        own.forEach((stack, slips) -> {
            final Stack.Stacked said = stack.stacked(layout, slips);
            over.addAll(said.over());
            levels.putAll(said.levels());
        });
        return new Built(new Network(drawn.governed(), drawn.roads(), drawn.junctions(), drawn.forks(), over,
                drawn.landmarks()), levels);
    }
}
