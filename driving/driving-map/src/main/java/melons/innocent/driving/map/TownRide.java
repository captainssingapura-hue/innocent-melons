package melons.innocent.driving.map;

import javafx.application.Platform;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.Routes;
import melons.innocent.road.sections.Way;
import melons.innocent.road.sections.town.TownMap;

import java.util.Optional;

/**
 * The made-up map in a window, and on it a car that goes by itself to wherever the road is clicked with the right
 * button, at {@code -Dspeed=} km/h.
 */
public final class TownRide {

    private static final double KMH = 100 / 3.6;
    private static final String FAST = "90";

    private TownRide() {
    }

    public static void main(final String[] args) {
        final MapWorks map = new MapWorks(new TownMap().map());
        final String first = map.spec().sections().stream().filter(one -> one.of().name().equals("Grand Avenue"))
                .findFirst().orElseThrow().section().name();
        final Ride ride = new Ride(map, new Routes.Place(first, Way.MAIN, 0), Double.parseDouble(System.getProperty(
                "speed", FAST)) * KMH);
        Platform.startup(() -> new MapWindow(map, "The made-up map", () -> Optional.of(ride.fix(System.nanoTime())),
                ride::to).shown());
    }
}
