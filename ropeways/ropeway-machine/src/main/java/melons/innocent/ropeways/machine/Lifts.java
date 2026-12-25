package melons.innocent.ropeways.machine;

import melons.innocent.ropeways.carriers.Cabin;
import melons.innocent.ropeways.carriers.Chair;
import melons.innocent.ropeways.carriers.ChairSpec;
import melons.innocent.ropeways.existences.Ropeways;

/**
 * The usual lifts, each the one machine with its own sizes. Every figure is a usual one from general knowledge of
 * such lifts, and no maker's or any one lift's.
 */
public record Lifts() {

    /** A chairlift for four whose chairs never let go: 2.3 m a second everywhere, a chair every 6 seconds. */
    public Lift fixedChair() {
        return new Lift(new Ropeways.FixedGripChairlift(), new Chair(new ChairSpec(4)), 420, 800, 230, 230, 6, 1_400,
                50, 100);
    }

    /** A chairlift for six whose chairs let go: 5 m a second on the line, 1 in a station, one every 6 seconds. */
    public Lift detachableChair() {
        return new Lift(new Ropeways.DetachableChairlift(), new Chair(new ChairSpec(6)), 520, 800, 500, 100, 6,
                2_200, 50, 100);
    }

    /** A gondola of cabins for eight: 6 m a second on the line, 0.3 in a station, a cabin every 12 seconds. */
    public Lift gondola() {
        return new Lift(new Ropeways.GondolaLift(), new Cabin(), 600, 1_000, 600, 30, 12, 2_600, 0, 150);
    }
}
