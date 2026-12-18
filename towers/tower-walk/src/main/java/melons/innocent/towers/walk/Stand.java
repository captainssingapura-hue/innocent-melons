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
import melons.innocent.towers.core.Matrix;
import melons.innocent.towers.core.Panels;
import melons.innocent.towers.core.Seated;
import melons.innocent.towers.core.Skeleton;
import melons.innocent.towers.core.Tower;
import melons.innocent.towers.core.WallPanel;
import melons.innocent.towers.core.Where;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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
            asks.addAll(List.of(new Ask(id, tower.faces()), new Ask(id, tower.boxes()), new Ask(id, tower.panels())));
            for (final Where at : wheres) {
                asks.add(new Ask(panel.id(id, at), panel.faces()));
                asks.add(new Ask(panel.id(id, at), panel.boxes()));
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

    /** The first look at what a flight among them meets. */
    CoarseLook look() {
        final CoarseLook look = new CoarseLook();
        fits(look.needs());
        matrix.stood().forEach(one -> look.stood(boxes(one)));
        return look;
    }
}
