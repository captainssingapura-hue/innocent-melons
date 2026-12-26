package melons.innocent.singapore.map;

import javafx.application.Application;
import javafx.stage.Stage;
import melons.innocent.road.map.Charted;
import melons.innocent.road.map.Looking;
import melons.innocent.road.map.RoadMap;
import melons.innocent.singapore.roads.Expressways;
import melons.innocent.singapore.roads.SingaporeDefaults;

import java.util.List;

/** The map of Singapore's expressways, the whole island's: how it is looked at is said of {@link RoadMap}. */
public final class ExpresswayMap extends Application {

    private static final Looking ISLAND = new Looking(0, 1_500, 0.026);

    public static void main(final String[] args) {
        launch(args);
    }

    @Override
    public void start(final Stage stage) {
        new RoadMap(new Charted("Singapore's expressways", new Expressways().mapped(), new SingaporeDefaults()
                .standards(), ISLAND, List.of(), List.of())).shown(stage);
    }
}
