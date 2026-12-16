package melons.innocent.singapore.navigator;

import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.transform.Scale;

/**
 * All of the roads at once, small, north up, in a corner of the map: where on them the car is, and how much of them the
 * map shows. The roads are drawn once and kept as a picture.
 */
final class Overview {

    private static final double METRE = 100;
    private static final double WIDE = 190;
    /** How far from the window's corner it is, and how far from its middle, at least. */
    private static final double IN = 14;
    private static final double CLEAR = 30;
    /** How much finer the picture is than it is shown, for a screen that shows it larger. */
    private static final double FINE = 2;
    private static final double EDGE = 10;

    private final Looking at;
    private final WritableImage picture;

    /** That of {@code plan}. To be made on JavaFX's thread. */
    Overview(final Plan plan) {
        final double west = plan.lengths().stream().mapToDouble(length -> length.box().west()).min().orElseThrow();
        final double east = plan.lengths().stream().mapToDouble(length -> length.box().east()).max().orElseThrow();
        final double south = plan.lengths().stream().mapToDouble(length -> length.box().south()).min().orElseThrow();
        final double north = plan.lengths().stream().mapToDouble(length -> length.box().north()).max().orElseThrow();
        final double scale = (WIDE - 2 * EDGE) / (east - west) * METRE;
        this.at = new Looking((west + east) / 2, (south + north) / 2, scale, 0, WIDE, (north - south) / METRE * scale
                + 2 * EDGE);
        final Canvas canvas = new Canvas(at.wide(), at.tall());
        final GraphicsContext g = canvas.getGraphicsContext2D();
        g.setFill(Color.WHITE);
        g.fillRect(0, 0, at.wide(), at.tall());
        g.setStroke(new Inks().ink());
        g.setLineWidth(1.4);
        plan.lengths().stream().filter(Length::main).forEach(length -> g.strokePolyline(
                length.rows().stream().mapToDouble(row -> at.across(row.x(), row.z())).toArray(),
                length.rows().stream().mapToDouble(row -> at.down(row.x(), row.z())).toArray(), length.rows().size()));
        final SnapshotParameters fine = new SnapshotParameters();
        fine.setTransform(new Scale(FINE, FINE));
        this.picture = canvas.snapshot(fine, null);
    }

    /** It in the corner of a window, with the car at {@code fix} and what {@code map} shows, if there is room. */
    void drawn(final GraphicsContext g, final Looking map, final Fix fix) {
        if (map.wide() / 2 < at.wide() + IN + CLEAR) {
            return;
        }
        g.save();
        g.translate(map.wide() - at.wide() - IN, map.tall() - at.tall() - IN);
        g.drawImage(picture, 0, 0, at.wide(), at.tall());
        g.setStroke(new Inks().ink());
        g.setLineWidth(1);
        g.strokeRect(0, 0, at.wide(), at.tall());
        final double reach = map.wide() / map.scale() * at.scale() / 2;
        final double x = at.across(map.x(), map.z());
        final double y = at.down(map.x(), map.z());
        if (reach > 5) {
            g.setStroke(new Inks().car());
            g.beginPath();
            g.rect(0, 0, at.wide(), at.tall());
            g.clip();
            g.save();
            g.translate(x, y);
            g.rotate(map.up());
            g.strokeRect(-reach, -reach * map.tall() / map.wide(), 2 * reach, 2 * reach * map.tall() / map.wide());
            g.restore();
        }
        g.setFill(new Inks().car());
        g.fillOval(at.across(fix.x(), fix.z()) - 4.5, at.down(fix.x(), fix.z()) - 4.5, 9, 9);
        g.restore();
    }
}
