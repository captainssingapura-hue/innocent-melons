package melons.innocent.towers.core;

import melons.innocent.core.aspects.Fit;
import melons.innocent.core.aspects.Needs;
import melons.innocent.core.attributes.Ask;
import melons.innocent.core.attributes.Plan;
import melons.innocent.core.attributes.Resolved;
import melons.innocent.core.attributes.Resolver;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.scene.Boxes;
import melons.innocent.physics.existences.Askers;
import melons.innocent.physics.existences.Aspects;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** One tower, its aspects derived for whoever asks, under every setting of the matrix. */
class TowerTest {

    private final Tower tower = new Tower();
    private final Matrix matrix = new Matrix(tower);
    private final Plan plan = new Plan(tower.slots());

    private Resolved all() {
        final List<Ask> asks = new ArrayList<>();
        matrix.stood().forEach(one -> {
            asks.add(new Ask(one.existence().id(), tower.faces()));
            asks.add(new Ask(one.existence().id(), tower.boxes()));
        });
        return new Resolver(plan, matrix.existences()).resolved(asks);
    }

    private Faces faces(final Resolved resolved, final Matrix.Stood one) {
        return resolved.value(new Ask(one.existence().id(), tower.faces()), Faces.class).orElseThrow();
    }

    private long glass(final Faces faces) {
        return faces.panels().stream().filter(panel -> panel.cover().clear()).count();
    }

    @Test
    void whoNeedsWhatATowerOffersFitsItAndWhoNeedsMoreIsToldWhatIsMissing() {
        final Fit fit = new Fit(tower.contracts(), plan);
        assertEquals(List.of(), plan.problems());
        assertEquals(List.of(), fit.problems(new Needs(new Askers.CoarseCollision(), Set.of(new Aspects.BoxModel())),
                tower.offers()));
        assertEquals(List.of(), fit.problems(new Needs(new Askers.MeshGenerator(), Set.of(new Aspects.SurfaceLayout())),
                tower.offers()));
        assertEquals(List.of("the surface-moves and a office-tower: nobody has said what answers walkable-surfaces"),
                fit.problems(new Needs(new Askers.SurfaceMoves(), Set.of(new Aspects.WalkableSurfaces(),
                        new Aspects.BoxModel())), tower.offers()));
        assertEquals(List.of("the fine-collision and a office-tower: it needs its solid-shape, which is not offered"),
                new Fit(tower.contracts().and(new Aspects.SolidShape(), Boxes.class), plan).problems(new Needs(
                        new Askers.FineCollision(), Set.of(new Aspects.SolidShape())), tower.offers()));
        assertEquals(List.of("the mesh-generator and a office-tower: surface-layout is answered by a Boxes, and the faces"
                + " of a tower is a Faces"), new Fit(tower.contracts().and(new Aspects.SurfaceLayout(), Boxes.class),
                plan).problems(new Needs(new Askers.MeshGenerator(), Set.of(new Aspects.SurfaceLayout())),
                tower.offers()));
    }

    @Test
    void everyTowerOfTheMatrixIsInsideItsBoxesWhichAreMadeFromNoFaces() {
        final Resolved resolved = all();
        assertEquals(List.of(), resolved.problems());
        for (final Matrix.Stood one : matrix.stood()) {
            final Ask asked = new Ask(one.existence().id(), tower.boxes());
            final Boxes boxes = resolved.value(asked, Boxes.class).orElseThrow();
            for (final Panel panel : faces(resolved, one).panels()) {
                assertTrue(boxes.hold(panel.box()), one.said() + ": " + panel);
            }
            assertTrue(resolved.why(asked).lines().noneMatch(line -> line.contains("faces")),
                    "its boxes are worked out without its faces");
        }
    }

    @Test
    void aTowerBeingBuiltHasMoreOfItTheMoreIsBuiltAndGlassOnlyOnceItsFrameIsUp() {
        final Resolved resolved = all();
        final List<Faces> rising = matrix.stood().stream().filter(one -> one.row().equals("being built"))
                .map(one -> faces(resolved, one)).toList();
        for (int at = 1; at < rising.size(); at++) {
            assertTrue(rising.get(at).panels().size() > rising.get(at - 1).panels().size(), "more of it at " + at);
            assertTrue(glass(rising.get(at)) >= glass(rising.get(at - 1)));
        }
        assertEquals(0, glass(rising.getFirst()), "a tenth built is a frame and a crane");
        assertTrue(glass(rising.getLast()) > 0);
    }

    @Test
    void anAbandonedTowerHasLostAboutSoMuchOfItsGlassAndNothingElse() {
        final Resolved resolved = all();
        final Faces banded = faces(resolved, matrix.stood().get(6));
        final double[] broken = {0.1, 0.3, 0.6, 0.9};
        final List<Matrix.Stood> abandoned = matrix.stood().stream().filter(one -> one.row().equals("abandoned"))
                .toList();
        for (int at = 0; at < broken.length; at++) {
            final Faces faces = faces(resolved, abandoned.get(at));
            assertEquals(1 - broken[at], glass(faces) / (double) glass(banded), 0.06);
            assertEquals(banded.panels().size() - glass(banded), faces.panels().size() - glass(faces));
        }
    }

    @Test
    void theSkeletonIsOneUnderEverySettingAndTowersThatSayTheSameHaveTheVerySameFaces() {
        final Resolved resolved = all();
        assertEquals(1, matrix.stood().stream().map(one -> resolved.value(new Ask(one.existence().id(),
                tower.skeleton()), Skeleton.class).orElseThrow()).distinct().count());
        final Ask first = new Ask(tower.existence("a", Map.of()).id(), tower.faces());
        final Ask second = new Ask(tower.existence("b", Map.of()).id(), tower.faces());
        final Resolved two = new Resolver(plan, wanted -> Map.of(first.of(), tower.existence("a", Map.of()),
                second.of(), tower.existence("b", Map.of()))).resolved(List.of(first, second));
        assertSame(two.value(first, Faces.class).orElseThrow(), two.value(second, Faces.class).orElseThrow(),
                "made once for both");
    }
}
