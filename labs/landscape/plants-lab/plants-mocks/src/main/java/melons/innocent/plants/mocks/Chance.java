package melons.innocent.plants.mocks;

/**
 * Chance worked out from numbers, and so the same every time it is asked.
 *
 * @param kind whose chance it is: another number is another
 */
record Chance(int kind) {

    /** A share of one, for one of many things and one of the figures it has. */
    double share(final int one, final int figure) {
        long mixed = one * 0x9E3779B97F4A7C15L ^ (8L * kind + figure) * 0xC2B2AE3D27D4EB4FL;
        mixed = (mixed ^ mixed >>> 31) * 0xBF58476D1CE4E5B9L;
        return ((mixed ^ mixed >>> 29) >>> 11 & 0xFFFF) / 65_535.0;
    }
}
