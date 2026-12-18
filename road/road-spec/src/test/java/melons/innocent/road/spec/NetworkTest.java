package melons.innocent.road.spec;

import melons.innocent.road.core.Grade;
import org.junit.jupiter.api.Test;

import java.time.Year;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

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
    void aTeeSoundEveryRoadLaidOutAfterIt() {
        final Network network = examples.ferryCross(examples.tee(), examples.millLane("ferry cross", "mill lane"));
        assertEquals(List.of(), network.problems());
        final List<String> order = network.order().orElseThrow();
        assertTrue(order.indexOf("ferry cross") < order.indexOf("mill lane"));
        assertTrue(order.indexOf("ferry cross") < order.indexOf("quay road"));
    }

    @Test
    void twoRoadsEachLeavingTheOtherLaidOutUnlessBothLeaveALengthOpen() {
        final Section on = new Section(10_000, examples.nineMetres());
        assertEquals(List.of(), facing(on).problems());
        assertTrue(facing(on.then()).order().isEmpty());
    }

    /** Two roads, each joining the other, each {@code on}. */
    private Network facing(final Section on) {
        final Road one = road("one", new End.Placed(new Pose(0, 0, 0, 0)), new End.Gate("on two", Fork.GATE))
                .laid(List.of(on));
        final Road two = road("two", new End.Placed(new Pose(0, 0, 0, 0)), new End.Gate("on one", Fork.GATE))
                .laid(List.of(on));
        return new Network(examples.anyone(), List.of(one, two), List.of(), List.of(new Fork("on two", "two", 5_000,
                Side.LEFT), new Fork("on one", "one", 5_000, Side.LEFT)), List.of(), List.of());
    }

    /** Roads going round, from each junction to the next. */
    @Test
    void aRoundaboutRoadsRoundFromEachJunctionToTheNext() {
        final List<Road> roads = new ArrayList<>();
        final List<Junction> junctions = new ArrayList<>();
        for (int k = 0; k < 4; k++) {
            junctions.add(new Junction("ring " + k, 0, 0, 0, List.of(new Arm(new Mouth("on", 500, 0, 90)),
                    new Arm(new Mouth("out", 0, 500, 0)), new Arm(new Mouth("back", -500, 0, 270)))));
            roads.add(road("ring road " + k, new End.Gate("ring " + k, "on"), new End.Gate("ring " + (k + 1) % 4,
                    "back")));
            roads.add(road("road " + k, new End.Gate("ring " + k, "out"), new End.Free()));
        }
        final Network network = new Network(examples.anyone(), roads, junctions, List.of(), List.of());
        assertEquals(List.of(), network.problems());
        assertTrue(network.order().isPresent());
    }

    @Test
    void aRoadBetweenALandmarkAndAJunctionItsLengthsLeftOpen() {
        final Section on = new Section(1_000, examples.nineMetres()).then();
        final Road link = new Road("link", new Asked(50), new Given.Derived<>(), new Given.Derived<>(),
                examples.twoWay(), new End.Gate("old bridge",
                "north"), new End.Gate("square", "west"), List.of(on, on.bending(new Bend.Curve(9_000, Side.LEFT)),
                on.rising(new Grade(2))), List.of(), List.of());
        final Junction square = new Junction("square", 50_000, 80_000, 500, arms("west", "north", "east"));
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
        // the mill lane starts at its mouth: traffic comes into the junction against it, and leaves with it
        final Movement in = movement("mill lane", "back", "quay", "out");
        // and the ferry road ends at its own, and comes in with it
        final Movement out = movement("ferry", "out", "mill lane", "out");
        assertEquals(List.of(), problems(List.of(in, out), "mill lane"));
        assertEquals(1, problems(List.of(movement("mill lane", "out", "quay", "out")), "mill lane").size());
        assertEquals(1, problems(List.of(movement("quay", "out", "mill lane", "out")), "mill lane").size());
        assertEquals(1, problems(List.of(movement("ferry", "left shoulder", "mill lane", "out")), "mill lane")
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
                .problems().stream().filter(p -> p.contains("no such mouth")).count());
        assertThrows(IllegalArgumentException.class, () -> examples.tee().with(examples.tee().arms().subList(0, 1)));
        assertThrows(IllegalArgumentException.class, () -> examples.tee().with(arms("west", "west")));
        final Network twice = new Network(examples.anyone(), List.of(lane, lane), List.of(), List.of(), List.of());
        assertTrue(twice.problems().contains("two pieces are called mill lane"));
    }

    /** Six ways are one piece as three are; and the next of the last is the first. */
    @Test
    void asManyWaysAsComeToIt() {
        final String[] names = {"a", "b", "c", "d", "e", "f"};
        final Junction six = new Junction("six ways", 0, 0, 0, arms(names));
        final List<Road> roads = Arrays.stream(names).map(name -> road(name + " road", new End.Gate("six ways", name),
                new End.Free())).toList();
        assertEquals(List.of(), new Network(examples.anyone(), roads, List.of(six), List.of(), List.of()).problems());
        assertEquals(1, new Network(examples.anyone(), roads.subList(1, 6), List.of(six), List.of(), List.of())
                .problems().size());
        assertEquals("a", six.next(six.arms().getLast()).name());
        assertEquals("c", six.arm("c").orElseThrow().name());
    }

    /** One seen in a mirror goes round the other way, each corner between the same two arms; and back again. */
    @Test
    void mirrored() {
        final List<Arm> arms = new ArrayList<>(examples.tee().arms());
        arms.set(0, new Arm("mill lane", arms.getFirst().mouths(), new Given.Stated<>(700.0)));
        final Network network = examples.ferryCross(examples.tee().with(arms), examples.millLane("ferry cross",
                "mill lane"));
        final Network mirrored = new Mirrored(network).network();
        assertEquals(List.of(), mirrored.problems());
        final Junction there = mirrored.junctions().getFirst();
        final Arm quay = there.arm("quay").orElseThrow();
        assertEquals(700, quay.corner().or(0.0));
        assertEquals("mill lane", there.next(quay).name());
        assertEquals(-500, there.mouth("mill lane").orElseThrow().x());
        assertEquals(network, new Mirrored(mirrored).network());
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

    /** Arms of one road each, called so, going round evenly. */
    private List<Arm> arms(final String... names) {
        final List<Arm> arms = new ArrayList<>();
        for (int k = 0; k < names.length; k++) {
            final double facing = 360.0 * k / names.length;
            arms.add(new Arm(new Mouth(names[k], 3_000 * Math.sin(Math.toRadians(facing)),
                    3_000 * Math.cos(Math.toRadians(facing)), facing)));
        }
        return arms;
    }

    private List<String> approached(final Approach approach) {
        final List<Arm> arms = new ArrayList<>(examples.tee().arms());
        arms.set(0, new Arm(new Mouth("mill lane", 500, 1_500, 20, new Given.Stated<>(approach))));
        return examples.ferryCross(examples.tee().with(arms), examples.millLane("ferry cross", "mill lane"))
                .problems();
    }

    private List<String> problems(final List<Movement> movements, final String givesWay) {
        final Junction tee = examples.tee();
        return examples.ferryCross(new Junction(tee.name(), tee.x(), tee.z(), tee.up(), tee.arms(),
                new Given.Stated<>(movements), new Given.Stated<>(new RightOfWay.GiveWay(List.of(givesWay))), tee
                        .round()),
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
