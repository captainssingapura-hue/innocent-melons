package melons.innocent.demos.roads.ride;

import java.util.Optional;

/** A machine that may be in a run, over a road or off it. */
public enum Machine {

    /** The GLM motorcycle; off the road, what is usual of one, its mock. */
    MOTORCYCLE("The motorcycle", true, "motorcycle"),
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
    QUAD("A quad", false, "quad"),
    /** What is usual of a motorcycle with a car made fast to its side, its mock. */
    SIDECAR("A motorcycle and sidecar", false, "sidecar"),
    /** What is usual of a micro van, its mock. */
    MICRO_VAN("A micro van", false, "micro-van"),
    /** The micro van's front, and a bed behind it, its mock. */
    MICRO_TRUCK("A micro truck", false, "micro-truck"),
    /** What is usual of a trike, a motorcycle's front with two wheels behind, its mock. */
    TRIKE("A motor trike", false, "trike"),
    /** One that carries, its mock. */
    CARGO_TRIKE("A cargo trike", false, "cargo-trike"),
    /** One that is hired, its mock. */
    RICKSHAW("An auto-rickshaw", false, "rickshaw"),
    /** An off-road car that is hardly more than its wheels, its mock. */
    BUGGY("A dune buggy", false, "buggy");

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
