package melons.innocent.extended.seats;

import com.example.fxsuite.taxonomy.Leaf;

/** How thick the walls are of each kind of part a seat is made of, where it is of sheet or of pipe. */
@FunctionalInterface
public interface SeatWalls {

    /** How thick those of {@code kind} are, in centimetres. */
    double of(Leaf<?> kind);
}
