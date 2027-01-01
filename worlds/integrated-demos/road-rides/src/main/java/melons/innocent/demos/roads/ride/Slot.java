package melons.innocent.demos.roads.ride;

import java.util.List;
import java.util.Set;

/** A place for one machine of a type, beside those of the others: any of its type stands in it, one at a time. */
public enum Slot {

    BIKES("Motorcycles and trikes", Machine.MOTORCYCLE, Machine.SIDECAR, Machine.QUAD, Machine.TRIKE,
            Machine.CARGO_TRIKE, Machine.RICKSHAW),
    CARS("Cars and pickups", Machine.SUV, Machine.SALOON, Machine.BUGGY, Machine.MICRO_VAN, Machine.MICRO_TRUCK,
            Machine.HEAVY_PICKUP, Machine.DUALLY),
    HEAVIES("Trucks, buses and tractors", Machine.TRUCK, Machine.BUS, Machine.DOUBLE_DECKER, Machine.FARM_TRACTOR,
            Machine.AMERICAN_TRUCK, Machine.AMERICAN_TRACTOR, Machine.EUROPEAN_TRACTOR, Machine.AMERICAN_SEMI,
            Machine.EUROPEAN_SEMI, Machine.TRUCK_AND_TRAILER),
    HELICOPTERS("Helicopters", Machine.HELICOPTER, Machine.CHINOOK, Machine.KA_52),
    AEROPLANES("Aeroplanes", Machine.PORTER, Machine.TWIN_OTTER, Machine.AEROBATIC, Machine.HERCULES,
            Machine.AIRLINER, Machine.TWO_AISLES, Machine.BIG_TWIN, Machine.HUMPED, Machine.TWO_DECKED),
    OTHERS("Other aircraft", Machine.QUADROTOR, Machine.GYROPLANE, Machine.TILTROTOR, Machine.AIRSHIP);

    private final String called;
    private final List<Machine> all;

    Slot(final String called, final Machine... all) {
        this.called = called;
        this.all = List.of(all);
    }

    public String called() {
        return called;
    }

    /** What may stand in it. */
    public List<Machine> all() {
        return all;
    }

    /** What stands in it to begin with: the first of its own that is among {@code asked}, or its first. */
    public Machine first(final Set<Machine> asked) {
        return all.stream().filter(asked::contains).findFirst().orElse(all.getFirst());
    }
}
