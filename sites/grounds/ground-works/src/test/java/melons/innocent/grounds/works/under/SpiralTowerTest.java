package melons.innocent.grounds.works.under;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Strip;
import melons.innocent.grounds.core.growing.GroundBlocks;
import melons.innocent.grounds.core.growing.Grounds;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A spiral tower for two roads, one going up and one coming down: its floors are theirs and its columns for both. */
class SpiralTowerTest {

    /** Nearly level, and falling a little to the east. */
    private record Slope() implements Heights {

        @Override
        public double high(final double across, final double along) {
            return -0.1 * across;
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.GRASS;
        }
    }

    private static final int TURNS = 3;
    private static final double RISE = 1_600;

    private final Relief land = new Relief(new Slope(), 400_000, 400_000, 100_000, 1_000);
    private final List<Part> parts = List.of(new Part("up", 0, 1_000), new Part("down", 0, 1_200));
    private final List<Strip> under = List.of(road(6_000, true), road(7_600, false));
    private final SpiralTower bare = new SpiralTower("a tower", parts, new SpiralTower.Middle(0, 0), List.of(54.0, 68.0,
            82.0), new SpiralTower.Section(1.8, 2.8), new SpiralTower.Section(1.8, 1.8), new SpiralTower.Floor(0.3, 4.5,
                    1.2), List.of());
    private final SpiralTower found = new ProposedTower(bare, 16, under, land, 0).found();

    /** The underside of a road round and round to the left, seven metres wide: up, or down the other way. */
    private Strip road(final double round, final boolean up) {
        final List<Spot> left = new ArrayList<>();
        final List<Spot> right = new ArrayList<>();
        for (int degrees = 0; degrees <= 360 * TURNS; degrees += 3) {
            final double turned = Math.toRadians(-degrees);
            final double gone = up ? degrees : 360 * TURNS - degrees;
            final double high = 3_000 + RISE * gone / 360;
            left.add(new Spot((round - 350) * Math.sin(turned), high, (round - 350) * Math.cos(turned)));
            right.add(new Spot((round + 350) * Math.sin(turned), high, (round + 350) * Math.cos(turned)));
        }
        return new Strip(left, right);
    }

    private FittedTower fitted(final SpiralTower tower) {
        return new FittedTower(tower, under, land, 0);
    }

    @Test
    void oneIsProposedThatFitsAndIsReadAsItIsWritten() {
        assertEquals(List.of(), fitted(found).problems());
        assertEquals(48, found.columns().size(), "three in each of sixteen ways");
        assertEquals(found, new SupportingText().read(new SupportingText().text(found, "found")));
        found.columns().forEach(one -> assertTrue(one.top() > 28 + 16 * (TURNS - 1) && one.foot() < 10, "to the top"));
    }

    @Test
    void itHasAFloorToEachRoadAsThatGoes() {
        final List<Strip> floors = new Bed(found, under).surfaces().each();
        assertEquals(2, floors.size());
        assertEquals(under.getFirst().left().size(), floors.getFirst().left().size());
        assertEquals(under.getLast().left().get(7).up() + 30, floors.getLast().left().get(7).up(), 1e-9);
        assertThrows(IllegalStateException.class, () -> new Bed(found, under).strip(), "and not one surface");
        // a road told in two that go on from each other is one floor
        final List<Strip> halves = List.of(under.getFirst().part(0, 50_000), under.getFirst().part(50_000, 100_000));
        assertEquals(1, new Bed(found, halves).surfaces().each().size());
    }

    @Test
    void aBeamGoesUnderEachFloorFromColumnToColumnAndTheRoadIsClear() {
        final List<Strip> floors = new Bed(found, under).surfaces().each();
        final BuiltTower built = new BuiltTower(found, floors, new Spot(0, 0, 0));
        final List<Umbrella> solids = built.solid().solids();
        final double way = found.ways().get(5);
        int beams = 0;
        for (final Strip floor : floors) {
            final List<BuiltTower.Passed> passed = built.passed(floor, way);
            assertEquals(TURNS, passed.size(), "once a turn");
            for (final BuiltTower.Passed one : passed) {
                beams++;
                final Spot middle = one.inner().plus(one.outer()).times(0.5);
                final Spot out = one.outer().minus(one.inner()).unit();
                final double beam = middle.up() - 150 - 60;
                assertTrue(in(solids, new Spot(middle.across(), beam, middle.along())), "a beam under it");
                assertTrue(in(solids, middle.plus(out.times(600)).minus(new Spot(0, 210, 0))), "as far as its columns");
                assertTrue(in(solids, middle.minus(out.times(600)).minus(new Spot(0, 210, 0))), "on either side");
                for (final double high : new double[] {50, 200, 520}) {
                    assertFalse(in(solids, middle.plus(new Spot(0, high, 0))), "nothing in the way of who is on it");
                }
            }
        }
        assertEquals(2 * TURNS, beams);
        assertTrue(built.dug().lengths().isEmpty(), "it stands on the land as that is");
    }

    @Test
    void oneThatDoesNotFitIsSaidNotTo() {
        final List<SpiralTower.Column> columns = new ArrayList<>(found.columns());
        final SpiralTower.Column first = columns.getFirst();
        columns.set(0, new SpiralTower.Column(first.ring(), first.way(), 20, first.top()));
        assertTrue(fitted(with(columns)).problems().getFirst().contains("over the land"), "a column in the air");
        final List<SpiralTower.Column> outer = found.columns().stream().filter(one -> one.ring() == 2).toList();
        final List<String> problems = fitted(with(outer)).problems();
        assertTrue(problems.stream().anyMatch(one -> one.endsWith("rests on no column")), "the inner road's");
        assertTrue(problems.getLast().contains("rest on two columns"), "and no beam on two");
        assertThrows(IllegalArgumentException.class, () -> with(List.of(new SpiralTower.Column(3, 0, 0,
                9))), "no ring");
    }

    private SpiralTower with(final List<SpiralTower.Column> columns) {
        return new SpiralTower(bare.name(), parts, bare.middle(), bare.rings(), bare.column(), bare.beam(), bare
                .floor(), columns);
    }

    private boolean in(final List<Umbrella> solids, final Spot spot) {
        return solids.stream().anyMatch(one -> one.form().orElseThrow().off(spot).far() <= 0);
    }

    @Test
    void theGroundIsItsOwnUnderItsLowestFloorsAndBareAtItsColumns() {
        final BuiltTower built = new BuiltTower(found, new Bed(found, under).surfaces().each(), new Spot(0, 0, 0));
        final Grounds grounds = new GroundBlocks(land, Map.of("it", built.takes())).grounds();
        for (final SpiralTower.Column column : found.columns()) {
            final Spot middle = built.column(column).top().round().middle();
            final Grounds.Owned foot = grounds.at(middle.across(), middle.along(), land.natural(middle.across(), middle
                    .along())).orElseThrow();
            assertTrue(foot.left().under() <= foot.left().up());
        }
        // half a turn up, and there the first of three floors: under that, less slab, girder and beam
        final Grounds.Owned under = grounds.at(0, -6_000, 0).orElseThrow();
        assertTrue(under.left().woods());
        assertEquals(3_000 + RISE / 2 + 30 - 100 * (0.3 + 1.2 + 1.8), under.left().under(), 10);
        assertEquals(Optional.empty(), grounds.at(0, 0, 0), "in its middle the ground is the land's");
        assertEquals(Optional.empty(), grounds.at(10_000, 0, -1_000));
    }
}
