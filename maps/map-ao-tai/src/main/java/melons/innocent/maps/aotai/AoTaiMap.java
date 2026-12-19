package melons.innocent.maps.aotai;

import javafx.application.Application;
import javafx.stage.Stage;
import melons.innocent.maps.land.LandMap;

/** The base map of the Ao-Tai ridge, opened: how it is looked at is said of {@link LandMap}. */
public final class AoTaiMap extends Application {

    public static void main(final String[] args) {
        launch(args);
    }

    @Override
    public void start(final Stage stage) {
        new LandMap(new AoTai().chart()).shown(stage);
    }
}
