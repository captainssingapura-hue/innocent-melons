package melons.innocent.core.scene;

import melons.innocent.core.index.Bounds;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * The one place where what is attached to what is changed, and how each thing is otherwise than its design. A thing
 * given another parent is, in the world, where it was and turned as it was, and only what its place is measured from is
 * another. Nothing comes to be beneath itself. What was attached to a thing that is gone goes to whatever that was
 * attached to.
 *
 * <p>It is what the next scene is worked out in and then thrown away: {@link #scene} gives the scene.
 */
public final class Changes {

    /** How far a thing's middle must be out of the space it is in before it is in another, in centimetres. */
    private static final double PAST = 20;

    private final Known known;
    private final Beneath beneath;

    Changes(final Known from) {
        this.known = new Known(new TreeMap<>(from.things()), from.roots().copy(),
                new HashMap<>(from.unders()), new HashMap<>(from.states()));
        this.beneath = new Beneath(known);
    }

    /** The scene as it has been changed to. */
    public Scene scene() {
        return new Scene(known);
    }

    /** A new thing called {@code name}, standing in the world itself. */
    public Changes rooted(final String name, final Umbrella umbrella, final Frame stands) {
        return come(name, new Thing(umbrella, new Attached(stands)));
    }

    /** A new thing called {@code name} on what is at {@code on}, {@code stands} being in the frame of that. */
    public Changes set(final String name, final Umbrella umbrella, final Path on, final Frame stands) {
        return come(name, new Thing(umbrella, new Attached(Optional.empty(), Optional.of(on), Optional.empty(),
                stands))).settled(name);
    }

    /** The thing called {@code name} stands so in the frame it is in already. */
    public Changes moved(final String name, final Frame stands) {
        final Thing thing = known.thing(name);
        put(name, thing.attached(thing.attached().standing(stands)));
        return this;
    }

    /** It is held fast by what is at {@code by}, as a seat holds one who sits; what it is on is kept. */
    public Changes held(final String name, final Path by) {
        final Attached now = known.thing(name).attached();
        return attach(name, new Attached(Optional.of(by), now.on(), now.in(), now.stands()));
    }

    /** It is no longer held. */
    public Changes let(final String name) {
        final Attached now = known.thing(name).attached();
        return attach(name, new Attached(Optional.empty(), now.on(), now.in(), now.stands()));
    }

    /** It stands on what is at {@code on}. */
    public Changes on(final String name, final Path on) {
        final Attached now = known.thing(name).attached();
        return attach(name, new Attached(now.held(), Optional.of(on), now.in(), now.stands()));
    }

    /** It stands on nothing: it has jumped, or fallen. */
    public Changes off(final String name) {
        final Attached now = known.thing(name).attached();
        return attach(name, new Attached(now.held(), Optional.empty(), now.in(), now.stands()));
    }

    /**
     * The thing or the part at {@code path} is in {@code state} from now on, or with none as it was designed. What is
     * attached to a part of it goes where that part goes.
     */
    public Changes state(final Path path, final Optional<State> state) {
        final Bounds design = known.umbrella(path).bounds();
        final States states = known.states(path.thing()).with(path.parts(), state);
        if (states.none()) {
            known.states().remove(path.thing());
        } else {
            known.states().put(path.thing(), states);
        }
        if (!known.umbrella(path).bounds().equals(design)) {
            throw new IllegalArgumentException(path + " is not within the same bounds in another state, " + state);
        }
        beneath.otherwise(path);
        return this;
    }

    /**
     * The space it is in is found afresh from where its middle is: it stays in the one it is in until it is some way
     * out of that, so one who stands in a doorway does not go to and fro. A root is in none, whatever it stands in.
     */
    public Changes settled(final String name) {
        return known.thing(name).attached().parent().isEmpty() ? this : spaced(name);
    }

    private Changes spaced(final String name) {
        final Attached now = known.thing(name).attached();
        final Place place = known.place(new Path(name));
        if (now.in().filter(in -> known.place(in).from(place.middle()) <= PAST).isPresent()) {
            return this;
        }
        final Optional<Path> into = known.space(place.middle(), Optional.of(name)).or(now::in);
        return attach(name, new Attached(now.held(), now.on(), into, now.stands()));
    }

    /** The thing called {@code name} is gone, and what was attached to it or to a part of it goes to its own parent. */
    public Changes gone(final String name) {
        final Attached its = known.thing(name).attached();
        final List<String> left = known.things().entrySet().stream()
                .filter(other -> !other.getValue().attached().without(name).equals(other.getValue().attached()))
                .map(Map.Entry::getKey).toList();
        for (final String other : left) {
            final Attached now = known.thing(other).attached().without(name);
            attach(other, new Attached(now.held(), now.on(), now.in().or(its::in), now.stands()));
        }
        known.things().remove(name);
        known.states().remove(name);
        known.roots().lost(name);
        its.parent().ifPresent(parent -> beneath.lost(parent, name));
        left.forEach(this::spaced);
        return this;
    }

    private Changes come(final String name, final Thing thing) {
        if (known.things().containsKey(name)) {
            throw new IllegalArgumentException("there is already a thing called " + name);
        }
        // what it is to be attached to must be there
        thing.attached().parent().ifPresent(known::umbrella);
        put(name, thing);
        return this;
    }

    /** Every change of parent goes through here: where the thing is in the world is as it was. */
    private Changes attach(final String name, final Attached next) {
        final Thing thing = known.thing(name);
        if (next.parent().equals(thing.attached().parent())) {
            put(name, thing.attached(next));
            return this;
        }
        next.parent().ifPresent(parent -> {
            known.umbrella(parent);
            if (known.above(parent.thing()).contains(name)) {
                throw new IllegalArgumentException(name + " cannot be beneath itself, by " + parent);
            }
        });
        final Frame world = known.frame(new Path(name));
        put(name, thing.attached(next.standing(
                next.parent().map(parent -> known.frame(parent).within(world)).orElse(world))));
        return this;
    }

    /** It is put as it now is, and what is kept beneath its old parent and its new one is brought up to date. */
    private void put(final String name, final Thing thing) {
        final Optional<Path> is = thing.attached().parent();
        final Optional<Path> was = Optional.ofNullable(known.things().put(name, thing))
                .flatMap(before -> before.attached().parent()).filter(parent -> !is.equals(Optional.of(parent)));
        was.ifPresent(parent -> beneath.lost(parent, name));
        is.ifPresentOrElse(parent -> {
            known.roots().lost(name);
            beneath.has(parent, name);
        }, () -> beneath.root(name));
    }
}
