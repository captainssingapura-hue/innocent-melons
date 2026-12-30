package melons.innocent.powertrain.mocks;

/** The engine and the gears usual in each kind of thing that is driven, for one there is no made engine for yet. */
public enum UsualUnit {
    CAR,
    OFF_ROAD_CAR,
    MOTORCYCLE,
    SIDECAR_OUTFIT,
    QUAD,
    MICRO_VAN,
    MICRO_TRUCK,
    CRUISER,
    RICKSHAW,
    BUGGY,
    TRACTOR,
    TRUCK,
    AMERICAN_HAULER,
    EUROPEAN_HAULER,
    HEAVY_PICKUP,
    BUS,
    GYROPLANE,
    MULTICOPTER,
    AEROBATIC;

    /** It, each as its sheet says. */
    public MockUnit unit() {
        final UsualMotors motors = new UsualMotors();
        final UsualGears gears = new UsualGears();
        return switch (this) {
            case CAR -> new MockUnit(motors.car(), gears.car());
            case OFF_ROAD_CAR -> new MockUnit(motors.offRoad(), gears.offRoad());
            case MOTORCYCLE -> new MockUnit(motors.motorcycle(), gears.motorcycle());
            case SIDECAR_OUTFIT -> new MockUnit(motors.outfit(), gears.outfit());
            case QUAD -> new MockUnit(motors.quad(), gears.quad());
            case MICRO_VAN -> new MockUnit(motors.microVan(), gears.microVan());
            case MICRO_TRUCK -> new MockUnit(motors.microTruck(), gears.microTruck());
            case CRUISER -> new MockUnit(motors.cruiser(), gears.cruiser());
            case RICKSHAW -> new MockUnit(motors.rickshaw(), gears.rickshaw());
            case BUGGY -> new MockUnit(motors.buggy(), gears.buggy());
            case TRACTOR -> new MockUnit(motors.tractor(), gears.tractor());
            case TRUCK -> new MockUnit(motors.truck(), gears.truck());
            case AMERICAN_HAULER -> new MockUnit(motors.americanHauler(), gears.americanHauler());
            case EUROPEAN_HAULER -> new MockUnit(motors.europeanHauler(), gears.europeanHauler());
            case HEAVY_PICKUP -> new MockUnit(motors.heavyPickup(), gears.heavyPickup());
            case BUS -> new MockUnit(motors.bus(), gears.bus());
            case GYROPLANE -> new MockUnit(motors.gyroplane(), gears.gyroplane());
            case AEROBATIC -> new MockUnit(motors.aerobatic(), gears.gyroplane());
            // it turns a generator, as straight as another turns a propeller
            case MULTICOPTER -> new MockUnit(motors.multicopter(), gears.gyroplane());
        };
    }
}
