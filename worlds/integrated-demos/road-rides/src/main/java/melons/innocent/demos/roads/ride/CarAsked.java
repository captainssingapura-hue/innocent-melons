package melons.innocent.demos.roads.ride;

import com.example.fxsuite.existence.Vehicles;

import melons.innocent.vehicles.mocks.Design;
import melons.innocent.vehicles.mocks.Drawn;

import java.util.Locale;

/**
 * What the run asks to drive: the large SUV, or where it says {@code -Dride.car=santana} the retro saloon, or
 * {@code -Dride.car=tractor} the road tractor; off the road, {@code truck}, {@code bus}, {@code farm-tractor},
 * {@code quad}, {@code motorcycle} and {@code sidecar} too; and where it says {@code -Dride.mock=true}, that one's
 * mock.
 */
record CarAsked() {

    /** What is driven off the road: any of those, or what is usual of a kind there is no model of yet. */
    Driveable offRoad() {
        return offRoad(System.getProperty("ride.car", "").toLowerCase(Locale.ROOT));
    }

    /** The one that {@code asked} would have: any but the others' words is the large SUV. */
    Driveable offRoad(final String asked) {
        return switch (asked) {
            case "truck" -> new UsualVehicle(new Vehicles.Truck());
            case "bus" -> new UsualVehicle(new Vehicles.Bus());
            case "farm-tractor" -> new UsualVehicle(new Vehicles.FarmTractor());
            case "quad" -> new UsualVehicle(new Vehicles.Quad());
            case "motorcycle" -> new UsualVehicle(new Vehicles.Motorcycle());
            case "sidecar" -> new UsualVehicle(new Vehicles.SidecarOutfit());
            case "micro-van" -> new UsualVehicle(new Vehicles.MicroVan());
            case "trike" -> new UsualVehicle(new Vehicles.Trike());
            case "micro-truck" -> new UsualVehicle(Design.MICRO_TRUCK.proxy());
            case "cargo-trike" -> new UsualVehicle(Design.CARGO_TRIKE.proxy());
            case "rickshaw" -> new UsualVehicle(Design.RICKSHAW.proxy());
            case "buggy" -> new UsualVehicle(Design.BUGGY.proxy());
            case "heavy-pickup" -> new UsualVehicle(Design.HEAVY_PICKUP.proxy());
            case "dually" -> new UsualVehicle(Design.DUALLY.proxy());
            case "double-decker" -> new UsualVehicle(Design.DOUBLE_DECKER.proxy());
            case "american-truck" -> new UsualVehicle(Design.AMERICAN_TRUCK.proxy());
            case "american-tractor" -> new UsualVehicle(Design.AMERICAN_TRACTOR.proxy());
            case "european-tractor" -> new UsualVehicle(Design.EUROPEAN_TRACTOR.proxy());
            case "american-semi" -> new WithTrailer(Design.AMERICAN_TRACTOR, Drawn.AMERICAN_TRAILER);
            case "european-semi" -> new WithTrailer(Design.EUROPEAN_TRACTOR, Drawn.EUROPEAN_TRAILER);
            case "truck-and-trailer" -> new WithTrailer(Design.AMERICAN_TRUCK, Drawn.DECK_TRAILER);
            case "gyroplane" -> new Aircraft(new Vehicles.Gyroplane());
            case "quadrotor" -> new Aircraft();
            case "helicopter" -> new Aircraft(new Vehicles.Helicopter());
            case "chinook" -> new Aircraft(new Vehicles.TandemHelicopter());
            case "ka-52" -> new Aircraft(new Vehicles.CoaxialHelicopter());
            case "tiltrotor" -> new Aircraft(new Vehicles.TiltRotor());
            case "airship" -> new Aircraft(new Vehicles.Airship());
            case "airliner" -> new Aircraft(new Vehicles.Airliner());
            case "787" -> new Aircraft(Design.TWO_AISLES.proxy());
            case "777" -> new Aircraft(Design.BIG_TWIN.proxy());
            case "747" -> new Aircraft(Design.HUMPED.proxy());
            case "380" -> new Aircraft(Design.TWO_DECKED.proxy());
            case "porter" -> new Aircraft(new Vehicles.Aeroplane());
            case "twin-otter" -> new Aircraft(Design.TWIN_OTTER.proxy());
            case "hercules" -> new Aircraft(Design.FREIGHTER.proxy());
            case "aerobatic" -> new Aircraft(Design.AEROBATIC.proxy());
            default -> car(asked);
        };
    }

    CarOnRoad car() {
        return car(System.getProperty("ride.car", "").toLowerCase(Locale.ROOT));
    }

    private CarOnRoad car(final String asked) {
        final CarOnRoad car = "tractor".equals(asked) ? new Tractor() : new GlmCar("santana".equals(asked));
        return Boolean.getBoolean("ride.mock") ? new MockCar(car) : car;
    }
}
