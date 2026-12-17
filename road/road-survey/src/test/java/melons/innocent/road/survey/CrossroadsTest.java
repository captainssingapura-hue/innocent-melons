package melons.innocent.road.survey;

import melons.innocent.road.design.Area;
import melons.innocent.road.design.Fault;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Soundness;
import melons.innocent.road.spec.Authority;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Governed;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Laid;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.Separation;
import melons.innocent.road.spec.Side;
import melons.innocent.road.spec.Strip;
import melons.innocent.road.spec.Strips;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;
import org.junit.jupiter.api.Test;

import java.time.Year;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Streets laid out going on through each other end at a junction where they meet, and lie where they did. */
class CrossroadsTest {

    private static final double LONG = 40_000;

    private final Standards standards = new Standards(List.of(new CommonStandard()));

    /** A street of two lanes, one way, its line along its left edge, from a place and heading so. */
    private Road road(final String name, final double x, final double z, final double heading, final double length) {
        return new Road(name, new CommonRoad.Street(CommonRoad.Role.ARTERIAL, CommonRoad.Street.Speed.KMH_50),
                new Given.Derived<>(), new Given.Derived<>(), new Strips(List.of(new Strip.Shoulder("inner"),
                        new Strip.Lane("one", Strip.Way.WITH), new Strip.Lane("two", Strip.Way.WITH),
                        new Strip.Shoulder("outer")), 0), new End.Placed(new Pose(x, z, 0, heading)), new End.Free(),
                List.of(new Section(length, List.of(new Laid(50), new Laid(350), new Laid(350), new Laid(50)))),
                List.of(), List.of());
    }

    private Layout layout(final List<Road> roads, final List<Separation> over) {
        return new Layout(new Network(new Governed(new Authority("somebody", Optional.of(CommonStandard.ANYONE),
                Side.RIGHT), Year.of(2026)), roads, List.of(), List.of(), over, List.of()), standards);
    }

    /** Two ways along, two across, and one that only comes to them from the south: "East 1" is what goes east. */
    private Layout town(final List<Separation> over) {
        return layout(List.of(road("East 1", -20_000, -300, 90, LONG), road("East 2", 20_000, 300, 270, LONG),
                road("North 1", 300, -20_000, 0, LONG), road("North 2", -300, 20_000, 180, LONG),
                road("Side 1", 12_000, -300, 180, 10_000)), over);
    }

    private List<Meets.Place> places(final Layout layout) {
        return new Meets(layout, new TreeSet<>(layout.lines().keySet()), 3_500).places(Set.of("East 1", "East 2"));
    }

    private Crossroads crossroads(final Layout layout) {
        return new Crossroads(layout, places(layout), road -> road.substring(0, road.indexOf(' ')), place ->
                Optional.empty());
    }

    @Test
    void aCrossroadsAndATee() {
        final Layout layout = town(List.of());
        final Crossroads crossroads = crossroads(layout);
        final Network network = crossroads.network();
        assertEquals(List.of(), network.problems());
        assertEquals(List.of(), crossroads.said());
        assertEquals(List.of(4, 3), network.junctions().stream().map(Junction::arms).map(List::size).sorted((a, b) ->
                b - a).toList());
        assertEquals(Set.of("East x North", "East x Side"), network.junctions().stream().map(Junction::name)
                .collect(Collectors.toSet()));
        // each way along is cut at both; the side street, which begins at the one, has one piece
        assertEquals(List.of("East 1-1", "East 1-2", "East 1-3", "East 2-1", "East 2-2", "East 2-3", "North 1-1",
                "North 1-2", "North 2-1", "North 2-2", "Side 1-1"), network.roads().stream().map(Road::name).sorted()
                .toList());
        final Layout now = new Layout(network, standards);
        assertTrue(now.arrived().stream().allMatch(one -> one.off() < 0.1), "each comes to its mouth");
        network.roads().forEach(road -> {
            final Pose at = now.lines().get(road.name()).at(2_000);
            final String was = road.name().substring(0, road.name().indexOf('-'));
            assertEquals(layout.lines().get(was).at(0).heading(), at.heading(), 1e-6, road.name());
            assertEquals(0, Math.abs(Math.sin(Math.toRadians(at.heading()))) > 0.5 ? at.z() - layout.lines().get(was)
                    .at(0).z() : at.x() - layout.lines().get(was).at(0).x(), 1e-3, road.name() + " lies where it did");
        });
        assertEquals(List.of(), new Soundness(standards).faults(network).stream().map(Fault::said).toList());
        assertEquals(8, new Area(now, network.junctions().stream().filter(junction -> junction.arms().size() == 4)
                .findFirst().orElseThrow()).openings().size());
    }

    /** Where one is said to pass over the other they do not meet. */
    @Test
    void noneWhereOnePassesOver() {
        final List<Separation> over = List.of(over("North 1", "East 1", 19_700), over("North 1", "East 2", 20_300),
                over("North 2", "East 1", 20_300), over("North 2", "East 2", 19_700));
        assertEquals(1, places(town(over)).size());
    }

    private Separation over(final String upper, final String lower, final double near) {
        return new Separation(upper + " over " + lower, upper, lower, new Given.Stated<>(near), new Given.Derived<>());
    }
}
