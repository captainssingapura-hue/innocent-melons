package melons.innocent.driving.roads;

import com.example.fxsuite.avatar.sim.Place;
import com.example.fxsuite.vulkan.bench.Roamer;
import com.example.fxsuite.vulkan.bench.Walk;
import hue.captains.singapura.tao.ontology.Scalar;
import javafx.application.Platform;
import melons.innocent.driving.navigator.Navigator;
import melons.innocent.glm.testdrive.GlmDrive;
import melons.innocent.road.spec.Padding;
import melons.innocent.road.tiles.Roads;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * The GLM test drive's car driven on a place's roads, which are made in tiles as they are come to: W the throttle, S
 * the brake, A and D the wheel, as its test drive says. What a run says of it begins with the place's name, {@code
 * -Dsingapore.road=} for Singapore's: {@code road} the road it starts on, {@code at} so many metres along it; {@code
 * guided} so many seconds drives it by itself, at {@code speed} km/h, along that road, round and round if it goes
 * round, or onto those that {@code then} says, one after another ({@code slip 28,PIE 2}), each where it is come to. A
 * map of the roads, and where on them the car is, opens in a window of its own ({@link Navigator}), unless {@code map}
 * is {@code false}; {@code to}, a road and how many metres along it ({@code PIE 2,1500}), leads the car there from the
 * start, as choosing it on the map does. The car as {@link GlmDrive} says.
 *
 * @param title what its window is called
 * @param place the place's name, in what a run says
 * @param road  the road it starts on, unless the run says another
 * @param at    how far along it, in metres
 * @param land  what the land round its roads is covered with
 */
public record RoadDrive(String title, String place, String road, double at, Padding.Cover land) implements Scalar {

    private static final double METRE = 100;
    private static final double KMH = METRE / 3.6;
    private static final double SLOW = 60;

    /** Where the land is grass. */
    public RoadDrive(final String title, final String place, final String road, final double at) {
        this(title, place, road, at, Padding.Cover.GRASS);
    }

    /** It driven on {@code roads}, until its window is closed. */
    public void driven(final Roads roads) throws IOException {
        final Guide guide = new Guide(roads, legs(roads));
        final double[] start = guide.start();
        final GlmDrive car = new GlmDrive();
        final Roamer roamer = car.roamer(new Place(start[0], start[1], start[2] + car.chassis().ride(), start[3]));
        final double seconds = said("guided", 0);
        final Tracked tracked = new Tracked(seconds > 0
                ? new Guided(roamer, guide, said("speed", SLOW) * KMH, seconds) : roamer);
        // a film has no windows
        final boolean map = System.getProperty("bench.film", "").isBlank() && !"false".equals(told("map", "true"));
        final Navigator navigator = new Navigator(roads, tracked::last, place, led(roads));
        final Walk walk = new Walk(title, (card, laid) -> new RoadsPlace(card, laid, roads, land, start[0],
                start[1], tracked::read, navigator::lead, tracked::last), tracked);
        if (map) {
            mapped(walk, navigator);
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

    /** Where the run says the car is to be led from the start: a road, and how many metres along it. */
    private Optional<melons.innocent.driving.navigator.Place> led(final Roads roads) {
        final String to = told("to", "");
        final int comma = to.lastIndexOf(',');
        if (comma >= 0 && !roads.layout().lines().containsKey(to.substring(0, comma).strip())) {
            throw new IllegalArgumentException("there is no road to lead to called " + to.substring(0, comma).strip());
        }
        return comma < 0 ? Optional.empty() : Optional.of(new melons.innocent.driving.navigator.Place(to.substring(0,
                comma).strip(), Double.parseDouble(to.substring(comma + 1)) * METRE));
    }

    /** The way the run says: along the road it begins on, and onto each it says then, to the last one's end. */
    private List<Guide.Leg> legs(final Roads roads) {
        final Way way = new Way(roads.layout());
        final String first = told("road", road);
        final List<String> names = new ArrayList<>(List.of(first));
        Arrays.stream(told("then", "").split(",")).map(String::strip).filter(name -> !name.isEmpty())
                .forEach(names::add);
        if (names.size() == 1 && way.round(first)) {
            // as often round as there is time for
            for (double left = said("guided", 0) * said("speed", SLOW) * KMH; left > 0; left -= way.length(first)) {
                names.add(first);
            }
        }
        return way.along(names, said("at", at) * METRE);
    }

    private double said(final String what, final double unless) {
        return Double.parseDouble(told(what, Double.toString(unless)));
    }

    private String told(final String what, final String unless) {
        final String said = System.getProperty(place + "." + what, "");
        return said.isBlank() ? unless : said;
    }
}
