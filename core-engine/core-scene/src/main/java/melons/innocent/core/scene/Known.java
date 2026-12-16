package melons.innocent.core.scene;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;

/**
 * What is worked out of a scene's things, whether they are being changed or only read: where each is in the world,
 * what it is, how far it and all attached to it reach, and what space a spot is in.
 *
 * @param things every thing, by its name
 * @param roots  those that stand in the world itself, each with how far it reaches
 * @param unders what is attached at each place that has anything at or beneath it
 * @param states how each thing is otherwise than its design, of those that are
 */
record Known(Map<String, Thing> things, Listing roots, Map<Path, Under> unders,
             Map<String, States> states) {

    Thing thing(final String name) {
        return Optional.ofNullable(things.get(name)).orElseThrow(
                () -> new NoSuchElementException("nothing is called " + name));
    }

    /** How the thing called {@code name} is otherwise than its design. */
    States states(final String name) {
        final States its = states.get(name);
        return its == null ? new States() : its;
    }

    /** The thing or the part at {@code path}, as it is. */
    Umbrella umbrella(final Path path) {
        States states = states(path.thing());
        Umbrella umbrella = states.of(thing(path.thing()).umbrella());
        for (final String part : path.parts()) {
            states = states.down(part);
            umbrella = states.of(umbrella.part(part).umbrella());
        }
        return umbrella;
    }

    /** How the frame of what is at {@code path} lies in the world: every frame above it, put together. */
    Frame frame(final Path path) {
        final Thing thing = thing(path.thing());
        final Frame stands = thing.attached().stands();
        Frame frame = thing.attached().parent().map(parent -> frame(parent).with(stands)).orElse(stands);
        States states = states(path.thing());
        Umbrella umbrella = states.of(thing.umbrella());
        for (final String name : path.parts()) {
            final Umbrella.Fitted part = umbrella.part(name);
            frame = frame.with(part.stands());
            states = states.down(name);
            umbrella = states.of(part.umbrella());
        }
        return frame;
    }

    /** Where the box of what is at {@code path} is in the world. */
    Place place(final Path path) {
        return new Place(umbrella(path).bounds(), frame(path));
    }

    /** How far what is at {@code path} reaches with all that is attached to it, in its own frame. */
    Bounds full(final Path path) {
        final Bounds own = umbrella(path).bounds();
        return Optional.ofNullable(unders.get(path)).map(under -> own.and(under.round())).orElse(own);
    }

    /** The thing called {@code name}, and every thing its place is measured from, however far up. */
    Set<String> above(final String name) {
        final Set<String> above = new HashSet<>();
        Optional<String> next = Optional.of(name);
        while (next.isPresent() && above.add(next.get())) {
            next = thing(next.get()).attached().parent().map(Path::thing);
        }
        return above;
    }

    /** Every thing and part of one whose own box is within {@code distance} of {@code place}. */
    List<Path> near(final Place place, final double distance) {
        return new Search(this, place, distance).found();
    }

    /** The solids that may be within {@code distance} of {@code place}: too many perhaps, and never one too few. */
    List<Path> solids(final Place place, final double distance) {
        return new Solids(this, place, distance).found();
    }

    /** The smallest space that {@code spot} is in, of those that {@code but} is not above. */
    Optional<Path> space(final Spot spot, final Optional<String> but) {
        return near(new Place(spot), 0).stream().filter(path -> umbrella(path).space().isPresent())
                .filter(path -> but.filter(above(path.thing())::contains).isEmpty())
                .min(Comparator.comparingDouble(this::room));
    }

    private double room(final Path path) {
        final Bounds bounds = umbrella(path).bounds();
        final Spot span = bounds.most().minus(bounds.least());
        return span.across() * span.up() * span.along();
    }
}
