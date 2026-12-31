package melons.innocent.road.sections.listed;

import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.ForkSection;
import melons.innocent.road.sections.Intersection;
import melons.innocent.road.sections.JunctionSection;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.Line;
import melons.innocent.road.sections.Mouth;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.Road;
import melons.innocent.road.sections.RoadMap;
import melons.innocent.road.sections.Run;
import melons.innocent.road.sections.SectionId;
import melons.innocent.road.sections.Step;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Requirement;
import melons.innocent.road.spec.Side;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A map written down as lists is the same map when it is read, and is told a row to each section. */
class ListedRoadsTest {

    private enum Class implements Requirement {
        FAST, SLOW
    }

    private static final Lanes TWO = new Lanes(2, 350, 50);
    private static final Lanes ONE = new Lanes(1, 350, 50);
    private static final End AT = new End(new Pose(100, -250, 25, 90), new Grade(1.5), new Crossfall(2), new Curvature(
            0), TWO);

    private final Classes classes = new Classes(Map.of("fast road", Class.FAST, "slow road", Class.SLOW));

    private final RoadMap map = new RoadMap(List.of(new Road("Long Road", Class.FAST), new Road("Side Road",
            Class.SLOW)), List.of(new Intersection("The Meeting", List.of("Long Road", "Side Road"), Class.SLOW)),
            List.of(new Owned(new PlainSection(new SectionId("Long Road 1", 1).name(), AT, new Line(List.of(new Step(
                    5_000, 0), new Step(2_500, 0.5e-5)), List.of(new Step(7_500, -2)), List.of(new Step(5_000, 2),
                        new Step(
                            2_500, -1, 0.0025)), 0.00125), Side.RIGHT, TWO), new Owned.Owner.OfRoad("Long Road")),
                    new Owned(new ForkSection(new SectionId("Long Road 1", 2).name(), ForkSection.Kind.PARTING, AT,
                            new Run(12_000, new Curvature(0), new Grade(1.5), new Crossfall(2)), TWO, Side.RIGHT, ONE,
                            new Crossfall(4), 150), new Owned.Owner.OfIntersection("The Meeting"), new Given.Stated<>(
                                    Class.FAST)), new Owned(new JunctionSection(new SectionId("The Meeting", 1).name(),
                                            List.of(new Mouth("in", "Long Road", true, AT, 0), new Mouth("out",
                                                    "Side Road", false, AT, 600), new Mouth("other out",
                                                            "Side Road", false, AT, 600)),
                                                                List.of(new JunctionSection.Lead(
                                                            "in", "out")), new Given.Derived<>()),
                                            new Owned.Owner.OfIntersection("The Meeting"))));

    @Test
    void whatIsReadIsWhatWasWritten() {
        assertEquals(map, new ListedRoads(map, classes).map(classes));
    }

    @Test
    void eachSectionIsARowAndSaysItsKindAndNotWhatThatIs() {
        final List<String> rows = new ListedRoads(map, classes).sections().lines().toList();
        assertEquals(1 + map.sections().size(), rows.size());
        assertTrue(rows.get(1)
                .startsWith("Long Road 1\t1\tfast road, 2 lanes, told along its right\troad Long Road\t1"),
                rows.get(1));
        assertTrue(rows.get(1).endsWith("\t0.125\t50:0 25:0.5\t75:-2\t50:2 25:-1:0.25"), rows.get(1));
    }

    @Test
    void aWordThatNobodyKnowsIsRefused() {
        final ListedRoads written = new ListedRoads(map, classes);
        final Classes fewer = new Classes(Map.of("fast road", Class.FAST));
        assertThrows(IllegalArgumentException.class, () -> written.map(fewer));
        assertThrows(IllegalArgumentException.class, () -> new ListedRoads(map, fewer));
    }

    @Test
    void aSectionIsKnownByItsStretchAndItsNumber() {
        final SectionId id = new SectionId("A Road, from here to there", 12);
        assertEquals(id, new SectionId(id.name()));
        assertThrows(IllegalArgumentException.class, () -> new SectionId("no such name 3"));
    }
}
