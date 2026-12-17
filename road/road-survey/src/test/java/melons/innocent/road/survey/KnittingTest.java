package melons.innocent.road.survey;

import melons.innocent.road.design.Fault;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Soundness;
import melons.innocent.road.spec.Authority;
import melons.innocent.road.spec.Bend;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Governed;
import melons.innocent.road.spec.Laid;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.Side;
import melons.innocent.road.spec.Strip;
import melons.innocent.road.spec.Strips;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;
import org.junit.jupiter.api.Test;

import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Two streets that go on from each other made one, and a slip road that only comes near it made to come out on it. */
class KnittingTest {

    private final Standards standards = new Standards(List.of(new CommonStandard()));

    private Road road(final String name, final CommonRoad asked, final int lanes, final Pose from,
                      final List<Section> sections) {
        final List<Strip> strips = new ArrayList<>(List.of(new Strip.Shoulder("inner")));
        for (int k = 1; k <= lanes; k++) {
            strips.add(new Strip.Lane("lane " + k, Strip.Way.WITH));
        }
        strips.add(new Strip.Shoulder("outer"));
        return new Road(name, asked, new Given.Derived<>(), new Given.Derived<>(), new Strips(strips, 0),
                new End.Placed(from), new End.Free(), sections, List.of(), List.of());
    }

    private List<Laid> laid(final int lanes) {
        final List<Laid> laid = new ArrayList<>(List.of(new Laid(50)));
        for (int k = 0; k < lanes; k++) {
            laid.add(new Laid(350));
        }
        laid.add(new Laid(50));
        return laid;
    }

    @Test
    void oneStreetAndASlipRoadOntoIt() {
        final CommonRoad street = new CommonRoad.Street(CommonRoad.Role.ARTERIAL, CommonRoad.Street.Speed.KMH_50);
        final Section on = new Section(20_000, laid(3));
        // up from the south, round to the right, and left pointing at the street, not along it
        final Road slip = road("slip", new CommonRoad.Slip(CommonRoad.Slip.Speed.KMH_30), 1, new Pose(15_000, -15_000,
                0, 0), List.of(new Section(10_000, laid(1)), new Section(3_000 * Math.toRadians(60), laid(1)).bending(
                        new Bend.Curve(3_000, Side.RIGHT)), new Section(2_000, laid(1))));
        final Layout layout = new Layout(new Network(new Governed(new Authority("somebody", Optional.of(
                CommonStandard.ANYONE), Side.RIGHT), Year.of(2026)), List.of(road("first", street, 3, new Pose(0, 0, 0,
                        90), List.of(on)), road("then", street, 3, new Pose(20_000, 0, 0, 90), List.of(on)), slip),
                List.of(), List.of(), List.of()), standards);
        final Knitting knitting = new Knitting(layout).chained("avenue", List.of("first", "then")).with("slip")
                .joining("slip", "avenue");
        final Network network = knitting.network();
        assertEquals(List.of(), network.problems());
        assertEquals(List.of("avenue", "slip"), network.roads().stream().map(Road::name).toList());
        assertEquals(40_000, network.road("avenue").orElseThrow().length().orElseThrow(), 1);
        final Fork fork = network.forks().getFirst();
        assertEquals(Side.RIGHT, fork.side());
        final Layout.Joined joined = new Layout(network, standards).joined().getFirst();
        assertTrue(joined.off() < 1 && Math.abs(joined.aside()) < 0.01, joined.toString());
        // it lies where it did, but for where it turns to come alongside
        final Pose half = new Layout(network, standards).lines().get("slip").at(8_000);
        assertEquals(0, Math.hypot(half.x() - 15_000, half.z() + 7_000), 60);
        assertEquals(1, knitting.said().size());
        assertEquals(List.of(), new Soundness(standards).faults(network).stream().map(Fault::said).toList());
    }
}
