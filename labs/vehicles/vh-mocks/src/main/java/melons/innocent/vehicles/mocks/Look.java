package melons.innocent.vehicles.mocks;

import com.example.fxsuite.existence.Vehicles;
import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.vehicles.Sheet;

/**
 * How a mock of some kind of vehicle is drawn: in a few dozen plain pieces, about as fine as the walks' bot is, all of
 * them worked out from the boxes, the wheels and whatever else its sheet has. It asks for the boxes the usual sheet of
 * that kind has, by name; so a design's sheet is to be the usual one, changed.
 */
interface Look {

    /** {@code sheet}'s vehicle put into {@code to}, piece by piece. */
    void drawn(Sheet sheet, Shapes to);

    /** The look of every kind there is. */
    record Looks() {

        Look of(final Leaf<?> kind) {
            return switch (kind) {
                case Vehicles.RoadCar car -> new Cars(false);
                case Vehicles.OffRoadCar car -> new Cars(true);
                case Vehicles.Truck truck -> new Trucks();
                case Vehicles.Trailer trailer -> new Trailers();
                case Vehicles.Bus bus -> new Buses();
                case Vehicles.Motorcycle motorcycle -> new Motorcycles();
                case Vehicles.SidecarOutfit outfit -> new Sidecars();
                case Vehicles.Quad quad -> new Quads();
                case Vehicles.FarmTractor tractor -> new FarmTractors();
                case Vehicles.Tracked tracked -> new Bulldozers();
                case Vehicles.Boat boat -> new Boats();
                case Vehicles.TiltRotor rotor -> new TiltRotors();
                default -> throw new IllegalArgumentException(kind.title() + " is no kind of vehicle");
            };
        }
    }
}
