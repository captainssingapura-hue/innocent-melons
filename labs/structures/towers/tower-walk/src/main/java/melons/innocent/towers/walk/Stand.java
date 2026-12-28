package melons.innocent.towers.walk;

import com.example.fxsuite.taxonomy.Leaf;
import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.aspects.Fit;
import melons.innocent.core.aspects.Needs;
import melons.innocent.core.attributes.Ask;
import melons.innocent.core.attributes.Id;
import melons.innocent.core.attributes.Plan;
import melons.innocent.core.attributes.Resolved;
import melons.innocent.core.attributes.Resolver;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Covers;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Boxes;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Clad;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Massed;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.physics.existences.Askers;
import melons.innocent.physics.existences.Aspects;
import melons.innocent.physics.existences.SubWorlds;
import melons.innocent.towers.core.Attached;
import melons.innocent.towers.core.AttachedKind;
import melons.innocent.towers.core.Attachments;
import melons.innocent.towers.core.Faced;
import melons.innocent.towers.core.Generic;
import melons.innocent.towers.core.Matrix;
import melons.innocent.towers.core.Skeleton;
import melons.innocent.towers.core.Standable;
import melons.innocent.towers.core.Tower;
import melons.innocent.towers.core.TowerInScene;
import melons.innocent.towers.core.Units;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The matrix of towers as whoever asks of them has it, with no card: each asker is first held against what a tower and
 * each kind of thing attached to one offer, and refused in words where they do not fit; then it is told only the aspect
 * it asked for, of each tower and of each thing attached to it, put where the tower seats it. Nothing here knows which
 * kinds of thing are attached to a tower, nor what any of them is like: it asks each by what its kind offers.
 */
public record Stand(Standable tower, Matrix matrix, Resolved resolved) {

    Stand() {
        this(0);
    }

    /** The matrix; or, where {@code many} is more than none, so many towers that vary by chance. */
    Stand(final int many) {
        this(new Tower(), many);
    }

    private Stand(final Tower tower, final int many) {
        this(tower, new Matrix(tower, many));
    }

    /** Those towers of {@code matrix}. */
    public Stand(final Standable tower, final Matrix matrix) {
        this(tower, matrix, new Resolver(new Plan(tower.all()), matrix.existences(tower)).resolved(new Stand(tower,
                matrix, new Resolved(Map.of())).asks()));
    }

    /** All that is asked: every aspect of each tower, and of each thing attached to it. */
    private List<Ask> asks() {
        final List<Ask> towers = matrix.stood().stream().map(one -> new Ask(one.existence().id(), tower.attached()))
                .toList();
        final Resolved first = new Resolver(new Plan(tower.all()), matrix.existences(tower)).resolved(towers);
        final List<Ask> asks = new ArrayList<>(towers);
        for (final Ask one : towers) {
            tower.offers().aspects().values().forEach(aspect -> asks.add(new Ask(one.of(), aspect)));
            tower.rooms().ifPresent(rooms -> asks.add(new Ask(one.of(), rooms)));
            for (final Attached attached : first.value(one, Attachments.class).orElseThrow().all()) {
                final AttachedKind kind = kind(attached);
                kind.offers().aspects().values().forEach(aspect -> asks.add(new Ask(kind.id(one.of(),
                        attached.name()), aspect)));
            }
        }
        return asks;
    }

    private AttachedKind kind(final Attached attached) {
        return tower.kinds().stream().filter(kind -> kind.kind().equals(attached.kind())).findFirst().orElseThrow();
    }

    /** That a tower and each kind of thing attached to one give {@code needs} what it asks for, or why not. */
    public void fits(final Needs needs) {
        final Plan plan = new Plan(tower.all());
        final List<String> problems = new ArrayList<>(plan.problems());
        final Fit fit = new Fit(tower.contracts(), plan);
        problems.addAll(fit.problems(needs, tower.offers()));
        tower.kinds().forEach(kind -> problems.addAll(fit.problems(needs, kind.offers())));
        problems.addAll(resolved.problems());
        if (!problems.isEmpty()) {
            throw new IllegalStateException(String.join("; ", problems));
        }
    }

    private <V extends ValueObject> V had(final Ask ask, final Class<V> as) {
        return resolved.value(ask, as).orElseThrow();
    }

    private List<Attached> attached(final Id id) {
        return had(new Ask(id, tower.attached()), Attachments.class).all();
    }

    /** What {@code attached} to the tower {@code on} answers for {@code aspect}. */
    private <V extends ValueObject> V answer(final Id on, final Attached attached, final Leaf<?> aspect,
                                             final Class<V> as) {
        final AttachedKind kind = kind(attached);
        return had(new Ask(kind.id(on, attached.name()), kind.offers().aspects().get(aspect)), as);
    }

    /** How the faces of {@code one} and of all that is attached to it are laid out, in the tower's frame. */
    public Faces faces(final Matrix.Stood one) {
        final Id id = one.existence().id();
        final Faces own = had(new Ask(id, tower.faces()), Faces.class);
        final List<Panel> all = new ArrayList<>(own.panels());
        final List<Sheet> sheets = new ArrayList<>(own.sheets());
        for (final Attached attached : attached(id)) {
            final Faces seated = attached.seat().out(answer(id, attached, new Aspects.SurfaceLayout(), Faces.class));
            all.addAll(seated.panels());
            sheets.addAll(seated.sheets());
        }
        return new Faces(all, sheets);
    }

    /** The boxes of {@code one} and of all that is attached to it, where it stands. */
    List<Bounds> boxes(final Matrix.Stood one) {
        final Id id = one.existence().id();
        final List<Bounds> all = new ArrayList<>(had(new Ask(id, tower.boxes()), Boxes.class).all());
        for (final Attached attached : attached(id)) {
            answer(id, attached, new Aspects.BoxModel(), Boxes.class).all().forEach(box -> all.add(
                    attached.seat().out(box)));
        }
        final Spot by = new Spot(one.across(), 0, one.along());
        return all.stream().map(box -> new Bounds(box.least().plus(by), box.most().plus(by))).toList();
    }

    /** What going about them on foot needs to be told of a thing: its own shape, from which what bears it is found. */
    public Needs moves() {
        return new Needs(new Askers.SurfaceMoves(), Set.of(new Aspects.SolidShape()));
    }

    /**
     * {@code one} as an umbrella object of the scene, each thing attached to it as it is set beforehand; and each of
     * its rooms, where its kind says it has any, a space to be in. At any spot it is made of what it is drawn with
     * there.
     */
    public Umbrella umbrella(final Matrix.Stood one) {
        final Id id = one.existence().id();
        final Map<String, Umbrella> parts = new HashMap<>();
        for (final Attached attached : attached(id)) {
            final AttachedKind kind = kind(attached);
            final Id its = kind.id(id, attached.name());
            parts.put(attached.name(), kind.inScene(attribute -> had(new Ask(its, attribute), ValueObject.class),
                    attached.seat()));
        }
        tower.rooms().ifPresent(rooms -> had(new Ask(id, rooms), Units.class).all().forEach(room -> parts.put(
                "room " + (room.division() + 1) + " of storey " + (room.storey() + 1), new Plain(room.room(),
                        new SubWorlds.GenericBuilding()))));
        final Covers covers = new Covers(() -> faces(one));
        return new Clad(new TowerInScene(had(new Ask(id, tower.solid()), Massed.class).solids(), parts).umbrella(),
                spot -> covers.at(spot).map(Cover::material));
    }

    /** What {@code one} is called in the scene. */
    public String name(final Matrix.Stood one) {
        return one.existence().id().address();
    }

    /** All of them in one scene, each a root where it stands, nothing yet changed in play. */
    public Scene scene() {
        fits(moves());
        Changes changes = new Scene().changes();
        for (final Matrix.Stood one : matrix.stood()) {
            changes = changes.rooted(name(one), umbrella(one), new Frame(new Spot(one.across(), 0, one.along())));
        }
        return changes.scene();
    }

    /** The skeleton of {@code one}: its lines, its levels and its core; only a building has one. */
    public Skeleton skeleton(final Matrix.Stood one) {
        if (!(tower instanceof Generic building)) {
            throw new IllegalStateException("a " + tower.kind() + " is no building, and has no skeleton");
        }
        return had(new Ask(one.existence().id(), building.skeleton()), Skeleton.class);
    }

    /** How {@code one}'s own faces and those of what is attached to it are laid out as they are in {@code scene}. */
    public Faces faces(final Matrix.Stood one, final Scene scene) {
        final Id id = one.existence().id();
        final Faces own = had(new Ask(id, tower.faces()), Faces.class);
        final List<Panel> all = new ArrayList<>(own.panels());
        final List<Sheet> sheets = new ArrayList<>(own.sheets());
        for (final Attached attached : attached(id)) {
            if (scene.umbrella(new Path(name(one), attached.name())) instanceof Faced now) {
                all.addAll(now.faces());
                sheets.addAll(now.sheets());
            }
        }
        return new Faces(all, sheets);
    }

    /** The first look at what a flight among them meets. */
    CoarseLook look() {
        final CoarseLook look = new CoarseLook();
        fits(look.needs());
        matrix.stood().forEach(one -> look.stood(boxes(one)));
        return look;
    }
}
