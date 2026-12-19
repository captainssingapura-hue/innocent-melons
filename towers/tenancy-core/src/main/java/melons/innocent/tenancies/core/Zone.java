package melons.innocent.tenancies.core;

/**
 * Where a shop's sign may go, in its own frame: between its room's two sides, over its way in on the fascia from
 * {@code low} to {@code high}, the fascia's front at {@code front} along and the room's face at {@code face}.
 *
 * @param left  the room's left side, across
 * @param right its right side
 * @param low   where the fascia begins over the lowest floor
 * @param high  where it ends, under the floor or ceiling over
 * @param front how far along the fascia's front is
 * @param face  how far along the room's face is, which nothing of the sign goes behind
 */
record Zone(double left, double right, double low, double high, double front, double face) {

    double middle() {
        return (left + right) / 2;
    }

    double wide() {
        return right - left;
    }

    double tall() {
        return high - low;
    }
}
