package melons.innocent.singapore.roads;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Layout;
import melons.innocent.road.mapping.Likeness;
import melons.innocent.road.mapping.Mapped;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Road;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Which slip roads of the map are no slip roads, but ways through a junction of streets at the end of one: a stub from
 * it to the street; and a turn from one slip road to another, which goes round a corner as no road laid out does, so
 * that it lies well off the one that was mapped. They wait for the streets. One that is left hanging from neither end,
 * the others gone, is gone too.
 *
 * @param expressways all the roads, with what each was made from
 * @param layout      them laid out
 */
record Links(Expressways expressways, Layout layout) implements Scalar {

    /** How long a stub is, at most, in centimetres. */
    private static final double STUB = 5_000;
    /** How far off where it was mapped a turn strays, at least somewhere. */
    private static final double OFF = 1_500;

    /** Their names, among {@code slips}. */
    Set<String> of(final List<String> slips) {
        final Set<String> links = expressways.roads().stream().filter(mapped -> slips.contains(mapped.road().name())
                && (stub(mapped.road()) || turn(mapped, slips))).map(mapped -> mapped.road().name())
                .collect(Collectors.toCollection(HashSet::new));
        boolean more = true;
        while (more) {
            more = links.addAll(slips.stream().filter(slip -> !links.contains(slip) && loose(slip, links)).toList());
        }
        return links;
    }

    /** Whether a road is a short one that ends, or begins, at no other. */
    private boolean stub(final Road road) {
        return layout.lines().get(road.name()).road().length() < STUB
                && !(road.start() instanceof End.Gate && road.finish() instanceof End.Gate);
    }

    private boolean turn(final Mapped mapped, final List<String> slips) {
        final String name = mapped.road().name();
        return forks(name).stream().map(fork -> fork.road().equals(name) ? branch(fork) : fork.road())
                .allMatch(slips::contains) && new Likeness().strays(mapped, layout.lines().get(name)) > OFF;
    }

    /** Whether nothing is left for a road to leave or join, nor anything that leaves or joins it. */
    private boolean loose(final String slip, final Set<String> links) {
        return forks(slip).stream().allMatch(fork -> links.contains(fork.road().equals(slip) ? branch(fork)
                : fork.road()));
    }

    private List<Fork> forks(final String road) {
        return layout.network().forks().stream().filter(fork -> fork.road().equals(road) || branch(fork).equals(road))
                .toList();
    }

    private String branch(final Fork fork) {
        final Network network = layout.network();
        return network.at(fork.name(), Fork.GATE).map(Road::name).orElseThrow();
    }
}
