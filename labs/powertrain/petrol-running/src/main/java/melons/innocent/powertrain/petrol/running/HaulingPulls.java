package melons.innocent.powertrain.petrol.running;

import melons.innocent.powertrain.running.Motor;
import melons.innocent.powertrain.running.Pulling;

import java.util.List;

/**
 * How hard the petrol engines made to haul pull, a pickup's: strong from low down, and turning no faster than they
 * need to. Where the maker of a comparable pickup gives it, it is its own: the V6's and the V8's best, 542 newton
 * metres at 3,000 turns a minute and 325 horsepower at 5,000, 556 at 4,250 and 400 at 6,000; and the big pushrod
 * V8's, 658 at 4,000 and 430 horsepower at 5,500.
 *
 * <p>Claude's estimates, all the rest: how hard they pull between those; their idle; the pushrod V8's limit, 6,000,
 * as its owners read its red line at 5,500 or 6,000; what turns them over, the pushrod V8's as the others' for its
 * size; and how heavy what turns in them is.
 *
 * @param name what the engine is called
 */
public record HaulingPulls(String name) {

    private static final double IDLE = 650;
    private static final double DRAGS = 28;
    private static final double RISING = 0.008;
    private static final double BIG_DRAGS = 51;
    private static final double BIG_RISING = 0.0146;

    /** The range's V6. */
    public Motor six() {
        return new Motor(name, pulling(new double[][] {{600, 260}, {1_500, 400}, {2_200, 520}, {3_000, 542},
            {4_000, 520}, {5_000, 463}, {6_000, 360}}), IDLE, 6_000, DRAGS, RISING, 0.26);
    }

    /** The range's V8. */
    public Motor eight() {
        return new Motor(name, pulling(new double[][] {{600, 330}, {1_500, 440}, {2_500, 500}, {4_250, 556},
            {6_000, 475}, {6_500, 430}}), IDLE, 6_500, DRAGS, RISING, 0.32);
    }

    /** The big V8 with pushrods. */
    public Motor pushrodEight() {
        return new Motor(name, pulling(new double[][] {{600, 430}, {1_500, 550}, {2_500, 622}, {4_000, 658},
            {5_500, 557}, {6_000, 490}}), IDLE, 6_000, BIG_DRAGS, BIG_RISING, 0.6);
    }

    private Pulling pulling(final double[][] pulls) {
        return new Pulling(List.of(pulls).stream().map(p -> new Pulling.At(p[0], p[1])).toList());
    }
}
