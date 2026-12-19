package melons.innocent.maps.land;

/**
 * Where on a drawing a place along a course at some height is.
 *
 * @param length how long the course is, in metres
 * @param floor  the lowest height drawn
 * @param top    the highest
 * @param wide   how wide the drawing is, in points
 * @param tall   how tall
 */
record Scaled(double length, double floor, double top, double wide, double tall) {

    /** What is left free round what is drawn: for the heights it is read against, the distances and the heading. */
    static final double LEFT = 62;
    static final double RIGHT = 22;
    static final double TOP = 52;
    static final double BOTTOM = 26;

    double across(final double gone) {
        return LEFT + gone / length * (wide - LEFT - RIGHT);
    }

    double down(final double metres) {
        return tall - BOTTOM - (metres - floor) / (top - floor) * (tall - TOP - BOTTOM);
    }

    /** How far along the course what is so far across is. */
    double gone(final double across) {
        return (across - LEFT) / (wide - LEFT - RIGHT) * length;
    }

    /** How many times larger heights are than distances. */
    double larger() {
        return (tall - TOP - BOTTOM) / (top - floor) / ((wide - LEFT - RIGHT) / length);
    }
}
