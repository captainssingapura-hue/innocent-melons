package melons.innocent.frame.pickup.spec;

import java.util.List;

/**
 * A rod bent from a crossmember to a pin across the frame, which a rubber is pushed onto. In centimetres.
 *
 * @param name        what it is called
 * @param crossmember which crossmember it is on
 * @param bends       the places it goes through, from the crossmember; the last two are its pin's ends
 */
public record RodHook(String name, String crossmember, List<Bend> bends) {

    /**
     * A place it goes through.
     *
     * @param out   how far to the right of the frame's middle
     * @param up    how high over the ground
     * @param along where along the frame, ahead of the front axle
     */
    public record Bend(double out, double up, double along) {
    }

    public RodHook {
        bends = List.copyOf(bends);
        if (bends.size() < 3) {
            throw new IllegalArgumentException("a rod goes somewhere before its pin: " + bends);
        }
    }
}
