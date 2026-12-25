package melons.innocent.grounds.pictures;

import java.util.List;

/**
 * Measures lines on a picture pinned to the ground: a place every ten metres along each.
 *
 * @param laid the picture, its snow found
 * @param pin  where it lies on the ground
 */
public record Measuring(Laid laid, Pin pin) {

    private static final double APART = 10;

    /** What the picture says of {@code line}. */
    public Measured of(final Traced line) {
        final List<Traced.Along> spots = line.every(APART);
        final double[] widths = spots.stream().mapToDouble(spot -> laid.wide(pin, spot)).filter(wide -> wide > 0)
                .sorted().toArray();
        return new Measured(line.name(), laid.share(pin, spots), at(widths, 0.5), at(widths, 0.25),
                at(widths, 0.75));
    }

    private double at(final double[] sorted, final double share) {
        return sorted.length == 0 ? 0 : sorted[(int) Math.min(sorted.length - 1, Math.floor(share * sorted.length))];
    }
}
