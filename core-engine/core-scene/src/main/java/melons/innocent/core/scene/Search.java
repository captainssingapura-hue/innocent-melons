package melons.innocent.core.scene;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The one search there is, for whatever is asked: down the trees from the roots, each thing in its own frame, and into
 * a thing only where it, with all that is attached to it, is near enough. Nothing in or on a thing is nearer than the
 * box round all of it, so what is passed over holds nothing that was looked for.
 */
final class Search {

    /** How much further is gone down than is asked, so that no rounding of the last figure passes anything over. */
    private static final double SLACK = 1e-6;

    private final Known known;
    private final Place place;
    private final double distance;
    private final Apart apart = new Apart();
    private final List<Path> found = new ArrayList<>();

    Search(final Known known, final Place place, final double distance) {
        this.known = known;
        this.place = place;
        this.distance = distance;
    }

    /** All that is found, a thing before its parts and what is on it: the world's index first, then down the trees. */
    List<Path> found() {
        known.roots().within(asked(new Frame())).forEach(name -> look(name, new Frame()));
        return List.copyOf(found);
    }

    private void look(final String name, final Frame outer) {
        final Thing thing = known.thing(name);
        look(new Path(name), thing.umbrella(), outer.with(thing.attached().stands()), known.states(name));
    }

    /** Looks into what is at {@code path}, its {@code design} being as {@code states} have it. */
    private void look(final Path path, final Umbrella design, final Frame frame, final States states) {
        final Umbrella umbrella = states.of(design);
        final Optional<Under> under = Optional.ofNullable(known.unders().get(path));
        final Bounds own = umbrella.bounds();
        final Bounds full = under.map(any -> own.and(any.round())).orElse(own);
        if (!apart.within(place, new Place(full, frame), distance + SLACK)) {
            return;
        }
        if (apart.within(place, new Place(own, frame), distance)) {
            found.add(path);
        }
        final List<String> reached = umbrella.parts(asked(frame));
        reached.forEach(name -> part(path, umbrella, frame, name, states));
        under.ifPresent(any -> {
            // a part may be out of reach itself, and what sticks out of it within it
            any.parts().stream().filter(name -> !reached.contains(name))
                    .forEach(name -> part(path, umbrella, frame, name, states));
            any.things().forEach(name -> look(name, frame));
        });
    }

    private void part(final Path path, final Umbrella umbrella, final Frame frame, final String name,
                      final States states) {
        final Umbrella.Fitted part = umbrella.part(name);
        look(path.down(name), part.umbrella(), frame.with(part.stands()), states.down(name));
    }

    /** The upright box of {@code frame} round everywhere within the distance of the place. */
    private Bounds asked(final Frame frame) {
        final Bounds round = new Place(place.box(), frame.within(place.stands())).round();
        final double more = distance + SLACK;
        return new Bounds(round.least().minus(new Spot(more, more, more)),
                round.most().plus(new Spot(more, more, more)));
    }
}
