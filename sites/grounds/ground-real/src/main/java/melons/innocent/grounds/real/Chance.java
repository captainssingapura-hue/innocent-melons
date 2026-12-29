package melons.innocent.grounds.real;

/**
 * What is left to chance about one square of a land: a number worked out from where the square is, the same every time
 * and unlike its neighbours', a few of whose bits go to each thing that is to be settled.
 *
 * @param column which square it is, across
 * @param row    and along
 */
record Chance(int column, int row) {

    /** Eight bits of it from so far up, as a share of one. */
    double share(final int from) {
        long mixed = column * 0x9E3779B97F4A7C15L ^ row * 0xC2B2AE3D27D4EB4FL;
        mixed = (mixed ^ mixed >>> 31) * 0xBF58476D1CE4E5B9L;
        mixed = (mixed ^ mixed >>> 29) * 0x94D049BB133111EBL;
        return ((mixed ^ mixed >>> 32) >>> from & 0xFF) / 255.0;
    }
}
