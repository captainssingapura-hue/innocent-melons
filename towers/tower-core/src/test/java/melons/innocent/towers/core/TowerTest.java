package melons.innocent.towers.core;

import melons.innocent.core.aspects.Fit;
import melons.innocent.core.aspects.Needs;
import melons.innocent.core.attributes.Ask;
import melons.innocent.core.attributes.Id;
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
import static org.junit.jupiter.api.Assertions.assertTrue;

/** One tower and its panels, their aspects derived for whoever asks, under every setting of the matrix. */
class TowerTest {

    private final Tower tower = new Tower();
    private final WallPanel panel = new WallPanel(tower);
    private final WallPanel pane = new WallPanel(tower, Half.GLASS);
    private final Matrix matrix = new Matrix(tower);
    private final Plan plan = new Plan(tower.all());

    /** Every tower of the matrix and every panel of each, asked for its faces and its boxes. */
    private Resolved all() {
        final List<Ask> asks = new ArrayList<>();
        for (final Matrix.Stood one : matrix.stood()) {
            final Id id = one.existence().id();
            asks.add(new Ask(id, tower.faces()));
            asks.add(new Ask(id, tower.boxes()));
            for (final Where where : wheres()) {
                asks.add(new Ask(panel.id(id, where), panel.faces()));
                asks.add(new Ask(panel.id(id, where), panel.boxes()));
                asks.add(new Ask(pane.id(id, where), pane.faces()));
            }
        }
        return new Resolver(plan, matrix.existences()).resolved(asks);
    }

    private List<Where> wheres() {
        final Id any = matrix.stood().getFirst().existence().id();
        return new Resolver(plan, matrix.existences()).resolved(List.of(new Ask(any, tower.panels())))
                .value(new Ask(any, tower.panels()), Panels.class).orElseThrow().all();
    }

    /** How many of {@code one}'s panels have their wall there. */
    private long there(final Resolved resolved, final Matrix.Stood one) {
        return there(resolved, one, panel);
    }

    /** How many of {@code one}'s panels have that half of them there. */
    private long there(final Resolved resolved, final Matrix.Stood one, final WallPanel half) {
        return wheres().stream().filter(where -> !resolved.value(new Ask(half.id(one.existence().id(), where),
                half.faces()), Faces.class).orElseThrow().panels().isEmpty()).count();
    }

    @Test
    void whoNeedsWhatATowerOrAPanelOffersFitsItAndWhoNeedsMoreIsToldWhatIsMissing() {
        final Fit fit = new Fit(tower.contracts(), plan);
        final Needs coarse = new Needs(new Askers.CoarseCollision(), Set.of(new Aspects.BoxModel()));
        final Needs meshes = new Needs(new Askers.MeshGenerator(), Set.of(new Aspects.SurfaceLayout()));
        assertEquals(List.of(), plan.problems());
        assertEquals(List.of(), fit.problems(coarse, tower.offers()));
        assertEquals(List.of(), fit.problems(meshes, tower.offers()));
        assertEquals(List.of(), fit.problems(coarse, panel.offers()));
        assertEquals(List.of(), fit.problems(meshes, panel.offers()));
        assertEquals(List.of("the surface-moves and a office-tower: nobody has said what answers walkable-surfaces"),
                fit.problems(new Needs(new Askers.SurfaceMoves(), Set.of(new Aspects.WalkableSurfaces(),
                        new Aspects.BoxModel())), tower.offers()));
        final Needs moves = new Needs(new Askers.SurfaceMoves(), Set.of(new Aspects.SolidShape()));
        assertEquals(List.of(), fit.problems(moves, tower.offers()));
        assertEquals(List.of(), fit.problems(moves, panel.offers()));
        assertEquals(List.of("the mesh-generator and a office-tower: surface-layout is answered by a Boxes, and the"
                + " faces of a tower is a Faces"), new Fit(tower.contracts().and(new Aspects.SurfaceLayout(),
                Boxes.class),
                plan).problems(meshes, tower.offers()));
    }

    @Test
    void everyTowerAndEveryPanelIsInsideItsOwnBoxesAndAPanelIsWhereItsTowerSeatsIt() {
        final Resolved resolved = all();
        assertEquals(List.of(), resolved.problems());
        assertEquals(4 * 6 * 20, wheres().size(), "a panel a bay of a storey of a side");
        for (final Matrix.Stood one : matrix.stood()) {
            final Id id = one.existence().id();
            final Boxes boxes = resolved.value(new Ask(id, tower.boxes()), Boxes.class).orElseThrow();
            for (final Panel piece : resolved.value(new Ask(id, tower.faces()), Faces.class).orElseThrow().panels()) {
                assertTrue(boxes.hold(piece.box()), one.said() + ": " + piece);
            }
            final Skeleton skeleton = resolved.value(new Ask(id, tower.skeleton()), Skeleton.class).orElseThrow();
            for (final Where where : wheres()) {
                final Id its = panel.id(id, where);
                final Boxes own = resolved.value(new Ask(its, panel.boxes()), Boxes.class).orElseThrow();
                for (final Panel piece : resolved.value(new Ask(its, panel.faces()), Faces.class).orElseThrow()
                        .panels()) {
                    assertTrue(own.hold(piece.box()), its + ": " + piece);
                    final var seated = new Seated(skeleton, where).out(piece.box());
                    assertTrue(Math.max(Math.abs(seated.least().across()), Math.abs(seated.most().across()))
                            >= skeleton.wide() || Math.max(Math.abs(seated.least().along()),
                            Math.abs(seated.most().along())) >= skeleton.deep(), its + " is on the tower's face");
                    assertTrue(seated.least().up() >= skeleton.levels().get(where.storey()) - 1e-9
                            && seated.most().up() <= skeleton.levels().get(where.storey() + 1) + 1e-9);
                }
            }
        }
    }

    @Test
    void aTowerBeingBuiltHasItsPanelsInToTheFloorItsStatusSaysAndNoneAbove() {
        final Resolved resolved = all();
        final int[] closed = {0, 2, 7, 12, 17};
        for (int at = 0; at < closed.length; at++) {
            assertEquals(closed[at] * 24L, there(resolved, matrix.stood().get(at)), matrix.stood().get(at).said());
            assertEquals(closed[at] * 24L, there(resolved, matrix.stood().get(at), pane), "and as many panes");
        }
        final Id half = matrix.stood().get(2).existence().id();
        assertEquals(new Intact(), resolved.value(new Ask(panel.id(half, new Where(Side.FRONT, 6, 0)), panel.state()),
                PanelState.class).orElseThrow());
        assertEquals(new Nothing(), resolved.value(new Ask(panel.id(half, new Where(Side.FRONT, 7, 0)),
                panel.state()), PanelState.class).orElseThrow());
    }

    @Test
    void anAbandonedTowerHasLostAboutSoMuchOfItsGlassAndNoWallAndABlastTakesBothRoundOnePlace() {
        final Resolved resolved = all();
        final double[] gone = {0.1, 0.3, 0.6};
        for (int at = 0; at < gone.length; at++) {
            assertEquals(1 - gone[at], there(resolved, matrix.stood().get(9 + at), pane) / 480.0, 0.05);
            assertEquals(480, there(resolved, matrix.stood().get(9 + at)), "every wall still stands");
        }
        final Id blown = matrix.stood().get(12).existence().id();
        for (final Where where : wheres()) {
            final boolean near = where.side() == Side.BACK && Math.hypot(where.storey() - 10, where.bay() - 3) <= 4.2;
            if (near) {
                assertEquals(new Nothing(), resolved.value(new Ask(panel.id(blown, where), panel.state()),
                        PanelState.class).orElseThrow(), where.toString());
            }
        }
        assertTrue(there(resolved, matrix.stood().get(12)) < 480 - 40);
    }

    @Test
    void whatIsAttachedToATowerIsItsPanelsAndItsTrimsEachMadeFromItsNameAndFittingEveryAsker() {
        final Id on = matrix.stood().get(15).existence().id();
        final Ask ask = new Ask(on, tower.attached());
        final List<Attached> all = new Resolver(plan, matrix.existences()).resolved(List.of(ask))
                .value(ask, Attachments.class).orElseThrow().all();
        assertEquals(2 * 480 + 4 + 4, all.size(), "a wall and a pane a cell, a top a side, and four corners");
        final Fit fit = new Fit(tower.contracts(), plan);
        for (final AttachedKind kind : tower.kinds()) {
            for (final var aspect : List.of(new Aspects.BoxModel(), new Aspects.SolidShape(),
                    new Aspects.SurfaceLayout())) {
                assertEquals(List.of(), fit.problems(new Needs(new Askers.MeshGenerator(), Set.of(aspect)),
                        kind.offers()));
            }
        }
        final WallTrim trim = new WallTrim(tower);
        final List<Ask> faces = all.stream().filter(one -> one.kind().equals(trim.kind())).map(one -> new Ask(
                trim.id(on, one.name()), trim.faces())).toList();
        final Resolved resolved = new Resolver(plan, matrix.existences()).resolved(faces);
        assertEquals(List.of(), resolved.problems());
        final Skeleton skeleton = resolved.value(new Ask(on, tower.skeleton()), Skeleton.class).orElseThrow();
        long pieces = 0;
        for (final Attached one : all.stream().filter(one -> one.kind().equals(trim.kind())).toList()) {
            for (final Panel piece : resolved.value(new Ask(trim.id(on, one.name()), trim.faces()), Faces.class)
                    .orElseThrow().panels()) {
                final var seated = one.seat().out(piece.box());
                assertTrue(seated.most().up() <= skeleton.levels().getLast() + 20 && seated.least().up() >= 0);
                assertTrue(Math.abs(seated.most().across()) <= skeleton.wide() + 70
                        && Math.abs(seated.least().across()) <= skeleton.wide() + 70, one.name() + ": " + seated);
                pieces++;
            }
        }
        assertEquals(4 * 4 + 4 * Math.round(skeleton.levels().getLast() / 30), pieces,
                "four steps of cornice a side, and a stone a course a corner");
        // while it is being built its corners go up with its envelope, and it has no top yet
        final Id rising = matrix.stood().get(2).existence().id();
        final Resolved part = new Resolver(plan, matrix.existences()).resolved(all.stream().filter(one ->
                one.kind().equals(trim.kind())).map(one -> new Ask(trim.id(rising, one.name()), trim.faces()))
                .toList());
        for (final Attached one : all.stream().filter(one -> one.kind().equals(trim.kind())).toList()) {
            final List<Panel> its = part.value(new Ask(trim.id(rising, one.name()), trim.faces()), Faces.class)
                    .orElseThrow().panels();
            assertEquals(one.name().startsWith("top") ? 0 : 1, its.size(), one.name());
            its.forEach(piece -> assertEquals(skeleton.levels().get(7), piece.box().most().up(), 1e-9));
        }
    }

    @Test
    void aStatusSaysLittleAndWhatIsSaidPanelByPanelIsOverWhatARuleSays() {
        final Where one = new Where(Side.LEFT, 3, 2);
        final Status status = new Status.Sparse(new Status.UpTo(new Status.All(new Nothing()), 5, new Intact()),
                Map.of(one, new Nothing()));
        assertEquals(new Nothing(), status.of(one));
        assertEquals(new Intact(), status.of(new Where(Side.LEFT, 3, 3)));
        assertEquals(new Nothing(), status.of(new Where(Side.LEFT, 5, 2)));
    }

    @Test
    void theSkeletonIsOneUnderEverySettingAndAPanelIsMadeFromItsNameAlone() {
        final Resolved resolved = all();
        assertEquals(1, matrix.stood().stream().map(one -> resolved.value(new Ask(one.existence().id(),
                tower.skeleton()), Skeleton.class).orElseThrow()).distinct().count());
        final Id on = matrix.stood().getFirst().existence().id();
        final Where where = new Where(Side.RIGHT, 12, 4);
        final var made = panel.made(panel.id(on, where)).orElseThrow();
        assertEquals(on, made.given().get(panel.of()));
        assertEquals(where, made.given().get(panel.where()));
        assertTrue(panel.made(on).isEmpty(), "a tower is no panel");
    }
}
