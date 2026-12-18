package melons.innocent.grounds.core;

import melons.innocent.core.aspects.Fit;
import melons.innocent.core.aspects.Needs;
import melons.innocent.core.attributes.Ask;
import melons.innocent.core.attributes.Existence;
import melons.innocent.core.attributes.Id;
import melons.innocent.core.attributes.Plan;
import melons.innocent.core.attributes.Resolved;
import melons.innocent.core.attributes.Resolver;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Blocks;
import melons.innocent.core.scene.Boxes;
import melons.innocent.physics.existences.Askers;
import melons.innocent.physics.existences.Aspects;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A football pitch of any size, as a box said piecewise and asked by cells of any size. */
class PitchTest {

    private final Pitch pitch = new Pitch();
    private final Plan plan = new Plan(pitch.all());
    private final Existence usual = pitch.existence("the usual", Map.of());
    private final Map<Id, Existence> all = new HashMap<>();
    private final Existence small = pitch.existence("five a side", Map.of(pitch.size(),
            new PitchSize(4_000, 2_000, 200),
            pitch.layers(), new Layers(List.of(new Layer(Ground.GRASS, 6), new Layer(Ground.ROOTZONE, 44),
                    new Layer(Ground.SUBSOIL, 150)))));

    private Resolved resolved(final List<Ask> asks) {
        all.put(usual.id(), usual);
        all.put(small.id(), small);
        return new Resolver(plan, wanted -> {
            final Map<Id, Existence> found = new HashMap<>();
            for (final Id id : wanted) {
                final Existence one = all.containsKey(id) ? all.get(id) : pitch.fittings().stream()
                        .flatMap(fitting -> fitting.made(id).stream()).findFirst().orElse(null);
                if (one != null) {
                    found.put(id, one);
                }
            }
            return found;
        }).resolved(asks);
    }

    private <V extends hue.captains.singapura.tao.ontology.ValueObject> V its(final Existence one,
            final melons.innocent.core.attributes.Attribute what, final Class<V> as) {
        final Ask ask = new Ask(one.id(), what);
        final Resolved had = resolved(List.of(ask));
        assertEquals(List.of(), had.problems());
        return had.value(ask, as).orElseThrow();
    }

    @Test
    void aPitchAndWhatIsFittedToItGiveEveryAskerWhatItNeeds() {
        assertEquals(List.of(), plan.problems());
        final Fit fit = new Fit(pitch.contracts(), plan);
        final List<Needs> askers = List.of(new Needs(new Askers.CoarseCollision(), Set.of(new Aspects.BoxModel())),
                new Needs(new Askers.MeshGenerator(), Set.of(new Aspects.SurfaceLayout())),
                new Needs(new Askers.SurfaceMoves(), Set.of(new Aspects.SolidShape())));
        for (final Needs needs : askers) {
            assertEquals(List.of(), fit.problems(needs, pitch.offers()));
            pitch.fittings().forEach(fitting -> assertEquals(List.of(), fit.problems(needs, fitting.offers())));
        }
    }

    @Test
    void itIsABoxOfItsSizeFilledToItsTopWithItsLayersTheTopmostFirst() {
        final Pieces said = its(usual, pitch.pieces(), Pieces.class);
        assertEquals(new Bounds(new Spot(-3_800, -150, -5_650), new Spot(3_800, 0, 5_650)), said.box());
        assertEquals(List.of(Ground.GRASS, Ground.ROOTZONE, Ground.DRAINAGE, Ground.SUBSOIL),
                said.all().stream().map(Piece::of).toList());
        assertEquals(Ground.GRASS, said.at(new Spot(0, -1, 0)));
        assertEquals(Ground.ROOTZONE, said.at(new Spot(100, -20, -4_000)));
        assertEquals(Ground.SUBSOIL, said.at(new Spot(0, -149, 0)));
        assertEquals(Ground.NOTHING, said.at(new Spot(0, 1, 0)), "over its top");
        assertEquals(Ground.NOTHING, said.at(new Spot(3_900, -10, 0)), "beside it");
        final Pieces other = its(small, pitch.pieces(), Pieces.class);
        assertEquals(new Bounds(new Spot(-1_200, -200, -2_200), new Spot(1_200, 0, 2_200)), other.box());
        assertEquals(3, other.all().size());
    }

    @Test
    void aCellOfAnySizeIsToldWhatItHoldsAsEverySpotOfItSays() {
        final Pieces said = its(usual, pitch.pieces(), Pieces.class);
        // its bottom is ground throughout at any size, and a great cell over it is nothing throughout
        assertEquals(new Held(Set.of(Ground.SUBSOIL)), said.held(said.cell(50, new Spot(120, -120, 3_000))));
        assertEquals(new Held(Set.of(Ground.NOTHING)), said.held(said.cell(1_000, new Spot(0, 1_500, 0))));
        // a metre cell at its top holds its upper three layers and the air over them, a centimetre cell only its grass
        assertEquals(new Held(Set.of(Ground.GRASS, Ground.ROOTZONE, Ground.DRAINAGE, Ground.NOTHING)),
                said.held(said.cell(100, new Spot(0, -1, 0))));
        assertEquals(new Held(Set.of(Ground.GRASS)), said.held(said.cell(1, new Spot(0, -1, 0))));
        final SplittableRandom chance = new SplittableRandom(7);
        for (int tried = 0; tried < 4_000; tried++) {
            final double size = new double[] {1, 7, 10, 33, 100, 250, 1_000}[chance.nextInt(7)];
            final Bounds cell = said.cell(size, new Spot(chance.nextDouble(-4_500, 4_500), chance.nextDouble(-200, 60),
                    chance.nextDouble(-6_500, 6_500)));
            final Held held = said.held(cell);
            final Set<Ground> seen = new java.util.HashSet<>();
            for (int spot = 0; spot < 400; spot++) {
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
    void itsSurfaceIsAGraphOfItsFourCornersAndItsAspectsAreItsBoxItsLayersAndTheirFaces() {
        final Surface surface = its(small, pitch.surface(), Surface.class);
        assertEquals(List.of("row 0 point 0", "row 0 point 1", "row 1 point 0", "row 1 point 1"),
                surface.graph().vertices().listed().stream().map(Corner::name).toList());
        assertEquals(4, surface.graph().edges().listed().size());
        assertEquals(0, surface.high(300, -700), 1e-9);
        final Pieces said = its(small, pitch.pieces(), Pieces.class);
        assertEquals(List.of(said.box()), its(small, pitch.boxes(), Boxes.class).all());
        assertEquals(said.all().stream().map(Piece::shape).toList(), its(small, pitch.solid(), Heap.class).blocks());
        assertEquals(3, its(small, pitch.solid(), Heap.class).solids().size(), "a solid a layer, and held by nothing");
        final List<Panel> faces = its(small, pitch.faces(), Faces.class).panels();
        assertEquals(3, faces.size());
        assertEquals(Ground.GRASS.material(), faces.getFirst().cover().material());
    }

    @Test
    void heldInAnEnclosureItIsALargerBoxWithAFloorAndFourWallsAndItsGroundIsAsItWas() {
        final Existence held = pitch.existence("held", Map.of(pitch.size(), new PitchSize(4_000, 2_000, 200),
                pitch.holding(), new Holding.Enclosed(25, 30, 10)));
        all.put(held.id(), held);
        final Bounds ground = its(held, pitch.pieces(), Pieces.class).box();
        assertEquals(new Bounds(ground.least().minus(new Spot(30, 25, 30)), new Spot(ground.most().across() + 30, 10,
                ground.most().along() + 30)), its(held, pitch.boxes(), Boxes.class).round());
        final List<Panel> faces = its(held, pitch.faces(), Faces.class).panels();
        assertEquals(4 + 5, faces.size(), "its four layers, and a floor and four walls");
        final Boxes box = its(held, pitch.boxes(), Boxes.class);
        faces.forEach(piece -> assertTrue(box.hold(piece.box()), piece.toString()));
        assertEquals(4 + 5, its(held, pitch.solid(), Heap.class).solids().size());
        assertEquals(Ground.GRASS, its(held, pitch.pieces(), Pieces.class).at(new Spot(0, -1, 0)));
    }

    @Test
    void itsLinesAndItsGoalsAreAttachedToItMadeFromTheirNamesAndFittedToItsSize() {
        for (final Existence one : List.of(usual, small)) {
            final PitchSize size = its(one, pitch.size(), PitchSize.class);
            final List<Fixed> fixed = its(one, pitch.attached(), Fixtures.class).all();
            assertEquals(List.of("lines", "goal near", "goal far"), fixed.stream().map(Fixed::name).toList());
            final PitchFitting lines = pitch.fittings().get(0);
            final PitchFitting goal = pitch.fittings().get(1);
            final Existence painted = lines.made(lines.id(one.id(), "lines")).orElseThrow();
            for (final Panel line : its(painted, lines.faces(), Faces.class).panels()) {
                assertTrue(Math.abs(line.box().least().across()) <= size.width() / 2 + 1e-9
                        && Math.abs(line.box().most().across()) <= size.width() / 2 + 1e-9
                        && Math.abs(line.box().least().along()) <= size.length() / 2 + 1e-9
                        && Math.abs(line.box().most().along()) <= size.length() / 2 + 1e-9, "within the field of play");
                assertEquals(0, line.box().least().up(), 1e-9, "on the grass");
            }
            assertEquals(List.of(), its(painted, lines.solid(), Blocks.class).all(), "paint stops nobody");
            final Existence stood = goal.made(goal.id(one.id(), "goal near")).orElseThrow();
            assertEquals(6, its(stood, goal.solid(), Blocks.class).all().size(), "posts, crossbar, stays and back bar");
            assertTrue(its(stood, goal.boxes(), Boxes.class).round().most().across() * 2 < size.width());
        }
    }
}
