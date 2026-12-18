package melons.innocent.beijing.map;

import javafx.application.Application;
import javafx.stage.Stage;
import melons.innocent.beijing.roads.Rings;
import melons.innocent.road.map.Charted;
import melons.innocent.road.map.Looking;
import melons.innocent.road.map.Named;
import melons.innocent.road.map.RoadMap;
import melons.innocent.road.mapping.Underlay;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonStandard;
import melons.innocent.road.tracing.Trace;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

/**
 * The map of Beijing's 2nd Ring and the old city, its interchanges and junctions named: how it is looked at is said of
 * {@link RoadMap}.
 *
 * <p>{@code -Dmap.under=} OpenStreetMap extracts, as it is made from, {@code ;} between them, shows every road in those
 * beneath, made or not.
 */
public final class RingMap extends Application {

    private static final Looking CITY = new Looking(150, 400, 0.07);
    private static final double METRE = 100;

    public static void main(final String[] args) {
        launch(args);
    }

    @Override
    public void start(final Stage stage) throws Exception {
        final Rings rings = new Rings();
        final List<Named> named = Stream.of(rings.interchanges(), rings.junctions()).flatMap(some -> some.entrySet()
                .stream()).map(one -> new Named(one.getKey(), one.getValue().x() / METRE, one.getValue().z() / METRE))
                .toList();
        final String under = System.getProperty("map.under", "");
        final List<Trace> beneath = under.isBlank() ? List.of() : new Underlay(Rings.MIDDLE).of(
                Arrays.stream(under.split(";")).map(File::new).toList());
        new RoadMap(new Charted("Beijing within the 2nd Ring", rings.city(), new Standards(List.of(
                new CommonStandard())), CITY, named, beneath)).shown(stage);
    }
}
