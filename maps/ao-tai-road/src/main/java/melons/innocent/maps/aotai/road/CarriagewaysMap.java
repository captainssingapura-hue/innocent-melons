package melons.innocent.maps.aotai.road;

import javafx.application.Application;
import javafx.stage.Stage;
import melons.innocent.grounds.core.Relief;
import melons.innocent.maps.aotai.AoTai;
import melons.innocent.maps.land.LandMap;
import melons.innocent.maps.land.Profile;

import java.util.List;

/**
 * Both carriageways on the ridge's base map as they are specified, and under it one of them against the ground it goes
 * over: the eastbound, or with {@code -Droad.profile=west} the westbound.
 */
public final class CarriagewaysMap extends Application {

    private static final double APART = 10;
    private static final double NEAR = 150;

    public static void main(final String[] args) {
        launch(args);
    }

    @Override
    public void start(final Stage stage) {
        final AoTai ridge = new AoTai();
        final Relief land = ridge.chart().base().natural();
        final double datum = ridge.chart().base().called().datum();
        final RidgeRoads roads = new RidgeRoads();
        final OverLand over = new OverLand(land, datum);
        final List<Deck> decks = List.of(over.deck(roads.eastbound(), roads.ramp()), over.deck(roads.westbound(), roads
                .ramp()));
        final Deck shown = decks.get("west".equals(System.getProperty("road.profile", "east")) ? 1 : 0);
        new LandMap(ridge.chart().with(new Lines(decks)).along(new Profile(land, datum, shown.course(), APART,
                ridge.peaks().named(), NEAR)).planned(shown.plan())).shown(stage);
    }
}
