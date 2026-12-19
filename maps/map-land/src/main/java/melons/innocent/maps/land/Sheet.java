package melons.innocent.maps.land;

import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.geometry.VPos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

import java.util.ArrayList;
import java.util.List;

/**
 * What a map is drawn on, as it is looked at: places of the ground are told in metres east and north of its middle.
 * Words never lie over words: where some are already, no more are put, so whatever matters most is to be lettered
 * first.
 */
public final class Sheet {

    /** One hand for every name, Chinese or Latin. */
    private static final String HAND = "Microsoft YaHei";
    private static final double SPARE = 3;

    private final GraphicsContext on;
    private final Looking at;
    private final double wide;
    private final double tall;
    private final List<Bounds> taken = new ArrayList<>();

    Sheet(final GraphicsContext on, final Looking at, final double wide, final double tall) {
        this.on = on;
        this.at = at;
        this.wide = wide;
        this.tall = tall;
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
        final Font font = Font.font(HAND, bold ? FontWeight.BOLD : FontWeight.NORMAL, size);
        final Text measured = new Text(said);
        measured.setFont(font);
        final double along = measured.getLayoutBounds().getWidth() / 2;
        final double high = size / 2;
        final double cos = Math.abs(Math.cos(Math.toRadians(turned)));
        final double sin = Math.abs(Math.sin(Math.toRadians(turned)));
        final double half = along * cos + high * sin + SPARE;
        final double up = along * sin + high * cos + SPARE;
        final Bounds here = new BoundingBox(across - half, down - up, 2 * half, 2 * up);
        if (!new BoundingBox(0, 0, wide, tall).contains(here) || taken.stream().anyMatch(here::intersects)) {
            return false;
        }
        taken.add(here);
        on.save();
        on.translate(across, down);
        on.rotate(turned);
        on.setFont(font);
        on.setTextAlign(TextAlignment.CENTER);
        on.setTextBaseline(VPos.CENTER);
        on.setStroke(Color.web("#fbfaf6", 0.85));
        on.setLineWidth(3);
        on.strokeText(said, 0, 0);
        on.setFill(ink);
        on.fillText(said, 0, 0);
        on.restore();
        return true;
    }
}
