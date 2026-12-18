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
import melons.innocent.core.scene.Blocks;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Made;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.core.Fixed;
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
 * Two football pitches laid out, with no card: one of the size said, sunk so its grass is level with the ground; and
 * a small one standing on the ground, cut out as it were, so its layers show at its sides. Each asker is held against
 * what a pitch and its fittings offer before anything is made, and then told only the aspect it asked for.
 */
record Laid(Pitch pitch, List<Stood> stood, Resolved resolved) {

    /** A pitch, what it is called, and where the middle of its top is. */
    record Stood(Existence existence, String said, Spot at) {
    }

    /** A pitch so long and wide with such a margin, in centimetres, and the small one beside it. */
    Laid(final PitchSize size) {
        this(new Pitch(), size);
    }

    private Laid(final Pitch pitch, final PitchSize size) {
        this(pitch, List.of(new Stood(pitch.existence("the pitch", Map.of(pitch.size(), size)), "sunk level with the"
                + " ground", new Spot(0, 0, size.length() / 2 + size.margin() + 1_500)),
                new Stood(pitch.existence("the cut pitch", Map.of(pitch.size(), new PitchSize(4_000, 2_000, 200),
                        pitch.layers(), new Layers(List.of(new Layer(Ground.GRASS, 8), new Layer(Ground.ROOTZONE, 50),
                                new Layer(Ground.DRAINAGE, 40), new Layer(Ground.SUBSOIL, 102))))), "standing on the"
                        + " ground to show its layers", new Spot(-size.width() / 2 - size.margin() - 3_000, 200,
                        4_000))));
    }

    private Laid(final Pitch pitch, final List<Stood> stood) {
        this(pitch, stood, new Laid(pitch, stood, new Resolved(Map.of())).all());
    }

    private Resolver resolver() {
        final Map<Id, Existence> pitches = new HashMap<>();
        stood.forEach(one -> pitches.put(one.existence().id(), one.existence()));
        return new Resolver(new Plan(pitch.all()), wanted -> {
            final Map<Id, Existence> found = new HashMap<>();
            for (final Id id : wanted) {
                final Existence one = pitches.containsKey(id) ? pitches.get(id) : pitch.fittings().stream()
                        .flatMap(fitting -> fitting.made(id).stream()).findFirst().orElse(null);
                if (one != null) {
                    found.put(id, one);
                }
            }
            return found;
        });
    }

    /** Every aspect of each pitch and of each thing fitted to it. */
    private Resolved all() {
        final List<Ask> pitches = stood.stream().map(one -> new Ask(one.existence().id(), pitch.attached())).toList();
        final Resolved first = resolver().resolved(pitches);
        final List<Ask> asks = new ArrayList<>(pitches);
        for (final Ask one : pitches) {
            asks.add(new Ask(one.of(), pitch.pieces()));
            pitch.offers().aspects().values().forEach(aspect -> asks.add(new Ask(one.of(), aspect)));
            for (final Fixed fixed : first.value(one, Fixtures.class).orElseThrow().all()) {
                final PitchFitting kind = kind(fixed);
                kind.offers().aspects().values().forEach(aspect -> asks.add(new Ask(kind.id(one.of(), fixed.name()),
                        aspect)));
            }
        }
        return resolver().resolved(asks);
    }

    private PitchFitting kind(final Fixed fixed) {
        return pitch.fittings().stream().filter(kind -> kind.kind().equals(fixed.kind())).findFirst().orElseThrow();
    }

    /** That a pitch and what is fitted to one give {@code needs} what it asks for, or why not. */
    void fits(final Needs needs) {
        final Plan plan = new Plan(pitch.all());
        final List<String> problems = new ArrayList<>(plan.problems());
        final Fit fit = new Fit(pitch.contracts(), plan);
        problems.addAll(fit.problems(needs, pitch.offers()));
        pitch.fittings().forEach(kind -> problems.addAll(fit.problems(needs, kind.offers())));
        problems.addAll(resolved.problems());
        if (!problems.isEmpty()) {
            throw new IllegalStateException(String.join("; ", problems));
        }
    }

    private <V extends ValueObject> V had(final Ask ask, final Class<V> as) {
        return resolved.value(ask, as).orElseThrow();
    }

    private List<Fixed> fixed(final Stood one) {
        return had(new Ask(one.existence().id(), pitch.attached()), Fixtures.class).all();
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
    Pieces pieces(final Stood one) {
        return had(new Ask(one.existence().id(), pitch.pieces()), Pieces.class);
    }

    /** How the faces of {@code one} and of what is fitted to it are laid out, in the pitch's frame. */
    Faces faces(final Stood one) {
        final Id id = one.existence().id();
        final List<Panel> all = new ArrayList<>(had(new Ask(id, pitch.faces()), Faces.class).panels());
        for (final Fixed fixed : fixed(one)) {
            final PitchFitting kind = kind(fixed);
            had(new Ask(kind.id(id, fixed.name()), kind.offers().aspects().get(new Aspects.SurfaceLayout())),
                    Faces.class).panels().forEach(piece -> all.add(new Panel(seated(fixed, piece.box()),
                    piece.cover())));
        }
        return new Faces(all);
    }

    /** What going about on foot needs to be told of a thing. */
    Needs moves() {
        return new Needs(new Askers.SurfaceMoves(), Set.of(new Aspects.SolidShape()));
    }

    /** {@code one} as an umbrella object of the scene: a part to each block of it and of what is fitted to it. */
    private Umbrella umbrella(final Stood one) {
        final Id id = one.existence().id();
        final Map<String, Umbrella.Fitted> parts = new TreeMap<>();
        final List<Bounds> layers = had(new Ask(id, pitch.solid()), Blocks.class).all();
        for (int layer = 0; layer < layers.size(); layer++) {
            parts.put("layer " + (layer + 1), new Umbrella.Fitted(new Frame(), new Plain(layers.get(layer))));
        }
        for (final Fixed fixed : fixed(one)) {
            final PitchFitting kind = kind(fixed);
            final List<Bounds> blocks = had(new Ask(kind.id(id, fixed.name()), kind.offers().aspects().get(
                    new Aspects.SolidShape())), Blocks.class).all();
            for (int block = 0; block < blocks.size(); block++) {
                parts.put(fixed.name() + " " + (block + 1), new Umbrella.Fitted(new Frame(), new Plain(seated(fixed,
                        blocks.get(block)))));
            }
        }
        return new Made(parts);
    }

    /** Both in one scene, each a root where it stands. */
    Scene scene() {
        fits(moves());
        Changes changes = new Scene().changes();
        for (final Stood one : stood) {
            changes = changes.rooted(one.existence().id().address(), umbrella(one), new Frame(one.at()));
        }
        return changes.scene();
    }
}
