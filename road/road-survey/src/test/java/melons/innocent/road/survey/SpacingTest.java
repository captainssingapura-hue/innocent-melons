package melons.innocent.road.survey;

import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Soundness;
import melons.innocent.road.spec.Authority;
import melons.innocent.road.spec.Bend;
import melons.innocent.road.spec.Carrier;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Governed;
import melons.innocent.road.spec.Laid;
import melons.innocent.road.spec.Mirrored;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Small networks a map might give, with one thing wrong between two of their roads, drawn again: nothing is wrong
 * between them any more, only what had to give way has, and what is at a place along a road has stayed there.
 */
class SpacingTest {

    private static final CommonRoad FAST = new CommonRoad.Expressway(CommonRoad.Expressway.Speed.KMH_80);
    private static final CommonRoad SLOW = new CommonRoad.Slip(CommonRoad.Slip.Speed.KMH_40);
    private static final double LENGTH = 100_000;

    private final Standards standards = new Standards(List.of(new CommonStandard()));

    /** Straight north, two lanes of 3.5 m, its right edge where the map begins. */
    private final Road north = road("north", FAST, at(0, 0, 0), List.of(straight(LENGTH)), List.of());

    @Test
    void leftAloneWhereNothingIsWrong() {
        final Network network = network(List.of(north, road("south", FAST, at(150, LENGTH, 180), List.of(straight(
                LENGTH)), List.of())), List.of(), List.of());
        assertEquals(network, spaced(network));
    }

    /** They run towards each other, over each other for a while, and apart: each has gone half the way to its left. */
    @Test
    void twoThatGoOppositeWaysEachGiveWay() {
        final Network network = network(List.of(north, road("south", FAST, at(350, LENGTH, 181), List.of(
                bending(LENGTH, -2_865_000)), List.of())), List.of(), List.of());
        final Layout was = new Layout(network, standards);
        assertTrue(new Soundness(standards).faults(network).getFirst().worst() < -50);
        final Layout now = new Layout(spaced(network), standards);
        final double middle = now.lines().get("north").at(LENGTH / 2).x();
        assertTrue(middle < -50, "it has not given way");
        assertEquals(middle, was.lines().get("south").at(LENGTH / 2).x() - now.lines().get("south").at(LENGTH / 2).x(),
                60);
        assertTrue(Math.abs(now.lines().get("north").at(0).x()) < 20, "it gives way where there is room");
    }

    /** Over each other by more than half of either, as a map has them, and where traffic keeps right: to its right. */
    @Test
    void twoThatGoOppositeWaysWhereTrafficKeepsRight() {
        final Network network = new Network(new Governed(new Authority("a country", Optional.of(CommonStandard.ANYONE),
                Side.LEFT), Year.of(2026)), List.of(north, road("south", FAST, at(0, LENGTH, 181), List.of(
                        bending(LENGTH, -2_865_000)), List.of())), List.of(), List.of(), List.of(), List.of());
        final Layout left = new Layout(spaced(network), standards);
        final Layout right = new Layout(spaced(new Mirrored(network).network()), standards);
        for (double s = 0; s < LENGTH; s += 5_000) {
            assertEquals(-left.lines().get("north").at(s).x(), right.lines().get("north").at(s).x(), 1);
            assertEquals(-left.lines().get("south").at(s).x(), right.lines().get("south").at(s).x(), 1);
        }
    }

    @Test
    void theSlowerGivesWayToTheFaster() {
        final Network network = network(List.of(north, road("beside", SLOW, at(700, 20_000, 0), List.of(straight(
                40_000)), List.of())), List.of(), List.of());
        final Network spaced = spaced(network);
        assertEquals(north.sections().size(), spaced.road("north").orElseThrow().sections().size());
        final Layout now = new Layout(spaced, standards);
        assertTrue(Math.abs(now.lines().get("north").at(40_000).x()) < 15);
        assertTrue(now.lines().get("beside").at(20_000).x() > 810);
    }

    /** A road that comes out 3 m beside the lanes it joins, and 5 m short of there, and what is along it. */
    @Test
    void oneThatMissesTheRoadItJoins() {
        final Fork on = new Fork("on", "north", 60_500, Side.LEFT);
        final Road slip = new Road("slip", SLOW, new Given.Derived<>(), new Given.Derived<>(), strips(), at(-1_000,
                20_000, 0), on.gate(), List.of(straight(40_000)), List.of(), List.of(new Stretch(10_000, 12_000,
                        new Carrier.Bridge())));
        final Network network = network(List.of(north, slip), List.of(on), List.of());
        assertEquals(1, new Layout(network, standards).joined().stream().filter(joined -> joined.off() > 400).count());
        final Network spaced = spaced(network);
        assertEquals(north, spaced.road("north").orElseThrow());
        final Layout now = new Layout(spaced, standards);
        assertTrue(now.joined().getFirst().off() < 1 && Math.abs(now.joined().getFirst().aside()) < 0.01);
        final Stretch bridge = spaced.road("slip").orElseThrow().carried().getFirst();
        assertEquals(30_000, now.lines().get("slip").at(bridge.from()).z(), 30);
    }

    /** The fork goes where the road it is on does, and so does what leaves it there; what was said to cross does. */
    @Test
    void whatIsAlongARoadStaysWhereItWas() {
        final Fork off = new Fork("off", "north", 50_000, Side.LEFT);
        final Road slip = new Road("slip", SLOW, new Given.Derived<>(), new Given.Derived<>(), strips(), off.gate(),
                new End.Free(), List.of(bending(20_000, -30_000)), List.of(), List.of());
        final Road south = road("south", FAST, at(-100, LENGTH, 180), List.of(straight(LENGTH)), List.of());
        final Road east = road("east", SLOW, at(-20_000, 80_000, 90), List.of(straight(40_000)), List.of());
        final Network spaced = spaced(network(List.of(north, south, slip, east), List.of(off), List.of(over("north",
                "east", 80_300), over("south", "east", 19_700), over("south", "north", 1_000))));
        // it is said of where they only run beside each other, and no more
        assertEquals(List.of("north over east", "south over east"), spaced.separations().stream().map(
                Separation::name).toList());
        final Alignment line = new Layout(spaced, standards).lines().get("north");
        assertEquals(50_000, line.at(spaced.forks().getFirst().at()).z(), 5);
        assertEquals(80_300, line.at(spaced.separations().getFirst().near().or(0.0)).z(), 5);
    }

    /** {@code network} with nothing wrong between its roads. */
    private Network spaced(final Network network) {
        final Spacing spacing = new Spacing(network, standards);
        assertEquals(List.of(), spacing.unmet());
        assertEquals(List.of(), spacing.network().problems());
        assertEquals(List.of(), new Soundness(standards).faults(spacing.network()));
        return spacing.network();
    }

    private Network network(final List<Road> roads, final List<Fork> forks, final List<Separation> over) {
        return new Network(new Governed(CommonStandard.ANYONE, Year.of(2026)), roads, List.of(),
                forks, over, List.of());
    }

    private Separation over(final String upper, final String lower, final double near) {
        return new Separation(upper + " over " + lower, upper, lower, new Given.Stated<>(near), new Given.Derived<>());
    }

    private End at(final double x, final double z, final double heading) {
        return new End.Placed(new Pose(x, z, 0, heading));
    }

    private Section straight(final double length) {
        return new Section(length, List.of(new Laid(350), new Laid(350)));
    }

    /** Round to the right, or to the left below nothing. */
    private Section bending(final double length, final double radius) {
        return straight(length).bending(new Bend.Curve(Math.abs(radius), radius > 0 ? Side.RIGHT : Side.LEFT));
    }

    private Strips strips() {
        return new Strips(List.of(new Strip.Lane("two", Strip.Way.WITH), new Strip.Lane("one", Strip.Way.WITH)), 2);
    }

    private Road road(final String name, final CommonRoad asked, final End start, final List<Section> sections,
                      final List<Stretch> carried) {
        return new Road(name, asked, new Given.Derived<>(), new Given.Derived<>(), strips(), start, new End.Free(),
                sections, List.of(), carried);
    }
}
