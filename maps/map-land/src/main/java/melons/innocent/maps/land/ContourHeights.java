package melons.innocent.maps.land;

import javafx.scene.paint.Color;

/**
 * How high a land's heavy contours are, written along them here and there: at most once in each piece of the sheet,
 * where one passes nearest the piece's middle.
 *
 * @param seen     the land as it is seen
 * @param contours its contours
 * @param fine     how many of its pixels there are to a point
 */
record ContourHeights(Seen seen, Contours contours, double fine) {

    private static final Color INK = Color.web("#6b431d");
    private static final double SIZE = 10.5;
    /** How wide and tall a piece is, how much of it is looked in, and every how many points. */
    private static final int WIDE = 230;
    private static final int TALL = 170;
    private static final int WITHIN = 70;
    private static final int STEP = 2;
    /** How many points heavy contours are to be apart for their heights to be read. */
    private static final double APART = 20;
    private static final double QUARTER = 90;

    void draw(final Sheet sheet) {
        for (int down = TALL / 2; down < seen.tall() / fine; down += TALL) {
            for (int across = WIDE / 2; across < seen.wide() / fine; across += WIDE) {
                piece(sheet, across, down);
            }
        }
    }

    private void piece(final Sheet sheet, final int middle, final int centre) {
        double nearest = Double.MAX_VALUE;
        int bestAcross = -1;
        int bestDown = -1;
        for (int down = centre - WITHIN; down <= centre + WITHIN; down += STEP) {
            for (int across = middle - WITHIN; across <= middle + WITHIN; across += STEP) {
                final double off = Math.hypot(across - middle, down - centre);
                if (off < nearest && lies((int) (across * fine), (int) (down * fine))) {
                    nearest = off;
                    bestAcross = across;
                    bestDown = down;
                }
            }
        }
        if (bestAcross >= 0) {
            written(sheet, bestAcross, bestDown);
        }
    }

    /** Whether a heavy contour lies at a pixel, with room beside it. */
    private boolean lies(final int across, final int down) {
        if (across < 0 || down < 0 || across >= seen.wide() || down >= seen.tall() || !seen.on(across, down)) {
            return false;
        }
        final double metres = seen.metres(across, down);
        final double steep = fine * seen.pixel() * Math.hypot(seen.eastward(across, down), seen.northward(across,
                down));
        final double off = Math.abs(metres - contours.heavy() * Math.rint(metres / contours.heavy()));
        return steep > 0 && off / steep < 1 && contours.heavy() / steep > APART;
    }

    private void written(final Sheet sheet, final int across, final int down) {
        final int x = (int) (across * fine);
        final int y = (int) (down * fine);
        // along the contour, which is square to the way the land rises; and never upside down
        double turned = Math.toDegrees(Math.atan2(seen.eastward(x, y), seen.northward(x, y)));
        turned = turned > QUARTER ? turned - 2 * QUARTER : turned < -QUARTER ? turned + 2 * QUARTER : turned;
        final long metres = contours.heavy() * Math.round(seen.metres(x, y) / contours.heavy());
        sheet.write(String.valueOf(metres), across, down, turned, SIZE, false, INK);
    }
}
