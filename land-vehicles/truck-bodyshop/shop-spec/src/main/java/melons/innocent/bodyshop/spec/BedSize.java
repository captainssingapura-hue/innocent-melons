package melons.innocent.bodyshop.spec;

import java.util.stream.IntStream;

/**
 * How big a bed's deck is, and how it is divided: crossmembers evenly along it, the rails at its two ends taking the
 * places of the first and the last. Its front is at nought along, all of it behind that.
 *
 * @param pitch how far each crossmember is from the next
 * @param bays  how many times that it is long
 * @param half  how far out the backs of its side rails are
 * @param sills how far out the outer sides of its sills are
 */
public record BedSize(double pitch, int bays, double half, double sills) {

    /** 24 feet long, a crossmember to the foot. */
    BedSize(final double sills) {
        this(30.48, 24, 124, sills);
    }

    /** How long it is. */
    public double length() {
        return pitch * bays;
    }

    /** Where the crossmember numbered {@code k} from the front is, that end's rail nought. */
    public double along(final int k) {
        return -pitch * k;
    }

    /** The numbers of its crossmembers. */
    public IntStream crossmembers() {
        return IntStream.range(1, bays);
    }

    /** Those that a gusset holds out from the sills: every third. */
    public IntStream gusseted() {
        return crossmembers().filter(k -> k % 3 == 2);
    }

    /** Those that a pocket is at the end of: every other. */
    public IntStream pocketed() {
        return crossmembers().filter(k -> k % 2 == 1);
    }
}
