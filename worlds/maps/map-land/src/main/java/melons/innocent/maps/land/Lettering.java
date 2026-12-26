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
 * Words put on a drawing. Words never lie over words: where some are already, no more are put, so whatever matters most
 * is to be lettered first.
 */
final class Lettering {

    /** One hand for every name, Chinese or Latin. */
    private static final String HAND = "Microsoft YaHei";
    private static final double SPARE = 3;

    private final GraphicsContext on;
    private final Bounds all;
    private final List<Bounds> taken = new ArrayList<>();

    Lettering(final GraphicsContext on, final double wide, final double tall) {
        this.on = on;
        this.all = new BoundingBox(0, 0, wide, tall);
    }

    /** As {@link Sheet#write}. */
    boolean write(final String said, final double across, final double down, final double turned, final double size,
                  final boolean bold, final Color ink) {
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
        if (!all.contains(here) || taken.stream().anyMatch(here::intersects)) {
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
