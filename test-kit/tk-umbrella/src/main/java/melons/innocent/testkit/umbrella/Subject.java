package melons.innocent.testkit.umbrella;

import melons.innocent.core.moving.Mover;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.testkit.Site;

import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

/**
 * What is worked on: an umbrella object, what is put on it to begin with, and what it is drawn as, where that is said.
 * This is all the bench is told of it.
 *
 * @param name     what it is called in the scene
 * @param umbrella the object
 * @param put      what is put on it and on its parts, in order
 * @param worn     what it is drawn as in its materials, by the thing or the part whose frame each is in; nothing, where
 *                 it is only drawn as the engine is told of it
 * @param in       how far across it its way in is, where a figure is set down before it; before its middle, if it has
 *                  none
 * @param site     what it stands in unless another is chosen
 * @param motions  what moves it and what is put on it, by the thing's name, of those that move
 */
public record Subject(String name, Umbrella umbrella, List<Put> put, Map<Path, List<Worn>> worn, OptionalDouble in,
                      Site site, Map<String, Mover> motions) {

    /** One that does not move of itself. */
    public Subject(final String name, final Umbrella umbrella, final List<Put> put, final Map<Path, List<Worn>> worn,
                   final OptionalDouble in, final Site site) {
        this(name, umbrella, put, worn, in, site, Map.of());
    }

    /** One that is drawn only as the engine is told of it. */
    public Subject(final String name, final Umbrella umbrella, final List<Put> put) {
        this(name, umbrella, put, Map.of(), OptionalDouble.empty(), Site.RULED);
    }

    /**
     * A thing put on what is at a path.
     *
     * @param name     what it is called
     * @param umbrella the thing
     * @param on       what it is put on
     * @param stands   how it lies there
     */
    public record Put(String name, Umbrella umbrella, Path on, Frame stands) {
    }

    public Subject {
        put = List.copyOf(put);
        worn = Map.copyOf(worn);
        motions = Map.copyOf(motions);
    }

    /** It come into the scene {@code changes} make, standing so in the world, and all that is put on it. */
    Changes stood(final Changes changes, final Frame stands) {
        changes.rooted(name, umbrella, stands);
        put.forEach(thing -> changes.set(thing.name(), thing.umbrella(), thing.on(), thing.stands()));
        return changes;
    }
}
