package melons.innocent.grounds.views;

import java.util.Locale;

/**
 * A view of a web map from straight above, north up: the spot at its middle, in degrees, and its zoom, each zoom
 * twice as near as the one before. How large a point of it is on the ground follows from those two alone.
 *
 * @param north its middle, so far north
 * @param east  and east
 * @param zoom  its zoom, from 3 to 21
 */
public record MapView(double north, double east, int zoom) {

    /** How many metres a point is at the equator at no zoom at all. */
    private static final double WHOLE = 156_543.03392;

    public MapView {
        if (!(north > -85 && north < 85 && east >= -180 && east <= 180) || zoom < 3 || zoom > 21) {
            throw new IllegalArgumentException("a view is of a spot on the Earth at a zoom from 3 to 21: " + north
                    + ", " + east + ", " + zoom);
        }
    }

    /** How many metres of ground a point of the view is, across and down alike. */
    public double metres() {
        return WHOLE * Math.cos(Math.toRadians(north)) / Math.pow(2, zoom);
    }

    /** Its address on the map: the satellite view of it. */
    public String address() {
        return String.format(Locale.ROOT, "https://www.google.com/maps/@%.7f,%.7f,%dz/data=!3m1!1e3", north, east,
                zoom);
    }

    /** What its picture is kept as. */
    public String kept() {
        return String.format(Locale.ROOT, "view_%.6f_%.6f_%dz.png", north, east, zoom);
    }

}
