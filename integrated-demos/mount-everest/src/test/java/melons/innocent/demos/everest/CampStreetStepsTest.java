package melons.innocent.demos.everest;

import melons.innocent.core.motion.Spot;
import melons.innocent.tenancies.lettings.Tenanted;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntPredicate;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * How long a step of the engine takes in the camp's street, a hundred and twenty to a second, with no window: the bot
 * standing in the gap, walking along a line of shops, walking into the McDonald's and up its stair, and turning about
 * upstairs. Each is said, its mean and its worst; and none is to come near a picture's whole time.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CampStreetStepsTest {

    /** How long a picture is, of which the steps a picture takes must be well within, in milliseconds. */
    private static final double PICTURE = 16.7;
    private static final String UP = "CONTROL:0.3;SHIFT+W:0.6;@-90:0.5;SHIFT+W:1.8;@90:0.5;SHIFT+W:3.2;:1";
    private static final String ABOUT = ";@360:3;@-360:3";
    /** How many steps the climb takes before the turning about begins, with the script's lead and some to spare. */
    private static final int CLIMBED = 120 * 9;

    private Street street;

    @BeforeAll
    void sitedOnce() {
        Assumptions.assumeTrue(new Cached().has(), "the elevation cache has not the files");
        street = new Street();
    }

    /** The mean and worst of the steps whose number {@code counted} takes, in milliseconds, said and returned. */
    private double timed(final String what, final Tenanted tenancy, final Spot at, final double degrees,
                         final String script, final IntPredicate counted) {
        final List<Long> all = new ArrayList<>();
        street.walked(0, tenancy, at, degrees, script, stepped -> all.add(stepped.nanos()));
        final double[] ms = java.util.stream.IntStream.range(0, all.size()).filter(counted).mapToDouble(step ->
                all.get(step) / 1e6).toArray();
        final double mean = java.util.Arrays.stream(ms).average().orElseThrow();
        final double worst = java.util.Arrays.stream(ms).max().orElseThrow();
        System.out.printf("STEP %-48s %5d steps, mean %.3f ms, worst %.3f ms%n", what, ms.length, mean, worst);
        return mean;
    }

    @Test
    void aStepInTheStreetIsWellWithinAPictureStandingWalkingClimbingAndTurningAbout() {
        final Tenanted mcdonalds = street.tenancy("MCDONALDS at the camp street");
        final double face = mcdonalds.room().least().along();
        // once to warm, not counted
        street.walked(0, mcdonalds, new Spot(0, 0, face - 60), UP, stepped -> { });
        final List<Double> means = List.of(
                timed("standing in the gap", mcdonalds, new Spot(0, 0, face - 700), 0, "CONTROL:0.3;:4",
                        step -> step > 120),
                timed("walking along a line of shops", street.tenancy("the camp street's north side: tea: bay 1 of"
                        + " storey 1"), new Spot(0, 0, face - 120), 90, "CONTROL:0.3;SHIFT+W:7", step -> step > 120),
                timed("walking into the McDonald's and up its stair", mcdonalds, new Spot(0, 0, face - 60), 0, UP,
                        step -> step > 60),
                timed("turning about upstairs", mcdonalds, new Spot(0, 0, face - 60), 0, UP + ABOUT,
                        step -> step > CLIMBED));
        means.forEach(mean -> assertTrue(mean < PICTURE / 4, "a step's mean " + mean + " ms"));
    }
}
