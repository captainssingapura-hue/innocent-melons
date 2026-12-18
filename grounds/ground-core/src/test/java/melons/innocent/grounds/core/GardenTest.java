package melons.innocent.grounds.core;

import melons.innocent.core.aspects.Fit;
import melons.innocent.core.aspects.Needs;
import melons.innocent.core.attributes.Ask;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Existence;
import melons.innocent.core.attributes.Plan;
import melons.innocent.core.attributes.Resolved;
import melons.innocent.core.attributes.Resolver;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Boxes;
import melons.innocent.core.scene.Form;
import melons.innocent.physics.existences.Askers;
import melons.innocent.physics.existences.Aspects;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A garden's ground, a hill and the basin of a pond, as a box said piecewise under a surface that is a graph. */
class GardenTest {

    private final Garden garden = new Garden();
    private final Plan plan = new Plan(garden.all());
    private final Existence usual = garden.existence("the usual", Map.of());

    private <V extends hue.captains.singapura.tao.ontology.ValueObject> V its(final Attribute what,
                                                                           final Class<V> as) {
        final Ask ask = new Ask(usual.id(), what);
        final Resolved had = new Resolver(plan, wanted -> Map.of(usual.id(), usual)).resolved(List.of(ask));
        assertEquals(List.of(), had.problems());
        return had.value(ask, as).orElseThrow();
    }

    @Test
    void aGardenGivesEveryAskerWhatItNeeds() {
        assertEquals(List.of(), plan.problems());
        final Fit fit = new Fit(garden.contracts(), plan);
        assertEquals(List.of(), fit.problems(new Needs(new Askers.CoarseCollision(), Set.of(new Aspects.BoxModel())),
                garden.offers()));
        assertEquals(List.of(), fit.problems(new Needs(new Askers.MeshGenerator(),
                Set.of(new Aspects.SurfaceLayout())), garden.offers()));
        assertEquals(List.of(), fit.problems(new Needs(new Askers.SurfaceMoves(), Set.of(new Aspects.SolidShape())),
                garden.offers()));
    }

    @Test
    void itsSurfaceIsAGraphOfRowsOfPointsWithAHillAPondsBasinAndLevelEdges() {
        final Surface surface = its(garden.surface(), Surface.class);
        assertEquals(41 * 61, surface.graph().vertices().listed().size(), "a point a metre each way");
        assertEquals(40 * 61 + 41 * 60, surface.graph().edges().listed().size(), "and a line to each neighbour");
        assertEquals(500, surface.high(-600, 2_000), 1e-6, "the top of its hill, 5 m up");
        assertEquals(-160, surface.high(0, -400), 1e-6, "the bottom of its pond's basin, 1.6 m down");
        assertTrue(surface.high(900, -1_500) > -40, "and the promontory that stands out into it");
        for (int column = 0; column <= 40; column++) {
            assertEquals(0, surface.point(column, 0).up(), 1e-9);
            assertEquals(0, surface.point(column, 60).up(), 1e-9);
        }
        for (int row = 0; row <= 60; row++) {
            assertEquals(0, surface.point(0, row).up(), 1e-9);
            assertEquals(0, surface.point(40, row).up(), 1e-9, "level where it meets what holds it");
        }
        assertTrue(surface.facing(-600, 2_000).up() > 0.999, "level at the top");
        assertTrue(surface.facing(-600, 1_400).along() < -0.3, "and facing down its slope on the way up");
    }

    @Test
    void aCellOfAnySizeIsToldWhatItHoldsAsEverySpotOfItSays() {
        final Pieces said = its(garden.pieces(), Pieces.class);
        assertEquals(new Bounds(new Spot(-2_000, -350, -3_000), new Spot(2_000, 500, 3_000)), said.box());
        assertEquals(new Held(Set.of(Ground.SOIL)), said.held(said.cell(100, new Spot(0, -300, 0))), "deep down");
        assertEquals(new Held(Set.of(Ground.NOTHING)), said.held(said.cell(100, new Spot(0, 300, -2_000))),
                "over the level part");
        assertEquals(new Held(Set.of(Ground.SOIL)), said.held(said.cell(100, new Spot(-600, 300, 2_000))),
                "inside the hill");
        assertEquals(new Held(Set.of(Ground.NOTHING)), said.held(said.cell(50, new Spot(0, -30, -400))),
                "in the air of the basin, under where the ground was");
        final SplittableRandom chance = new SplittableRandom(11);
        for (int tried = 0; tried < 3_000; tried++) {
            final double size = new double[] {5, 25, 100, 400, 1_000}[chance.nextInt(5)];
            final Bounds cell = said.cell(size, new Spot(chance.nextDouble(-2_400, 2_400), chance.nextDouble(-400, 500),
                    chance.nextDouble(-3_400, 3_400)));
            final Held held = said.held(cell);
            final Set<Ground> seen = new HashSet<>();
            for (int spot = 0; spot < 300; spot++) {
                seen.add(said.at(new Spot(chance.nextDouble(cell.least().across(), cell.most().across()),
                        chance.nextDouble(cell.least().up(), cell.most().up()),
                        chance.nextDouble(cell.least().along(), cell.most().along()))));
            }
            assertTrue(held.all().containsAll(seen), cell + " holds " + held + ", and a spot of it says " + seen);
            if (held.throughout()) {
                assertEquals(held.all(), seen, "one thing throughout, and every spot says that");
            }
        }
    }

    @Test
    void itsShapeIsTheGroundUnderItsSurfaceAndItsEnclosureAndItsFacesASheetOverIt() {
        final Surface surface = its(garden.surface(), Surface.class);
        final Heap heap = its(garden.solid(), Heap.class);
        assertEquals(1, heap.under().size());
        assertEquals(5, heap.blocks().size(), "a floor and four walls");
        final Form ground = heap.under().getFirst();
        assertEquals(0, ground.off(new Spot(-600, 500, 2_000)).far(), 1e-6, "on the top of its hill");
        assertTrue(ground.off(new Spot(-600, 300, 2_000)).far() < 0, "within the hill");
        assertTrue(ground.off(new Spot(0, -50, -400)).far() > 0, "in the air of the basin");
        final SplittableRandom chance = new SplittableRandom(3);
        for (int tried = 0; tried < 2_000; tried++) {
            final Spot spot = new Spot(chance.nextDouble(-1_990, 1_990), chance.nextDouble(-340, 600),
                    chance.nextDouble(-2_990, 2_990));
            final double over = spot.up() - surface.high(spot.across(), spot.along());
            assertEquals(Math.signum(over), Math.signum(ground.off(spot).far()), spot.toString());
            assertTrue(Math.abs(ground.off(spot).far()) <= Math.abs(over) + 1e-9, "never more room than there is");
        }
        final Faces faces = its(garden.faces(), Faces.class);
        assertEquals(5, faces.panels().size());
        assertEquals(2, faces.sheets().size(), "grass, and the bed of the basin");
        assertEquals(40 * 60, faces.sheets().stream().mapToInt(sheet -> sheet.patches().size()).sum());
        assertTrue(faces.sheets().get(1).patches().size() > 100, "a bed of some size");
        for (final Patch patch : faces.sheets().get(0).patches()) {
            patch.corners().forEach(corner -> assertEquals(surface.high(corner.across(), corner.along()), corner.up(),
                    1e-9));
        }
        final Bounds box = its(garden.boxes(), Boxes.class).round();
        assertEquals(new Bounds(new Spot(-2_030, -380, -3_030), new Spot(2_030, 500, 3_030)), box);
    }
}
