package melons.innocent.maps.aotai.road;

import javafx.application.Application;
import javafx.stage.Stage;
import melons.innocent.maps.aotai.AoTai;
import melons.innocent.maps.land.LandMap;

/** The Ao-Tai road over the ridge's base map, as far as it is designed: its heights by the crest's, its spirals. */
public final class AoTaiRoadMap extends Application {

    public static void main(final String[] args) {
        launch(args);
    }

    @Override
    public void start(final Stage stage) {
        final AoTai ridge = new AoTai();
        final RoughLevels levels = new RoughLevels();
        new LandMap(ridge.chart().with(new SpiralRamps(levels.plan(), ridge.crest(), levels.spiral())).planned(
                levels.plan())).shown(stage);
    }
}
