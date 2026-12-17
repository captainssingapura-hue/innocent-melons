package melons.innocent.lifts.spec;

import java.util.List;
import java.util.OptionalInt;
import java.util.stream.IntStream;

/**
 * One lift with everything said: what there is to be built, and what it is moved by.
 *
 * @param shaft    its own share of the shaft
 * @param landings where it stops, the lowest first
 * @param car      its car
 * @param doorway  the car's opening
 * @param opening  each landing's, as wide as that or wider
 * @param works    what moves it
 * @param lining   what it is lined with
 */
public record Lift(Shaft shaft, List<Landing> landings, Car car, Doorway doorway, Doorway opening, Works works,
                   Lining lining) {

    public Lift {
        landings = List.copyOf(landings);
    }

    /** How far its car goes in all. */
    public double travel() {
        return landings.getLast().high() - landings.getFirst().high();
    }

    /** Which landing is called {@code name}, from nothing for the lowest; nothing, where it stops at none so called. */
    public OptionalInt named(final String name) {
        return IntStream.range(0, landings.size())
                .filter(at -> landings.get(at).name().equalsIgnoreCase(name.strip())).findFirst();
    }
}
