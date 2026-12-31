package melons.innocent.grounds.real;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.climate.Location;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Housed;
import melons.innocent.grounds.leaves.Cover;
import melons.innocent.grounds.leaves.Figures;
import melons.innocent.grounds.leaves.FinerHeights;
import melons.innocent.grounds.leaves.HeightGrid;
import melons.innocent.grounds.leaves.LandLeaves;
import melons.innocent.grounds.leaves.NaturalLand;
import melons.innocent.grounds.leaves.PlantedArea;
import melons.innocent.grounds.leaves.PlantedAreas;
import melons.innocent.grounds.leaves.Points;
import melons.innocent.grounds.leaves.RunningWater;
import melons.innocent.grounds.leaves.RunningWaters;
import melons.innocent.grounds.leaves.StandingWater;
import melons.innocent.grounds.leaves.StandingWaters;
import melons.innocent.grounds.leaves.TreeTops;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A land worked out by its graph from leaves alone: with no file, of a place that is nowhere. */
class LandGraphTest {

    private static final double HALF = 95_000;

    private final NaturalLand land = new NaturalLand();
    private final LandGraph graph = new LandGraph(5);
    private final MadeUp place = new MadeUp();
    private final LandLeaves leaves = place.leaves();

    /** What a land comes to at one spot. */
    private record At(double across, double along, Object what) {
    }

    private Heights worked(final LandLeaves from) {
        return graph.relief(from).heights().orElseThrow();
    }

    /** Everything a land says, each with where it says it; but for its waters, whose sheets are whole things. */
    private Set<At> all(final LandLeaves from) {
        final Heights heights = worked(from);
        final Set<At> all = new HashSet<>();
        for (double across = -HALF; across <= HALF; across += 630) {
            for (double along = -HALF; along <= HALF; along += 630) {
                final double high = heights.high(across, along);
                all.add(new At(across, along, List.of(high, heights.faces(across, along), heights.cover(across, along,
                        high, 1), heights.wet(across, along, high, 1), heights.woods().map(woods -> woods
                                .over(0, 0)))));
            }
        }
        for (final Grown one : heights.grown(heights::high)) {
            all.add(new At(one.foot().across(), one.foot().along(), one));
        }
        for (final Housed one : heights.houses(heights::high)) {
            all.add(new At(one.foot().across(), one.foot().along(), one));
        }
        return all;
    }

    /** How far from a spot, in metres, anything is other than it was. */
    private double reach(final Attribute leaf, final ValueObject changed, final double across, final double along) {
        final Set<At> was = all(leaves);
        final Set<At> now = all(leaves.with(leaf, changed));
        final List<At> other = new ArrayList<>(was.stream().filter(one -> !now.contains(one)).toList());
        other.addAll(now.stream().filter(one -> !was.contains(one)).toList());
        assertTrue(!other.isEmpty(), "nothing came of " + leaf);
        return other.stream().mapToDouble(one -> Math.hypot(one.across() - across, one.along() - along)).max()
                .orElseThrow() / 100;
    }

    private double stated(final Attribute leaf) {
        return land.leaves().stream().filter(one -> one.attribute().equals(leaf)).findFirst().orElseThrow().reach();
    }

    @Test
    void nothingIsWrongWithItAndItReadsEveryLeafThatMakesAShape() {
        assertEquals(List.of(), graph.plan().problems());
        final Set<Attribute> shaping = new HashSet<>(land.slots().keySet());
        shaping.removeAll(List.of(land.peaks(), land.climate()));
        assertEquals(shaping, new ReliefOfLeaves(5).stages().getFirst().may());
    }

    @Test
    void theSameLeavesComeToTheSameLandAndALandWithoutGroundIsRefused() {
        assertEquals(all(leaves), all(place.leaves()));
        final LandLeaves none = new LandLeaves(leaves.location(), leaves.extent(), leaves.character());
        final String refused = assertThrows(IllegalArgumentException.class, () -> graph.relief(none)).getMessage();
        assertTrue(refused.contains(land.ground().name()), refused);
    }

    @Test
    void aHeightIsMetNoFurtherOffThanItIsSaidTo() {
        final int point = 30 * MadeUp.POINTS + 40;
        final double met = reach(land.ground(), place.ground(point, 300), 40 * 3_125 - 100_000, 30 * 3_125 - 100_000);
        assertTrue(met > 31 && met <= stated(land.ground()), met + " m");
    }

    @Test
    void whatCoversASquareIsMetNoFurtherOffThanItIsSaidTo() {
        final Place where = new Place(leaves);
        for (final int[] square : new int[][] {{300, 100}, {100, 150}, {200, 150}, {225, 100}}) {
            final double across = ((MadeUp.WEST + square[0] + 0.5) / 12_000 - 12) * where.eastward() * 100;
            final double along = ((MadeUp.SOUTH + square[1] + 0.5) / 12_000 - 46) * where.northward() * 100;
            final double met = reach(land.cover(), place.cover(square[1] * MadeUp.WIDE + square[0], Cover.CROPS),
                    across, along);
            assertTrue(met <= stated(land.cover()), met + " m from " + Arrays.toString(square));
        }
    }

    @Test
    void aFinerHeightIsMetNoFurtherOffThanItIsSaidTo() {
        final Points points = new Points(0, 0, 195.3125, 129, 129);
        final float[] high = new float[points.count()];
        Arrays.fill(high, 20_000);
        final LandLeaves finer = leaves.with(land.finer(), new FinerHeights(List.of(new HeightGrid(points, 1_000,
                new Figures(high)))));
        high[64 * 129 + 64] += 50;
        final LandLeaves other = leaves.with(land.finer(), new FinerHeights(List.of(new HeightGrid(points, 1_000,
                new Figures(high)))));
        final Heights was = worked(finer);
        final Heights now = worked(other);
        final double middle = 64 * 195.3125;
        double met = 0;
        for (double across = middle - 2_000; across <= middle + 2_000; across += 40) {
            for (double along = middle - 2_000; along <= middle + 2_000; along += 40) {
                if (was.high(across, along) != now.high(across, along) || !was.faces(across, along).equals(now.faces(
                        across, along))) {
                    met = Math.max(met, Math.hypot(across - middle, along - middle) / 100);
                }
            }
        }
        assertTrue(met > 0 && met <= stated(land.finer()), met + " m");
    }

    @Test
    void whateverElseIsSaidOfItIsMetInTheLandToo() {
        final Location middle = leaves.location();
        final double off = 0.002;
        final List<Location> round = List.of(new Location(middle.north() - off, middle.east() - 3 * off), new Location(
                middle.north() - off, middle.east() - off), new Location(middle.north() + off, middle.east() - off),
                new Location(middle.north() + off, middle.east() - 3 * off));
        final Points points = new Points(-100_000, -100_000, 1_562.5, 129, 129);
        final float[] over = new float[points.count()];
        Arrays.fill(over, 700);
        final Map<Attribute, ValueObject> said = Map.of(land.planted(), new PlantedAreas(List.of(new PlantedArea(
                PlantedArea.Planting.OIL_PALMS, round))), land.trees(), new TreeTops(points, new Figures(over)), land
                        .standing(), new StandingWaters(List.of(new StandingWater("lake", round, 9)), List.of()));
        said.forEach((leaf, value) -> assertNotEquals(all(leaves), all(leaves.with(leaf, value)), leaf.toString()));
        final Heights wet = worked(leaves.with(land.running(), new RunningWaters(List.of(new RunningWater(
                RunningWater.Runs.STREAM, "", round)))));
        final Heights dry = worked(leaves);
        assertTrue(wet.waters(wet::high).size() > dry.waters(dry::high).size());
        final Spot shore = new Spot(-20_000, 0, 0);
        assertTrue(worked(leaves.with(land.standing(), said.get(land.standing()))).high(shore.across() * 1.5, 0) < dry
                .high(shore.across() * 1.5, 0), "a bed is dug");
    }
}
