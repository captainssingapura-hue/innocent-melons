package melons.innocent.grounds.pictures;

import java.util.List;

/**
 * A picture with its snow found, and lines laid on it by a pin: how much of them is on snow, and how wide the snow is
 * across a line.
 *
 * @param picture the picture
 * @param lying   each of its points, whether it is snow
 */
public record Laid(Picture picture, boolean[] lying) {

    /** How far to either side of a line snow is followed at most, in metres. */
    private static final double FURTHEST = 150;

    public Laid(final Picture picture, final Snow snow) {
        this(picture, snow.lying(picture));
    }

    /** Whether the spot so far east and north is on snow, pinned so. */
    public boolean snowy(final Pin pin, final double east, final double north) {
        final int across = (int) Math.round(pin.across(east));
        final int down = (int) Math.round(pin.down(north));
        return picture.has(across, down) && lying[down * picture.wide() + across];
    }

    /** How much of {@code spots} is on snow, of one. */
    public double share(final Pin pin, final List<Traced.Along> spots) {
        int on = 0;
        for (final Traced.Along spot : spots) {
            on += snowy(pin, spot.east(), spot.north()) ? 1 : 0;
        }
        return spots.isEmpty() ? 0 : (double) on / spots.size();
    }

    /** How wide the snow is across a line at {@code spot}, in metres; nothing if the spot is not on snow. */
    public double wide(final Pin pin, final Traced.Along spot) {
        if (!snowy(pin, spot.east(), spot.north())) {
            return 0;
        }
        final double step = Math.min(pin.metresAcross(), pin.metresDown()) / 2;
        double wide = 0;
        for (int side = -1; side <= 1; side += 2) {
            double out = 0;
            while (out < FURTHEST && snowy(pin, spot.east() + side * out * spot.goingNorth(), spot.north() - side
                    * out * spot.goingEast())) {
                out += step;
            }
            wide += out;
        }
        return wide;
    }
}
