package melons.innocent.road.design;

import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Grade;
import melons.innocent.road.spec.Bend;
import melons.innocent.road.spec.Crossing;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Governed;
import melons.innocent.road.spec.Laid;
import melons.innocent.road.spec.Limits;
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
import org.junit.jupiter.api.Test;

import java.time.Year;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Roads worked out and looked at with no land under them: the design paper's road over a river, as high as its
 * sections add up to and sound; the test drive's track, sound as a slip road at 20 km/h and too sharply bent at 30;
 * and a road wrong in each way it can be, found so.
 */
class ChecksTest {

    private final Checks checks = new Checks(new Standards(List.of(new CommonStandard())));
    private final CommonRoad county = new CommonRoad.Highway(CommonRoad.Standing.COUNTY,
            CommonRoad.Highway.Speed.KMH_60);
    private final Strips twoWay = new Strips(List.of(new Strip.Shoulder("left"), new Strip.Lane("out",
            Strip.Way.WITH), new Strip.Lane("back", Strip.Way.AGAINST), new Strip.Shoulder("right")), 2);
    private final Section level = new Section(20_000, List.of(new Laid(100), new Laid(350), new Laid(350),
            new Laid(100)));
    private final Section up = level.then(25_000).rising(new Grade(3));
    private final Section down = up.rising(new Grade(-3));

    @Test
    void theRoadOverTheRiverAsHighAsItAddsUpToAndSound() {
        final Road road = road(county, List.of(up, level, down), List.of(river(600)));
        assertEquals(List.of(), checks.findings(network(road)));
        final Worked worked = worked(road);
        assertEquals(750, worked.risen(35_000), 1e-6);
        assertEquals(0, worked.risen(70_000), 1e-6);
        // at the crest it is under where its slopes would meet, by the change times the curve's length over 8
        assertEquals(750 - 0.03 * 3_600 / 8, worked.risen(25_000), 1e-6);
    }

    @Test
    void tooLowForABridgeWhereTheRiverNeedsMoreRoom() {
        // 3.84 m is left with 6 m of headroom, and 2.57 m wanted
        assertEquals(List.of(), kinds(road(county, List.of(up, level, down), List.of(river(720)))));
        final Finding finding = checks.findings(network(road(county, List.of(up, level, down),
                List.of(river(800))))).getFirst();
        assertEquals(Finding.Kind.SHALLOW, finding.kind());
        assertEquals(184, finding.worst(), 1);
        assertEquals(257, finding.allowed(), 1);
    }

    @Test
    void theTrackSoundAtTwentyAndTooSharplyBentAtThirty() {
        assertEquals(List.of(), kinds(track(CommonRoad.Slip.Speed.KMH_20)));
        final List<Finding> findings = checks.findings(network(track(CommonRoad.Slip.Speed.KMH_30)));
        assertTrue(findings.stream().anyMatch(f -> f.kind() == Finding.Kind.GRIP), findings.toString());
        // its line falls at 6.5%, and its inner edge at 8.6%: over the 8.5% a slip road at 30 km/h may
        assertTrue(findings.stream().anyMatch(f -> f.kind() == Finding.Kind.STEEP && Math.abs(f.worst() - 8.65) < 0.01),
                findings.toString());
    }

    @Test
    void eachWayItCanBeWrongFound() {
        assertEquals(List.of(Finding.Kind.STEEP), kinds(road(county, List.of(level.rising(new Grade(8))), List.of())));
        assertTrue(kinds(road(county, List.of(level.bending(new Bend.Curve(400, Side.LEFT))), List.of()))
                .contains(Finding.Kind.FOLDED));
        assertEquals(List.of(Finding.Kind.GRIP), kinds(road(county, List.of(level.bending(
                new Bend.Curve(10_000, Side.LEFT))), List.of())));
        final Laid flat = new Laid(450, new Given.Stated<>(new Crossfall(0)), new Given.Derived<>());
        assertEquals(List.of(Finding.Kind.UNDRAINED), kinds(road(county, List.of(level.across(List.of(new Laid(0),
                flat, flat, new Laid(0)))), List.of())));
        assertEquals(List.of(Finding.Kind.CRAMPED, Finding.Kind.CRAMPED), kinds(road(county, List.of(up,
                level.then(3_000), down, down.then(1_000).rising(new Grade(0))), List.of())));
    }

    @Test
    void waterStandsWhereTheBankingTurnsOverOnTheLevel() {
        final Section bend = level.bending(new Bend.Curve(20_000, Side.RIGHT));
        assertEquals(List.of(Finding.Kind.UNDRAINED), kinds(road(county, List.of(level, bend), List.of())));
        final Grade gentle = new Grade(1);
        assertEquals(List.of(), kinds(road(county, List.of(level.rising(gentle), bend.rising(gentle)), List.of())));
    }

    @Test
    void theSameHoweverItIsParted() {
        final Road whole = road(county, List.of(up, level, down), List.of(river(600)));
        final Road parted = road(county, List.of(up.then(5_000), up.then(20_000), level.then(500), level.then(19_500),
                down), List.of(river(600)));
        assertEquals(worked(whole).slope(), worked(parted).slope());
        assertEquals(checks.findings(network(whole)), checks.findings(network(parted)));
        assertThrows(IllegalArgumentException.class, () -> worked(road(county, List.of(up.then()), List.of())));
    }

    @Test
    void said() {
        assertEquals("the road, 0 m to 200 m along, rises or falls by 8.0% at an edge, and may by 7.0%",
                checks.findings(network(road(county, List.of(level.rising(new Grade(8))), List.of()))).getFirst()
                        .said());
    }

    private Road track(final CommonRoad.Slip.Speed at) {
        final double round = 2 * Math.PI * 1_800 * 1.5;
        final Strips oneWay = new Strips(List.of(new Strip.Shoulder("left"), new Strip.Lane("one", Strip.Way.WITH),
                new Strip.Lane("two", Strip.Way.WITH), new Strip.Shoulder("right")), 2);
        final Section climb = up.then(1_100 / 0.06).rising(new Grade(6));
        return new Road("the road", new CommonRoad.Slip(at), new Given.Derived<>(), new Given.Derived<>(), oneWay,
                new End.Placed(new Pose(0, 0, 0, 0)), new End.Free(), List.of(climb, level.then(12_000),
                climb.then(round).rising(new Grade(-100 * 1_100 / round)).bending(new Bend.Curve(1_800, Side.RIGHT))),
                List.of(), List.of());
    }

    private Crossing river(final double headroom) {
        return new Crossing("the river", 35_000, 60, 4_000, 100, headroom, new Given.Derived<>());
    }

    private Worked worked(final Road road) {
        return new Worked(road, new CommonStandard().rules(county));
    }

    private List<Finding.Kind> kinds(final Road road) {
        return checks.findings(network(road)).stream().map(Finding::kind).toList();
    }

    private Network network(final Road road) {
        return new Network(new Governed(CommonStandard.ANYONE, Year.of(2026)), List.of(road), List.of(), List.of(),
                List.of());
    }

    private Road road(final CommonRoad asked, final List<Section> sections, final List<Crossing> crossings) {
        return new Road("the road", asked, new Given.Derived<>(), new Given.Derived<>(), twoWay,
                new End.Placed(new Pose(0, 0, 400, 90)), new End.Free(), sections.stream().map(s -> s.within(
                        new Limits())).toList(), crossings, List.of());
    }
}
