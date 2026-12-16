package melons.innocent.singapore.drive;

import com.example.fxsuite.avatar.sim.Place;
import com.example.fxsuite.vulkan.bench.Roamer;
import com.example.fxsuite.vulkan.bench.Walk;
import javafx.application.Platform;
import melons.innocent.glm.testdrive.GlmDrive;
import melons.innocent.road.tiles.Roads;
import melons.innocent.singapore.navigator.Navigator;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * The GLM test drive's car driven on Singapore's expressways, those done so far: all of the Central Expressway, with
 * every slip road of it, and the carriageways of those it meets. Their roads are made in tiles as they are come to: W
 * the throttle, S the brake, A and D the wheel, as its test drive says. It starts on the Central Expressway, on its way
 * to cross over the Pan-Island; or, as the run says, {@code -Dsingapore.road=} on another road, {@code -Dsingapore.at=}
 * so many metres along it. {@code -Dsingapore.guided=} so many seconds drives it by itself, at
 * {@code -Dsingapore.speed=} km/h, along that road and on to those that {@code -Dsingapore.then=} says, each with where
 * it is come onto ({@code slip 28@0}), for a run to be filmed. A map of the roads, and where on them the car is,
 * opens in a window of its own ({@link Navigator}), unless the run says {@code -Dsingapore.map=false}. The car as
 * {@link GlmDrive} says. Map data (c) OpenStreetMap contributors, available under the Open Database License (ODbL).
 */
public final class ExpresswayDrive {

    private static final String TITLE = "Singapore: the Central Expressway"
            + "  (map data © OpenStreetMap contributors)";
    private static final double METRE = 100;
    private static final double KMH = METRE / 3.6;

    public static void main(final String[] args) throws IOException {
        new ExpresswayDrive().run();
    }

    private void run() throws IOException {
        final Roads roads = new Kept().roads();
        final Guide guide = new Guide(roads, legs(roads));
        final double[] start = guide.start();
        final GlmDrive car = new GlmDrive();
        final Roamer roamer = car.roamer(new Place(start[0], start[1], start[2] + car.chassis().ride(), start[3]));
        final double seconds = said("singapore.guided", 0);
        final Tracked tracked = new Tracked(seconds > 0
                ? new Guided(roamer, guide, said("singapore.speed", 60) * KMH, seconds) : roamer);
        final Walk walk = new Walk(TITLE, (card, laid) -> new ExpresswayPlace(card, laid, roads, start[0], start[1],
                tracked::read), tracked);
        // a film has no windows
        if (System.getProperty("bench.film", "").isBlank() && !"false".equals(System.getProperty("singapore.map"))) {
            mapped(walk, new Navigator(roads, tracked::last));
        } else {
            walk.run();
        }
    }

    /** {@code walk} with {@code map} open beside it: JavaFX begun here for both, and ended when the walk is over. */
    private void mapped(final Walk walk, final Navigator map) throws IOException {
        Platform.setImplicitExit(false);
        Platform.startup(map::shown);
        try {
            walk.beside().run();
        } finally {
            Platform.runLater(() -> {
                map.hidden();
                Platform.exit();
            });
        }
    }

    /** The way the run says: each road from where it is come onto to where the next leaves it, or to its end. */
    private List<Guide.Leg> legs(final Roads roads) {
        final List<String> names = new ArrayList<>(List.of(System.getProperty("singapore.road", "CTE 1")));
        final List<Double> froms = new ArrayList<>(List.of(said("singapore.at", 6_500) * METRE));
        for (final String next : System.getProperty("singapore.then", "").split(",")) {
            if (!next.isBlank()) {
                final String[] parts = next.split("@");
                names.add(parts[0].strip());
                froms.add(parts.length > 1 ? Double.parseDouble(parts[1]) * METRE : 0);
            }
        }
        final List<Guide.Leg> legs = new ArrayList<>();
        for (int k = 0; k < names.size(); k++) {
            final String name = names.get(k);
            if (!roads.layout().lines().containsKey(name)) {
                throw new IllegalArgumentException("no road here is called " + name + "; there are "
                        + roads.layout().lines().keySet());
            }
            final double end = roads.layout().lines().get(name).road().length();
            final String next = k + 1 < names.size() ? names.get(k + 1) : "";
            legs.add(new Guide.Leg(name, froms.get(k), roads.layout().network().forks().stream()
                    .filter(fork -> fork.road().equals(name) && roads.layout().network().road(next)
                            .filter(road -> fork.gate().equals(road.start())).isPresent())
                    .mapToDouble(fork -> fork.at()).findFirst().orElse(end)));
        }
        return legs;
    }

    private double said(final String property, final double unless) {
        final String said = System.getProperty(property, "");
        return said.isBlank() ? unless : Double.parseDouble(said);
    }
}
