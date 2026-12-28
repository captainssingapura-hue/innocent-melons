package melons.innocent.earth.globe;

import java.util.Optional;

/**
 * A view worked out as far as it goes for every point alike, for a picture asks of many thousands of them.
 *
 * @param eye     where it is looked at from
 * @param right   the way that is right in the picture
 * @param up      the way that is up in it
 * @param forward the way it is looked
 * @param scale   how many pixels a thing is long that is as long as it is far
 * @param wide    how wide the picture is, in pixels
 * @param high    how high it is
 */
public record Sight(Point eye, Point right, Point up, Point forward, double scale, double wide, double high) {

    /** The highest there is on the globe, in radii: what stands beyond the edge of the sea may still be seen. */
    static final double HIGHEST = 0.02;

    /** Where a point is in the picture, or beside it; nothing, for one behind the eye or behind the globe. */
    public Optional<View.Pixel> pixel(final Point point) {
        final Point from = point.minus(eye);
        final double ahead = from.dot(forward);
        if (ahead <= 0 || hidden(from)) {
            return Optional.empty();
        }
        return Optional.of(new View.Pixel(wide / 2 + scale * from.dot(right) / ahead, high / 2 - scale * from.dot(up)
                / ahead));
    }

    /** Whether the globe itself is between the eye and a point on it or over it, so far and that way from the eye. */
    private boolean hidden(final Point way) {
        final double nearest = -way.dot(eye) / way.dot(way);
        // past the nearest the way comes to the middle of the globe, and nearer to it there than the ground is
        return nearest < 1 - 1e-9 && eye.plus(way.times(nearest)).length() < 1 - 1e-9;
    }

    /** Whether any of a ball round a point of the globe may be in the picture, and this side of the globe. */
    public boolean within(final Point middle, final double round) {
        final double off = eye.length();
        final double reach = Math.acos(1 / off) + Math.acos(1 / (1 + HIGHEST)) + 2 * Math.asin(Math.min(1, round / 2));
        if (Math.acos(Math.clamp(middle.dot(eye) / off / middle.length(), -1, 1)) > reach) {
            return false;
        }
        final Point from = middle.minus(eye);
        final double corner = Math.atan(Math.hypot(wide, high) / 2 / scale);
        final double away = from.length();
        return away <= round || Math.acos(Math.clamp(from.dot(forward) / away, -1, 1)) <= corner + Math.asin(round
                / away);
    }
}
