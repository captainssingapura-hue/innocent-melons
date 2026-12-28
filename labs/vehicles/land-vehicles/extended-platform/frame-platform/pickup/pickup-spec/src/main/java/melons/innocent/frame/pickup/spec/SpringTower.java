package melons.innocent.frame.pickup.spec;

/**
 * The tower on a rail over the front axle, which a coil round its damper pushes up against: sheet bent over in an arch,
 * open outward, its two legs standing on the rail and running down its outer side, a wall behind. In centimetres, on
 * the right.
 *
 * @param along  where the coil's middle is along the frame, ahead of the front axle
 * @param out    how far out the coil's middle is at its top
 * @param up     how high its top is over the ground
 * @param wide   how wide it is over its legs, along the frame
 * @param round  how round its shoulders are
 * @param back   how far out its wall behind is
 * @param reach  how far out its top reaches at the middle
 * @param foot   how far down the rail's outer side its legs run
 * @param hole   how big the hole for the damper is
 * @param bolts  how far from there the three holes for its studs are
 */
public record SpringTower(double along, double out, double up, double wide, double round, double back, double reach,
                          double foot, double hole, double bolts) {

    /** What the rail calls where it stands. */
    public static final String NAME = "spring tower";

    public SpringTower {
        if (!(back < out - hole / 2 && out + hole / 2 < reach) || wide <= 2 * round) {
            throw new IllegalArgumentException("a tower round its damper's hole: " + back + ", " + out + ", " + reach);
        }
    }
}
