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

    /** It worked out as far as it goes for every point alike. */
    public Sight sight() {
        return new Sight(eye.point(), eye.right(), eye.up(), eye.forward(), scale(), wide, high);
    }

    /** Where a point is in the picture, or beside it; nothing, for one behind the eye or behind the globe. */
    public Optional<Pixel> pixel(final Point point) {
        return sight().pixel(point);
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
        final Sight sight = sight();
        new Tile(0, 0, 0).coarsest().forEach(tile -> seen(tile, sight, finest, all));
        return all;
    }

    private void seen(final Tile tile, final Sight sight, final int finest, final List<Tile> all) {
        final Point middle = tile.at(0.5, 0.5).point();
        double round = 0;
        for (int corner = 0; corner < 4; corner++) {
            round = Math.max(round, tile.at(corner / 2, corner % 2).point().minus(middle).length());
        }
        if (!sight.within(middle, round + Sight.HIGHEST)) {
            return;
        }
        final double near = Math.max(sight.eye().minus(middle).length() - round, eye.far() / 2);
        if (tile.level() < finest && Math.toRadians(tile.degrees()) / near * sight.scale() > COVERS) {
            tile.parts().forEach(part -> seen(part, sight, finest, all));
        } else {
            all.add(tile);
        }
    }
}
