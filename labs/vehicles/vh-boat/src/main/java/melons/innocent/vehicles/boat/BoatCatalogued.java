package melons.innocent.vehicles.boat;

import com.example.fxsuite.catalogue.Entry;
import com.example.fxsuite.catalogue.Gives;
import com.example.fxsuite.catalogue.Named;
import com.example.fxsuite.existence.Vehicles;

import java.util.List;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.vehicles.mocks.Sheets;
import melons.innocent.vehicles.mocks.UsualVehicles;

/** The river boat, for the catalogue. */
public record BoatCatalogued() {

    private static final double CM = 100;

    /** What is usual of a boat, as long, as wide and as deep in the water as this one. */
    private Sheet sheet() {
        final RiverBoat boat = new RiverBoat();
        final Sheet usual = new Sheets().of(new Vehicles.Boat());
        final double half = boat.beam() / 2 / CM;
        final double end = boat.length() / 2 / CM;
        final Carried.Afloat afloat = (Carried.Afloat) usual.carried();
        return new Sheet(usual.weight(), new Carried.Afloat(boat.length() / CM, boat.beam() / CM, boat.draught() / CM,
                afloat.rudder()), usual.power(), usual.blocks()).within(new Spot(-half, 0, -end), new Spot(half,
                        usual.most().up(), end));
    }

    /** It alone. */
    public List<Entry> entries() {
        return List.of(new UsualVehicles().mocked(new Entry("river boat", new Named<>(new Vehicles.Boat(), "River boat"), "A Singapore river boat"
                + " in its livery, with a timber cabin and a wheelhouse."), this::sheet).giving(Gives.PARTS, RiverBoat.class,
                        RiverBoat::new).giving(Gives.STATES, RiverBoat.class, RiverBoat::new));
    }
}
