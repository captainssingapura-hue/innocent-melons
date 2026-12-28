package melons.innocent.grounds.real;

/**
 * Chance that lies in patches: at each spot a figure between nought and one, near alike at spots near each other and
 * nothing alike a patch away, worked out from where the spot is, so it is the same every time it is asked.
 *
 * @param size  how large its patches are, in centimetres
 * @param which which of the many such there are: two of one size and another number have nothing to do with each other
 */
record Mottled(double size, long which) {

    double at(final double across, final double along) {
        final long west = (long) Math.floor(across / size);
        final long south = (long) Math.floor(along / size);
        final double x = eased(across / size - west);
        final double z = eased(along / size - south);
        return (1 - z) * ((1 - x) * chance(west, south) + x * chance(west + 1, south)) + z * ((1 - x) * chance(west,
                south + 1) + x * chance(west + 1, south + 1));
    }

    private double eased(final double part) {
        return part * part * (3 - 2 * part);
    }

    /** A share of one, by two whole numbers. */
    private double chance(final long across, final long along) {
        long mixed = across * 0x9E3779B97F4A7C15L ^ along * 0xC2B2AE3D27D4EB4FL ^ which * 0x165667B19E3779F9L;
        mixed = (mixed ^ mixed >>> 32) * 0xD6E8FEB86659FD93L;
        mixed = (mixed ^ mixed >>> 32) * 0xD6E8FEB86659FD93L;
        return ((mixed ^ mixed >>> 32) >>> 11) * 0x1.0p-53;
    }
}
