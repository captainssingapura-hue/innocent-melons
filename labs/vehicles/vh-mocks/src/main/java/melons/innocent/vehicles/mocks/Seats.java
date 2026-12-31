package melons.innocent.vehicles.mocks;

import com.example.fxsuite.existence.Vehicles;
import com.example.fxsuite.taxonomy.Leaf;

import melons.innocent.core.motion.Spot;

import java.util.Optional;

/** Where the eyes of whoever drives the usual vehicle of every kind are, in metres from its nought. */
public record Seats() {

    /** Those of {@code kind}; nothing, where nobody sits in it to drive or fly it. */
    public Optional<Spot> of(final Leaf<?> kind) {
        return Optional.ofNullable(switch (kind) {
            case Vehicles.RoadCar car -> new Spot(-0.36, 1.19, -1.62);
            case Vehicles.OffRoadCar car -> new Spot(-0.4, 1.58, -1.5);
            case Vehicles.MicroVan van -> new Spot(-0.36, 1.5, -0.42);
            case Vehicles.Truck truck -> new Spot(-0.62, 2.35, 0.35);
            case Vehicles.Bus bus -> new Spot(-0.65, 1.95, 1.7);
            case Vehicles.FarmTractor tractor -> new Spot(0, 2.2, -2.3);
            case Vehicles.Quad quad -> new Spot(0, 1.72, -0.64);
            case Vehicles.Motorcycle motorcycle -> new Spot(0, 1.67, -0.69);
            case Vehicles.SidecarOutfit outfit -> new Spot(0, 1.67, -0.69);
            case Vehicles.Trike trike -> new Spot(0, 1.65, -0.87);
            case Vehicles.Gyroplane gyroplane -> new Spot(0, 1.641, 0.98);
            case Vehicles.Multicopter multicopter -> new Spot(0, 1.56, 0.06);
            case Vehicles.Helicopter helicopter -> new Spot(0.46, 1.862, 3.479);
            case Vehicles.TandemHelicopter helicopter -> new Spot(0.52, 2.022, 6.049);
            case Vehicles.CoaxialHelicopter helicopter -> new Spot(-0.45, 2.142, 2.449);
            case Vehicles.TiltRotor rotor -> new Spot(0.5, 2.322, 5.349);
            case Vehicles.Aeroplane aeroplane -> new Spot(-0.32, 2.122, 1.169);
            case Vehicles.Airliner airliner -> new Spot(-0.53, 3.652, 15.239);
            case Vehicles.Airship airship -> new Spot(0.5, 2.262, 11.849);
            default -> null;
        });
    }
}
