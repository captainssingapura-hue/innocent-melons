package melons.innocent.lifts.spec;

import java.util.HashSet;
import java.util.List;

/**
 * What a building declares of one bank of lifts.
 *
 * @param shaft    the room it leaves for them
 * @param landings where they stop, the lowest first
 * @param cars     how many there are, side by side
 * @param stated   whatever else it says
 */
public record Bank(Shaft shaft, List<Landing> landings, int cars, Stated stated) {

    public Bank {
        landings = List.copyOf(landings);
        if (landings.size() < 2 || cars < 1) {
            throw new IllegalArgumentException("a bank has a car at least, and two landings to go between");
        }
        if (new HashSet<>(landings.stream().map(Landing::name).toList()).size() < landings.size()) {
            throw new IllegalArgumentException("no two landings have one name");
        }
        for (int at = 1; at < landings.size(); at++) {
            if (landings.get(at).high() <= landings.get(at - 1).high()) {
                throw new IllegalArgumentException("the landings from the lowest up: " + landings.get(at));
            }
        }
    }
}
