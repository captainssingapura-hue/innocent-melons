package melons.innocent.core.scene;

import com.example.fxsuite.taxonomy.Node;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;

/**
 * The scene graph: every thing there is, what each is attached to and how each is otherwise than its design, as a
 * value. Where a thing is in the world, what
 * is near a place and which space a spot is in are worked out when asked. Nothing in a scene changes;
 * {@link #changes} begins the next one from it.
 */
public final class Scene {

    private final SortedMap<String, Thing> things;
    private final Known known;

    /** Nothing anywhere. */
    public Scene() {
        this(new Known(Map.of(), new Listing(), Map.of(), Map.of()));
    }

    /** What {@code worked} has come to, so that nothing done to it since is seen here. */
    Scene(final Known worked) {
        this.things = Collections.unmodifiableSortedMap(new TreeMap<>(worked.things()));
        this.known = new Known(things, worked.roots().copy(),
                Map.copyOf(worked.unders()), Map.copyOf(worked.states()));
    }

    /** Every thing, by its name. */
    public SortedMap<String, Thing> things() {
        return things;
    }

    /** The things that stand in the world itself. */
    public SortedSet<String> roots() {
        return known.roots().names();
    }

    /** What the thing called {@code name} is, and what it is attached to. */
    public Thing thing(final String name) {
        return known.thing(name);
    }

    /** How the thing called {@code name} is otherwise than its design: as a tree, with only what differs in it. */
    public States states(final String name) {
        return known.states(name);
    }

    /** The state of the thing or the part at {@code path} itself; nothing, where it is as it was designed. */
    public Optional<State> state(final Path path) {
        States states = known.states(path.thing());
        for (final String part : path.parts()) {
            states = states.down(part);
        }
        return states.own();
    }

    /** Every thing and every part of one that has a state of its own, in order. */
    public List<Path> stated() {
        return known.states().keySet().stream().sorted()
                .flatMap(name -> known.states(name).stated(new Path(name)).stream()).toList();
    }

    /** The thing or the part at {@code path}, as it is: its design, in whatever state it is in. */
    public Umbrella umbrella(final Path path) {
        return known.umbrella(path);
    }

    /** How the frame of what is at {@code path} lies in the world. */
    public Frame frame(final Path path) {
        return known.frame(path);
    }

    /** Where the box of what is at {@code path} is in the world, with nothing that is attached to it. */
    public Place place(final Path path) {
        return known.place(path);
    }

    /** How far what is at {@code path} reaches with all that is in it and on it, in its own frame. */
    public Bounds full(final Path path) {
        return known.full(path);
    }

    /** The things attached to what is at {@code path} itself, in order of name. */
    public List<String> attached(final Path path) {
        return Optional.ofNullable(known.unders().get(path)).map(under -> List.copyOf(under.things()))
                .orElse(List.of());
    }

    /** Every thing, and every part of one, whose box is within {@code distance} of {@code place}, straight. */
    public List<Path> near(final Place place, final double distance) {
        return known.near(place, distance);
    }

    /**
     * The solids that may be within {@code distance} of {@code place}, each to be asked by its own shape
     * ({@link Umbrella#form}): the first look, by boxes, which may name too many and never one too few.
     */
    public List<Path> solids(final Place place, final double distance) {
        return known.solids(place, distance);
    }

    /** How far {@code place} is from the box of what is at {@code path}, straight; nothing, where they meet. */
    public double far(final Place place, final Path path) {
        return new Apart().between(place, place(path));
    }

    /**
     * The one question, put to the solid at {@code path} about a {@code spot} of the world: how far off its surface is,
     * and which way is out, in the world.
     */
    public Form.Off off(final Path path, final Spot spot) {
        return standing(path).off(spot);
    }

    /**
     * What the solid at {@code path} is made of at a {@code spot} of the world, on its surface: as it says itself; else
     * as what it is a part of says, and so on out to the whole thing. Nothing, where none of them does.
     */
    public Optional<Node> madeOf(final Path path, final Spot spot) {
        final Optional<Node> own = umbrella(path).madeOf(frame(path).inward(spot));
        return own.isPresent() ? own : path.up().flatMap(whole -> madeOf(whole, spot));
    }

    /** The solid at {@code path} where it stands in the world, for whoever is to ask it many things. */
    public Standing standing(final Path path) {
        final Umbrella umbrella = umbrella(path);
        return new Standing(path, umbrella.form().orElseThrow(
                () -> new IllegalArgumentException(path + " is not solid, or only in its parts")),
                umbrella.bounds(), frame(path));
    }

    /**
     * The space {@code spot} is in, the smallest of those that hold it, so a room before its house and a house before
     * the open air; nothing, where none does.
     */
    public Optional<Path> space(final Spot spot) {
        return known.space(spot, Optional.empty());
    }

    /** Whose parent is another than it was in {@code before}, in order of name: what came or went is not among them. */
    public List<Handed> since(final Scene before) {
        return things.keySet().stream().filter(before.things::containsKey)
                .map(name -> new Handed(name, before.thing(name).attached().parent(),
                        thing(name).attached().parent()))
                .filter(handed -> !handed.from().equals(handed.to())).toList();
    }

    /** The next scene, begun from this one, which stays as it is. */
    public Changes changes() {
        return new Changes(known);
    }
}
