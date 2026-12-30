package melons.innocent.vehicles.mocks;

import com.example.fxsuite.existence.Vehicles;
import com.example.fxsuite.taxonomy.Leaf;

import melons.innocent.core.motion.Spot;
import melons.innocent.powertrain.mocks.UsualUnit;

import java.util.Optional;

/** The engine usual in every kind of vehicle that has one it is driven or flown by, and where in it that sits. */
public record Engines() {

    /** That in {@code kind}; nothing, where nothing turns wheels. */
    public Optional<InIt> of(final Leaf<?> kind) {
        return Optional.ofNullable(switch (kind) {
            // across, just ahead of the wheels it turns
            case Vehicles.RoadCar car -> in(UsualUnit.CAR, 0.5, 0.12);
            case Vehicles.OffRoadCar car -> in(UsualUnit.OFF_ROAD_CAR, 0.75, -0.15);
            // under its front seats, behind the wheels there
            case Vehicles.MicroVan van -> in(UsualUnit.MICRO_VAN, 0.45, -0.55);
            // under its cab, and behind its back axle
            case Vehicles.Truck truck -> in(UsualUnit.TRUCK, 1, -0.1);
            case Vehicles.Bus bus -> in(UsualUnit.BUS, 0.8, -8.4);
            case Vehicles.FarmTractor tractor -> in(UsualUnit.TRACTOR, 1.1, -0.45);
            // between its wheels, low
            case Vehicles.Quad quad -> in(UsualUnit.QUAD, 0.45, -0.68);
            case Vehicles.Motorcycle motorcycle -> in(UsualUnit.MOTORCYCLE, 0.42, -0.74);
            case Vehicles.Trike trike -> in(UsualUnit.CRUISER, 0.46, -0.82);
            case Vehicles.SidecarOutfit outfit -> in(UsualUnit.SIDECAR_OUTFIT, 0.42, -0.74);
            // behind its mast, its propeller on it
            case Vehicles.Gyroplane gyroplane -> in(UsualUnit.GYROPLANE, 1.25, -2.05);
            // behind whoever flies it, its generator on it
            case Vehicles.Multicopter multicopter -> in(UsualUnit.MULTICOPTER, 1.02, -0.92);
            // at its tail, the only one of its three that is not out at a side
            case Vehicles.Airship airship -> in(UsualUnit.AEROBATIC, 10.3, -37);
            default -> null;
        });
    }

    private InIt in(final UsualUnit unit, final double high, final double ahead) {
        return new InIt(unit, new Spot(0, high, ahead));
    }
}
