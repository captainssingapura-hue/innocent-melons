package melons.innocent.driving.navigator;

import javafx.scene.canvas.GraphicsContext;

import java.util.function.BiConsumer;

/** Draws the whole of the map: the roads, and what is over them. To be made and used on JavaFX's thread. */
final class MapDrawn {

    private static final double NORTH = 34;

    private final RoadsDrawn roads;
    private final Overview overview;
    private final Finder finder;

    MapDrawn(final Plan plan) {
        this.roads = new RoadsDrawn(plan);
        this.overview = new Overview(plan);
        this.finder = new Finder(plan);
    }

    Finder finder() {
        return finder;
    }

    /** The map looked at so, the car at {@code fix} on {@code road}, and {@code over} drawn over the roads. */
    void drawn(final GraphicsContext g, final Looking at, final Fix fix, final String road,
               final BiConsumer<GraphicsContext, Looking> over) {
        g.setFill(new Inks().paper());
        g.fillRect(0, 0, at.wide(), at.tall());
        roads.drawn(g, at, road);
        over.accept(g, at);
        final MarksDrawn marks = new MarksDrawn();
        marks.names(g, at, roads.seen(at).toList(), fix);
        marks.car(g, at, fix);
        marks.north(g, at, NORTH);
        marks.scale(g, at);
        overview.drawn(g, at, fix);
    }
}
