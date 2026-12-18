package melons.innocent.towers.walk;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.aspects.Fit;
import melons.innocent.core.aspects.Needs;
import melons.innocent.core.attributes.Ask;
import melons.innocent.core.attributes.Id;
import melons.innocent.core.attributes.Plan;
import melons.innocent.core.attributes.Resolved;
import melons.innocent.core.attributes.Resolver;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Boxes;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Blocks;
import melons.innocent.physics.existences.Askers;
import melons.innocent.physics.existences.Aspects;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.towers.core.Cell;
import melons.innocent.towers.core.PanelInScene;
import melons.innocent.towers.core.PanelState;
import melons.innocent.towers.core.TowerInScene;
import melons.innocent.towers.core.Matrix;
import melons.innocent.towers.core.Panels;
import melons.innocent.towers.core.Seated;
import melons.innocent.towers.core.Skeleton;
import melons.innocent.towers.core.Tower;
import melons.innocent.towers.core.WallPanel;
import melons.innocent.towers.core.Where;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The matrix of towers as whoever asks of them has it, with no card: each asker is first held against what a tower
 * and a panel offer, and refused in words where they do not fit; then it is told only the aspect it asked for, of
 * each tower and of each of its panels, a panel's put where its tower seats it. Nothing here knows what state a panel
 * is in.
 */
record Stand(Tower tower, WallPanel panel, Matrix matrix, Resolved resolved) {

    Stand() {
        this(new Tower());
    }

    private Stand(final Tower tower) {
        this(tower, new WallPanel(tower), new Matrix(tower));
    }

    private Stand(final Tower tower, final WallPanel panel, final Matrix matrix) {
        this(tower, panel, matrix, new Resolver(new Plan(tower.all()), matrix.existences()).resolved(new Stand(tower,
                panel, matrix, new Resolved(Map.of())).asks()));
    }

    /** All that is asked: each tower's faces and boxes, and each of its panels'. */
    private List<Ask> asks() {
        final Id any = matrix.stood().getFirst().existence().id();
        final Ask where = new Ask(any, tower.panels());
        final List<Where> wheres = new Resolver(new Plan(tower.all()), matrix.existences()).resolved(List.of(where))
                .value(where, Panels.class).orElseThrow().all();
        final List<Ask> asks = new ArrayList<>();
        for (final Matrix.Stood one : matrix.stood()) {
            final Id id = one.existence().id();
            asks.addAll(List.of(new Ask(id, tower.faces()), new Ask(id, tower.boxes()), new Ask(id, tower.panels()),
                    new Ask(id, tower.solid())));
            for (final Where at : wheres) {
                asks.add(new Ask(panel.id(id, at), panel.faces()));
                asks.add(new Ask(panel.id(id, at), panel.boxes()));
                asks.add(new Ask(panel.id(id, at), panel.solid()));
                asks.add(new Ask(panel.id(id, at), panel.cell()));
                asks.add(new Ask(panel.id(id, at), panel.state()));
            }
        }
        return asks;
    }

    /** That a tower and a panel give {@code needs} what it asks for, or why not. */
    void fits(final Needs needs) {
        final Plan plan = new Plan(tower.all());
        final List<String> problems = new ArrayList<>(plan.problems());
        final Fit fit = new Fit(tower.contracts(), plan);
        problems.addAll(fit.problems(needs, tower.offers()));
        problems.addAll(fit.problems(needs, panel.offers()));
        problems.addAll(resolved.problems());
        if (!problems.isEmpty()) {
            throw new IllegalStateException(String.join("; ", problems));
        }
    }

    private <V extends ValueObject> V had(final Ask ask, final Class<V> as) {
        return resolved.value(ask, as).orElseThrow();
    }

    private List<Where> wheres(final Id id) {
        return had(new Ask(id, tower.panels()), Panels.class).all();
    }

    /** How the faces of {@code one} and of all its panels are laid out, in the tower's frame. */
    Faces faces(final Matrix.Stood one) {
        final Id id = one.existence().id();
        final Skeleton skeleton = had(new Ask(id, tower.skeleton()), Skeleton.class);
        final List<Panel> all = new ArrayList<>(had(new Ask(id, tower.faces()), Faces.class).panels());
        for (final Where where : wheres(id)) {
            final Seated seated = new Seated(skeleton, where);
            had(new Ask(panel.id(id, where), panel.faces()), Faces.class).panels().forEach(piece -> all.add(
                    new Panel(seated.out(piece.box()), piece.cover())));
        }
        return new Faces(all);
    }

    /** The boxes of {@code one} and of all its panels, where it stands. */
    List<Bounds> boxes(final Matrix.Stood one) {
        final Id id = one.existence().id();
        final Skeleton skeleton = had(new Ask(id, tower.skeleton()), Skeleton.class);
        final List<Bounds> all = new ArrayList<>(had(new Ask(id, tower.boxes()), Boxes.class).all());
        for (final Where where : wheres(id)) {
            final Seated seated = new Seated(skeleton, where);
            had(new Ask(panel.id(id, where), panel.boxes()), Boxes.class).all().forEach(box -> all.add(
                    seated.out(box)));
        }
        final Spot by = new Spot(one.across(), 0, one.along());
        return all.stream().map(box -> new Bounds(box.least().plus(by), box.most().plus(by))).toList();
    }

    /** What going about them on foot needs to be told of a thing: its own shape, from which what bears it is found. */
    Needs moves() {
        return new Needs(new Askers.SurfaceMoves(), Set.of(new Aspects.SolidShape()));
    }

    /** {@code one} as an umbrella object of the scene, each panel in the state it is set in beforehand. */
    Umbrella umbrella(final Matrix.Stood one) {
        final Id id = one.existence().id();
        final Skeleton skeleton = had(new Ask(id, tower.skeleton()), Skeleton.class);
        final Map<Where, PanelInScene> panels = new HashMap<>();
        for (final Where where : wheres(id)) {
            panels.put(where, new PanelInScene(had(new Ask(panel.id(id, where), panel.cell()), Cell.class),
                    new Seated(skeleton, where), had(new Ask(panel.id(id, where), panel.state()), PanelState.class)));
        }
        return new TowerInScene(had(new Ask(id, tower.solid()), Blocks.class).all(), panels).umbrella();
    }

    /** What {@code one} is called in the scene. */
    String name(final Matrix.Stood one) {
        return one.existence().id().address();
    }

    /** All of them in one scene, each a root where it stands, nothing yet changed in play. */
    Scene scene() {
        fits(moves());
        Changes changes = new Scene().changes();
        for (final Matrix.Stood one : matrix.stood()) {
            changes = changes.rooted(name(one), umbrella(one), new Frame(new Spot(one.across(), 0, one.along())));
        }
        return changes.scene();
    }

    /** How {@code one}'s own faces and those of its panels are laid out as they are in {@code scene}, in its frame. */
    Faces faces(final Matrix.Stood one, final Scene scene) {
        final Id id = one.existence().id();
        final List<Panel> all = new ArrayList<>(had(new Ask(id, tower.faces()), Faces.class).panels());
        for (final Where where : wheres(id)) {
            if (scene.umbrella(new Path(name(one), where.toString())) instanceof PanelInScene now) {
                all.addAll(now.faces());
            }
        }
        return new Faces(all);
    }

    /** The first look at what a flight among them meets. */
    CoarseLook look() {
        final CoarseLook look = new CoarseLook();
        fits(look.needs());
        matrix.stood().forEach(one -> look.stood(boxes(one)));
        return look;
    }
}
