package melons.innocent.bodyshop.spec;

import java.util.List;

/**
 * The lines of a bonnet's right wing, each by how far ahead of the front axle, in centimetres over the ground and from
 * the truck's middle: out from the shell's lower edge to a corner, and from that down to its own lower edge, that goes
 * round the wheel and ahead of it along the bumper's top. All chosen, round the tyre as it goes up and down; its
 * corner about as high as the crease along the reference's side.
 *
 * @param out      how far out its corner and its lower edge are
 * @param shoulder how high its corner is
 * @param round    how far from that it begins to go round
 * @param low      how high its lower edge is ahead of the wheel
 * @param slant    how much further ahead it is for each centimetre down, by the shell's ribs
 * @param arch     where it goes round the wheel
 */
public record WingLines(Flowing out, Flowing shoulder, Flowing round, Flowing low, Flowing slant, Arch arch) {

    /**
     * How its lower edge goes round the wheel.
     *
     * @param up     how high the middle of that round is
     * @param radius how far round it is
     */
    public record Arch(double up, double radius) {
    }

    /** The day cab's. */
    WingLines() {
        this(new Flowing(List.of(-40.0, -15.0, 0.0, 45.0, 70.0, 95.0, 108.0, 119.2),
                        List.of(108.0, 122.0, 124.5, 124.5, 121.0, 107.0, 90.5, 69.7)),
                new Flowing(List.of(-40.0, 0.0, 45.0, 70.0, 90.0, 105.0, 119.2),
                        List.of(121.0, 133.0, 138.0, 136.5, 130.0, 121.0, 109.0)),
                new Flowing(List.of(-40.0, 45.0, 70.0, 119.2), List.of(6.0, 9.0, 5.0, 4.0)),
                new Flowing(List.of(55.0, 88.0, 113.0, 119.2), List.of(94.2, 93.0, 90.6, 89.6)),
                new Flowing(List.of(85.0, 100.0, BonnetLines.NOSE), List.of(0.0, 0.05, 0.1516)),
                new Arch(50.7, 67));
    }

    /** How high its lower edge is {@code along}. */
    double lip(final double along) {
        final double beside = arch.radius() * arch.radius() - along * along;
        return beside <= 0 ? low.of(along) : Math.max(low.of(along), arch.up() + Math.sqrt(beside));
    }
}
