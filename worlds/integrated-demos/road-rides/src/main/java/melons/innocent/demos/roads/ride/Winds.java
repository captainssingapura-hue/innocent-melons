package melons.innocent.demos.roads.ride;

import java.util.List;
import java.util.StringTokenizer;
import java.util.function.ToDoubleFunction;

import com.example.fxsuite.vulkan.bench.Dial;
import melons.innocent.core.air.Air;
import melons.innocent.core.air.Weather;
import melons.innocent.core.motion.Spot;

/**
 * The air over a place, for whatever flies in it: which way the wind blows, how hard and how unsteadily, and whether it
 * is as thin as it is so high over the sea; set in the place's console while it is flown through. To begin with there
 * is
 * no wind, or as {@code -Dride.wind=} says: how many knots, from how many degrees, and in what gusts, nought to two.
 */
final class Winds {

    private static final double KNOT = 0.514444;
    private static final double CM = 100;
    private static final int STEP = 5;
    private static final int MOST = 40;
    private static final double GUSTS = 0.22;
    private static final List<String> WAYS = List.of("the north", "the north-east", "the east", "the south-east",
            "the south", "the south-west", "the west", "the north-west");

    private final ToDoubleFunction<Spot> land;
    private final double datum;
    private final Dial blows;
    private final Dial from;
    private final Dial gusts;
    private final Dial thin;

    /** Over ground that is as high as {@code land} says, {@code datum} more than that over the sea, in metres. */
    Winds(final ToDoubleFunction<Spot> land, final double datum, final String first) {
        final StringTokenizer said = new StringTokenizer(first, ",");
        this.land = land;
        this.datum = datum;
        this.blows = new Dial("The wind blows at, in knots", 0, MOST, next(said, 0)).since(0);
        this.from = new Dial("It blows from", WAYS, (int) Math.round(next(said, 270) / 45) % WAYS.size()).since(6);
        this.gusts = new Dial("It blows", List.of("steadily", "in gusts", "in hard gusts"), (int) next(said,
                0)).since(0);
        this.thin = new Dial("The air is", List.of("as thick as by the sea", "as thin as it is so high up"),
                1).since(0);
    }

    /** As the run is told to have it. */
    Winds(final ToDoubleFunction<Spot> land, final double datum) {
        this(land, datum, System.getProperty("ride.wind", "0"));
    }

    /** None, over level ground by the sea. */
    Winds() {
        this(at -> 0, 0, "0");
    }

    private double next(final StringTokenizer said, final double usual) {
        return said.hasMoreTokens() ? Double.parseDouble(said.nextToken().trim()) : usual;
    }

    /** What it is set by. */
    List<Dial> dials() {
        return List.of(blows, from, gusts, thin);
    }

    /** The air {@code at} a spot, in metres, at a time in seconds. From any thread. */
    Air at(final Spot at, final double time) {
        final Weather weather = new Weather(Math.toRadians(45.0 * from.step()), Math.round(blows.value() / STEP * STEP)
                * KNOT, GUSTS * gusts.step());
        return new Air(weather.thick(thin.step() == 1 ? at.up() + datum : 0), weather.goes(at, at.up() -
                land.applyAsDouble( at), time));
    }

    /** As the heights of a land say it, those being in centimetres. */
    record Over(java.util.function.DoubleBinaryOperator high) implements ToDoubleFunction<Spot> {

        @Override
        public double applyAsDouble(final Spot at) {
            return high.applyAsDouble(at.across() * CM, at.along() * CM) / CM;
        }
    }
}
