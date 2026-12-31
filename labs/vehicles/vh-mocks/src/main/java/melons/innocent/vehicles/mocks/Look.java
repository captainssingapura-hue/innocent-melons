package melons.innocent.vehicles.mocks;

import com.example.fxsuite.existence.Vehicles;
import com.example.fxsuite.taxonomy.Leaf;

import melons.innocent.core.vehicles.Sheet;

import java.util.Optional;

/**
 * How a mock of some kind of vehicle is drawn: in a few dozen plain pieces, about as fine as the walks' bot is, all of
 * them worked out from the boxes, the wheels and whatever else its sheet has. It asks for the boxes the usual sheet of
 * that kind has, by name; so a design's sheet is to be the usual one, changed.
 */
interface Look {

    /** {@code sheet}'s vehicle put into {@code to}, piece by piece. */
    void drawn(Sheet sheet, Shapes to);

    /** The look of every kind there is; of a design, by what of its own its sheet has. */
    record Looks() {

        Look of(final Mock mock) {
            final Leaf<?> kind = mock.kind();
            return switch (kind) {
                case Vehicles.RoadCar car -> new Cars(false, false);
                case Vehicles.OffRoadCar car -> has(mock, "cage") ? new Buggies(mock.engine().orElseThrow())
                        : has(mock, "bed") ? new Pickups() : new Cars(true, true);
                case Vehicles.MicroVan van -> has(mock, "bed") ? new MicroTrucks() : new Cars(true, false);
                case Vehicles.Trike trike -> has(mock, "hood") ? new Rickshaws(mock.engine().orElseThrow())
                        : new Trikes(mock.engine().orElseThrow());
                case Vehicles.Truck truck -> has(mock, "bonnet") ? new Bonneted() : has(mock, "body") ? new Trucks()
                        : new CabOvers();
                case Vehicles.Trailer trailer -> has(mock, "drawbar") ? new DeckTrailers() : new Trailers();
                case Vehicles.Bus bus -> has(mock, "upper saloon") ? new DoubleDeckers() : new Buses();
                case Vehicles.Motorcycle motorcycle -> new Motorcycles(Optional.empty());
                case Vehicles.SidecarOutfit outfit -> new Sidecars(mock.engine().orElseThrow());
                case Vehicles.Quad quad -> new Quads(mock.engine().orElseThrow());
                case Vehicles.FarmTractor tractor -> new FarmTractors();
                case Vehicles.Tracked tracked -> new Bulldozers();
                case Vehicles.Boat boat -> new Boats();
                case Vehicles.TiltRotor rotor -> new TiltRotors();
                case Vehicles.Gyroplane gyroplane -> new Gyroplanes(mock.engine().orElseGet(() -> new Engines().of(kind)
                        .orElseThrow()));
                case Vehicles.Helicopter helicopter -> new Helicopters();
                case Vehicles.TandemHelicopter helicopter -> new Tandems();
                case Vehicles.CoaxialHelicopter helicopter -> new Coaxials();
                case Vehicles.Aeroplane aeroplane -> has(mock, "left nacelle") ? new TwinOtters()
                        : has(mock, "cockpit") ? new Tumblers() : has(mock, "hold") ? new Freighters() : new Porters();
                case Vehicles.Multicopter multicopter -> new Quadrotors(mock.engine().orElseGet(() -> new Engines().of(
                        kind).orElseThrow()));
                case Vehicles.Airliner airliner -> new Airliners(has(mock, "two decks") ? new Liners().twoDecked()
                        : has(mock, "hump") ? new Liners().humped()
                        : has(mock, "long body") ? new Liners().bigTwin()
                        : has(mock, "wide body") ? new Liners().twoAisles()
                        : new Liners().singleAisle());
                case Vehicles.Airship airship -> new Airships();
                default -> throw new IllegalArgumentException(kind.title() + " is no kind of vehicle");
            };
        }

        private boolean has(final Mock mock, final String box) {
            return mock.sheet().blocks().stream().anyMatch(block -> block.name().equals(box));
        }
    }
}
