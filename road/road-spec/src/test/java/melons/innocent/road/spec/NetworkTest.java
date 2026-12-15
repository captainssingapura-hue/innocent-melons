package melons.innocent.road.spec;

import melons.innocent.road.core.Grade;
import org.junit.jupiter.api.Test;

import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Roads and how they meet: a T, a roundabout, a road over another and a landmark, each sound and laid out in an order;
 * an approach and a way through stated; and every name that is not there, every lane going the wrong way and every
 * piece waiting on itself said.
 */
class NetworkTest {

    private final Examples examples = new Examples();

    @Test
    void aTeeSoundItsThroughRoadLaidOutFirst() {
        final Network network = examples.ferryCross(examples.tee(), examples.millLane("ferry cross", "mill lane"));
        assertEquals(List.of(), network.problems());
        assertEquals(Optional.of(List.of("ferry road", "ferry cross", "mill lane")), network.order());
    }

    @Test
    void twoRoadsEachRunningToTheOtherLaidOutUnlessBothLeaveALengthOpen() {
        final Section on = new Section(10_000, examples.nineMetres());
        assertEquals(List.of(), facing(on).problems());
        assertTrue(facing(on.then()).order().isEmpty());
    }

    /** Two roads, each ending on the other, each {@code on}. */
    private Network facing(final Section on) {
        final Road one = road("one", new End.Placed(new Pose(0, 0, 0, 0)), new End.Gate("on two", "one"))
                .laid(List.of(on));
        final Road two = road("two", new End.Placed(new Pose(0, 0, 0, 0)), new End.Gate("on one", "two"))
                .laid(List.of(on));
        return new Network(examples.anyone(), List.of(one, two), List.of(
                new Junction("on two", new Heights.Through("two", 5_000), List.of(new Arm("one", 0))),
                new Junction("on one", new Heights.Through("one", 5_000), List.of(new Arm("two", 0)))), List.of(),
                List.of());
    }

    @Test
    void aRoundaboutARoadRoundWithAJunctionForEachArm() {
        final double round = 2 * Math.PI * 2_000;
        final Road ring = new Road("the ring", new Asked(30), new Given.Derived<>(), new Given.Derived<>(),
                examples.track().strips(),
                new End.Placed(new Pose(0, 0, 0, 0)), new End.Round(), List.of(new Section(round,
                examples.nineMetres()).bending(new Bend.Curve(2_000, Side.RIGHT))), List.of(), List.of());
        final List<Road> roads = new ArrayList<>(List.of(ring));
        final List<Junction> junctions = new ArrayList<>();
        for (int k = 0; k < 4; k++) {
            junctions.add(new Junction("ring " + k, new Heights.Through("the ring", round * k / 4),
                    List.of(new Arm("road " + k, 270 + 90 * k))));
            roads.add(road("road " + k, new End.Gate("ring " + k, "road " + k), new End.Free()));
        }
        final Network network = new Network(examples.anyone(), roads, junctions, List.of(), List.of());
        assertEquals(List.of(), network.problems());
        assertEquals("the ring", network.order().orElseThrow().getFirst());
    }

    @Test
    void aRoadBetweenALandmarkAndAJunctionItsLengthsLeftOpen() {
        final Section on = new Section(1_000, examples.nineMetres()).then();
        final Road link = new Road("link", new Asked(50), new Given.Derived<>(), new Given.Derived<>(),
                examples.twoWay(), new End.Gate("old bridge",
                "north"), new End.Gate("square", "west"), List.of(on, on.bending(new Bend.Curve(9_000, Side.LEFT)),
                on.rising(new Grade(2))), List.of(), List.of());
        final Junction square = new Junction("square", new Heights.Level(50_000, 80_000, 500, new Given.Derived<>()),
                List.of(new Arm("west", 270), new Arm("north", 0), new Arm("east", 90)));
        final Network network = new Network(examples.anyone(), List.of(link, road("n", new End.Gate("square", "north"),
                new End.Free()), road("e", new End.Gate("square", "east"), new End.Free())), List.of(square),
                List.of(new Separation("over", "n", "link", new Given.Derived<>(), new Given.Derived<>())),
                List.of(new Landmark("old bridge", "an old bridge", new Pose(0, 0, 900, 0))));
        assertEquals(List.of(), network.problems());
        assertTrue(network.order().orElseThrow().indexOf("link") > network.order().orElseThrow().indexOf("square"));
        assertThrows(IllegalArgumentException.class, () -> new Separation("x", "n", "n", new Given.Derived<>(),
                new Given.Derived<>()));
    }

    @Test
    void waysThroughGoingTheWayTheirLanesDo() {
        // the mill lane starts at its arm: traffic comes into the junction against it, and leaves with it
        final Movement in = movement("mill lane", "back", Junction.AHEAD, "out");
        final Movement out = movement(Junction.BACK, "out", "mill lane", "out");
        assertEquals(List.of(), problems(List.of(in, out), "mill lane"));
        assertEquals(1, problems(List.of(movement("mill lane", "out", Junction.AHEAD, "out")), "mill lane").size());
        assertEquals(1, problems(List.of(movement(Junction.AHEAD, "out", "mill lane", "out")), "mill lane").size());
        assertEquals(1, problems(List.of(movement(Junction.BACK, "left shoulder", "mill lane", "out")), "mill lane")
                .size());
        assertEquals(1, problems(List.of(in), "quay street").size());
    }

    @Test
    void anApproachStatedInPartOrAsAWholeWithItsRoadsStrips() {
        final Section out = new Section(4_000, examples.nineMetres()).rising(new Grade(-1));
        assertEquals(List.of(), approached(new Approach.Eased(new Given.Stated<>(1_500.0), new Given.Derived<>())));
        assertEquals(List.of(), approached(new Approach.Whole(List.of(out, out.then(3_000)))));
        assertEquals(1, approached(new Approach.Whole(List.of(out.across(List.of(new Laid(900)))))).size());
        assertThrows(IllegalArgumentException.class, () -> new Approach.Whole(List.of(out.then())));
    }

    @Test
    void whatIsNotThereSaid() {
        final Road lane = examples.millLane("ferry cross", "mill lane");
        assertEquals(1, examples.ferryCross(examples.tee(), examples.millLane("ferry crossing", "mill lane"))
                .problems().stream().filter(p -> p.contains("not there")).count());
        assertEquals(1, examples.ferryCross(examples.tee(), examples.millLane("ferry cross", "mill road"))
                .problems().stream().filter(p -> p.contains("no such arm")).count());
        assertEquals(1, examples.ferryCross(new Junction("ferry cross", new Heights.Through("ferry road", 71_000),
                examples.tee().arms()), lane).problems().size());
        assertEquals(1, examples.ferryCross(new Junction("ferry cross", new Heights.Through("quay road", 0),
                examples.tee().arms()), lane).problems().size());
        // a road whose own end is at a junction it goes through
        assertEquals(1, examples.ferryCross(new Junction("ferry cross", new Heights.Through("mill lane", 0),
                examples.tee().arms()), lane).problems().stream().filter(p -> p.contains("go round")).count());
        final Network twice = new Network(examples.anyone(), List.of(lane, lane), List.of(), List.of(), List.of());
        assertTrue(twice.problems().contains("two pieces are called mill lane"));
    }

    @Test
    void aCornerStatedByTheTwoArmsItIsBetweenAlike() {
        assertEquals(List.of(), cornered(900, 900));
        assertEquals(1, cornered(900, 600).size());
    }

    @Test
    void aRoadBuiltToItsOwnStandardsOrItsNetworks() {
        final Governed old = new Governed(examples.anyone().by(), Year.of(1960));
        final Road lane = examples.millLane("ferry cross", "mill lane");
        final Road own = new Road(lane.name(), lane.asked(), new Given.Stated<>(old), lane.headroom(), lane.strips(),
                lane.start(), lane.finish(), lane.sections(), lane.crossings(), lane.carried());
        final Network network = examples.ferryCross(examples.tee(), own);
        assertEquals(List.of(), network.problems());
        assertEquals(old, network.over(own));
        assertEquals(examples.anyone(), network.over(lane));
    }

    /** A junction of three arms, the corner between its first and the next round stated by both. */
    private List<String> cornered(final double right, final double left) {
        final Arm north = new Arm("north", 0, new Given.Derived<>(), new Given.Stated<>(right),
                new Given.Derived<>());
        final Arm east = new Arm("east", 90, new Given.Stated<>(left), new Given.Derived<>(), new Given.Derived<>());
        return new Network(examples.anyone(), List.of(road("n", new End.Gate("square", "north"), new End.Free()),
                road("e", new End.Gate("square", "east"), new End.Free()),
                road("w", new End.Gate("square", "west"), new End.Free())), List.of(new Junction("square",
                new Heights.Level(0, 0, 0, new Given.Derived<>()), List.of(new Arm("west", 270), north, east))),
                List.of(), List.of()).problems();
    }

    private List<String> approached(final Approach approach) {
        final Arm arm = new Arm("mill lane", 70, new Given.Derived<>(), new Given.Stated<>(1_000.0),
                new Given.Stated<>(approach));
        return examples.ferryCross(new Junction("ferry cross", examples.tee().heights(), List.of(arm)),
                examples.millLane("ferry cross", "mill lane")).problems();
    }

    private List<String> problems(final List<Movement> movements, final String givesWay) {
        return examples.ferryCross(new Junction("ferry cross", examples.tee().heights(), examples.tee().arms(),
                new Given.Stated<>(movements), new Given.Stated<>(new RightOfWay.GiveWay(List.of(givesWay)))),
                examples.millLane("ferry cross", "mill lane")).problems();
    }

    private Movement movement(final String from, final String in, final String to, final String out) {
        return new Movement(new Movement.Place(from, in), new Movement.Place(to, out));
    }

    private Road road(final String name, final End start, final End finish) {
        return new Road(name, new Asked(50), new Given.Derived<>(), new Given.Derived<>(), examples.twoWay(), start,
                finish,
                List.of(new Section(10_000, examples.nineMetres())), List.of(), List.of());
    }
}
