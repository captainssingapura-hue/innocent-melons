package melons.innocent.vehicles.mocks;

import com.example.fxsuite.existence.Vehicles;
import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.vehicles.Sheet;

import java.util.stream.Stream;

/**
 * The usual sheet of every kind of vehicle there is: figures of no one make, about the middle of what such vehicles are
 * made as, and estimates all of them. A design says its own where it has them, and only those.
 */
public record Sheets() {

    /** The usual sheet of {@code kind}; refused, of what is no kind of vehicle. */
    public Sheet of(final Leaf<?> kind) {
        final Sheet all = said(kind);
        return new Engines().of(kind).map(engine -> holding(all, engine)).orElse(all);
    }

    /** {@code sheet} with the weight of that engine where it is. */
    Sheet holding(final Sheet sheet, final InIt engine) {
        return new Sheet(sheet.weight().with(Stream.concat(sheet.weight().lumps().stream(), Stream.of(
                engine.lump())).toList()), sheet.carried(), sheet.power(), sheet.blocks());
    }

    private Sheet said(final Leaf<?> kind) {
        return switch (kind) {
            case Vehicles.RoadCar road -> new OnRoads().car();
            case Vehicles.OffRoadCar off -> new OnRoads().offRoadCar();
            case Vehicles.MicroVan van -> new Smalls().microVan();
            case Vehicles.Trike trike -> new Threes().motorTrike();
            case Vehicles.Truck truck -> new Heavy().truck();
            case Vehicles.Bus bus -> new Heavy().bus();
            case Vehicles.Trailer trailer -> new Heavy().trailer();
            case Vehicles.FarmTractor tractor -> new OffRoads().farmTractor();
            case Vehicles.Quad quad -> new OffRoads().quad();
            case Vehicles.Tracked tracked -> new OffRoads().tracked();
            case Vehicles.Motorcycle motorcycle -> new OnRoads().motorcycle();
            case Vehicles.SidecarOutfit outfit -> new OnRoads().sidecarOutfit();
            case Vehicles.Boat boat -> new Elsewhere().boat();
            case Vehicles.TiltRotor rotors -> new PodRotored().tiltRotor();
            case Vehicles.Gyroplane gyroplane -> new AirTurned().gyroplane();
            case Vehicles.Multicopter multicopter -> new Hovering().quadrotor();
            case Vehicles.Helicopter helicopter -> new MainRotored().helicopter();
            case Vehicles.TandemHelicopter helicopter -> new TandemRotored().helicopter();
            case Vehicles.CoaxialHelicopter helicopter -> new CoaxialRotored().helicopter();
            case Vehicles.Aeroplane aeroplane -> new Winged().porter();
            case Vehicles.Airliner airliner -> new JetWinged().singleAisle();
            case Vehicles.Airship airship -> new GasFilled().airship();
            default -> throw new IllegalArgumentException(kind.title() + " is no kind of vehicle");
        };
    }
}
