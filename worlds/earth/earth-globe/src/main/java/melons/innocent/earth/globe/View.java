package melons.innocent.earth.globe;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The globe as it is in a picture: which tiles are in it, where a spot is, and what spot is under a point.
 *
 * @param eye  where it is looked at from
 * @param wide how wide the picture is, in pixels
 * @param high how high it is
 */
public record View(Eye eye, double wide, double high) {

    /** How much the picture takes in from its foot to its top, in degrees. */
    public static final double OPEN = 35;

    /** How many pixels of the picture a tile may cover from north to south before it is parted. */
    private static final double COVERS = 340;

    /** The highest there is on the globe, in radii: what stands beyond the edge of the sea may still be seen. */
    private static final double HIGHEST = 0.02;

    /**
     * A point of the picture.
     *
     * @param x pixels from its left
     * @param y pixels from its top
     */
    public record Pixel(double x, double y) {
    }

    /** How many pixels a thing is long that is as long as it is far. */
    private double scale() {
        return high / 2 / Math.tan(Math.toRadians(OPEN / 2));
    }

    /** How many radii of the Earth a pixel is on the ground in the middle of the picture. */
    public double radii() {
        return eye.far() / scale();
    }

    /** Where a point is in the picture, or beside it; nothing, for one behind the eye or behind the globe. */
    public Optional<Pixel> pixel(final Point point) {
        final Point from = point.minus(eye.point());
        final double ahead = from.dot(eye.forward());
        if (ahead <= 0 || hidden(point)) {
            return Optional.empty();
        }
        return Optional.of(new Pixel(wide / 2 + scale() * from.dot(eye.right()) / ahead, high / 2 - scale() * from.dot(
                eye.up()) / ahead));
    }

    /** Whether the globe itself is between a point on it or over it and the eye. */
    private boolean hidden(final Point point) {
        final Point way = point.minus(eye.point());
        final double nearest = -way.dot(eye.point()) / way.dot(way);
        // past the nearest the way comes to the middle of the globe, and nearer to it there than the ground is
        return nearest < 1 - 1e-9 && eye.point().plus(way.times(nearest)).length() < 1 - 1e-9;
    }

    /** The spot under a point of the picture; nothing, where the sky is. */
    public Optional<Spot> spot(final Pixel pixel) {
        final Point way = eye.forward().plus(eye.right().times((pixel.x() - wide / 2) / scale())).plus(eye.up().times(
                (high / 2 - pixel.y()) / scale())).one();
        final double along = -way.dot(eye.point());
        final double under = along * along - eye.point().dot(eye.point()) + 1;
        return under < 0 || along < 0 ? Optional.empty() : Optional.of(eye.point().plus(way.times(along - Math.sqrt(
                under))).spot());
    }

    /** The tiles in the picture, each as fine as it is seen, and none finer than {@code finest}. */
    public List<Tile> tiles(final int finest) {
        final List<Tile> all = new ArrayList<>();
        new Tile(0, 0, 0).coarsest().forEach(tile -> seen(tile, finest, all));
        return all;
    }

    private void seen(final Tile tile, final int finest, final List<Tile> all) {
        final Point middle = tile.at(0.5, 0.5).point();
        double round = 0;
        for (int corner = 0; corner < 4; corner++) {
            round = Math.max(round, tile.at(corner / 2, corner % 2).point().minus(middle).length());
        }
        if (!within(middle, round + HIGHEST)) {
            return;
        }
        final double near = Math.max(eye.point().minus(middle).length() - round, eye.far() / 2);
        if (tile.level() < finest && Math.toRadians(tile.degrees()) / near * scale() > COVERS) {
            tile.parts().forEach(part -> seen(part, finest, all));
        } else {
            all.add(tile);
        }
    }

    /** Whether any of a ball round a point of the globe may be in the picture, and this side of the globe. */
    private boolean within(final Point middle, final double round) {
        final double off = eye.point().length();
        final double reach = Math.acos(1 / off) + Math.acos(1 / (1 + HIGHEST)) + 2 * Math.asin(Math.min(1, round / 2));
        if (Math.acos(Math.clamp(middle.dot(eye.point()) / off, -1, 1)) > reach) {
            return false;
        }
        final Point from = middle.minus(eye.point());
        final double corner = Math.atan(Math.hypot(wide, high) / 2 / scale());
        final double away = from.length();
        return away <= round || Math.acos(Math.clamp(from.dot(eye.forward()) / away, -1, 1)) <= corner + Math.asin(
                round / away);
    }
}
