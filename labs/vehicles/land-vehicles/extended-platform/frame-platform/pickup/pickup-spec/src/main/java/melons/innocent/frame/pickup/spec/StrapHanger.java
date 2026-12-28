package melons.innocent.frame.pickup.spec;

import java.util.List;

/**
 * What a strap that goes across under a fuel tank hangs from, on a crossmember over the tank: a plate down from it on
 * either side of the tank, the strap bolted to the side of each that is toward the tank. In centimetres.
 *
 * @param name        what it is called
 * @param crossmember which crossmember it is on, its plates under the middle of that
 * @param plates      its plates, the left one first
 * @param bottom      how high they end over the ground
 * @param strap       how high a strap is bolted
 * @param wide        how wide they are along the frame
 */
public record StrapHanger(String name, String crossmember, List<Hung> plates, double bottom, double strap,
                          double wide) {

    /**
     * One plate.
     *
     * @param out where its side toward the tank is, to the right of the frame's middle; to the left, less than nought
     * @param top how high it meets the crossmember
     */
    public record Hung(double out, double top) {
    }

    public StrapHanger {
        plates = List.copyOf(plates);
        final double least = plates.stream().mapToDouble(Hung::top).min().orElseThrow();
        if (plates.size() != 2 || !(bottom < strap && strap < least)) {
            throw new IllegalArgumentException("a plate each side, a strap's end on it: " + plates + ", " + strap);
        }
    }
}
