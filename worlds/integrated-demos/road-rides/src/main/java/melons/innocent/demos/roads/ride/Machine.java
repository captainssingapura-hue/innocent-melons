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
    BUGGY("A dune buggy", false, "buggy"),
    /** A heavy pickup, its mock. */
    HEAVY_PICKUP("A heavy pickup", false, "heavy-pickup"),
    /** One on six wheels, its mock. */
    DUALLY("A dual-wheel pickup", false, "dually"),
    /** A city's bus with two floors, its mock. */
    DOUBLE_DECKER("A double-deck bus", false, "double-decker"),
    /** The bonneted truck with a body of its own, its mock. */
    AMERICAN_TRUCK("An American rigid truck", false, "american-truck"),
    /** The bonneted road tractor by itself, its mock. */
    AMERICAN_TRACTOR("An American road tractor", false, "american-tractor"),
    /** The European one, its mock. */
    EUROPEAN_TRACTOR("A European road tractor", false, "european-tractor"),
    /** The bonneted one with its semi-trailer. */
    AMERICAN_SEMI("An American semi-trailer truck", false, "american-semi"),
    /** The European one with its own. */
    EUROPEAN_SEMI("A European semi-trailer truck", false, "european-semi"),
    /** The bonneted truck with a trailer on its hook. */
    TRUCK_AND_TRAILER("An American truck and trailer", false, "truck-and-trailer"),
    /** What rolls on three wheels, and flies. */
    GYROPLANE("A light gyroplane", false, "gyroplane"),
    /** What stands in the air on four rotors, and rolls on nothing. */
    QUADROTOR("A manned quadrotor", false, "quadrotor"),
    /** What flies on one large rotor and rolls on three wheels. */
    HELICOPTER("A Black Hawk helicopter", false, "helicopter"),
    /** What flies on two, one behind the other, and rolls on six. */
    CHINOOK("A Chinook helicopter", false, "chinook"),
    /** What flies on two, one over the other, and rolls on four. */
    KA_52("A Ka-52 helicopter", false, "ka-52"),
    /** What flies on two rotors on pods, which stand up to lift it and are turned ahead to pull it on its wings. */
    TILTROTOR("A tiltrotor, its rotors on pods that turn", false,
            "tiltrotor"),
    /** What gas holds up, and propellers that swivel take along. */
    AIRSHIP("An airship", false, "airship"),
    /** An aeroplane for short strips, one propeller before it, flown by its own system or by hand. */
    PORTER("A Turbo Porter aeroplane", false, "porter"),
    /** One with an engine on each wing, which flies on with one. */
    TWIN_OTTER("A Twin Otter aeroplane", false, "twin-otter"),
    /** One flown any way up. */
    AEROBATIC("An aerobatic aeroplane", false, "aerobatic"),
    /** One with four engines, which carries vehicles. */
    HERCULES("A Hercules aeroplane", false, "hercules"),
    /** One with an aisle, two jets and wheels that fold, which goes nearly as fast as sound. */
    AIRLINER("A 737 MAX alike airliner", false, "airliner"),
    /** One with two aisles, and long wings that bend. */
    TWO_AISLES("A 787-9 alike airliner", false, "787"),
    /** The largest with two engines, and six wheels to a leg. */
    BIG_TWIN("A 777-300ER alike airliner", false, "777"),
    /** The one with four engines and a hump. */
    HUMPED("A 747-8 alike airliner", false, "747"),
    /** The one with two decks from end to end. */
    TWO_DECKED("An A380 alike airliner", false, "380");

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
