package melons.innocent.grounds.houses;

import melons.innocent.grounds.walk.OnTheRide;
import melons.innocent.houses.core.House;
import melons.innocent.houses.walk.Roofs;
import melons.innocent.towers.core.Matrix;
import melons.innocent.towers.core.Tower;
import melons.innocent.towers.walk.Stand;

import java.util.List;
import java.util.Map;

/**
 * A village house on the base test for whatever is built to stand still: the usual house, of timber under grey tiles,
 * set on the turntable on the shuttle, which it knows nothing of, as nothing of the ride knows it is a house.
 *
 * @param stand the house as whoever draws and walks a building has it
 * @param roofs how it is tiled
 * @param ride  the ride with it on it
 */
public record HouseRide(Stand stand, List<Roofs.Roof> roofs, OnTheRide ride) {

    /** What the house is called in the scene. */
    static final String HOUSE = "the house";

    /** The usual house. */
    public HouseRide() {
        this(new House());
    }

    private HouseRide(final House house) {
        this(house, new Stand(house, new Matrix(new Tower(), List.of(new Matrix.Stood(house.existence(HOUSE, Map.of()),
                "houses", "a village house", 0, 0)))));
    }

    private HouseRide(final House house, final Stand stand) {
        this(stand, new Roofs(stand, house).all(), new SetOnTheTable(stand, stand.matrix().stood()
                .getFirst()).ride());
    }

    public HouseRide {
        stand.fits(stand.moves());
        roofs = List.copyOf(roofs);
    }
}
