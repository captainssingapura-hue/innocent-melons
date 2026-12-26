package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.index.Bounds;

/**
 * The room a building wants empty under its foot, in its own frame: a pit for machinery, say. Its groundwork digs as
 * much out of the land before anything is built; what the room is lined and floored with is the building's own.
 *
 * @param room the room, its top at the building's foot or under it
 */
public record Hollow(Bounds room) implements Scalar {

    public Hollow {
        if (room.most().up() > 1e-9 || room.least().up() >= room.most().up()) {
            throw new IllegalArgumentException("a hollow is under its building's foot, and some way deep: " + room);
        }
    }
}
