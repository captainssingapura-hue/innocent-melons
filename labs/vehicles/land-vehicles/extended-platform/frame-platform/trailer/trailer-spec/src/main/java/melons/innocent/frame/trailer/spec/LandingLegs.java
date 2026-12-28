package melons.innocent.frame.trailer.spec;

/**
 * The two legs a semitrailer stands on in front when no tractor holds it up: one each side, said as the right one, an
 * inner tube wound down out of an outer, both square; a crank on the left turns them together. In centimetres.
 *
 * @param along   where their middles are along the frame
 * @param out     how far out they are
 * @param wide    how wide the outer tube is, either way
 * @param top     how high its top is over the ground
 * @param low     how high its bottom is
 * @param shaft   how high the shaft between the two is
 * @param bracket how far out the outer side of the bracket is that one is bolted to
 * @param half    how far that reaches ahead of the leg's middle, and behind
 * @param foot    how high the foot is, wound up
 * @param down    how far it is wound down from there
 */
public record LandingLegs(double along, double out, double wide, double top, double low, double shaft, double bracket,
                          double half, double foot, double down) {

    /** How far they can be wound down. */
    public static final double TRAVEL = 35;

    public LandingLegs {
        if (down < 0 || down > TRAVEL) {
            throw new IllegalArgumentException("its legs wound down from 0 to " + TRAVEL + ", not " + down);
        }
        if (bracket >= out - wide / 2 || low >= shaft || shaft >= top) {
            throw new IllegalArgumentException("a leg outside its bracket, its shaft into it");
        }
    }

    /** How high the underside of the foot is now. */
    public double stands() {
        return foot - down;
    }
}
