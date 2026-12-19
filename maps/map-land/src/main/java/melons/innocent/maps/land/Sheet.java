package melons.innocent.maps.land;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * What a map is drawn on, as it is looked at: places of the ground are told in metres east and north of its middle.
 * Words never lie over words: where some are already, no more are put, so whatever matters most is to be lettered
 * first.
 */
public final class Sheet {

    private final GraphicsContext on;
    private final Looking at;
    private final double wide;
    private final double tall;
    private final Lettering words;

    Sheet(final GraphicsContext on, final Looking at, final double wide, final double tall) {
        this.on = on;
        this.at = at;
        this.wide = wide;
        this.tall = tall;
        this.words = new Lettering(on, wide, tall);
    }

    /** What to draw with. */
    public GraphicsContext on() {
        return on;
    }

    public Looking at() {
        return at;
    }

    /** How far across the sheet a place so far east is. */
    public double across(final double east) {
        return at.across(east, wide);
    }

    /** How far down it a place so far north is. */
    public double down(final double north) {
        return at.down(north, tall);
    }

    /** Whether a point of it is in sight, or so near its edge that what is drawn there may be. */
    public boolean sees(final double across, final double down, final double near) {
        return across > -near && down > -near && across < wide + near && down < tall + near;
    }

    /**
     * Writes {@code said}, its middle at a point, turned by so many degrees, in letters so large with a pale edge;
     * unless there are words there already or it would not be wholly on the sheet. Whether it was written.
     */
    public boolean write(final String said, final double across, final double down, final double turned,
                         final double size, final boolean bold, final Color ink) {
        return words.write(said, across, down, turned, size, bold, ink);
    }
}
