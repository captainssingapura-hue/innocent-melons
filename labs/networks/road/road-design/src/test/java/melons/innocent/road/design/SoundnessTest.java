package melons.innocent.road.design;

import melons.innocent.road.spec.Bend;
import melons.innocent.road.spec.Carrier;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Governed;
import melons.innocent.road.spec.Laid;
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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Small networks with one thing wrong between two roads, or with what looks wrong and is not: each found as what it is
 * and nothing else. Every road is 7 m wide but where it says, its line down its right edge.
 */
class SoundnessTest {

    private static final double LENGTH = 100_000;
    private static final double LANE = 350;

    private final Soundness soundness = new Soundness(new Standards(List.of(new CommonStandard())));

    /** Straight north, its right edge where the map begins. */
    private final Road north = road("north", new End.Placed(new Pose(0, 0, 0, 0)), LENGTH, 2, List.of());

    @Test
    void twoBesideEachOtherWithRoomAndWithout() {
        assertEquals(List.of(), faults(List.of(north, south(150)), List.of(), List.of()));
        final List<Fault> near = faults(List.of(north, south(70)), List.of(), List.of());
        assertEquals(List.of(Fault.Kind.CLOSE), kinds(near));
        assertEquals(70, near.getFirst().worst(), 1);
        assertEquals(0, near.getFirst().from(), 1);
        assertEquals(LENGTH, near.getFirst().to(), 1);
        final List<Fault> over = faults(List.of(north, south(-300)), List.of(), List.of());
        assertEquals(List.of(Fault.Kind.CLOSE), kinds(over));
        assertEquals(-300, over.getFirst().worst(), 1);
        assertEquals("south, 0 m to 1000 m along, has -3.0 m between it and north, and must have 1.2",
                over.getFirst().said());
    }

    @Test
    void oneInATunnelUnderTheOther() {
        final List<Stretch> tunnel = List.of(new Stretch(0, LENGTH, new Carrier.Tunnel()));
        assertEquals(List.of(), faults(List.of(north, road("south", at(-300), LENGTH, 2, tunnel)), List.of(),
                List.of()));
        assertEquals(List.of(Fault.Kind.CLOSE), kinds(faults(List.of(road("north", north.start(), LENGTH, 2, tunnel),
                road("south", at(-300), LENGTH, 2, tunnel)), List.of(), List.of())));
    }

    @Test
    void oneAcrossAnotherSaidAndNot() {
        final Road east = east(50_000, LENGTH);
        final List<Fault> unsaid = faults(List.of(north, east), List.of(), List.of());
        assertEquals(List.of(Fault.Kind.UNSAID), kinds(unsaid));
        assertEquals(List.of(), faults(List.of(north, east), List.of(), List.of(over("east", "north", 30_000))));
        assertEquals(List.of(), faults(List.of(north, east), List.of(), List.of(over("north", "east", 50_000))));
        // said of somewhere else along it, it is not said here, and is of nowhere there
        assertEquals(List.of(Fault.Kind.UNSAID, Fault.Kind.NOWHERE), kinds(faults(List.of(north, east), List.of(),
                List.of(over("north", "east", 90_000)))));
        // one that ends on the other is over it too, if that is said
        assertEquals(List.of(), faults(List.of(north, east(50_000, 29_800)), List.of(), List.of(over("east", "north",
                29_500))));
    }

    @Test
    void saidToCrossWhereTheyOnlyRunBeside() {
        assertEquals(List.of(Fault.Kind.NOWHERE), kinds(faults(List.of(north, south(150)), List.of(), List.of(
                over("south", "north", 50_000)))));
    }

    @Test
    void overEachOtherWhereTheyForkAndWhereTwoLeaveOne() {
        final Fork exit = new Fork("exit", "north", 40_000, Side.LEFT);
        final Road slip = leaving("slip", exit, Side.LEFT);
        assertEquals(List.of(), faults(List.of(north, slip), List.of(exit), List.of()));
        // another off the same lanes 20 m on, and one off the slip road itself where that has only just begun
        final Fork next = new Fork("next", "north", 42_000, Side.LEFT);
        final Fork third = new Fork("third", "slip", 1_000, Side.LEFT);
        assertEquals(List.of(), faults(List.of(north, slip, leaving("second", next, Side.LEFT)), List.of(exit, next),
                List.of()));
        assertEquals(List.of(), faults(List.of(north, slip, leaving("second", third, Side.LEFT)), List.of(exit, third),
                List.of()));
    }

    @Test
    void lanesThatHaveRoomToCloseAndThatHaveNot() {
        // four lanes, one of which goes on: three to close, which takes 240 m
        for (final double length : new double[] {60_000, 10_000}) {
            final Fork on = new Fork("on", "wide", length, Side.LEFT);
            final Road wide = road("wide", north.start(), length, 4, List.of());
            final List<Fault> faults = faults(List.of(wide, road("narrow", on.gate(), LENGTH, 1, List.of())),
                    List.of(on), List.of());
            assertEquals(length > 50_000 ? List.of() : List.of(Fault.Kind.STOPS), kinds(faults));
        }
    }

    private List<Fault> faults(final List<Road> roads, final List<Fork> forks, final List<Separation> over) {
        final Network network = new Network(new Governed(CommonStandard.ANYONE, Year.of(2026)), roads, List.of(),
                forks, over, List.of());
        assertEquals(List.of(), network.problems());
        return soundness.faults(network);
    }

    private List<Fault.Kind> kinds(final List<Fault> faults) {
        return faults.stream().map(Fault::kind).toList();
    }

    private Separation over(final String upper, final String lower, final double near) {
        return new Separation(upper + " over " + lower, upper, lower, new Given.Stated<>(near), new Given.Derived<>());
    }

    /** The other way, its right edge so far to the right of the other's, back to back with it. */
    private Road south(final double apart) {
        return road("south", at(apart), LENGTH, 2, List.of());
    }

    private End at(final double apart) {
        return new End.Placed(new Pose(apart, LENGTH, 0, 180));
    }

    private Road east(final double along, final double length) {
        return road("east", new End.Placed(new Pose(-30_000, along, 0, 90)), length, 2, List.of());
    }

    private Road leaving(final String name, final Fork fork, final Side side) {
        final Section straight = new Section(2_000, laid(1));
        return new Road(name, new CommonRoad.Slip(CommonRoad.Slip.Speed.KMH_40), new Given.Derived<>(),
                new Given.Derived<>(), strips(1), fork.gate(), new End.Free(), List.of(straight, new Section(20_000,
                        laid(1)).bending(new Bend.Curve(20_000, side))), List.of(), List.of());
    }

    private Road road(final String name, final End start, final double length, final int lanes,
                      final List<Stretch> carried) {
        return new Road(name, new CommonRoad.Expressway(CommonRoad.Expressway.Speed.KMH_80), new Given.Derived<>(),
                new Given.Derived<>(), strips(lanes), start, new End.Free(), List.of(new Section(length, laid(lanes))),
                List.of(), carried);
    }

    private Strips strips(final int lanes) {
        final List<Strip> strips = new ArrayList<>();
        for (int k = 0; k < lanes; k++) {
            strips.add(new Strip.Lane("lane " + k, Strip.Way.WITH));
        }
        return new Strips(strips, lanes);
    }

    private List<Laid> laid(final int lanes) {
        return Collections.nCopies(lanes, new Laid(LANE));
    }
}
