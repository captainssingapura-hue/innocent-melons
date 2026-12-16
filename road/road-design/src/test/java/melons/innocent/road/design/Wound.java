package melons.innocent.road.design;

import melons.innocent.road.core.Grade;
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

import java.time.Year;
import java.util.List;

/**
 * A small network with something of everything that is worked out: a road winding both ways, up and down, a lane added
 * and dropped; one that leaves it; and one that leaves that. Run, it says each one's fingerprint.
 */
final class Wound {

    private static final Bend STRAIGHT = new Bend.Straight();

    private final Fork exit = new Fork("exit", "main", 75_000, Side.LEFT);
    private final Fork further = new Fork("further", "ramp", 22_000.5, Side.RIGHT);

    public static void main(final String[] args) {
        System.out.println(new Wound().prints());
    }

    /** Each road's fingerprint. */
    String prints() {
        final Layout layout = layout(network().roads());
        return String.join(" ", layout.lines().entrySet().stream().map(line -> line.getKey() + " "
                + line.getValue().fingerprint()).toList());
    }

    /** {@code roads} of it alone, laid out, with every fork on them, its branch there or not. */
    Layout layout(final List<Road> roads) {
        final List<String> names = roads.stream().map(Road::name).toList();
        return new Layout(new Network(network().governed(), roads, List.of(), network().forks().stream()
                .filter(fork -> names.contains(fork.road())).toList(), List.of(), List.of()),
                new Standards(List.of(new CommonStandard())));
    }

    Network network() {
        final Road main = road("main", new CommonRoad.Expressway(CommonRoad.Expressway.Speed.KMH_80),
                new End.Placed(new Pose(123_456.7, -98_765.4, 1_500, 33.3)), List.of(
                        section(30_000, 2, STRAIGHT, 1.5), section(45_000, 3, curve(70_000, Side.RIGHT), -2.25),
                        section(40_000, 2, curve(55_000, Side.LEFT), 0.4), section(35_000, 3, STRAIGHT, 3),
                        section(30_000, 2, curve(90_000.5, Side.LEFT), -1.1)));
        final Road ramp = road("ramp", new CommonRoad.Slip(CommonRoad.Slip.Speed.KMH_40), exit.gate(), List.of(
                section(12_000, 1, STRAIGHT, 2), section(20_000, 2, curve(9_000, Side.LEFT), -3)));
        final Road spur = road("spur", new CommonRoad.Slip(CommonRoad.Slip.Speed.KMH_30), further.gate(), List.of(
                section(9_000, 1, curve(6_000, Side.RIGHT), 1)));
        return new Network(new Governed(CommonStandard.ANYONE, Year.of(2026)), List.of(main, ramp, spur), List.of(),
                List.of(exit, further), List.of(), List.of());
    }

    private Bend curve(final double radius, final Side toward) {
        return new Bend.Curve(radius, toward);
    }

    private Section section(final double length, final int lanes, final Bend bend, final double slope) {
        return new Section(length, List.of(new Laid(250), new Laid(lanes > 2 ? 350 : 0), new Laid(lanes > 1 ? 350 : 0),
                new Laid(365), new Laid(50))).rising(new Grade(slope)).bending(bend);
    }

    private Road road(final String name, final CommonRoad asked, final End start, final List<Section> sections) {
        final Strip.Way with = Strip.Way.WITH;
        return new Road(name, asked, new Given.Derived<>(), new Given.Derived<>(), new Strips(List.of(
                new Strip.Shoulder("outer"), new Strip.Lane("lane 3", with), new Strip.Lane("lane 2", with),
                new Strip.Lane("lane 1", with), new Strip.Shoulder("inner")), 5), start, new End.Free(), sections,
                List.of(), List.of());
    }
}
