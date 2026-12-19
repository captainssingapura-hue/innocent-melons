package melons.innocent.maps.land;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

import java.util.List;

/**
 * A course drawn over a map, marked at every so many kilometres along it as its profile is.
 *
 * @param profile the course, and how the land goes along it
 */
public record Line(Profile profile) implements Layer {

    /** How far apart the marks are, in metres: the same here and along the profile. */
    static final double MARKED = 5_000;
    static final String INK = "#1f4fa8";
    private static final double THOUSAND = 1_000;
    private static final double UNDER = 14;
    private static final double DOT = 3.5;

    @Override
    public String name() {
        return profile.name();
    }

    @Override
    public void draw(final Sheet sheet) {
        final GraphicsContext g = sheet.on();
        g.save();
        g.setLineCap(StrokeLineCap.ROUND);
        g.setLineJoin(StrokeLineJoin.ROUND);
        stroked(sheet, Color.web("#ffffff", 0.8), 5);
        stroked(sheet, Color.web(INK), 2.2);
        g.restore();
        for (double gone = 0; gone <= profile.length(); gone += MARKED) {
            final Course.Point at = profile.at(gone).at();
            final double across = sheet.across(at.x());
            final double down = sheet.down(at.z());
            if (sheet.sees(across, down, UNDER)) {
                g.setFill(Color.WHITE);
                g.fillOval(across - DOT - 1.5, down - DOT - 1.5, 2 * DOT + 3, 2 * DOT + 3);
                g.setFill(Color.web(INK));
                g.fillOval(across - DOT, down - DOT, 2 * DOT, 2 * DOT);
                sheet.write(String.format("%.0f km", gone / THOUSAND), across, down + UNDER, 0, 11, true,
                        Color.web(INK));
            }
        }
    }

    private void stroked(final Sheet sheet, final Color colour, final double thick) {
        final GraphicsContext g = sheet.on();
        final List<Profile.Stop> stops = profile.stops();
        g.setStroke(colour);
        g.setLineWidth(thick);
        g.strokePolyline(stops.stream().mapToDouble(stop -> sheet.across(stop.at().x())).toArray(), stops.stream()
                .mapToDouble(stop -> sheet.down(stop.at().z())).toArray(), stops.size());
    }
}
