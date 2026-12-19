package melons.innocent.core.scene;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The first look for what is solid near a place: down the trees by boxes, naming each solid that may be near. A thing
 * that answers for itself is named and its parts are not gone into. A thing that with all its parts and all that is
 * attached to it is no bigger than what is asked about has all its solids named in one go, with no look at the box of
 * each: naming one too many costs whoever asks one finer question, and leaving one out would be wrong.
 */
final class Solids {

    /** How much further is gone down than is asked, so that no rounding of the last figure passes anything over. */
    private static final double SLACK = 1e-6;

    private final Known known;
    private final Place place;
    private final double distance;
    private final Apart apart = new Apart();
    private final List<Path> found = new ArrayList<>();

    Solids(final Known known, final Place place, final double distance) {
        this.known = known;
        this.place = place;
        this.distance = distance;
    }

    List<Path> found() {
        known.roots().within(asked(new Frame())).forEach(name -> look(name, new Frame(), false));
        return List.copyOf(found);
    }

    private void look(final String name, final Frame outer, final boolean all) {
        final Thing thing = known.thing(name);
        look(new Path(name), thing.umbrella(), outer.with(thing.attached().stands()), known.states(name),
                all);
    }

    /** Looks into what is at {@code path}, and names {@code all} its solids where it has been settled that it may. */
    private void look(final Path path, final Umbrella design, final Frame frame, final States states,
                      final boolean all) {
        final Umbrella umbrella = states.of(design);
        final Optional<Under> under = Optional.ofNullable(known.unders().get(path));
        final Bounds own = umbrella.bounds();
        final Bounds full = under.map(any -> own.and(any.round())).orElse(own);
        final Place whole = new Place(full, frame);
        if (!all && !apart.within(place, whole, distance + SLACK)) {
            return;
        }
        // all of it at once only where the place asked about holds the whole of it: a place that is long one way, as a
        // column looked down, is no larger than a thing for being long
        final boolean every = all || holds(asked(frame), full);
        final List<String> reached;
        if (umbrella.form().isPresent()) {
            if (every || under.isEmpty() || apart.within(place, new Place(own, frame), distance + SLACK)) {
                found.add(path);
            }
            reached = List.of();
        } else {
            reached = umbrella.parts(every ? own : asked(frame));
            reached.forEach(name -> part(path, umbrella, frame, name, states, every));
        }
        under.ifPresent(any -> {
            // what is attached to a part is looked for even where the part itself is not
            any.parts().stream().filter(name -> !reached.contains(name)).forEach(name -> {
                if (umbrella.form().isPresent()) {
                    attached(path.down(name), umbrella.part(name), frame, every);
                } else {
                    part(path, umbrella, frame, name, states, every);
                }
            });
            any.things().forEach(name -> look(name, frame, every));
        });
    }

    private void part(final Path path, final Umbrella umbrella, final Frame frame, final String name,
                      final States states, final boolean all) {
        final Umbrella.Fitted part = umbrella.part(name);
        look(path.down(name), part.umbrella(), frame.with(part.stands()), states.down(name), all);
    }

    /** Only what is attached to a part, or to a part of it, of something that is solid as a whole and is named so. */
    private void attached(final Path path, final Umbrella.Fitted part, final Frame outer, final boolean all) {
        final Frame frame = outer.with(part.stands());
        final Under under = known.unders().get(path);
        under.parts().forEach(name -> attached(path.down(name), part.umbrella().part(name), frame, all));
        under.things().forEach(name -> look(name, frame, all));
    }

    private boolean holds(final Bounds outer, final Bounds inner) {
        return outer.least().across() <= inner.least().across() && outer.least().up() <= inner.least().up()
                && outer.least().along() <= inner.least().along() && outer.most().across() >= inner.most().across()
                && outer.most().up() >= inner.most().up() && outer.most().along() >= inner.most().along();
    }

    /** The upright box of {@code frame} round everywhere within the distance of the place. */
    private Bounds asked(final Frame frame) {
        final Bounds round = new Place(place.box(), frame.within(place.stands())).round();
        final double more = distance + SLACK;
        return new Bounds(round.least().minus(new Spot(more, more, more)),
                round.most().plus(new Spot(more, more, more)));
    }
}
