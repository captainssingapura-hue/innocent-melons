package melons.innocent.demos.roads.ride;

import melons.innocent.core.flying.Pistons;
import melons.innocent.core.flying.Supply;
import melons.innocent.core.flying.Turbines;
import melons.innocent.vehicles.driven.Generating;

/** What gives an aircraft its power, in words: how its engine runs, what there is beside that, and what is left. */
interface Fuelled {

    /** Whether its engine runs. */
    boolean runs();

    String engine();

    String battery();

    String petrol();

    /** Whether there is something about it that whoever flies it has to know at once. */
    boolean fails();

    /** What {@code supply} is, in words. */
    record Of(Supply supply) {

        Fuelled said() {
            return switch (supply) {
                case Generating generating -> new Fed(generating);
                case Turbines turbines -> new Burning(turbines);
                case Pistons pistons -> new Cranking(pistons);
                default -> throw new IllegalArgumentException("nothing is said of " + supply);
            };
        }
    }
}
