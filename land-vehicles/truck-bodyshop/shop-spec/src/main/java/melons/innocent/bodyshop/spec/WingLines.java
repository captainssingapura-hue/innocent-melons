package melons.innocent.bodyshop.spec;

import java.util.List;

/**
 * The lines of a bonnet's right wing, each by how far ahead of the front axle, in centimetres over the ground and from
 * the truck's middle: out from the shell's lower edge to a corner, and from that down to its own lower edge, that goes
 * round the wheel. All chosen, round the tyre as it goes up and down.
 *
 * @param out      how far out its corner and its lower edge are
 * @param shoulder how high its corner is
 * @param round    how far from that it begins to go round
 * @param arch     where it goes round the wheel
 */
public record WingLines(Flowing out, Flowing shoulder, Flowing round, Arch arch) {

    /**
     * How its lower edge goes round the wheel.
     *
     * @param up     how high the middle of that round is
     * @param radius how far round it is
     * @param least  how high its lower edge is ahead of the wheel
     */
    public record Arch(double up, double radius, double least) {
    }

    /** The day cab's. */
    WingLines() {
        this(new Flowing(List.of(-40.0, -15.0, 0.0, 45.0, 70.0, 95.0, 110.0, 121.0),
                        List.of(108.0, 122.0, 124.5, 124.5, 121.0, 107.0, 91.0, 74.0)),
                new Flowing(List.of(-40.0, 0.0, 45.0, 80.0, 121.0), List.of(121.0, 131.0, 130.0, 121.0, 102.0)),
                new Flowing(List.of(-40.0, 45.0, 121.0), List.of(6.0, 9.0, 4.0)), new Arch(50.7, 67, 82));
    }

    /** How high its lower edge is {@code along}. */
    double lip(final double along) {
        final double beside = arch.radius() * arch.radius() - along * along;
        return beside <= 0 ? arch.least() : Math.max(arch.least(), arch.up() + Math.sqrt(beside));
    }
}
