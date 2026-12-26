package melons.innocent.grounds.walk;

import hue.captains.singapura.tao.ontology.ValueObject;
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
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Slot;
import melons.innocent.core.scene.Blocks;
import melons.innocent.core.scene.Boxes;
import melons.innocent.core.scene.Massed;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Made;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.core.Fixed;
import melons.innocent.grounds.core.Fixture;
import melons.innocent.grounds.core.Garden;
import melons.innocent.grounds.core.Holding;
import melons.innocent.grounds.core.Fixtures;
import melons.innocent.grounds.core.Layer;
import melons.innocent.grounds.core.Layers;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Pieces;
import melons.innocent.grounds.core.Pitch;
import melons.innocent.grounds.core.PitchFitting;
import melons.innocent.grounds.core.PitchSize;
import melons.innocent.physics.existences.Askers;
import melons.innocent.physics.existences.Aspects;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Fixtures of made ground laid out, with no card: a football pitch of the size said, sunk so its grass is level with
 * the ground; a small one held in an enclosure, standing on the ground; and a garden, its ground alone, in its
 * enclosure and standing on the ground too, since the level ground it stands on has no pit for a pond to go down
 * into. Each asker is held against what each kind and its fittings offer before anything is made, and then told only
 * the aspect it asked for. Nothing here knows which kind any of them is.
 */
public record Laid(List<Stood> stood, Resolved resolved) {

    /** What the ground is called in the scene, how far it reaches each way and how deep it is, in centimetres. */
    static final String GROUND = "the ground";
    private static final double YARD = 60_000;
    private static final double DEEP = 600;

    /** A fixture, of what kind it is, what is said of it, and where the middle of its ground's top is. */
    public record Stood(Fixture kind, Existence existence, String said, Spot at) {
    }

    /** A pitch so long and wide with such a margin, in centimetres; the small one beside it; and the garden. */
    Laid(final PitchSize size) {
        this(new Laid(List.of(), new Resolved(Map.of())).laid(size, new Pitch(), new Garden()));
    }

    /** Those fixtures, wherever each is. */
    public Laid(final List<Stood> stood) {
        this(stood, new Laid(stood, new Resolved(Map.of())).all());
    }

    private List<Stood> laid(final PitchSize size, final Pitch pitch, final Garden garden) {
        final double beside = size.width() / 2 + size.margin();
        return List.of(new Stood(pitch, pitch.existence("the pitch", Map.of(pitch.size(), size)), "sunk level with the"
                        + " ground", new Spot(0, 0, size.length() / 2 + size.margin() + 1_500)),
                new Stood(pitch, pitch.existence("the held pitch", Map.of(pitch.size(), new PitchSize(4_000, 2_000,
                        200), pitch.holding(), new Holding.Enclosed(25, 25, 0), pitch.layers(), new Layers(List.of(
                        new Layer(Ground.GRASS, 8), new Layer(Ground.ROOTZONE, 50), new Layer(Ground.DRAINAGE, 40),
                        new Layer(Ground.SUBSOIL, 77))))), "in its enclosure, standing on the ground",
                        new Spot(-beside - 3_000, 200, 4_000)),
                new Stood(garden, garden.existence("the garden", Map.of()), "its ground alone, a hill and a pond's"
                        + " basin, in its enclosure, set into the ground", new Spot(beside + 4_000, 0, 5_000)));
    }

    private Resolver resolver() {
        final Map<Id, Existence> pitches = new HashMap<>();
        stood.forEach(one -> pitches.put(one.existence().id(), one.existence()));
        return new Resolver(new Plan(slots()), wanted -> {
            final Map<Id, Existence> found = new HashMap<>();
            for (final Id id : wanted) {
                final Existence one = pitches.containsKey(id) ? pitches.get(id) : stood.stream().flatMap(
                        each -> each.kind().fittings().stream()).distinct()
                        .flatMap(fitting -> fitting.made(id).stream()).findFirst().orElse(null);
                if (one != null) {
                    found.put(id, one);
                }
            }
            return found;
        });
    }

    /** Every attribute of every kind laid out. */
    private Map<Attribute, Slot> slots() {
        final Map<Attribute, Slot> slots = new HashMap<>();
        stood.forEach(one -> slots.putAll(one.kind().all()));
        return slots;
    }

    /** Every aspect of each fixture and of each thing fitted to it. */
    private Resolved all() {
        final List<Ask> first = stood.stream().map(one -> new Ask(one.existence().id(), one.kind().attached()))
                .toList();
        final Resolved attached = resolver().resolved(first);
        final List<Ask> asks = new ArrayList<>(first);
        for (final Stood one : stood) {
            final Id id = one.existence().id();
            asks.add(new Ask(id, one.kind().pieces()));
            one.kind().offers().aspects().values().forEach(aspect -> asks.add(new Ask(id, aspect)));
            for (final Fixed fixed : attached.value(new Ask(id, one.kind().attached()), Fixtures.class).orElseThrow()
                    .all()) {
                final PitchFitting kind = kind(one, fixed);
                kind.offers().aspects().values().forEach(aspect -> asks.add(new Ask(kind.id(id, fixed.name()),
                        aspect)));
            }
        }
        return resolver().resolved(asks);
    }

    private PitchFitting kind(final Stood one, final Fixed fixed) {
        return one.kind().fittings().stream().filter(kind -> kind.kind().equals(fixed.kind())).findFirst()
                .orElseThrow();
    }

    /** That every kind laid out, and what is fitted to it, gives {@code needs} what it asks for, or why not. */
    public void fits(final Needs needs) {
        final Plan plan = new Plan(slots());
        final List<String> problems = new ArrayList<>(plan.problems());
        for (final Fixture kind : stood.stream().map(Stood::kind).distinct().toList()) {
            final Fit fit = new Fit(kind.contracts(), plan);
            problems.addAll(fit.problems(needs, kind.offers()));
            kind.fittings().forEach(fitting -> problems.addAll(fit.problems(needs, fitting.offers())));
        }
        problems.addAll(resolved.problems());
        if (!problems.isEmpty()) {
            throw new IllegalStateException(String.join("; ", problems));
        }
    }

    private <V extends ValueObject> V had(final Ask ask, final Class<V> as) {
        return resolved.value(ask, as).orElseThrow();
    }

    private List<Fixed> fixed(final Stood one) {
        return had(new Ask(one.existence().id(), one.kind().attached()), Fixtures.class).all();
    }

    /** {@code own}, a box in the frame of what is {@code fixed}, in the pitch's. */
    private Bounds seated(final Fixed fixed, final Bounds own) {
        final double turn = fixed.turned() ? -1 : 1;
        final Spot one = new Spot(turn * own.least().across(), own.least().up(), turn * own.least().along());
        final Spot other = new Spot(turn * own.most().across(), own.most().up(), turn * own.most().along());
        return new Bounds(new Spot(Math.min(one.across(), other.across()), one.up(), Math.min(one.along(),
                other.along())).plus(fixed.at()), new Spot(Math.max(one.across(), other.across()), other.up(),
                Math.max(one.along(), other.along())).plus(fixed.at()));
    }

    /** What {@code one} is said piecewise as. */
    public Pieces pieces(final Stood one) {
        return had(new Ask(one.existence().id(), one.kind().pieces()), Pieces.class);
    }

    /** How the faces of {@code one} and of what is fitted to it are laid out, in the pitch's frame. */
    public Faces faces(final Stood one) {
        final Id id = one.existence().id();
        final Faces own = had(new Ask(id, one.kind().offers().aspects().get(new Aspects.SurfaceLayout())),
                Faces.class);
        final List<Panel> all = new ArrayList<>(own.panels());
        for (final Fixed fixed : fixed(one)) {
            final PitchFitting kind = kind(one, fixed);
            had(new Ask(kind.id(id, fixed.name()), kind.offers().aspects().get(new Aspects.SurfaceLayout())),
                    Faces.class).panels().forEach(piece -> all.add(new Panel(seated(fixed, piece.box()),
                    piece.cover())));
        }
        return new Faces(all, own.sheets());
    }

    /** The box {@code one} is, with what holds it, in its own frame. */
    public Bounds box(final Stood one) {
        return had(new Ask(one.existence().id(), one.kind().offers().aspects().get(new Aspects.BoxModel())),
                Boxes.class).round();
    }

    /** What going about on foot needs to be told of a thing. */
    public Needs moves() {
        return new Needs(new Askers.SurfaceMoves(), Set.of(new Aspects.SolidShape()));
    }

    /** {@code one} as an umbrella object of the scene: a part to each block of it and of what is fitted to it. */
    public Umbrella umbrella(final Stood one) {
        final Id id = one.existence().id();
        final Map<String, Umbrella.Fitted> parts = new TreeMap<>();
        final List<Umbrella> solids = had(new Ask(id, one.kind().offers().aspects().get(new Aspects.SolidShape())),
                Massed.class).solids();
        for (int solid = 0; solid < solids.size(); solid++) {
            parts.put("solid " + (solid + 1), new Umbrella.Fitted(new Frame(), solids.get(solid)));
        }
        for (final Fixed fixed : fixed(one)) {
            final PitchFitting kind = kind(one, fixed);
            final List<Bounds> blocks = had(new Ask(kind.id(id, fixed.name()), kind.offers().aspects().get(
                    new Aspects.SolidShape())), Blocks.class).all();
            for (int block = 0; block < blocks.size(); block++) {
                parts.put(fixed.name() + " " + (block + 1), new Umbrella.Fitted(new Frame(), new Plain(seated(fixed,
                        blocks.get(block)))));
            }
        }
        return new Made(parts);
    }

    /**
     * The ground they stand on or in: a slab with a pit for each of them that reaches below where height is nothing.
     */
    public Yard yard() {
        final List<Bounds> pits = new ArrayList<>();
        for (final Stood one : stood) {
            final Bounds box = box(one);
            if (box.least().up() + one.at().up() < 0) {
                pits.add(new Bounds(box.least().plus(one.at()), box.most().plus(one.at())));
            }
        }
        return new Yard(YARD, DEEP, pits);
    }

    /** All of them in one scene, each a root where it stands, and the ground a root like them. */
    Scene scene() {
        fits(moves());
        Changes changes = new Scene().changes().rooted(GROUND, yard().umbrella(), new Frame());
        for (final Stood one : stood) {
            changes = changes.rooted(one.existence().id().address(), umbrella(one), new Frame(one.at()));
        }
        return changes.scene();
    }
}
