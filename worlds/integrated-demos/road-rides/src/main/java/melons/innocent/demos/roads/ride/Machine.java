package melons.innocent.demos.roads.ride;

import java.util.Optional;

/** A machine that may be in a run, over a road or off it. */
public enum Machine {

    /** The GLM motorcycle. */
    MOTORCYCLE("The motorcycle", true, null),
    /** The large SUV. */
    SUV("The large SUV", true, ""),
    /** The retro saloon. */
    SALOON("The retro saloon", true, "santana"),
    /** What is usual of a truck with a body of its own, its mock. */
    TRUCK("A truck", false, "truck"),
    /** What is usual of a city's bus, its mock. */
    BUS("A bus", false, "bus"),
    /** What is usual of a farm's tractor, its mock. */
    FARM_TRACTOR("A farm tractor", false, "farm-tractor"),
    /** What is usual of a quad, its mock. */
    QUAD("A quad", false, "quad");

    private final String called;
    private final boolean roads;
    private final String asked;

    Machine(final String called, final boolean roads, final String asked) {
        this.called = called;
        this.roads = roads;
        this.asked = asked;
    }

    /** What it is called. */
    public String called() {
        return called;
    }

    /** Whether it may be in a run over a road. */
    public boolean onRoads() {
        return roads;
    }

    /** What {@code -Dride.car=} says for it to be driven off the road; nothing, where it is not. */
    public Optional<String> asked() {
        return Optional.ofNullable(asked);
    }
}
