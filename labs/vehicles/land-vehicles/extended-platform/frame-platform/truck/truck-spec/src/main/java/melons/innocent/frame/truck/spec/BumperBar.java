package melons.innocent.frame.truck.spec;

import melons.innocent.frame.spec.Hole;

import java.util.List;

/**
 * The crossmember across a truck's very front, from one horn to the other, which the bumper is bolted to: an open
 * channel lying across, its web ahead with slots through it. In centimetres.
 *
 * @param front how far ahead of the front axle its web's front is
 * @param out   how far out each end is
 * @param size  how big the channel is
 * @param slots the slots in its web, each so far to the right of the middle
 * @param hinge how far out a bonnet's hinges are bolted to its web's front, halfway up
 * @param holds how far out a bumper's brackets are bolted there
 * @param stays and how far out the stays to its corners
 */
public record BumperBar(double front, double out, ChannelSize size, List<Hole> slots, double hinge, double holds,
                        double stays) {

    /** What it is called. */
    public static final String NAME = "bumper crossmember";

    public BumperBar {
        slots = List.copyOf(slots);
        if (slots.stream().anyMatch(s -> Math.abs(s.along()) + s.length() / 2 >= out)) {
            throw new IllegalArgumentException("slots within its ends");
        }
    }
}
