package melons.innocent.testkit.umbrella;

import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Umbrella;

import java.util.List;

/**
 * What is worked on: an umbrella object, and what is put on it to begin with. This is all the bench is told of it.
 *
 * @param name     what it is called in the scene
 * @param umbrella the object
 * @param put      what is put on it and on its parts, in order
 */
public record Subject(String name, Umbrella umbrella, List<Put> put) {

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
    }

    /** It come into the scene {@code changes} make, standing so in the world, and all that is put on it. */
    Changes stood(final Changes changes, final Frame stands) {
        changes.rooted(name, umbrella, stands);
        put.forEach(thing -> changes.set(thing.name(), thing.umbrella(), thing.on(), thing.stands()));
        return changes;
    }
}
