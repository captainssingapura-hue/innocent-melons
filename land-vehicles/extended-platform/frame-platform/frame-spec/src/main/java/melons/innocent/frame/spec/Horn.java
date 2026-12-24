package melons.innocent.frame.spec;

import java.util.List;

/**
 * The casting that carries a truck's rail on ahead of its end, said as the right one: a channel lying against the
 * rail's outer side, its flanges out, sweeping out and drawing in to go inside the bumper's crossmember. In
 * centimetres.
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

    /** Its front end. */
    public double front() {
        return across.stations().getFirst().along();
    }

    /** Its back one. */
    public double back() {
        return across.stations().getLast().along();
    }
}
