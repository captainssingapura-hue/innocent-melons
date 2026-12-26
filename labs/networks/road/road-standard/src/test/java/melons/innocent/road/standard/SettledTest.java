package melons.innocent.road.standard;

import melons.innocent.road.core.Crossfall;
import melons.innocent.road.spec.Approach;
import melons.innocent.road.spec.Arm;
import melons.innocent.road.spec.Bend;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Governed;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Mouth;
import melons.innocent.road.spec.Laid;
import melons.innocent.road.spec.Limits;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.Side;
import melons.innocent.road.spec.Strip;
import melons.innocent.road.spec.Strips;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;
import org.junit.jupiter.api.Test;

import java.time.Year;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Roads settled by their standard: whatever is left unstated said, whatever is stated kept, and settled again the
 * same; a straight crowned and a curve banked into, the more the tighter; and a junction's corners as both its roads
 * allow.
 */
class SettledTest {

    private final Standards standards = new Standards(List.of(new CommonStandard()));
    private final Governed anyone = new Governed(CommonStandard.ANYONE, Year.of(2026));
    private final Strips strips = new Strips(List.of(new Strip.Footway("left footway"), new Strip.Kerb("kerb", 15),
            new Strip.Lane("out", Strip.Way.WITH), new Strip.Lane("back", Strip.Way.AGAINST)), 3);
    private final List<Laid> laid = List.of(new Laid(200), new Laid(15), new Laid(350), new Laid(350));
    private final CommonRoad arterial = new CommonRoad.Street(CommonRoad.Role.ARTERIAL,
            CommonRoad.Street.Speed.KMH_50);
    private final CommonRoad access = new CommonRoad.Street(CommonRoad.Role.ACCESS, CommonRoad.Street.Speed.KMH_30);

    @Test
    void whatIsUnstatedSaidWhatIsStatedKeptAndSettledAgainTheSame() {
        final Laid level = new Laid(350, new Given.Stated<>(new Crossfall(0)), new Given.Derived<>());
        final Section section = new Section(10_000, List.of(laid.get(0), laid.get(1), level, laid.get(3)))
                .within(new Limits(new Given.Stated<>(50.0), new Given.Derived<>(), new Given.Derived<>()));
        final Settling settling = settling(arterial);
        final Road settled = settling.settled(road("high street", arterial, new End.Free(), section));
        final Section now = settled.sections().getFirst();
        assertEquals(530, settled.headroom().or(0.0));
        assertEquals(List.of(2.0, 0.0, 0.0, 2.5), falls(now));
        assertEquals(50, now.limits().bank().or(0.0));
        assertEquals(600, now.limits().cutting().or(0.0));
        assertEquals(20, now.laid().getFirst().pavement().stated().orElseThrow().depth());
        assertEquals(settled, settling.settled(settled));
    }

    @Test
    void bankedIntoACurveTheMoreTheTighter() {
        final double tightest = new CommonStandard().rules(arterial).motion().tightest(4);
        assertEquals(List.of(2.0, 0.0, 4.0, 4.0), falls(curved(tightest, Side.RIGHT)));
        assertEquals(List.of(2.0, 0.0, -4.0, -4.0), falls(curved(tightest, Side.LEFT)));
        final double middling = falls(curved(tightest * 1.3, Side.RIGHT)).getLast();
        assertTrue(middling > 2.5 && middling < 4, "between: " + middling);
        assertEquals(List.of(2.0, 0.0, 2.5, 2.5), falls(curved(tightest * 3, Side.RIGHT)));
        // a slight bend keeps its crown
        assertEquals(List.of(2.0, 0.0, -2.5, 2.5), falls(curved(tightest * 20, Side.RIGHT)));
    }

    @Test
    void aCornerAsBothItsRoadsAllowUnlessItIsStated() {
        final Section section = new Section(10_000, laid);
        final Road side = new Road("mews", access, new Given.Derived<>(), new Given.Derived<>(), strips,
                new End.Gate("corner", "mews"), new End.Free(), List.of(section), List.of(), List.of());
        final Network network = new Network(anyone, List.of(new Road("high street", arterial, new Given.Derived<>(),
                new Given.Derived<>(), strips, new End.Placed(new Pose(0, 0, 0, 0)),
                new End.Gate("corner", "high street"), List.of(section), List.of(), List.of()), side),
                List.of(new Junction("corner", 0, 11_000, 0, List.of(
                        new Arm("mews", List.of(new Mouth("mews", 1_000, 0, 90)), new Given.Stated<>(900.0)),
                        new Arm(new Mouth("high street", 0, -1_000, 180))))), List.of(), List.of());
        assertEquals(List.of(), network.problems());
        assertEquals(List.of(), standards.problems(network));
        final Network settled = new Settled(standards).network(network);
        final List<Arm> now = settled.junctions().getFirst().arms();
        assertEquals(900, now.getFirst().corner().or(0.0));
        assertEquals(600, now.getLast().corner().or(0.0));
        assertEquals(new Approach.Eased(new Given.Stated<>(300.0), new Given.Stated<>(30.0)),
                now.getFirst().mouths().getFirst().approach().stated().orElseThrow());
        assertEquals(settled, new Settled(standards).network(settled));
    }

    private Section curved(final double radius, final Side toward) {
        return settling(arterial).settled(road("bend", arterial, new End.Free(), new Section(10_000, laid)
                .bending(new Bend.Curve(radius, toward)))).sections().getFirst();
    }

    private Settling settling(final CommonRoad asked) {
        return new Settling(standards.rules(asked, anyone).orElseThrow());
    }

    private List<Double> falls(final Section section) {
        return section.laid().stream().map(l -> Math.round(1e6 * l.fall().or(new Crossfall(99)).percent()) / 1e6)
                .toList();
    }

    private Road road(final String name, final CommonRoad asked, final End finish, final Section section) {
        return new Road(name, asked, new Given.Derived<>(), new Given.Derived<>(), strips,
                new End.Placed(new Pose(0, 0, 0, 0)), finish, List.of(section), List.of(), List.of());
    }
}
