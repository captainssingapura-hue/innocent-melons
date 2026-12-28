package melons.innocent.frame.truck.spec;

import com.example.fxsuite.taxonomy.Leaf;

/**
 * A ring round a pipe or a round tank that runs along under a truck's rail, on a plate down from that rail's web. In
 * centimetres.
 *
 * @param name  what it is called
 * @param kind  what kind of part it is
 * @param side  which rail it is on: 1 the right one, -1 the left
 * @param along where its middle is along the frame, ahead of the front axle
 * @param at    where the middle of what it holds is, out from the frame's middle and over the ground
 * @param round how far round that is
 * @param top   how high its plate's top is over the ground
 * @param foot  its plate, as far down as under that middle
 */
public record HungRing(String name, Leaf<?> kind, int side, double along, ExhaustMounts.Place at, double round,
                       double top, ExhaustMounts.Foot foot) {

    public HungRing {
        if (Math.abs(side) != 1) {
            throw new IllegalArgumentException(name + ": on the right rail or the left: " + side);
        }
    }
}
