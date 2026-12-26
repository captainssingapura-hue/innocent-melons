package melons.innocent.driving.map;

import javafx.scene.canvas.GraphicsContext;
import melons.innocent.driving.guidance.Along;
import melons.innocent.driving.guidance.Fix;
import melons.innocent.driving.guidance.Guide;
import melons.innocent.road.sections.MapWorks;

/** Draws the whole of the map: the roads, the way one is led, and what is over them. On JavaFX's thread. */
final class Pictured {

    private static final double NORTH = 34;

    private final RoadsDrawn roads;
    private final Overview overview;
    private final WayDrawn way;

    Pictured(final MapWorks map, final Shapes shapes) {
        this.roads = new RoadsDrawn(shapes);
        this.overview = new Overview(shapes);
        this.way = new WayDrawn(new Along(map));
    }

    /** The map looked at so, whoever goes about on it at {@code fix} on {@code section}, led as {@code guide} does. */
    void drawn(final GraphicsContext g, final Looking at, final Fix fix, final String section, final Guide guide) {
        g.setFill(new Inks().paper());
        g.fillRect(0, 0, at.wide(), at.tall());
        roads.drawn(g, at, section);
        way.drawn(g, at, guide.route(), guide.come());
        final MarksDrawn marks = new MarksDrawn();
        marks.names(g, at, roads.seen(at).toList(), fix);
        marks.car(g, at, fix);
        marks.north(g, at, NORTH);
        marks.scale(g, at);
        overview.drawn(g, at, fix);
    }
}
