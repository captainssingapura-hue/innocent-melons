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
import melons.innocent.road.standard.Rules;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;
import org.junit.jupiter.api.Test;

import java.time.Year;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A road leaving a carriageway and one joining it: where each starts or should end found from the lanes the two have
 * there, whether those are handed over, shared or opened off the edge; on either side; and where the two part, as far
 * on as the curve that takes them apart takes to do it.
 */
class ForkedTest {

    private static final double LANE = 350;
    private static final double SHOULDER = 250;
    private static final double INNER = 50;
    private static final double AT = 60_000;
    private static final double RADIUS = 60_000;

    private final Standards standards = new Standards(List.of(new CommonStandard()));

    @Test
    void lanesHandedOverSharedOrOpenedOffTheEdge() {
        assertEquals(0, left(4, 3, 1).shared());
        assertEquals(1, left(4, 3, 2).shared());
        assertEquals(1, left(3, 3, 1).shared());
        assertEquals(2, left(3, 3, 2).shared());
        // three lanes kept of four, the fourth's right edge where the branch's lane begins, its own line past that
        assertEquals(-(INNER + 3 * LANE) + INNER, left(4, 3, 1).across(), 1e-6);
        assertEquals(-(INNER + 2 * LANE) + INNER, left(4, 3, 2).across(), 1e-6);
    }

    @Test
    void onTheRightFromTheLanesByTheLine() {
        final Forked right = forked(new Fork("exit", "main", AT, Side.RIGHT), 4, 2, 2);
        assertEquals(0, right.shared());
        assertEquals(0, right.across(), 1e-6);
    }

    @Test
    void startingWhereTheLanesAreHeadingAsTheyHead() {
        final Forked exit = left(4, 3, 1);
        final Pose main = exit.through().at(AT);
        final Pose gate = exit.gate();
        assertEquals(main.heading(), gate.heading(), 1e-9);
        assertEquals(-exit.across(), Math.hypot(gate.x() - main.x(), gate.z() - main.z()), 1e-6);
        // the road it is on bends to the right: tighter than its line on its right, and wider on its left
        assertTrue(exit.curvature() < exit.through().road().bend().at(AT).value());
    }

    @Test
    void partingAsFarOnAsTheirCurvesTake() {
        final Network network = network(new Fork("exit", "main", AT, Side.LEFT), 4, 3, 1);
        assertEquals(List.of(), network.problems());
        final Layout layout = new Layout(network, standards);
        final Forked forked = layout.forked(network.forks().getFirst()).orElseThrow();
        final Parting parting = new Parting(forked, layout.lines().get("branch"));
        // at the gate the branch's edge overlaps the shoulder beyond the lanes that stay
        assertEquals(-(SHOULDER + INNER), parting.until(0).getFirst().apart(), 1);
        final double nose = parting.nose(150).orElseThrow().out();
        // straight on from a road bending away round 600 m: apart by the square of how far, over twice that
        final double apart = SHOULDER + INNER + 150;
        assertEquals(Math.sqrt(2 * RADIUS * apart), nose, 0.35 * nose);
        assertTrue(parting.nose(1e7).isEmpty());
    }

    @Test
    void aRoadThatJoinsComingOutWhereItShould() {
        final Fork merge = new Fork("merge", "main", AT, Side.LEFT);
        final Road main = main(3, 4);
        final Alignment line = new Alignment(new Worked(main, rules(main), List.of(AT)), new Pose(0, 0, 0, 0));
        // laid back from where it should run in, a straight road starts so far behind there
        final Road straight = branch(1, new End.Placed(new Pose(0, 0, 0, 0)), merge.gate(), new Bend.Straight());
        final Pose gate = new Forked(merge, line, new Worked(straight, rules(straight))).gate();
        final double heading = Math.toRadians(gate.heading());
        final Pose start = new Pose(gate.x() - 20_000 * Math.sin(heading), gate.z() - 20_000 * Math.cos(heading), 0,
                gate.heading());
        final Network network = new Network(new Governed(CommonStandard.ANYONE, Year.of(2026)), List.of(main,
                branch(1, new End.Placed(start), merge.gate(), new Bend.Straight())), List.of(), List.of(merge),
                List.of(), List.of());
        assertEquals(List.of(), network.problems());
        final Layout.Joined joined = new Layout(network, standards).joined().getFirst();
        assertEquals(0, joined.off(), 1e-3);
        assertEquals(0, joined.aside(), 1e-9);
    }

    @Test
    void moreLanesThanThereAreAndComingOutBesideThemFound() {
        final Checks checks = new Checks(standards);
        final Fork exit = new Fork("exit", "main", AT, Side.LEFT);
        assertEquals(List.of(), checks.findings(network(exit, 4, 3, 1)));
        assertEquals(List.of(Finding.Kind.LANES), checks.findings(network(exit, 2, 2, 3)).stream()
                .map(Finding::kind).toList());
        final Fork merge = new Fork("merge", "main", AT, Side.LEFT);
        final Network astray = new Network(new Governed(CommonStandard.ANYONE, Year.of(2026)), List.of(main(3, 4),
                branch(1, new End.Placed(new Pose(0, 0, 0, 0)), merge.gate(), new Bend.Straight())), List.of(),
                List.of(merge), List.of(), List.of());
        assertEquals(List.of(Finding.Kind.ASTRAY), checks.findings(astray).stream().map(Finding::kind).toList());
    }

    private Forked left(final int before, final int after, final int lanes) {
        return forked(new Fork("exit", "main", AT, Side.LEFT), before, after, lanes);
    }

    private Forked forked(final Fork fork, final int before, final int after, final int lanes) {
        final Network network = network(fork, before, after, lanes);
        return new Layout(network, standards).forked(fork).orElseThrow();
    }

    private Network network(final Fork fork, final int before, final int after, final int lanes) {
        return new Network(new Governed(CommonStandard.ANYONE, Year.of(2026)), List.of(main(before, after),
                branch(lanes, fork.gate(), new End.Free(), new Bend.Straight())), List.of(), List.of(fork), List.of(),
                List.of());
    }

    /** A road of so many lanes before the fork and so many after, bending to the right all along. */
    private Road main(final int before, final int after) {
        final Bend right = new Bend.Curve(RADIUS, Side.RIGHT);
        return road("main", new CommonRoad.Expressway(CommonRoad.Expressway.Speed.KMH_80), 5,
                new End.Placed(new Pose(0, 0, 0, 0)), new End.Free(), List.of(section(before, 5, AT).bending(right),
                        section(after, 5, 40_000).bending(right)));
    }

    private Road branch(final int lanes, final End start, final End finish, final Bend bend) {
        return road("branch", new CommonRoad.Slip(CommonRoad.Slip.Speed.KMH_40), lanes, start, finish,
                List.of(section(lanes, lanes, 20_000).bending(bend)));
    }

    private Section section(final int lanes, final int most, final double length) {
        final List<Laid> laid = new ArrayList<>(List.of(new Laid(SHOULDER)));
        for (int k = most; k >= 1; k--) {
            laid.add(new Laid(k <= lanes ? LANE : 0));
        }
        laid.add(new Laid(INNER));
        return new Section(length, laid).rising(new Grade(1));
    }

    private Road road(final String name, final CommonRoad asked, final int most, final End start, final End finish,
                      final List<Section> sections) {
        final List<Strip> strips = new ArrayList<>(List.of(new Strip.Shoulder("outer")));
        for (int k = most; k >= 1; k--) {
            strips.add(new Strip.Lane("lane " + k, Strip.Way.WITH));
        }
        strips.add(new Strip.Shoulder("inner"));
        return new Road(name, asked, new Given.Derived<>(), new Given.Derived<>(), new Strips(strips, strips.size()),
                start, finish, sections, List.of(), List.of());
    }

    private Rules rules(final Road road) {
        return new CommonStandard().rules((CommonRoad) road.asked());
    }
}
