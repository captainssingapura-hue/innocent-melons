package melons.innocent.core.working;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.interaction.Action;
import melons.innocent.core.interaction.Bindings;
import melons.innocent.core.interaction.Hands;
import melons.innocent.core.interaction.Offer;
import melons.innocent.core.interaction.Relation;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Form;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Place;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.State;

import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * Things worked where they stand in a scene, whatever they are: which is at hand, one worked, and all of them taken a
 * tick on. Each gives its own next state ({@link Operated}); here it is put in the scene. What would come into a body,
 * as the shapes of its solids have it, waits for that body, and so it does for any
 * other thing of the scene; what goes away from one does not. Nobody reaches a thing with something between.
 *
 * @param bindings what can be done with which kind of thing
 */
public record Working(Bindings bindings) {

    /** How much nearer a solid must come to a body's middle to be coming at it, in centimetres. */
    private static final double COMES = 1e-6;
    /** How far about what moves other things are looked for, so that none it only just touches is passed over. */
    private static final double ASIDE = 0.1;
    /** How much of the way to a thing is looked along for what is between, short of what the thing itself is set in. */
    private static final double SHORT = 0.97;

    /**
     * The thing nearest to {@code hands}, by its solids, of those that something can be done with and that they reach.
     */
    public Optional<AtHand> atHand(final Scene scene, final Hands hands) {
        final Place at = new Place(hands.at());
        final List<Path> solids = scene.solids(at, hands.reach());
        Optional<AtHand> nearest = Optional.empty();
        double least = Double.POSITIVE_INFINITY;
        for (final Path path : scene.near(at, hands.reach())) {
            if (scene.umbrella(path) instanceof Operated operated) {
                final List<Offer> offers = bindings.offers(operated.kind(), Relation.NEAR).offered();
                final OptionalDouble far = offers.isEmpty() ? OptionalDouble.empty() : solids.stream()
                        .filter(solid -> beneath(solid, path)).map(solid -> scene.off(solid, hands.at()))
                        .filter(off -> reached(scene, solids, path, hands, off))
                        .mapToDouble(Form.Off::far).min();
                if (far.isPresent() && far.getAsDouble() < least) {
                    least = far.getAsDouble();
                    nearest = Optional.of(new AtHand(path, offers));
                }
            }
        }
        return nearest;
    }

    /** The nearest to {@code hands}, by its solids, of what may be asked for something where they are, and what. */
    public Optional<Path> answering(final Scene scene, final Hands hands) {
        final List<Path> solids = scene.solids(new Place(hands.at()), hands.reach());
        return scene.near(new Place(hands.at()), hands.reach()).stream()
                .filter(path -> asking(scene, path, hands).isPresent())
                .filter(path -> solids.stream().filter(solid -> beneath(solid, path))
                        .anyMatch(solid -> reached(scene, solids, path, hands, scene.off(solid, hands.at()))))
                .findFirst();
    }

    /** What may be asked of what is at {@code path} by {@code hands} where they are. */
    public Optional<Asking> asking(final Scene scene, final Path path, final Hands hands) {
        return scene.things().containsKey(path.thing()) && scene.umbrella(path) instanceof Answering answering
                ? answering.at(scene.frame(path).inward(hands.at())) : Optional.empty();
    }

    /** What is at {@code path} asked, with {@code word}, by {@code hands} where they are. */
    public Answering.Answer asked(final Scene scene, final Path path, final Hands hands, final String word) {
        return ((Answering) scene.umbrella(path)).asked(scene.frame(path).inward(hands.at()), word);
    }

    /** Whether the hands reach the nearest of a solid of what is at {@code path}, with none of any other between. */
    private boolean reached(final Scene scene, final List<Path> solids, final Path path, final Hands hands,
                            final Form.Off off) {
        final Spot spot = hands.at().minus(off.out().times(off.far()));
        final Spot near = hands.at().plus(spot.minus(hands.at()).times(SHORT));
        return hands.reaches(spot) && solids.stream().filter(solid -> !beneath(solid, path))
                .allMatch(solid -> scene.standing(solid).clear(hands.at(), near, 0) >= 1);
    }

    /**
     * The place on what is at {@code path} that {@code action} brings whoever has {@code hands} to: the nearest of
     * its places for that action; none, where it is nothing to rest on or has no such place.
     */
    public Optional<Rest> rest(final Scene scene, final Path path, final Action action, final Hands hands) {
        if (!(scene.umbrella(path) instanceof Rests resting)) {
            return Optional.empty();
        }
        final Spot own = scene.frame(path).inward(hands.at());
        return resting.rests().stream().filter(one -> one.by() == action).min(java.util.Comparator.comparingDouble(
                one -> one.at().at().minus(own).length()));
    }

    /** {@code scene} once {@code action} has been done with what is at {@code path}. */
    public Scene worked(final Scene scene, final Path path, final Action action) {
        if (scene.umbrella(path) instanceof Operated operated && bindings.of(operated.kind()).contains(action)) {
            return scene.changes().state(path, operated.worked(action)).scene();
        }
        return scene;
    }

    /**
     * {@code scene} a tick of so many {@code seconds} on: everything that has a state as it is next, but that what
     * would come into one of {@code bodies} waits. Where nothing is going on it is the very same scene.
     */
    public Scene ticked(final Scene scene, final List<Bounds> bodies, final double seconds) {
        Scene now = scene;
        for (final Path path : scene.stated()) {
            if (now.umbrella(path) instanceof Operated operated) {
                final Optional<State> next = operated.ticked(seconds);
                if (!next.equals(now.state(path))) {
                    final Scene then = now.changes().state(path, next).scene();
                    now = comes(now, then, path, bodies) || struck(now, then, path)
                            ? now.changes().state(path, operated.held(seconds)).scene() : then;
                }
            }
        }
        return now;
    }

    /**
     * Whether any solid of what is at {@code path} comes into a body, going from how it is {@code now} to {@code then}.
     */
    private boolean comes(final Scene now, final Scene then, final Path path, final List<Bounds> bodies) {
        return bodies.stream().anyMatch(body -> then.solids(new Place(body), 0).stream()
                .filter(solid -> beneath(solid, path))
                .anyMatch(solid -> then.standing(solid).meets(body) && nearer(now, then, solid, body.middle())));
    }

    /** Whether any solid of what is at {@code path} comes against another thing, but for what is attached to it. */
    private boolean struck(final Scene now, final Scene then, final Path path) {
        return then.solids(then.place(path), 0).stream().filter(solid -> beneath(solid, path)).anyMatch(solid ->
                then.solids(then.place(solid), ASIDE).stream()
                        .filter(other -> !other.thing().equals(path.thing()) && !carried(then, other.thing(), path))
                        .anyMatch(other -> then.standing(solid).touches(then.standing(other))
                                && nearer(now, then, solid, then.place(other).middle())));
    }

    /** Whether the thing called {@code name} is attached to what is at {@code path}, or to what is. */
    private boolean carried(final Scene scene, final String name, final Path path) {
        return scene.thing(name).attached().parent()
                .filter(parent -> beneath(parent, path) || carried(scene, parent.thing(), path)).isPresent();
    }

    private boolean nearer(final Scene now, final Scene then, final Path solid, final Spot middle) {
        return then.off(solid, middle).far() < now.off(solid, middle).far() - COMES;
    }

    private boolean beneath(final Path path, final Path whole) {
        return path.thing().equals(whole.thing()) && path.parts().size() >= whole.parts().size()
                && path.parts().subList(0, whole.parts().size()).equals(whole.parts());
    }
}
