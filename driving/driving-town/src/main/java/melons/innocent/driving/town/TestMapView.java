package melons.innocent.driving.town;

import javafx.application.Application;
import javafx.stage.Stage;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Layout;
import melons.innocent.road.map.Charted;
import melons.innocent.road.map.Looking;
import melons.innocent.road.map.Named;
import melons.innocent.road.map.RoadMap;
import melons.innocent.road.mapping.Mapped;
import melons.innocent.road.mapping.MappedRoads;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.SectionValues;
import melons.innocent.road.tracing.Trace;

import java.util.ArrayList;
import java.util.List;

/**
 * The made-up map in plan, in a window of its own, to be looked at: its roads, its junctions by name. Nothing is
 * checked by looking at it; {@code TestMapTest} does that.
 *
 * <pre>mvn -pl driving-town exec:java -Dexec.mainClass=melons.innocent.driving.town.TestMapView</pre>
 */
public final class TestMapView extends Application {

    private static final Looking WHOLE = new Looking(1_100, 250, 0.22);
    private static final double METRE = 100;
    private static final double EVERY = 1_000;

    public static void main(final String[] args) {
        launch(args);
    }

    @Override
    public void start(final Stage stage) {
        final TestMap map = new TestMap();
        final Network network = map.network();
        final Layout layout = new Layout(network, map.standards());
        final MappedRoads roads = new MappedRoads(network.governed(), network.roads().stream().map(road -> new Mapped(
                road, line(layout.lines().get(road.name())))).toList(), network.forks(), network.separations(),
                network.junctions(), new SectionValues<>());
        final List<Named> named = network.junctions().stream().map(junction -> new Named(junction.name(), junction.x()
                / METRE, junction.z() / METRE)).toList();
        new RoadMap(new Charted("A made-up map for roads of every kind", roads, map.standards(), WHOLE, named,
                List.of())).shown(stage);
    }

    /** A road's own line, as the real one it is drawn over. */
    private Trace line(final Alignment line) {
        final List<Trace.Place> places = new ArrayList<>();
        final int steps = (int) Math.max(1, Math.ceil(line.road().length() / EVERY));
        for (int k = 0; k <= steps; k++) {
            final Pose at = line.at(line.road().length() * k / steps);
            places.add(new Trace.Place(at.x(), at.z()));
        }
        return new Trace(places);
    }
}
