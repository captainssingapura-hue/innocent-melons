package melons.innocent.core.collision;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Place;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Standing;

/**
 * The first look: which solids of a scene a body may come to on its way, by boxes alone. The scene is asked for what is
 * round there and goes into a thing only where that is near, a city's block no further than its box, a building it
 * drives through down to the column; and it is asked a little further round than the way goes, so that it is asked
 * again only when that has been left or the scene is another. To be used on one thread, for one thing that goes about.
 */
public final class Nearby {

    /** How far further round than the way goes is asked, in centimetres. */
    private static final double SPARE = 1_000;

    private final Predicate<String> bars;
    private Optional<Scene> asked = Optional.empty();
    private Bounds within = new Bounds(new Spot(0, 0, 0), new Spot(0, 0, 0));
    private List<Standing> found = List.of();

    /** Of the things of a scene, those whose name {@code bars} says are in the way. */
    public Nearby(final Predicate<String> bars) {
        this.bars = bars;
    }

    /** The solids of {@code scene} whose boxes reach into {@code round}, in order of name. */
    public List<Standing> solids(final Scene scene, final Bounds round) {
        if (asked.filter(last -> last == scene).isEmpty() || !holds(within, round)) {
            final Spot spare = new Spot(SPARE, SPARE, SPARE);
            within = new Bounds(round.least().minus(spare), round.most().plus(spare));
            found = scene.solids(new Place(within), 0).stream().filter(path -> bars.test(path.thing())).sorted()
                    .map(scene::standing).toList();
            asked = Optional.of(scene);
        }
        return found.stream().filter(solid -> solid.round().overlaps(round)).toList();
    }

    private boolean holds(final Bounds outer, final Bounds inner) {
        return outer.and(inner).equals(outer);
    }
}
