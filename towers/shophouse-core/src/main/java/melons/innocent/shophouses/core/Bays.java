package melons.innocent.shophouses.core;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.towers.core.Skeleton;

/**
 * Where a row's bays and storeys lie, as a row fronting the usual way has them, in its own frame: the line its
 * shopfronts stand on in each storey, the room within the walls about each bay and storey, and how a bay counted from
 * the street's left is counted across the row's frame, which is the other way round where the row is mirrored.
 */
record Bays(Skeleton frame, Arcade arcade, boolean mirrored) {

    /** How thick a wall is, and a floor. */
    static final double WALL = 20;
    static final double SLAB = 20;

    /** How far back the shopfronts stand from the row's front. */
    double back() {
        return arcade instanceof Arcade.Walk walk ? walk.deep() : 0;
    }

    /** How many bays there are. */
    int count() {
        return frame.across().size() - 1;
    }

    /** The line the fronts of storey {@code storey} stand on: back under an arcade on the ground, else the front. */
    double face(final int storey) {
        return storey == 0 ? -frame.deep() + back() : -frame.deep();
    }

    /** Where the back wall begins. */
    double backWall() {
        return frame.deep() - WALL;
    }

    /** The bay counted across the usual frame that is bay {@code bay} from the street's left. */
    int across(final int bay) {
        return mirrored ? count() - 1 - bay : bay;
    }

    /** How far across the room of the bay {@code at} across the usual frame begins, within the wall on its left. */
    double left(final int at) {
        return at == 0 ? -frame.wide() + WALL : frame.across().get(at) + WALL / 2;
    }

    /** How far across it ends, within the wall on its right. */
    double right(final int at) {
        return at == count() - 1 ? frame.wide() - WALL : frame.across().get(at + 1) - WALL / 2;
    }

    /** The room within the walls of the bay {@code at} across the usual frame and of storey {@code storey}. */
    Bounds room(final int at, final int storey) {
        return new Bounds(new Spot(left(at), frame.levels().get(storey), face(storey)), new Spot(right(at),
                frame.levels().get(storey + 1) - SLAB, backWall()));
    }

    /** {@code box} as the row as it stands has it: front for back, where it is mirrored. */
    Bounds stood(final Bounds box) {
        return mirrored ? new Bounds(new Spot(box.least().across(), box.least().up(), -box.most().along()),
                new Spot(box.most().across(), box.most().up(), -box.least().along())) : box;
    }

    /** {@code spot} as the row as it stands has it. */
    Spot stood(final Spot spot) {
        return mirrored ? new Spot(spot.across(), spot.up(), -spot.along()) : spot;
    }
}
