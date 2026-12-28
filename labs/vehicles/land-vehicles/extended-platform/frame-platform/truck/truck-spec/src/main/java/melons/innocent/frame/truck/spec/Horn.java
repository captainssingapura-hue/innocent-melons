package melons.innocent.frame.truck.spec;

import melons.innocent.frame.spec.Edges;
import melons.innocent.frame.spec.Hole;
import melons.innocent.frame.spec.Station;

import java.util.List;

/**
 * The casting that carries a truck's rail on ahead of its end, said as the right one: a channel lying against the
 * rail's outer side, its flanges out, sweeping out ahead of that to let the radiator down between the two, and
 * drawing in to go inside the bumper's crossmember. In centimetres.
 *
 * @param across  its web's back and its flanges' edges, out from the frame's middle
 * @param upright its bottom and its top, over the rail's own middle height
 * @param bend    how round its corners are inside
 * @param bolts   the bolts it is held to the rail by
 */
public record Horn(Edges across, Edges upright, double bend, List<Hole> bolts) {

    /** What it is called. */
    public static final String NAME = "front horn";

    public Horn {
        bolts = List.copyOf(bolts);
    }

    /** The long tractor's, on a rail {@code out} from the frame's middle and twice {@code half} high. */
    Horn(final double out, final double half) {
        this(new Edges(List.of(new Station(116, 56.2, 64.5), new Station(108, 59.5, 66),
                new Station(90, 59.5, 66), new Station(77, out, 53), new Station(53.4, out, 53))),
                new Edges(List.of(new Station(116, -6.9, 6.9), new Station(108, -6.9, 5),
                        new Station(90, -half, 5), new Station(77, -half, 8), new Station(53.4, -half, 8))), 1,
                List.of(new Hole(58, 0, 2.4), new Hole(66, 5, 2.4), new Hole(66, -5, 2.4), new Hole(74, 5, 2.4),
                        new Hole(74, -5, 2.4)));
    }

    /** Its front end. */
    public double front() {
        return across.stations().getFirst().along();
    }

    /** Its back one. */
    public double back() {
        return across.stations().getLast().along();
    }
}
