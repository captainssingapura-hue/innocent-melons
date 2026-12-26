package melons.innocent.road.spec;

import melons.innocent.road.core.Grade;
import org.junit.jupiter.api.Test;

import java.time.Year;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A road's curve up and down from the heights said of it: straight between them, the slopes that are stated kept,
 * level where nothing is said; and wrong where two heights are said of one place, where what is stated cannot all be
 * so, or where a road is said to be as high where it meets a junction as the junction is not.
 */
class ProfileTest {

    private static final double HUNDRED = 10_000;
    private static final OptionalDouble NONE = OptionalDouble.empty();
    private static final OptionalDouble GROUND = OptionalDouble.of(0);

    @Test
    void straightBetweenWhatIsSaid() {
        // over something halfway along: up 6 m in 200 m, and down again in 100
        final Road over = road(section(), section().to(new Elevation(600)), section());
        assertEquals(List.of(3.0, 3.0, -6.0), slopes(new Profile(over).graded(GROUND, GROUND)));
        // nothing known at its ends: level up to what is said and level on past it
        assertEquals(List.of(0.0, 0.0, 0.0), slopes(new Profile(road(section(), section(), section())).graded(NONE,
                NONE)));
        assertEquals(List.of(3.0, 3.0, 0.0), slopes(new Profile(over).graded(GROUND, NONE)));
    }

    @Test
    void whatIsStatedIsKept() {
        // a stated slope of 2% amid a run: the others make up the rest, 8 m in 200 m
        final Road road = road(section(), section().rising(new Grade(2)), section().to(new Elevation(1_000)));
        assertEquals(List.of(4.0, 2.0, 4.0), slopes(new Profile(road).graded(GROUND, NONE)));
        // a road all of whose slopes are stated is as it was, whatever is known of its ends
        final Road stated = road(section().rising(new Grade(1)), section().rising(new Grade(-1)));
        assertEquals(stated, new Profile(stated).graded(OptionalDouble.of(500), GROUND));
        assertEquals(List.of(), new Profile(road).problems());
    }

    @Test
    void wrongOfTwoHeightsAtOnePlaceOrWhatCannotAllBeSo() {
        assertEquals(1, new Profile(road(section().to(new Elevation(500)), section().from(new Elevation(600))))
                .problems().size());
        assertEquals(List.of(), new Profile(road(section().to(new Elevation(500)), section().from(
                new Elevation(500.5)))).problems());
        // stated 1% for 100 m from 0, said to end 3 m up
        final List<String> problems = new Profile(road(section().from(new Elevation(0)).rising(new Grade(1)).to(
                new Elevation(300)))).problems();
        assertEquals(1, problems.size());
        assertTrue(problems.getFirst().contains("rises 1.00 m"), problems.getFirst());
    }

    @Test
    void asHighWhereItMeetsAJunctionAsTheJunctionIs() {
        final Junction one = new Junction("one", 0, 0, 0, List.of(new Arm("a", List.of(new Mouth("out", 0, 0, 0)),
                new Given.Derived<>()), new Arm("b", List.of(new Mouth("in", 0, 0, 180)), new Given.Derived<>())));
        final Road road = new Road("road", new Requirement() { }, new Given.Derived<>(), new Given.Derived<>(),
                strips(), one.gate(one.mouth("out").orElseThrow()), one.gate(one.mouth("in").orElseThrow()), List.of(
                        section().from(new Elevation(0)), section().to(new Elevation(200))), List.of(), List.of());
        final List<String> problems = new Network(new Governed(new Authority("anyone", Optional.empty(), Side.RIGHT),
                Year.of(2026)), List.of(road), List.of(one), List.of(), List.of()).problems();
        assertEquals(1, problems.stream().filter(problem -> problem.contains("2.0 m high where it ends")).count(),
                problems.toString());
    }

    private List<Double> slopes(final Road road) {
        return road.sections().stream().map(section -> section.slope().stated().orElseThrow().percent()).toList();
    }

    private Section section() {
        return new Section(HUNDRED, List.of(new Laid(350)));
    }

    private Road road(final Section... sections) {
        return new Road("road", new Requirement() { }, new Given.Derived<>(), new Given.Derived<>(), strips(),
                new End.Placed(new Pose(0, 0, 0, 0)), new End.Free(), List.of(sections), List.of(), List.of());
    }

    private Strips strips() {
        return new Strips(List.of(new Strip.Lane("lane", Strip.Way.WITH)), 1);
    }
}
