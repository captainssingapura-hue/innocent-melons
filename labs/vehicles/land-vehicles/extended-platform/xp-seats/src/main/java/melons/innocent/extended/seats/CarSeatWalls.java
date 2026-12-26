package melons.innocent.extended.seats;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.extended.existences.SeatParts;

import java.util.List;

/**
 * How thick the walls are of what a car's seats are made of, in centimetres: of each kind that is of sheet. All chosen.
 *
 * @param all each kind's
 */
public record CarSeatWalls(List<Wall> all) implements SeatWalls {

    /**
     * A kind's.
     *
     * @param kind  the kind
     * @param thick how thick its walls are
     */
    public record Wall(Leaf<?> kind, double thick) {
    }

    public CarSeatWalls {
        all = List.copyOf(all);
    }

    /** As they come. */
    public CarSeatWalls() {
        this(List.of(new Wall(new SeatParts.SeatPan(), 0.12), new Wall(new SeatParts.SeatBackFrame(), 0.15),
                new Wall(new SeatParts.SeatTrack(), 0.2)));
    }

    @Override
    public double of(final Leaf<?> kind) {
        return all.stream().filter(w -> w.kind().equals(kind)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException(kind + " has no walls")).thick();
    }

    /** Whether {@code kind} is one that has walls. */
    public boolean has(final Leaf<?> kind) {
        return all.stream().anyMatch(w -> w.kind().equals(kind));
    }

    /** The same, {@code kind}'s so thick instead. */
    public CarSeatWalls with(final Leaf<?> kind, final double thick) {
        return new CarSeatWalls(all.stream().map(w -> w.kind().equals(kind) ? new Wall(kind, thick) : w).toList());
    }
}
