package melons.innocent.tenancies.core;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * A tenancy's front, which is the face of its room toward the least along: a shop's, glazed or shuttered on its
 * lowest floor with a way in and a fascia over it that bears its board, glazed on every floor above; or a flat's, a
 * wall with a window in it, or a balcony within the room before a glazed wall; or none of its own, the building's front
 * kept. A way in is an open gap so far; a door
 * that opens of itself is to come.
 */
public sealed interface Front extends Scalar {

    /** How wide its way in from the street is; nothing, where it has none, as a flat over a shop has none. */
    double way();

    /** How far before the room's face anything of its own may stand: nothing, but for a front kept with a board. */
    default double proud() {
        return 0;
    }

    /**
     * Glass each side of a way in so wide, its middle so far across, under a fascia that begins so high over the
     * lowest floor.
     *
     * @param door how wide the way in is, in centimetres
     * @param at   how far across its middle is
     * @param head how high over the lowest floor the glass ends and the fascia begins
     */
    record Glazed(double door, double at, double head) implements Front {

        @Override
        public double way() {
            return door;
        }
    }

    /** As a glazed front, a steel shutter drawn down each side of its way in in place of the glass. */
    record Shuttered(double door, double at, double head) implements Front {

        @Override
        public double way() {
            return door;
        }
    }

    /**
     * A wall across the room's face with a window in its middle, so much of the room's width wide, from so high over
     * its floor to so high.
     */
    record Windowed(double share, double sill, double head) implements Front {

        @Override
        public double way() {
            return 0;
        }
    }

    /**
     * A balcony so deep within the room, a rail along the room's face, and behind it a wall with a glazed door so
     * much of the room's width wide.
     */
    record Balcony(double deep, double share) implements Front {

        @Override
        public double way() {
            return 0;
        }
    }

    /**
     * None of its own: the building's front is kept as it is, and the tenancy builds nothing there but the board with
     * its name, if it has one, standing so far before the room's face, clear of whatever the building has on its front.
     *
     * @param proud how far before the room's face the board stands
     */
    record Kept(double proud) implements Front {

        @Override
        public double way() {
            return 0;
        }
    }
}
