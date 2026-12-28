package melons.innocent.frame.pickup.spec;

import melons.innocent.frame.spec.Crossmember;
import melons.innocent.frame.spec.Hole;

import java.util.List;

/**
 * The middle piece of a rail: how far it runs, how much of each end is lapped inside its neighbours, the holes in its
 * two sides, and where what it carries meets it. In centimetres, each place along the frame, ahead of the front axle;
 * behind it less than nought.
 *
 * @param from         where its front end is
 * @param to           where its back end is
 * @param lapped       how much of each end is inside its neighbour
 * @param outer        the holes in its outer side
 * @param inner        the holes in its inner side
 * @param crossmembers the cab's crossmembers, which go through it, from the front: one at least
 * @param cabMount     where the cab's middle mount is on its outer side
 */
public record MiddlePiece(double from, double to, double lapped, List<Hole> outer, List<Hole> inner,
                          List<Crossmember> crossmembers, double cabMount) {

    public MiddlePiece {
        outer = List.copyOf(outer);
        inner = List.copyOf(inner);
        crossmembers = List.copyOf(crossmembers);
        if (from - to <= 2 * lapped) {
            throw new IllegalArgumentException("a middle piece longer than its two laps: " + from + " to " + to);
        }
        if (crossmembers.isEmpty()) {
            throw new IllegalArgumentException("a crossmember under the cab at least");
        }
    }

    /** How long it is, its laps and all. */
    public double length() {
        return from - to;
    }
}
