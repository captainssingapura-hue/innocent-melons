package melons.innocent.core.flying;

import melons.innocent.core.air.Air;
import melons.innocent.core.vehicles.FanJet;
import melons.innocent.core.vehicles.Fed;
import melons.innocent.core.vehicles.Piston;
import melons.innocent.core.vehicles.Turbine;

/**
 * What an aircraft's motors have their power from, whichever that is, as a value stepped along with them: in watts, as
 * the motors turn the rotors with them. The flying engine knows nothing of it but this.
 */
public interface Supply {

    /** How much there is at this moment, at the most. */
    double most();

    /** How much there is for as long as it goes on so, which whoever flies it counts on. */
    double steady();

    /** It {@code seconds} on, having given so many {@code watts} for them. */
    Supply given(double watts, double seconds);

    /** It in {@code air}, which what burns something has the less of the thinner it is; the same, of what does not. */
    default Supply in(final Air air) {
        return this;
    }

    /** It in {@code air} that it goes through so {@code fast}, in metres a second: which only a jet minds. */
    default Supply in(final Air air, final double fast) {
        return in(air);
    }

    /** Whether the {@code k}th of its engines runs, where it has several. */
    default boolean runs(final int k) {
        return steady() > 0;
    }

    /**
     * How much of what it was full of it has burnt, in kilograms, which it is so much lighter for: only of a jet, which
     * burns enough for that to tell.
     */
    default double spent() {
        return 0;
    }

    /** It with its engine to run, or stopped, as {@code told}; the same, of what has none. */
    default Supply switched(final Switched told) {
        return this;
    }

    /**
     * What an aeroplane's propellers, or its jets, are turned by, its tank full.
     *
     * @param by that
     */
    record Full(Fed by) {

        /** It, running. */
        public Supply supply() {
            return switch (by) {
                case Turbine turbine -> new Turbines(turbine);
                case Piston piston -> new Pistons(piston);
                case FanJet jet -> new Jets(jet);
            };
        }
    }

    /**
     * As much as its motors can take, without end.
     *
     * @param most that
     */
    record Unending(double most) implements Supply {

        @Override
        public double steady() {
            return most;
        }

        @Override
        public Supply given(final double watts, final double seconds) {
            return this;
        }
    }
}
