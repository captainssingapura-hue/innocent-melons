package melons.innocent.road.standard.race;

import melons.innocent.road.spec.Requirement;

/**
 * The classes of race track the race standard knows, by how they are laid out. A race track is a road: closed to
 * everyone but those who race, all one way, and coming back to where it begins.
 *
 * @param shape how it is laid out
 */
public record RaceTrack(Shape shape) implements Requirement {

    /**
     * How a track is laid out: an oval has two straights, and between them two bends, steeply banked; a circuit goes as
     * its ground does, by bends of every kind to either side, and lies on it nearly flat.
     */
    public enum Shape { OVAL, CIRCUIT }

    public RaceTrack {
        if (shape == null) {
            throw new IllegalArgumentException("a track is of some shape");
        }
    }
}
