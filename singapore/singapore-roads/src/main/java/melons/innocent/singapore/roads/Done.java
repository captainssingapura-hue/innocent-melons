package melons.innocent.singapore.roads;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Side;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Which of the expressways are done so far: the carriageways of them all, with the slip roads from one to another, so
 * that the island may be gone round, each no further than to the last of those; and all the slip roads of the Central
 * Expressway.
 *
 * <p>Where a carriageway ends at what is no expressway, at Tuas, at Woodlands and at Changi, there is a way on that is
 * on no map, made up so that nobody comes to the end of the road: round to the carriageway that comes back; and from
 * the Pan-Island's west end onto the Ayer Rajah, which runs by there. What the map leaves wrong with them is settled
 * last ({@link Settled}).
 */
public record Done() implements StatelessFunctionalObject {

    private static final List<String> WHOLE = List.of("CTE");
    private static final List<String> THROUGH = List.of("AYE", "BKE", "ECP", "KJE", "KPE", "MCE", "PIE", "SLE", "TPE");
    /** How sharply a turn bends that goes right round, and one that only goes off to a side: one over the radius. */
    private static final double ROUND = 1 / 6_000.0;
    private static final double ASIDE = 1 / 20_000.0;
    private static final double ONTO = 460_000;

    /** Them out of {@code expressways}, which {@code layout} has laid out: level, as those are. */
    public Network of(final Expressways expressways, final Layout layout) {
        final Set<String> whole = new Entire(WHOLE).of(expressways, layout).roads().stream().map(Road::name)
                .collect(Collectors.toSet());
        final Network turned = new Turning(layout.standards()).with(new Heads(layout).off(new Tails(whole, layout).off(
                new Entire(WHOLE, THROUGH).of(expressways, layout))), List.of(
                round("slip Tuas", 3, "AYE 1", "AYE 2", 3_000, 3_000),
                round("slip Woodlands", 2, "BKE 1", "BKE 2", 2_000, 3_000),
                round("slip Changi", 2, "ECP 2", "ECP 1", 18_000, 3_000),
                new Turn("slip Tuas link", 2, "PIE 1", Side.LEFT, "AYE 2", ONTO, Side.LEFT, List.of(
                        new Turn.Part(0, 20_000, true), new Turn.Part(-ASIDE, 44_000, true),
                        new Turn.Part(0, 20_000, true)))));
        return new Settled(layout.standards()).in(turned);
    }

    /** Right round from the end of one carriageway to the start of the other: out to the left, round, and back in. */
    private Turn round(final String name, final int lanes, final String from, final String onto, final double before,
                       final double after) {
        return new Turn(name, lanes, from, Side.RIGHT, onto, 0, Side.RIGHT, List.of(new Turn.Part(0, before, false),
                new Turn.Part(-ROUND, 6_000, true), new Turn.Part(ROUND, 31_000, true),
                new Turn.Part(-ROUND, 6_000, true), new Turn.Part(0, after, false)));
    }
}
