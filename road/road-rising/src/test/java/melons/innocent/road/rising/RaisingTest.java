package melons.innocent.road.rising;

import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.Carrier;
import melons.innocent.road.spec.Elevation;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Governed;
import melons.innocent.road.spec.Laid;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.RoadSection;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.SectionValues;
import melons.innocent.road.spec.Separation;
import melons.innocent.road.spec.Side;
import melons.innocent.road.spec.Stretch;
import melons.innocent.road.spec.Strip;
import melons.innocent.road.spec.Strips;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;
import org.junit.jupiter.api.Test;

import java.time.Year;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * One road over another: high enough where they cross, back on the ground at both its ends, no steeper than it may be
 * and never under the ground, the lower left level; a road that leaves it on its way up as high as it is; and two that
 * are each said to pass over the other told of, one of them left out.
 */
class RaisingTest {

    private static final double CLEAR = 6.5;
    private static final double LENGTH = 120_000;

    private final Standards standards = new Standards(List.of(new CommonStandard()));
    private final Raising raising = new Raising(standards, CLEAR);
    private final Road under = road("under", new End.Placed(new Pose(-LENGTH / 2, 0, 0, 90)), LENGTH);
    private final Road over = road("over", new End.Placed(new Pose(0, -LENGTH / 2, 0, 0)), LENGTH);
    private final Fork exit = new Fork("exit", "over", 50_000, Side.LEFT);

    @Test
    void highEnoughWhereTheyCrossAndDownAtBothEnds() {
        final Raising.Raised raised = raising.raised(network(List.of(under, over), List.of(), List.of("over")));
        assertEquals(List.of(), raised.left());
        final Layout layout = new Layout(raised.network(), standards);
        final Alignment upper = layout.lines().get("over");
        assertEquals(CLEAR * 100, upper.at(LENGTH / 2).up(), 20);
        assertEquals(0, upper.at(0).up(), 5);
        assertEquals(0, upper.end().up(), 5);
        for (double s = 0; s <= LENGTH; s += 500) {
            assertTrue(upper.at(s).up() > -2, "under the ground at " + s);
            assertTrue(Math.abs(upper.road().slope().at(s).percent()) < 4.1, "too steep at " + s);
            assertEquals(0, layout.lines().get("under").at(s).up(), 5);
        }
    }

    @Test
    void oneThatLeavesItOnItsWayUpAsHighAsItIs() {
        final Road ramp = road("ramp", exit.gate(), 60_000);
        final Raising.Raised raised = raising.raised(network(List.of(under, over, ramp), List.of(exit),
                List.of("over")));
        final Layout layout = new Layout(raised.network(), standards);
        final double there = layout.lines().get("over").at(exit.at()).up();
        assertTrue(there > 100, "not on its way up yet: " + there);
        assertEquals(there, layout.lines().get("ramp").at(0).up(), 1e-6);
        for (double s = 0; s < 4_000; s += 500) {
            assertEquals(layout.lines().get("over").at(exit.at() + s).up(), layout.lines().get("ramp").at(s).up(), 10);
        }
    }

    @Test
    void twoEachSaidToPassOverTheOtherToldOf() {
        final Raising.Raised raised = raising.raised(network(List.of(under, over), List.of(),
                List.of("over", "under")));
        assertEquals(1, raised.left().size(), raised.left().toString());
    }

    @Test
    void raisedALittleAndUnderTheGroundInATunnel() {
        final double from = 100_000;
        final double to = 140_000;
        final Road sunk = new Road("sunk", under.asked(), under.governed(), under.headroom(), under.strips(),
                new End.Placed(new Pose(0, 0, 0, 0)), under.finish(), List.of(under.sections().getFirst()
                        .then(240_000)), List.of(), List.of(new Stretch(from, to, new Carrier.Tunnel())));
        final Alignment line = new Layout(new Raising(standards, new Levels(CLEAR, 1.2, 7, 12)).raised(network(
                List.of(sunk), List.of(), List.of())).network(), standards).lines().get("sunk");
        assertEquals(120, line.at(30_000).up(), 50);
        assertEquals(120, line.at(210_000).up(), 50);
        for (double s = 0; s <= 240_000; s += 500) {
            final double up = line.at(s).up();
            assertTrue(Math.abs(line.road().slope().at(s).percent()) < 5.2, "too steep at " + s);
            assertTrue(s < from || s > to || up < -650, "not deep enough at " + s + ": " + up);
            assertTrue(s > 40_000 && s < 200_000 || up > -5, "under the ground far from its tunnel, at " + s);
        }
        assertEquals(-1_200, line.at((from + to) / 2).up(), 60);
    }

    /** An elevation said is kept, whatever else there is; the road comes to it and from it as gently as it may. */
    @Test
    void asHighAsItIsSaidToBe() {
        final Raising.Raised raised = raised("under", 50_000, 70_000, new Elevation.Absolute(-1_500));
        assertEquals(List.of(), raised.left());
        assertEquals(List.of(), raised.unmet());
        final Layout layout = new Layout(raised.network(), standards);
        final Alignment low = layout.lines().get("under");
        for (double s = 52_000; s <= 68_000; s += 500) {
            assertEquals(-1_500, low.at(s).up(), 25, "not as deep as is said, at " + s);
        }
        for (double s = 0; s <= LENGTH; s += 500) {
            assertTrue(Math.abs(low.road().slope().at(s).percent()) < 5.2, "too steep at " + s);
        }
        // with so much room under it already, the other need not rise
        assertEquals(0, layout.lines().get("over").at(LENGTH / 2).up(), 30);
        // told from the ground it is the same, while that is flat
        assertEquals(raised.network(), raised("under", 50_000, 70_000, new Elevation.Relative(Elevation.Level.GROUND,
                -1_500)).network());
    }

    @Test
    void whatCannotBeSaidSoAndWhatCannotBeKnown() {
        // 20 m up 100 m from where it begins on the ground: it is there, as is said, and told to be too steep
        final Raising.Raised raised = raised("over", 10_000, 30_000, new Elevation.Absolute(2_000));
        assertEquals(2_000, new Layout(raised.network(), standards).lines().get("over").at(20_000).up(), 150);
        assertEquals(1, raised.unmet().size());
        assertTrue(raised.unmet().getFirst().startsWith("over is as steep as"), raised.unmet().getFirst());
        assertThrows(IllegalArgumentException.class, () -> raised("under", 50_000, 70_000, new Elevation.Relative(
                Elevation.Level.SEABED, -1_400)));
        assertThrows(IllegalArgumentException.class, () -> raised("no road", 0, 10, new Elevation.Absolute(0)));
    }

    private Raising.Raised raised(final String road, final double from, final double to, final Elevation elevation) {
        return raising.raised(network(List.of(under, over), List.of(), List.of("over")), Set.of(), new Stated(
                new SectionValues<>(List.of(new SectionValues.Said<>(new RoadSection(road, from, to), elevation))),
                new FlatLand()));
    }

    @Test
    void whatIsOnABridgeFoundOverWhatIsNot() {
        final Road bridged = new Road("over", over.asked(), over.governed(), over.headroom(), over.strips(),
                over.start(), over.finish(), over.sections(), List.of(), List.of(new Stretch(50_000, 70_000,
                        new Carrier.Bridge())));
        final List<Separation> found = new Unsaid(network(List.of(under, bridged), List.of(), List.of()), standards)
                .said().separations();
        assertEquals(1, found.size());
        assertEquals("over", found.getFirst().upper());
        assertEquals(LENGTH / 2, found.getFirst().near().or(0.0), 1_500);
        // said already, it is not said again; and with nothing to tell them apart, they meet on the level
        assertEquals(1, new Unsaid(network(List.of(under, bridged), List.of(), List.of("over")), standards).said()
                .separations().size());
        assertEquals(0, new Unsaid(network(List.of(under, over), List.of(), List.of()), standards).said()
                .separations().size());
    }

    private Network network(final List<Road> roads, final List<Fork> forks, final List<String> uppers) {
        return new Network(new Governed(CommonStandard.ANYONE, Year.of(2026)), roads, List.of(), forks,
                uppers.stream().map(upper -> new Separation(upper + " on top", upper, upper.equals("over") ? "under"
                        : "over", new Given.Derived<>(), new Given.Derived<>())).toList(), List.of());
    }

    private Road road(final String name, final End start, final double length) {
        return new Road(name, new CommonRoad.Expressway(CommonRoad.Expressway.Speed.KMH_80), new Given.Derived<>(),
                new Given.Derived<>(), new Strips(List.of(new Strip.Lane("one", Strip.Way.WITH),
                        new Strip.Lane("two", Strip.Way.WITH)), 2), start, new End.Free(), List.of(
                                new Section(length, List.of(new Laid(350), new Laid(350)))), List.of(), List.of());
    }
}
