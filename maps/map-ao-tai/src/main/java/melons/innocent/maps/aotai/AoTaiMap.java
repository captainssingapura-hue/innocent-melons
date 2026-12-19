package melons.innocent.maps.aotai;

import javafx.application.Application;
import javafx.stage.Stage;
import melons.innocent.maps.land.Composed;
import melons.innocent.maps.land.LandMap;
import melons.innocent.maps.land.Line;
import melons.innocent.maps.land.Peaks;
import melons.innocent.maps.land.Profile;

import java.util.List;
import java.util.Optional;

/** The map of the Ao-Tai ridge: how it is looked at is said of {@link LandMap}. */
public final class AoTaiMap extends Application {

    private static final String CREDIT = "Produced using Copernicus WorldDEM-30 © DLR e.V. 2010-2014 and"
            + " © Airbus Defence and Space GmbH 2014-2018, provided under COPERNICUS by the European Union"
            + " and ESA; all rights reserved.   Peaks' names © OpenStreetMap contributors, ODbL";

    public static void main(final String[] args) {
        launch(args);
    }

    @Override
    public void start(final Stage stage) {
        final AoTai ridge = new AoTai();
        final Peaks peaks = ridge.peaks();
        final Profile crest = ridge.crest(peaks);
        new LandMap(ridge.base(), List.of(new Line(crest), peaks, new Composed(ridge.base())), Optional.of(crest),
                CREDIT).shown(stage);
    }
}
