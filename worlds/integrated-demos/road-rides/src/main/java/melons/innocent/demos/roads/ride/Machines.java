package melons.innocent.demos.roads.ride;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Which machines there are for what. */
public record Machines() {

    /** Those that may be in a run over a road: the rest are driven off it alone, there being no model of them yet. */
    public Set<Machine> onRoads() {
        return Stream.of(Machine.values()).filter(Machine::onRoads).collect(Collectors.toUnmodifiableSet());
    }

    /** Those that may be driven off it, by themselves. */
    public Set<Machine> offRoads() {
        return Stream.of(Machine.values()).filter(machine -> machine.asked().isPresent()).collect(Collectors
                .toUnmodifiableSet());
    }
}
