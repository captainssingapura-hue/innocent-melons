package melons.innocent.shophouses.core;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.towers.core.Skeleton;

/**
 * Where a row's bays and storeys lie, as a row is drawn: fronting the least along, the street on that side, its bays
 * counted from the street's left across the frame. The line its shopfronts stand on in each storey, and the room within
 * the walls about each bay and storey. As it stands it is turned half round, about its middle, so it fronts the most
 * along as everything is made; the street's left is then its most across, and nothing in it is mirrored.
 */
record Bays(Skeleton frame, Arcade arcade) {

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

    /** How far across the room of the bay {@code at} as it is drawn begins, within the wall on its left. */
    double left(final int at) {
        return at == 0 ? -frame.wide() + WALL : frame.across().get(at) + WALL / 2;
    }

    /** How far across it ends, within the wall on its right. */
    double right(final int at) {
        return at == count() - 1 ? frame.wide() - WALL : frame.across().get(at + 1) - WALL / 2;
    }

    /** The room within the walls of the bay {@code at} as it is drawn and of storey {@code storey}. */
    Bounds room(final int at, final int storey) {
        return new Bounds(new Spot(left(at), frame.levels().get(storey), face(storey)), new Spot(right(at),
                frame.levels().get(storey + 1) - SLAB, backWall()));
    }

    /** {@code box}, as it is drawn, as the row stands: turned half round. */
    Bounds stood(final Bounds box) {
        return new Bounds(new Spot(-box.most().across(), box.least().up(), -box.most().along()), new Spot(-box.least()
                .across(), box.most().up(), -box.least().along()));
    }

    /** {@code spot}, as it is drawn, as the row stands. */
    Spot stood(final Spot spot) {
        return new Spot(-spot.across(), spot.up(), -spot.along());
    }
}
