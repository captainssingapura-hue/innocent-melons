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
import melons.innocent.road.spec.Elevation;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.SectionValues;
import melons.innocent.road.tracing.Trace;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The made-up map in plan, in a window of its own, to be looked at: its roads, its junctions by name, and how high
 * its roads are said to be where that is said. Nothing is
 * checked by looking at it; {@code TestMapTest} does that.
 *
 * <pre>mvn -pl driving-town exec:java -Dexec.mainClass=melons.innocent.driving.town.TestMapView</pre>
 */
public final class TestMapView extends Application {

    private static final Looking WHOLE = new Looking(1_100, 250, 0.22);
    private static final double METRE = 100;
    private static final double EVERY = 1_000;
    /** How near two heights said alike are to be labelled once, in centimetres. */
    private static final double NEAR = 2_000;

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
        final List<Named> named = new ArrayList<>(network.junctions().stream().map(junction -> new Named(junction
                .name(), junction.x() / METRE, junction.z() / METRE)).toList());
        named.addAll(heights(network, layout));
        new RoadMap(new Charted("A made-up map for roads of every kind", roads, map.standards(), WHOLE, named,
                List.of())).shown(stage);
    }

    /**
     * How high its roads are said to be, each labelled where it is said: once for the two ways of a road, or for any
     * said so high so near one another.
     */
    private List<Named> heights(final Network network, final Layout layout) {
        final Map<String, Named> heights = new LinkedHashMap<>();
        for (final Road road : network.roads()) {
            double s = 0;
            for (final Section section : road.sections()) {
                final double at = s;
                section.start().stated().ifPresent(up -> height(heights, up, layout.lines().get(road.name()).at(at)));
                s += section.length().or(0.0);
                final double end = s;
                section.end().stated().ifPresent(up -> height(heights, up, layout.lines().get(road.name()).at(end)));
            }
        }
        return List.copyOf(heights.values());
    }

    private void height(final Map<String, Named> heights, final Elevation up, final Pose at) {
        final String said = String.format(Locale.ROOT, "%+.1f m", up.up() / METRE);
        heights.putIfAbsent(said + Math.round(at.x() / NEAR) + "," + Math.round(at.z() / NEAR), new Named(said,
                at.x() / METRE, at.z() / METRE));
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
