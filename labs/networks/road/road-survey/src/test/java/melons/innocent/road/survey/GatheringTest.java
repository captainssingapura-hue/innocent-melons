package melons.innocent.road.survey;

import melons.innocent.road.design.Area;
import melons.innocent.road.design.Fault;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Outline;
import melons.innocent.road.design.Passage;
import melons.innocent.road.design.Soundness;
import melons.innocent.road.spec.Authority;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Governed;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Laid;
import melons.innocent.road.spec.Mirrored;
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
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Streets gathered to junctions of every number of ways, keeping right: the edge of each whole, every corner as far
 * round as it is to be, and every way through on its ground.
 */
@Tag("slow")
class GatheringTest {

    private static final int TRIED = 25;
    private static final double SHOULDER = 50;
    private static final double LANE = 350;
    private static final double CORNER = 800;

    private final Standards standards = new Standards(List.of(new CommonStandard()));
    private final Governed governed = new Governed(new Authority("somebody", Optional.of(CommonStandard.ANYONE),
            Side.RIGHT), Year.of(2026));

    /** One carriageway of a street, its line along its inner edge. */
    private Road road(final String name, final int lanes, final End start, final End finish) {
        final List<Strip> strips = new ArrayList<>(List.of(new Strip.Shoulder("inner")));
        final List<Laid> laid = new ArrayList<>(List.of(new Laid(SHOULDER)));
        for (int k = 1; k <= lanes; k++) {
            strips.add(new Strip.Lane("lane " + k, Strip.Way.WITH));
            laid.add(new Laid(LANE));
        }
        strips.add(new Strip.Shoulder("outer"));
        laid.add(new Laid(SHOULDER));
        return new Road(name, new CommonRoad.Street(CommonRoad.Role.ACCESS, CommonRoad.Street.Speed.KMH_30),
                new Given.Derived<>(), new Given.Derived<>(), new Strips(strips, 0), start, finish,
                List.of(new Section(8_000, laid)), List.of(), List.of());
    }

    /** {@code bearings.length} streets of two ways, each way {@code lanes} wide. */
    private Network network(final double[] bearings, final int[] lanes, final double gap) {
        final List<Gathering.Street> streets = new ArrayList<>();
        for (int k = 0; k < bearings.length; k++) {
            final double wide = 2 * SHOULDER + lanes[k] * LANE;
            streets.add(new Gathering.Street("street " + k, bearings[k], List.of(
                    new Gathering.Way("in " + k, -gap / 2, -wide, 0), new Gathering.Way("out " + k, gap / 2, 0, wide)),
                    CORNER));
        }
        final Junction junction = new Gathering("here", 1_000, -2_000, 0, streets, 1_000).junction();
        final List<Road> roads = new ArrayList<>();
        for (int k = 0; k < bearings.length; k++) {
            roads.add(road("out " + k, lanes[k], junction.gate(junction.mouth("out " + k).orElseThrow()),
                    new End.Free()));
            final Pose at = junction.pose(junction.mouth("in " + k).orElseThrow());
            final double way = Math.toRadians(at.heading());
            roads.add(road("in " + k, lanes[k], new End.Placed(new Pose(at.x() + 8_000
                    * Math.sin(way), at.z() + 8_000 * Math.cos(way), 0, at.heading() + 180)),
                    junction.gate(junction.mouth("in " + k).orElseThrow())));
        }
        return new Network(governed, roads, List.of(junction), List.of(), List.of());
    }

    @Test
    void aCrossroadsOfTwoDividedStreets() {
        final Network network = network(new double[] {0, 90, 180, 270}, new int[] {2, 3, 2, 3}, 300);
        assertEquals(List.of(), network.problems());
        assertEquals(List.of(), new Soundness(standards).faults(network));
        final Layout layout = new Layout(network, standards);
        assertTrue(layout.arrived().size() == 4 && layout.arrived().stream().allMatch(one -> one.off() < 1e-3
                && Math.abs(one.aside()) < 1e-6));
        final Area area = new Area(layout, network.junctions().getFirst());
        assertEquals(8, area.openings().size());
        // each lane in to each lane out of every other street
        assertEquals(2 * (2 * (3 + 2 + 3) + 3 * (2 + 3 + 2)), area.passages().size());
        final Passage through = area.passages().stream().filter(one -> one.from().road().equals("in 2") && one.to()
                .road().equals("out 0") && one.lane().name().equals(one.onto().name())).findFirst().orElseThrow();
        assertEquals(through.length(), Math.hypot(through.at(0).x() - through.at(1e9).x(), through.at(0).z()
                - through.at(1e9).z()), 1e-6, "straight on is straight");
        // one that turns back is none of them, unless it is said
        assertTrue(area.passages().stream().noneMatch(one -> one.from().arm().equals(one.to().arm())));
    }

    /** From three ways to eight, at every angle there is room for; and each in a mirror is the same. */
    @Test
    void asManyWaysAsCome() {
        final Random random = new Random(5);
        int passages = 0;
        int astray = 0;
        for (int many = 3; many <= 8; many++) {
            for (int tried = 0; tried < TRIED; tried++) {
                final Network network = network(bearings(random, many), random.ints(many, 1, 4).toArray(),
                        100 + random.nextInt(1_000));
                final Layout layout = new Layout(network, standards);
                final Area area = new Area(layout, network.junctions().getFirst());
                final Outline outline = area.outline();
                final String said = many + " ways, " + tried;
                assertFalse(outline.crossed(), said);
                for (int k = 0; k < area.edges().size(); k++) {
                    assertTrue(area.edges().get(k).radius() > area.corners().get(k) - 1, said);
                }
                passages += area.passages().size();
                astray += (int) new Soundness(standards).faults(network).stream().filter(fault -> fault.kind()
                        == Fault.Kind.ASTRAY).count();
                final Outline other = new Area(new Layout(new Mirrored(network).network(), standards), new Mirrored(
                        network).network().junctions().getFirst()).outline();
                assertTrue(outline.points().stream().allMatch(spot -> Math.abs(other.within(-spot.x(), spot.z())) < 1),
                        said + " in a mirror");
            }
        }
        assertTrue(passages > 12_000 && astray < passages / 1_000, astray + " of " + passages + " leave it");
    }

    private double[] bearings(final Random random, final int many) {
        while (true) {
            final double[] bearings = random.doubles(many, 0, 360).sorted().toArray();
            boolean apart = bearings[0] + 360 - bearings[many - 1] > 25;
            for (int k = 1; k < many; k++) {
                apart &= bearings[k] - bearings[k - 1] > 25;
            }
            if (apart) {
                return bearings;
            }
        }
    }
}
