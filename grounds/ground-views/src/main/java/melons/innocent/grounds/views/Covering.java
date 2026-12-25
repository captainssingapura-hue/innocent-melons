package melons.innocent.grounds.views;

import java.util.ArrayList;
import java.util.List;

/**
 * The few large views that between them show the whole of an oblong of ground: rows and columns of them at one zoom,
 * each lapping over its neighbours, so that the map's own buttons along a view's edges hide nothing that the next view
 * does not show. They are worked out from the oblong alone and are the same every time, so a place is covered once
 * and its pictures kept.
 *
 * @param south the oblong's south edge, in degrees
 * @param west  its west edge
 * @param north its north edge
 * @param east  its east edge
 * @param zoom  the zoom every view is at
 * @param wide  how wide a view's picture is, in points
 * @param high  how high
 */
public record Covering(double south, double west, double north, double east, int zoom, int wide, int high) {

    /** How much of a view's width or height is not counted on, its edges being under the map's own buttons. */
    private static final double EDGES = 0.1;
    /** How many metres a degree north is. */
    private static final double DEGREE = 111_320;

    public Covering {
        if (!(north > south && east > west) || wide < 400 || high < 400) {
            throw new IllegalArgumentException("a covering is of an oblong with some ground in it, by views of 400"
                    + " points or more each way");
        }
    }

    /** An oblong covered at a zoom by views of 3,818 by 2,062 points, which a window of 3,840 by 2,160 shows. */
    public Covering(final double south, final double west, final double north, final double east, final int zoom) {
        this(south, west, north, east, zoom, 3_818, 2_062);
    }

    /** The views, the northmost row first and each row from the west. */
    public List<MapView> views() {
        final double metres = new MapView((south + north) / 2, (west + east) / 2, zoom).metres();
        final double eastward = DEGREE * Math.cos(Math.toRadians((south + north) / 2));
        final double across = (east - west) * eastward;
        final double along = (north - south) * DEGREE;
        final double shownAcross = wide * metres * (1 - EDGES);
        final double shownAlong = high * metres * (1 - EDGES);
        final int columns = Math.max(1, (int) Math.ceil(across / shownAcross));
        final int rows = Math.max(1, (int) Math.ceil(along / shownAlong));
        final List<MapView> views = new ArrayList<>();
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                final double fromWest = columns == 1 ? across / 2 : shownAcross / 2 + column
                        * (across - shownAcross) / (columns - 1);
                final double fromNorth = rows == 1 ? along / 2 : shownAlong / 2 + row * (along - shownAlong)
                        / (rows - 1);
                views.add(new MapView(north - fromNorth / DEGREE, west + fromWest / eastward, zoom));
            }
        }
        return views;
    }
}
