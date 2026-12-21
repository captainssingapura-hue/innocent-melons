package melons.innocent.core.driving;

/**
 * A road told across, at a place: its left edge, its right edge, the way it goes, and the line a rider keeps to there,
 * which lies between them. In metres, in the world's frame, height counted up.
 *
 * @param leftX  how far across the world its left edge is
 * @param leftZ  and how far along
 * @param leftUp and how high
 * @param rightX how far across the world its right edge is
 * @param rightZ and how far along
 * @param rightUp and how high
 * @param lineX  how far across the world the line a rider keeps to is
 * @param lineZ  and how far along
 */
public record Across(double leftX, double leftZ, double leftUp, double rightX, double rightZ, double rightUp,
                     double lineX, double lineZ) {

    /** How wide it is. */
    double wide() {
        return Math.hypot(rightX - leftX, rightZ - leftZ);
    }

    /** How far the line is from its left edge, across it. */
    double left() {
        return ((lineX - leftX) * (rightX - leftX) + (lineZ - leftZ) * (rightZ - leftZ)) / wide();
    }

    /** How far its right edge is from the line. */
    double right() {
        return wide() - left();
    }

    /** How high it is on the line. */
    double up() {
        return leftUp + (rightUp - leftUp) * left() / wide();
    }

    /** How much it falls for a metre to the right. */
    double tilt() {
        return (leftUp - rightUp) / wide();
    }
}
