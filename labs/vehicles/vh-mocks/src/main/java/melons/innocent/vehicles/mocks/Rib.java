package melons.innocent.vehicles.mocks;

/**
 * One rib of a loft, square to the way it goes, as wide to either side of its middle.
 *
 * @param along    where it is, along the loft
 * @param low      how high its foot is
 * @param high     how high its top is
 * @param lowHalf  how far out its foot reaches, either side
 * @param highHalf how far out its top does
 */
record Rib(double along, double low, double high, double lowHalf, double highHalf) {

    /** One with upright sides. */
    Rib(final double along, final double low, final double high, final double half) {
        this(along, low, high, half, half);
    }
}
