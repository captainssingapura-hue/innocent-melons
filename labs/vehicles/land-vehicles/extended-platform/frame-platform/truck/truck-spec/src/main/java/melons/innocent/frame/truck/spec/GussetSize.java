package melons.innocent.frame.truck.spec;

/**
 * How big the plates are that join a truck's crossmember to a rail, one over it and one under it: broad where they are
 * bent down against the rail's web and bolted to it, and drawing in to the crossmember. In centimetres.
 *
 * @param foot  how long it is along the rail
 * @param tip   how wide it is over the crossmember
 * @param reach how far in from the rail's web it reaches
 * @param rows  how many bolts one behind the other hold it to the crossmember, each side of its middle
 * @param apart how far those are from its middle, ahead and behind
 */
public record GussetSize(double foot, double tip, double reach, int rows, double apart) {

    public GussetSize {
        if (tip <= 0 || foot <= tip || reach <= 0 || rows < 1 || apart <= 0 || 2 * apart >= tip) {
            throw new IllegalArgumentException("a plate broadest at the rail, its bolts in its tip: " + foot + ", "
                    + tip);
        }
    }
}
